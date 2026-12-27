package com.ukbuild.padlink;

import android.Manifest;
import android.app.*;
import android.bluetooth.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.graphics.drawable.Icon;
import android.location.LocationManager;
import android.net.*;
import android.net.wifi.*;
import android.os.*;
import android.provider.Settings;

/**
 * Lightweight foreground monitor for the optional automation toggles.
 * Runs only while at least one toggle is enabled (or the boot trigger is pending).
 * API 26+ blocks manifest-registered ACTION_SCREEN_ON / ACTION_POWER_CONNECTED,
 * so those are received dynamically here, in a foreground service.
 */
public final class AutoMonitor extends Service {
    static final String CHANNEL="automation",ALERT_CHANNEL="automationAlert";
    static final int ID=60,ALERT_ID=61;
    static final long AUTO_COOLDOWN=90000, RECOVER_COOLDOWN=120000;
    static final long KEEP_INTERVAL=20000L;
    static final long KEEP_CONNECT_TIMEOUT=15000L;
    static final long KEEP_PROXY_TIMEOUT=8000L;
    static final long WIFI_RECHECK_DELAY=1200L;
    static final long[] KEEP_BACKOFF={3000L,10000L,30000L};
    static AutoMonitor running;
    final Handler handler=new Handler(Looper.getMainLooper());
    boolean power,screen,recoverEnabled,bootPending,onHotspot,eventsRegistered;
    boolean keepAlive,keepPaused,keepRegistered,keepConnected,keepConnecting,keepPendingProxy,registering,ending;
    int keepRetry,keepRegRetry;
    BluetoothAdapter bt;
    BluetoothHidDevice keepHid;
    BluetoothDevice keepPhone;
    PowerManager.WakeLock keepWake;
    ConnectivityManager cm;
    ConnectivityManager.NetworkCallback wifiCallback;
    BroadcastReceiver events;
    static SharedPreferences prefs(Context c){return HotspotService.prefs(c);}
    /**
     * Keep-alive runs only when the toggle is on for a remembered iPhone and the user has not
     * stopped the keyboard manually. After "키보드 종료" the saved toggle stays on, but the link
     * must not come back by itself when the app is sent to the background or the screen turns off.
     */
    static boolean keepAliveEnabled(SharedPreferences p,boolean keyboardPaused){
        return p.getBoolean("keepAlive",false)&&!p.getString("lastHidAddress","").isEmpty()&&!keyboardPaused;
    }
    static boolean keepAliveOn(Context c){return keepAliveEnabled(prefs(c),false);}
    static boolean isKeepAlive(Context c){return keepAliveOn(c);}
    static boolean active(Context c){
        SharedPreferences p=prefs(c);
        return Smart.extra(c)||p.getBoolean("autoOnPower",false)||p.getBoolean("autoOnScreen",false)
            ||(p.getBoolean("wifiRecover",false)&&!p.getString("hotspot","").isEmpty())
            ||keepAliveOn(c);
    }
    static boolean bootOn(Context c){
        SharedPreferences p=prefs(c);
        return p.getBoolean("autoOnBoot",false)&&!p.getString("lastHidAddress","").isEmpty();
    }
    static BluetoothHidDevice sharedHid(){
        AutoMonitor m=running;
        return m!=null&&m.keepRegistered&&m.keepHid!=null?m.keepHid:null;
    }
    static BluetoothDevice sharedPhone(){
        AutoMonitor m=running;
        return m!=null&&m.keepRegistered&&m.keepPhone!=null?m.keepPhone:null;
    }
    static boolean sharedConnected(){
        AutoMonitor m=running;
        return m!=null&&m.keepRegistered&&m.keepConnected&&m.keepHid!=null;
    }
    static void nudgeShared(){
        AutoMonitor m=running;
        if(m!=null)m.keepConnectNow();
    }
    static void reload(Context c){
        AutoMonitor m=running;
        if(!active(c)&&(m==null||!m.bootPending)){
            if(m!=null)c.stopService(new Intent(c,AutoMonitor.class));
            return;
        }
        if(m!=null)m.reloadKeep();else sync(c);
    }
    static void suspendShared(Context c){
        AutoMonitor m=running;
        if(m!=null){m.keepPaused=true;m.releaseKeep();m.notifyState();}
    }
    /** Clears a manual keyboard stop and hands the link back to keep-alive (explicit connect or toggle on). */
    static void resume(Context c){
        AutoMonitor m=running;
        if(m!=null&&!m.ending){m.keepPaused=false;m.reloadKeep();}
        else sync(c);
    }
    static void sync(Context c){
        if(active(c)){
            try{c.startForegroundService(new Intent(c,AutoMonitor.class));}catch(RuntimeException ignored){}
        }else if(running!=null&&!running.bootPending){
            c.stopService(new Intent(c,AutoMonitor.class));
        }
    }
    static PendingIntent autoOffIntent(Context c){
        Intent i=new Intent(c,AutoOffReceiver.class).setAction(AutoOffReceiver.ACTION);
        return PendingIntent.getBroadcast(c,77,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    }
    static void cancelAutoOff(Context c){
        try{
            AlarmManager am=c.getSystemService(AlarmManager.class);
            if(am!=null)am.cancel(autoOffIntent(c));
        }catch(RuntimeException ignored){}
        prefs(c).edit().remove("autoOffAt").apply();
        AutoMonitor m=running;
        if(m!=null)m.handler.removeCallbacks(m.autoOffTask);
    }
    static void scheduleAutoOff(Context c){
        cancelAutoOff(c);
        int minutes=prefs(c).getInt("autoOffMinutes",0);
        if(minutes<=0)return;
        long at=System.currentTimeMillis()+minutes*60000L;
        try{
            AlarmManager am=c.getSystemService(AlarmManager.class);
            if(am!=null)am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,autoOffIntent(c));
        }catch(RuntimeException ignored){}
        prefs(c).edit().putLong("autoOffAt",at).apply();
        AutoMonitor m=running;
        if(m!=null)m.armAutoOff(at);
    }
    static void restoreAutoOff(Context c){
        long at=prefs(c).getLong("autoOffAt",0);
        if(at<=System.currentTimeMillis()||prefs(c).getInt("autoOffMinutes",0)<=0){
            prefs(c).edit().remove("autoOffAt").apply();return;
        }
        try{
            AlarmManager am=c.getSystemService(AlarmManager.class);
            if(am!=null)am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,autoOffIntent(c));
        }catch(RuntimeException ignored){}
        AutoMonitor m=running;
        if(m!=null)m.armAutoOff(at);
    }
    /** Shared by AutoOffReceiver (alarm) and the in-service timer. Runs once per stored deadline. */
    static void fireAutoOff(Context c){
        SharedPreferences p=prefs(c);
        long at=p.getLong("autoOffAt",0);
        if(at<=0)return;
        p.edit().remove("autoOffAt").apply();
        try{
            AlarmManager am=c.getSystemService(AlarmManager.class);
            if(am!=null)am.cancel(autoOffIntent(c));
        }catch(RuntimeException ignored){}
        AutoMonitor m=running;
        if(m!=null)m.handler.removeCallbacks(m.autoOffTask);
        KeyguardManager km=c.getSystemService(KeyguardManager.class);
        if(km!=null&&km.isDeviceLocked()){
            // The shortcut cannot be sent while locked. Keep the deadline gone but offer the
            // off action again from a notification instead of failing silently in the service.
            HotspotService.result(c,"자동 끄기 · 잠금 상태");
            notifyAutoOff(c);
            return;
        }
        if(m!=null&&m.startHotspot(31))return;
        try{c.startForegroundService(HotspotService.intent(c,31));}
        catch(RuntimeException e){notifyAutoOff(c);}
    }
    static void notifyAutoOff(Context c){
        NotificationManager nm=c.getSystemService(NotificationManager.class);
        if(nm==null)return;
        nm.createNotificationChannel(new NotificationChannel(ALERT_CHANNEL,Lang.t(c,"자동화 알림"),NotificationManager.IMPORTANCE_DEFAULT));
        int flags=PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE;
        PendingIntent off=PendingIntent.getService(c,37,HotspotService.intent(c,31),flags);
        Notification n=new Notification.Builder(c,ALERT_CHANNEL).setSmallIcon(R.drawable.tile)
            .setContentTitle("PadLink · "+Lang.t(c,"자동 끄기 시간")).setContentText(Lang.t(c,"자동 끄기 시간이 되었습니다."))
            .setAutoCancel(true).setContentIntent(PendingIntent.getActivity(c,38,new Intent(c,Home.class),flags))
            .addAction(new Notification.Action.Builder(Icon.createWithResource(c,R.drawable.tile),Lang.t(c,"끄기"),off).build()).build();
        try{nm.notify(ALERT_ID,n);}catch(RuntimeException ignored){}
    }
    public IBinder onBind(Intent intent){return null;}
    void createChannels(){
        NotificationManager nm=getSystemService(NotificationManager.class);
        if(nm==null)return;
        nm.createNotificationChannel(new NotificationChannel(CHANNEL,Lang.t(this,"자동화"),NotificationManager.IMPORTANCE_LOW));
        nm.createNotificationChannel(new NotificationChannel(ALERT_CHANNEL,Lang.t(this,"자동화 알림"),NotificationManager.IMPORTANCE_DEFAULT));
    }
    static String join(String a,String b){
        return a==null||a.isEmpty()?b:a+" · "+b;
    }
    String stateText(){
        String text=null;
        if(keepAlive){
            String k=keepConnected?"스마트 잠금 연결 유지 중":keepRegistered?"스마트 잠금 재연결 중":"스마트 잠금 연결 준비 중";
            text=Lang.t(this,k);
        }
        if(power||screen)text=join(text,Lang.t(this,"자동 켜기 대기 중"));
        if(recoverEnabled)text=join(text,Lang.t(this,"Wi-Fi 끊김 감시 중"));
        if(text==null&&bootPending)text=Lang.t(this,"재부팅 시 자동 실행");
        return text==null?Lang.t(this,"자동화"):text;
    }
    Notification notification(){
        return new Notification.Builder(this,CHANNEL).setSmallIcon(R.drawable.tile)
            .setContentTitle("PadLink").setContentText(stateText()).setOnlyAlertOnce(true)
            .setOngoing(true).setCategory(Notification.CATEGORY_SERVICE).build();
    }
    void notifyState(){
        NotificationManager nm=getSystemService(NotificationManager.class);
        if(nm==null)return;
        try{nm.notify(ID,notification());}catch(RuntimeException ignored){}
    }
    boolean startForegroundSafe(){
        try{
            Notification n=notification();
            if(Build.VERSION.SDK_INT<29){startForeground(ID,n);return true;}
            int type=ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE;
            if((Session.enabled(this)||Rules.active(this)||recoverEnabled||power||screen)&&checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED){
                try{startForeground(ID,n,type|ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);return true;}
                catch(SecurityException ignored){}
            }
            startForeground(ID,n,type);
            return true;
        }catch(RuntimeException e){return false;}
    }
    public int onStartCommand(Intent i,int flags,int id){
        running=this;ending=false;
        SharedPreferences p=prefs(this);
        power=p.getBoolean("autoOnPower",false);
        screen=p.getBoolean("autoOnScreen",false);
        recoverEnabled=p.getBoolean("profilesAuto",false)||p.getBoolean("roam",false)||p.getBoolean("wifiRecover",false)&&!p.getString("hotspot","").isEmpty();
        keepAlive=keepAliveEnabled(p,keepPaused);
        boolean fromBoot=i!=null&&"boot".equals(i.getAction());
        if(fromBoot&&bootOn(this))bootPending=true;
        createChannels();
        if(!startForegroundSafe()){stopSelf();return START_NOT_STICKY;}
        if(!Smart.extra(this)&&!power&&!screen&&!recoverEnabled&&!keepAlive&&!bootPending){
            stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();return START_NOT_STICKY;
        }
        configure();
        if(bootPending)tryBoot();
        return START_STICKY;
    }
    final Runnable widgetPulse=new Runnable(){
        public void run(){
            if(ending||(!Plus.extra(AutoMonitor.this)&&!Session.enabled(AutoMonitor.this)&&prefs(AutoMonitor.this).getInt("goal",0)==0))return;
            Plus.autoProfile(AutoMonitor.this);Session.read(AutoMonitor.this);
            boolean awake=getSystemService(PowerManager.class).isInteractive();
            if(awake&&Session.enabled(AutoMonitor.this))PadWidget.refresh(AutoMonitor.this);
            handler.postDelayed(this,prefs(AutoMonitor.this).getLong("connectAt",0)>0?5000:awake?30000:60000);
        }
    };
    final Rules rules=new Rules(this);
    void configure(){
        rules.configure();Plus.autoProfile(this);
        handler.removeCallbacks(widgetPulse);handler.post(widgetPulse);
        boolean wantEvents=Smart.extra(this)||power||screen||bootPending;
        if(wantEvents&&!eventsRegistered){
            events=new BroadcastReceiver(){
                public void onReceive(Context c,Intent intent){
                    String a=intent==null?null:intent.getAction();
                    if(a==null)return;
                    if(Intent.ACTION_SCREEN_OFF.equals(a))Smart.sleep(c,true);
                    else if(Intent.ACTION_POWER_DISCONNECTED.equals(a)&&prefs(c).getBoolean("unplug",false))Plus.safeOff(c);
                    else if(Intent.ACTION_POWER_CONNECTED.equals(a))onPower();
                    else if(Intent.ACTION_SCREEN_ON.equals(a)||Intent.ACTION_USER_PRESENT.equals(a))onScreen(a);
                }
            };
            IntentFilter f=new IntentFilter();
            f.addAction(Intent.ACTION_SCREEN_ON);f.addAction(Intent.ACTION_SCREEN_OFF);
            f.addAction(Intent.ACTION_USER_PRESENT);
            f.addAction(Intent.ACTION_POWER_CONNECTED);f.addAction(Intent.ACTION_POWER_DISCONNECTED);
            try{
                if(Build.VERSION.SDK_INT>=33)registerReceiver(events,f,Context.RECEIVER_NOT_EXPORTED);
                else registerReceiver(events,f);
                eventsRegistered=true;
            }catch(RuntimeException e){eventsRegistered=false;}
        }else if(!wantEvents&&eventsRegistered){
            try{unregisterReceiver(events);}catch(RuntimeException ignored){}
            eventsRegistered=false;
        }
        configureWifi();
        configureKeepAlive();
        notifyState();
        long at=prefs(this).getLong("autoOffAt",0);
        if(at>0)armAutoOff(at);
    }
    void holdWake(){
        try{
            if(keepWake==null){
                PowerManager pm=getSystemService(PowerManager.class);
                if(pm==null)return;
                keepWake=pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"PadLink:keepAlive");
                keepWake.setReferenceCounted(false);
            }
            if(!keepWake.isHeld())keepWake.acquire();
        }catch(RuntimeException ignored){}
    }
    void releaseWake(){
        try{if(keepWake!=null&&keepWake.isHeld())keepWake.release();}catch(RuntimeException ignored){}
    }
    void reloadKeep(){
        if(ending)return;
        boolean on=keepAliveOn(this);
        if(!on)keepPaused=false;
        keepAlive=on&&!keepPaused;
        configureKeepAlive();
        notifyState();
    }
    void configureKeepAlive(){
        if(!keepAlive||prefs(this).getString("lastHidAddress","").isEmpty()){
            releaseKeep();
            return;
        }
        holdWake();
        if(bt==null){
            BluetoothManager manager=getSystemService(BluetoothManager.class);
            bt=manager==null?null:manager.getAdapter();
        }
        if(keepRegistered&&keepHid!=null){
            BluetoothDevice target=findKeepPhone();
            if(target==null)return;
            if(keepPhone==null||!target.getAddress().equals(keepPhone.getAddress())){
                BluetoothDevice previous=keepPhone;
                keepPhone=target;keepConnected=false;keepConnecting=false;keepRetry=0;
                handler.removeCallbacks(keepTick);handler.removeCallbacks(keepConnectTimeout);handler.removeCallbacks(keepReconnectTask);
                if(previous!=null&&!previous.getAddress().equals(target.getAddress())){
                    try{keepHid.disconnect(previous);}catch(RuntimeException ignored){}
                }
                keepConnectNow();
                notifyState();
            }
            return;
        }
        if(keepHid==null&&!keepPendingProxy)startKeepProxy();
        else if(keepHid!=null&&!registering)registerKeep();
    }
    BluetoothDevice findKeepPhone(){
        String address=prefs(this).getString("lastHidAddress","");
        if(address.isEmpty()||bt==null)return null;
        if(Build.VERSION.SDK_INT>=31&&checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED)return null;
        try{
            for(BluetoothDevice d:bt.getBondedDevices())if(address.equals(d.getAddress()))return d;
        }catch(RuntimeException ignored){}
        return null;
    }
    void startKeepProxy(){
        if(!keepAlive||ending||keepHid!=null||keepPendingProxy)return;
        if(bt==null){
            BluetoothManager manager=getSystemService(BluetoothManager.class);
            bt=manager==null?null:manager.getAdapter();
        }
        if(Build.VERSION.SDK_INT>=31&&checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED){releaseWake();return;}
        if(bt==null||!bt.isEnabled()){scheduleKeepProxyRetry();return;}
        keepPendingProxy=true;
        boolean ok=false;
        try{ok=bt.getProfileProxy(this,keepListener,BluetoothProfile.HID_DEVICE);}catch(RuntimeException e){ok=false;}
        if(!ok){keepPendingProxy=false;scheduleKeepProxyRetry();}
        else{handler.removeCallbacks(keepProxyTimeout);handler.postDelayed(keepProxyTimeout,KEEP_PROXY_TIMEOUT);}
    }
    /** A profile proxy that never binds must not leave keep-alive waiting forever. */
    final Runnable keepProxyTimeout=()->{
        if(ending||!keepAlive)return;
        if(keepPendingProxy&&keepHid==null){keepPendingProxy=false;scheduleKeepProxyRetry();}
    };
    final BluetoothProfile.ServiceListener keepListener=new BluetoothProfile.ServiceListener(){
        public void onServiceConnected(int id,BluetoothProfile profile){
            handler.removeCallbacks(keepProxyTimeout);
            if(!keepAlive||ending||keepHid!=null){
                if(profile!=keepHid&&bt!=null)try{bt.closeProfileProxy(id,profile);}catch(RuntimeException ignored){}
                return;
            }
            keepHid=(BluetoothHidDevice)profile;keepPendingProxy=false;
            registerKeep();
        }
        public void onServiceDisconnected(int id){
            keepHid=null;keepRegistered=false;keepConnected=false;keepConnecting=false;registering=false;
            handler.removeCallbacks(keepTick);handler.removeCallbacks(keepConnectTimeout);handler.removeCallbacks(keepProxyTimeout);
            if(keepAlive&&!ending)scheduleKeepProxyRetry();
        }
    };
    void registerKeep(){
        if(!keepAlive||ending||keepHid==null||keepRegistered||registering)return;
        final BluetoothHidDevice profile=keepHid;
        registering=true;
        try{
            BluetoothHidDeviceAppSdpSettings sdp=new BluetoothHidDeviceAppSdpSettings("PadLink","Smart Lock keep-alive","PadLink",(byte)64,Home.DESCRIPTOR);
            BluetoothHidDevice.Callback callback=new BluetoothHidDevice.Callback(){
                public void onAppStatusChanged(BluetoothDevice d,boolean ok){
                    if(keepHid!=profile||ending||!keepAlive)return;
                    registering=false;
                    if(!ok){scheduleKeepRegister();return;}
                    keepRegistered=true;keepRegRetry=0;keepRetry=0;
                    BluetoothDevice target=findKeepPhone();
                    if(target==null){keepPhone=null;notifyState();return;}
                    keepPhone=target;
                    int state=BluetoothProfile.STATE_DISCONNECTED;
                    try{state=profile.getConnectionState(target);}catch(RuntimeException ignored){}
                    if(state==BluetoothProfile.STATE_CONNECTED){onKeepConnected();return;}
                    if(state==BluetoothProfile.STATE_CONNECTING){keepConnecting=true;armKeepConnectTimeout();}
                    notifyState();
                    Home h=HotspotService.home.get();
                    if(h!=null)h.onKeepAliveState(false);
                    if(state!=BluetoothProfile.STATE_CONNECTING)keepConnectNow();
                }
                public void onConnectionStateChanged(BluetoothDevice d,int state){
                    if(keepHid!=profile||ending||d==null)return;
                    if(Build.VERSION.SDK_INT>=31&&checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED)return;
                    BluetoothDevice target=keepPhone!=null?keepPhone:findKeepPhone();
                    if(target==null||!d.getAddress().equals(target.getAddress()))return;
                    keepPhone=target;
                    if(state==BluetoothProfile.STATE_CONNECTED)onKeepConnected();
                    else if(state==BluetoothProfile.STATE_CONNECTING){keepConnecting=true;armKeepConnectTimeout();notifyState();}
                    else if(state==BluetoothProfile.STATE_DISCONNECTED)onKeepDisconnected();
                }
            };
            boolean sent=profile.registerApp(sdp,null,null,getMainExecutor(),callback);
            if(sent){
                handler.postDelayed(()->{
                    if(keepHid==profile&&registering&&!keepRegistered){registering=false;scheduleKeepRegister();}
                },8000);
            }else{registering=false;scheduleKeepRegister();}
        }catch(RuntimeException e){registering=false;scheduleKeepRegister();}
    }
    void onKeepConnected(){
        keepConnected=true;keepConnecting=false;keepRetry=0;keepRegRetry=0;
        handler.removeCallbacks(keepReconnectTask);
        handler.removeCallbacks(keepConnectTimeout);
        handler.removeCallbacks(keepTick);
        handler.postDelayed(keepTick,prefs(this).getInt("interval",20)*1000L);
        notifyState();
        Home h=HotspotService.home.get();
        if(h!=null)h.onKeepAliveState(true);
    }
    void onKeepDisconnected(){
        boolean was=keepConnected||keepConnecting;
        keepConnected=false;keepConnecting=false;
        handler.removeCallbacks(keepTick);
        handler.removeCallbacks(keepConnectTimeout);
        if(!was)return;
        notifyState();
        Home h=HotspotService.home.get();
        if(h!=null)h.onKeepAliveState(false);
        scheduleKeepReconnect();
    }
    void keepConnectNow(){
        if(!keepAlive||ending||keepHid==null||!keepRegistered||keepConnected||keepConnecting)return;
        handler.removeCallbacks(keepReconnectTask);
        BluetoothDevice target=findKeepPhone();
        if(target==null){keepPhone=null;notifyState();return;}
        keepPhone=target;
        try{
            int state=keepHid.getConnectionState(target);
            if(state==BluetoothProfile.STATE_CONNECTED){onKeepConnected();return;}
            if(state==BluetoothProfile.STATE_CONNECTING){keepConnecting=true;armKeepConnectTimeout();notifyState();return;}
            boolean sent=keepHid.connect(target);
            if(sent){if(!keepConnected){keepConnecting=true;armKeepConnectTimeout();notifyState();}}
            else scheduleKeepReconnect();
        }catch(RuntimeException e){scheduleKeepReconnect();}
    }
    void armKeepConnectTimeout(){
        handler.removeCallbacks(keepConnectTimeout);
        handler.postDelayed(keepConnectTimeout,KEEP_CONNECT_TIMEOUT);
    }
    final Runnable keepConnectTimeout=()->{
        if(ending||!keepAlive)return;
        if(!keepConnected&&keepConnecting){
            keepConnecting=false;
            scheduleKeepReconnect();
        }
    };
    void scheduleKeepReconnect(){
        if(!keepAlive||ending||keepHid==null||!keepRegistered||keepConnected||keepConnecting)return;
        int limit=prefs(this).getInt("limit",0);if(limit>0&&keepRetry>=limit)return;
        long delay=KEEP_BACKOFF[Math.min(keepRetry,KEEP_BACKOFF.length-1)];
        keepRetry++;
        handler.removeCallbacks(keepReconnectTask);
        handler.postDelayed(keepReconnectTask,delay);
    }
    final Runnable keepReconnectTask=()->keepConnectNow();
    final Runnable keepTick=()->runKeepTick();
    void runKeepTick(){
        if(!keepAlive||ending||keepHid==null||keepPhone==null||!keepConnected)return;
        if(HotspotService.sendingGesture){
            handler.postDelayed(keepTick,1200);
            return;
        }
        boolean ok=false;
        try{ok=keepHid.sendReport(keepPhone,1,new byte[8]);}catch(RuntimeException e){ok=false;}
        if(ok){
            handler.postDelayed(keepTick,prefs(this).getInt("interval",20)*1000L);
        }else{
            keepConnected=false;keepConnecting=false;
            notifyState();
            Home h=HotspotService.home.get();
            if(h!=null)h.onKeepAliveState(false);
            scheduleKeepReconnect();
        }
    }
    void scheduleKeepRegister(){
        if(!keepAlive||ending)return;
        registering=false;keepRegistered=false;keepConnected=false;keepConnecting=false;keepPendingProxy=false;
        handler.removeCallbacks(keepTick);
        handler.removeCallbacks(keepConnectTimeout);
        handler.removeCallbacks(keepReconnectTask);
        handler.removeCallbacks(keepProxyTimeout);
        BluetoothHidDevice old=keepHid;keepHid=null;
        if(old!=null){
            try{old.unregisterApp();}catch(RuntimeException ignored){}
            try{if(bt!=null)bt.closeProfileProxy(BluetoothProfile.HID_DEVICE,old);}catch(RuntimeException ignored){}
        }
        long delay=KEEP_BACKOFF[Math.min(keepRegRetry,KEEP_BACKOFF.length-1)];
        keepRegRetry++;
        handler.removeCallbacks(keepProxyRetryTask);
        handler.postDelayed(keepProxyRetryTask,delay);
        notifyState();
    }
    void scheduleKeepProxyRetry(){
        if(!keepAlive||ending)return;
        long delay=KEEP_BACKOFF[Math.min(keepRegRetry,KEEP_BACKOFF.length-1)];
        keepRegRetry++;
        keepPendingProxy=false;
        handler.removeCallbacks(keepProxyRetryTask);
        handler.postDelayed(keepProxyRetryTask,delay);
    }
    final Runnable keepProxyRetryTask=()->{
        if(!keepAlive||ending)return;
        if(keepHid==null)startKeepProxy();
        else if(!keepRegistered&&!registering)registerKeep();
    };
    void releaseKeep(){
        keepAlive=false;
        handler.removeCallbacks(keepTick);
        handler.removeCallbacks(keepConnectTimeout);
        handler.removeCallbacks(keepReconnectTask);
        handler.removeCallbacks(keepProxyRetryTask);
        handler.removeCallbacks(keepProxyTimeout);
        registering=false;keepRegistered=false;keepConnected=false;keepConnecting=false;keepPendingProxy=false;
        keepRetry=0;keepRegRetry=0;keepPhone=null;
        BluetoothHidDevice old=keepHid;keepHid=null;
        if(old!=null){
            try{old.unregisterApp();}catch(RuntimeException ignored){}
            try{if(bt!=null)bt.closeProfileProxy(BluetoothProfile.HID_DEVICE,old);}catch(RuntimeException ignored){}
            Home h=HotspotService.home.get();
            if(h!=null)h.onSharedReleased(old);
        }
        releaseWake();
    }
    void armAutoOff(long at){
        handler.removeCallbacks(autoOffTask);
        long delay=at-System.currentTimeMillis();
        if(delay<=0){handler.post(autoOffTask);return;}
        if(delay<=12*3600*1000L)handler.postDelayed(autoOffTask,delay);
    }
    final Runnable autoOffTask=()->{if(!ending)fireAutoOff(this);};
    String currentWifi(){
        try{
            LocationManager lm=getSystemService(LocationManager.class);
            if(lm==null||!lm.isLocationEnabled())return "";
            if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED)return "";
            WifiManager wm=getSystemService(WifiManager.class);
            if(wm==null)return "";
            WifiInfo info=wm.getConnectionInfo();
            if(info==null||info.getNetworkId()<0||info.getSupplicantState()!=SupplicantState.COMPLETED||info.getIpAddress()==0)return "";
            String name=info.getSSID();
            if(name==null||name.equals(WifiManager.UNKNOWN_SSID))return "";
            if(name.length()>1&&name.startsWith("\"")&&name.endsWith("\""))name=name.substring(1,name.length()-1);
            return name;
        }catch(RuntimeException ignored){return "";}
    }
    boolean wasTrusted;
    final Runnable settle=()->{Plus.autoProfile(this);Smart.net(this);};
    void configureWifi(){
        wasTrusted=prefs(this).getStringSet("trusted",java.util.Collections.emptySet()).contains(currentWifi());
        if(recoverEnabled&&wifiCallback==null){
            cm=getSystemService(ConnectivityManager.class);
            if(cm!=null){
                onHotspot=prefs(this).getString("hotspot","").equals(currentWifi());
                wifiCallback=new ConnectivityManager.NetworkCallback(){
                    public void onAvailable(Network network){handler.post(()->evaluateWifi(true));}
                    public void onLost(Network network){handler.post(()->evaluateWifi(false));}
                };
                try{
                    cm.registerNetworkCallback(new NetworkRequest.Builder()
                        .addTransportType(NetworkCapabilities.TRANSPORT_WIFI).build(),wifiCallback);
                }catch(RuntimeException e){wifiCallback=null;onHotspot=false;}
            }
        }else if(!recoverEnabled&&wifiCallback!=null){
            try{if(cm!=null)cm.unregisterNetworkCallback(wifiCallback);}catch(RuntimeException ignored){}
            wifiCallback=null;onHotspot=false;
        }
    }
    boolean wifiRecheckPending;
    void evaluateWifi(boolean available){evaluateWifi(available,false);}
    void evaluateWifi(boolean available,boolean recheck){
        handler.removeCallbacks(settle);handler.postDelayed(settle,4000);
        if(!prefs(this).getBoolean("wifiRecover",false))return;
        SharedPreferences p=prefs(this);
        if(!recoverEnabled)return;
        String ssid=p.getString("hotspot","");
        if(ssid.isEmpty())return;
        boolean connected=ssid.equals(currentWifi());
        if(available||connected){
            onHotspot=available?connected:true;
            // Right after onLost() WifiManager can still report the old network for a moment.
            // Confirm once before treating the hotspot link as still up.
            if(!available&&connected&&!recheck&&!wifiRecheckPending){
                wifiRecheckPending=true;
                handler.postDelayed(wifiRecheckTask,WIFI_RECHECK_DELAY);
            }
            return;
        }
        wifiRecheckPending=false;
        boolean was=onHotspot;onHotspot=false;
        if(!was||!p.getBoolean("lastOn",false)||HotspotService.running!=null)return;
        handler.removeCallbacks(delayedRecovery);handler.postDelayed(delayedRecovery,5000);
    }
    final Runnable wifiRecheckTask=()->{wifiRecheckPending=false;evaluateWifi(false,true);};
    final Runnable delayedRecovery=()->{if(!ending&&!Smart.wifi(this)&&prefs(this).getBoolean("lastOn",false)&&prefs(this).getBoolean("wifiRecover",false))recover();};
    void recover(){if(Smart.blocked(this)||prefs(this).getStringSet("trusted",java.util.Collections.emptySet()).contains(currentWifi()))return;
        SharedPreferences p=prefs(this);
        long now=System.currentTimeMillis();
        long remaining=Math.max(RECOVER_COOLDOWN-(now-p.getLong("wifiRecoverAt",0)),AUTO_COOLDOWN-(now-p.getLong("autoLastOn",0)));
        if(remaining>0){handler.removeCallbacks(delayedRecovery);handler.postDelayed(delayedRecovery,Math.min(remaining,RECOVER_COOLDOWN)+250);return;}
        p.edit().putLong("wifiRecoverAt",now).putLong("autoLastOn",now).apply();
        KeyguardManager km=getSystemService(KeyguardManager.class);
        if(km!=null&&km.isDeviceLocked()){
            HotspotService.result(this,"Wi-Fi 끊김 · 잠금 상태");
            notifyRecovery();
            return;
        }
        HotspotService.result(this,"Wi-Fi 끊김 · 다시 켜기");
        if(!startHotspot(30))notifyRecovery();
    }
    void onPower(){
        if(power)autoOn();
    }
    void onScreen(String action){rules.wake();Smart.sleep(this,false);
        if(bootPending){tryBoot();return;}
        if(screen)autoOn();
    }
    void autoOn(){autoOn(false);}
    void autoOn(boolean byApp){if(Smart.blocked(this)||prefs(this).getStringSet("trusted",java.util.Collections.emptySet()).contains(currentWifi()))return;
        SharedPreferences p=prefs(this);
        if(HotspotService.running!=null)return;
        String ssid=p.getString("hotspot","");
        if(ssid.isEmpty()||p.getString("lastHidAddress","").isEmpty())return;
        KeyguardManager km=getSystemService(KeyguardManager.class);
        if(km!=null&&km.isDeviceLocked())return;
        long now=System.currentTimeMillis();
        if(now-p.getLong("autoLastOn",0)<AUTO_COOLDOWN)return;
        if(ssid.equals(currentWifi()))return;
        p.edit().putLong("autoLastOn",now).apply();
        HotspotService.result(this,"자동 켜기 실행");
        try{startForegroundService(HotspotService.intent(this,30).putExtra("byApp",byApp));}catch(RuntimeException e){notifyReady();}
    }
    void tryBoot(){
        if(!bootPending||HotspotService.running!=null)return;
        KeyguardManager km=getSystemService(KeyguardManager.class);
        if(km!=null&&km.isDeviceLocked())return;
        if(!bootOn(this)||Smart.blocked(this)||prefs(this).getStringSet("trusted",java.util.Collections.emptySet()).contains(currentWifi()))bootPending=false;
        else{
            bootPending=false;
            prefs(this).edit().putLong("autoLastOn",System.currentTimeMillis()).apply();
            HotspotService.result(this,"재부팅 후 자동 켜기");
            if(!startHotspot(30))notifyReady();
        }
        if(!Smart.extra(this)&&!power&&!screen&&!recoverEnabled&&!keepAlive)stopSelf();
    }
    boolean startHotspot(int key){
        try{startForegroundService(HotspotService.intent(this,key));return true;}
        catch(RuntimeException e){return false;}
    }
    void notifyRecovery(){
        NotificationManager nm=getSystemService(NotificationManager.class);
        if(nm==null)return;
        nm.createNotificationChannel(new NotificationChannel(ALERT_CHANNEL,Lang.t(this,"자동화 알림"),NotificationManager.IMPORTANCE_DEFAULT));
        int flags=PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE;
        PendingIntent retry=PendingIntent.getService(this,32,HotspotService.intent(this,30),flags);
        Intent wifi;
        if(Build.VERSION.SDK_INT>=29){
            try{wifi=new Intent(Settings.Panel.ACTION_WIFI);}
            catch(RuntimeException e){wifi=new Intent(Settings.ACTION_WIFI_SETTINGS);}
        }else wifi=new Intent(Settings.ACTION_WIFI_SETTINGS);
        PendingIntent pick=PendingIntent.getActivity(this,33,wifi,flags);
        Icon icon=Icon.createWithResource(this,R.drawable.tile);
        Notification n=new Notification.Builder(this,ALERT_CHANNEL).setSmallIcon(R.drawable.tile)
            .setContentTitle("PadLink · "+Lang.t(this,"Wi-Fi 끊김")).setContentText(Lang.t(this,"핫스팟 연결이 끊겼습니다. 다시 켤까요?"))
            .setAutoCancel(true).setContentIntent(PendingIntent.getActivity(this,34,new Intent(this,Home.class),flags))
            .addAction(new Notification.Action.Builder(icon,Lang.t(this,"다시 켜기"),retry).build())
            .addAction(new Notification.Action.Builder(icon,Lang.t(this,"Wi-Fi 선택"),pick).build()).build();
        try{nm.notify(ALERT_ID,n);}catch(RuntimeException ignored){}
    }
    void notifyReady(){
        NotificationManager nm=getSystemService(NotificationManager.class);
        if(nm==null)return;
        nm.createNotificationChannel(new NotificationChannel(ALERT_CHANNEL,Lang.t(this,"자동화 알림"),NotificationManager.IMPORTANCE_DEFAULT));
        int flags=PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE;
        PendingIntent retry=PendingIntent.getService(this,35,HotspotService.intent(this,30),flags);
        Notification n=new Notification.Builder(this,ALERT_CHANNEL).setSmallIcon(R.drawable.tile)
            .setContentTitle("PadLink · "+Lang.t(this,"자동 켜기 준비됨")).setContentText(Lang.t(this,"자동 켜기 실행 제한 · 알림에서 켜세요"))
            .setAutoCancel(true).setContentIntent(PendingIntent.getActivity(this,36,new Intent(this,Home.class),flags))
            .addAction(new Notification.Action.Builder(Icon.createWithResource(this,R.drawable.tile),Lang.t(this,"켜기"),retry).build()).build();
        try{nm.notify(ALERT_ID,n);}catch(RuntimeException ignored){}
    }
    public void onDestroy(){
        rules.stop();
        ending=true;
        handler.removeCallbacksAndMessages(null);
        releaseKeep();
        if(eventsRegistered){
            try{unregisterReceiver(events);}catch(RuntimeException ignored){}
            eventsRegistered=false;
        }
        if(wifiCallback!=null&&cm!=null){
            try{cm.unregisterNetworkCallback(wifiCallback);}catch(RuntimeException ignored){}
            wifiCallback=null;
        }
        if(running==this)running=null;
        super.onDestroy();
    }
}
