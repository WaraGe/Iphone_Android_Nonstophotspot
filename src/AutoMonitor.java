package com.ukbuild.padlink;

import android.Manifest;
import android.app.*;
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
    static AutoMonitor running;
    final Handler handler=new Handler(Looper.getMainLooper());
    boolean power,screen,recoverEnabled,bootPending,onHotspot,eventsRegistered;
    ConnectivityManager cm;
    ConnectivityManager.NetworkCallback wifiCallback;
    BroadcastReceiver events;
    static SharedPreferences prefs(Context c){return HotspotService.prefs(c);}
    static boolean active(Context c){
        SharedPreferences p=prefs(c);
        return p.getBoolean("autoOnPower",false)||p.getBoolean("autoOnScreen",false)
            ||(p.getBoolean("wifiRecover",false)&&!p.getString("hotspot","").isEmpty());
    }
    static boolean bootOn(Context c){
        SharedPreferences p=prefs(c);
        return p.getBoolean("autoOnBoot",false)&&!p.getString("lastHidAddress","").isEmpty();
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
    }
    static void scheduleAutoOff(Context c){
        cancelAutoOff(c);
        int minutes=prefs(c).getInt("autoOffMinutes",0);
        if(minutes<=0)return;
        AlarmManager am=c.getSystemService(AlarmManager.class);
        if(am==null)return;
        long at=System.currentTimeMillis()+minutes*60000L;
        try{
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,autoOffIntent(c));
            prefs(c).edit().putLong("autoOffAt",at).apply();
        }catch(RuntimeException ignored){}
    }
    static void restoreAutoOff(Context c){
        long at=prefs(c).getLong("autoOffAt",0);
        if(at<=System.currentTimeMillis()||prefs(c).getInt("autoOffMinutes",0)<=0){
            prefs(c).edit().remove("autoOffAt").apply();return;
        }
        AlarmManager am=c.getSystemService(AlarmManager.class);
        if(am==null)return;
        try{am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,autoOffIntent(c));}catch(RuntimeException ignored){}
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
    String stateText(){
        String text=null;
        if(power||screen)text=Lang.t(this,"자동 켜기 대기 중");
        if(recoverEnabled)text=(text==null?"":text+" · ")+Lang.t(this,"Wi-Fi 끊김 감시 중");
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
            if((recoverEnabled||power||screen)&&checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED){
                try{startForeground(ID,n,type|ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);return true;}
                catch(SecurityException ignored){}
            }
            startForeground(ID,n,type);
            return true;
        }catch(RuntimeException e){stopSelf();return false;}
    }
    public int onStartCommand(Intent i,int flags,int id){
        running=this;
        SharedPreferences p=prefs(this);
        power=p.getBoolean("autoOnPower",false);
        screen=p.getBoolean("autoOnScreen",false);
        recoverEnabled=p.getBoolean("wifiRecover",false)&&!p.getString("hotspot","").isEmpty();
        boolean fromBoot=i!=null&&"boot".equals(i.getAction());
        if(fromBoot&&bootOn(this))bootPending=true;
        if(!power&&!screen&&!recoverEnabled&&!bootPending){stopSelf();return START_NOT_STICKY;}
        createChannels();
        if(!startForegroundSafe())return START_NOT_STICKY;
        configure();
        if(bootPending)tryBoot();
        return START_STICKY;
    }
    void configure(){
        boolean wantEvents=power||screen||bootPending;
        if(wantEvents&&!eventsRegistered){
            events=new BroadcastReceiver(){
                public void onReceive(Context c,Intent intent){
                    String a=intent==null?null:intent.getAction();
                    if(a==null)return;
                    if(Intent.ACTION_POWER_CONNECTED.equals(a))onPower();
                    else if(Intent.ACTION_SCREEN_ON.equals(a)||Intent.ACTION_USER_PRESENT.equals(a))onScreen(a);
                }
            };
            IntentFilter f=new IntentFilter();
            f.addAction(Intent.ACTION_SCREEN_ON);
            f.addAction(Intent.ACTION_USER_PRESENT);
            f.addAction(Intent.ACTION_POWER_CONNECTED);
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
        notifyState();
    }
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
    void configureWifi(){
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
    void evaluateWifi(boolean available){
        SharedPreferences p=prefs(this);
        if(!recoverEnabled)return;
        String ssid=p.getString("hotspot","");
        if(ssid.isEmpty())return;
        boolean connected=ssid.equals(currentWifi());
        if(available||connected){onHotspot=available?connected:true;return;}
        boolean was=onHotspot;onHotspot=false;
        if(!was||!p.getBoolean("lastOn",false)||HotspotService.running!=null)return;
        recover();
    }
    void recover(){
        SharedPreferences p=prefs(this);
        long now=System.currentTimeMillis();
        if(now-p.getLong("wifiRecoverAt",0)<RECOVER_COOLDOWN)return;
        p.edit().putLong("wifiRecoverAt",now).apply();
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
    void onScreen(String action){
        if(bootPending){tryBoot();return;}
        if(screen)autoOn();
    }
    void autoOn(){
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
        if(!startHotspot(30))notifyReady();
    }
    void tryBoot(){
        if(!bootPending||HotspotService.running!=null)return;
        KeyguardManager km=getSystemService(KeyguardManager.class);
        if(km!=null&&km.isDeviceLocked())return;
        if(!bootOn(this))bootPending=false;
        else{
            bootPending=false;
            prefs(this).edit().putLong("autoLastOn",System.currentTimeMillis()).apply();
            HotspotService.result(this,"재부팅 후 자동 켜기");
            if(!startHotspot(30))notifyReady();
        }
        if(!power&&!screen&&!recoverEnabled)stopSelf();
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
        handler.removeCallbacksAndMessages(null);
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
