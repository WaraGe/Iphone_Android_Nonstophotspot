package com.ukbuild.padlink;

import android.Manifest;
import android.app.*;
import android.bluetooth.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.drawable.Icon;
import android.location.LocationManager;
import android.net.wifi.*;
import android.os.*;
import android.widget.Toast;
import java.lang.ref.WeakReference;

/** User-initiated shortcut. No polling outside the bounded connection window. */
public final class HotspotService extends Service implements BluetoothProfile.ServiceListener {
    static final String CHANNEL="shortcut";
    static final int ID=50;
    static WeakReference<Home> home=new WeakReference<>(null);
    static HotspotService running;
    static volatile boolean sendingGesture;
    boolean borrowed;
    final Handler handler=new Handler(Looper.getMainLooper());
    BluetoothAdapter adapter;
    BluetoothHidDevice hid;
    BluetoothDevice phone;
    int key;
    boolean registered,transmitting,waiting,location,ended;
    String message,ssid;
    long deadline;
    static Intent intent(Context c,int key){return new Intent(c,HotspotService.class).putExtra("key",key);}
    static SharedPreferences prefs(Context c){return c.getSharedPreferences("updates",0);}
    static int activeKey(){return running==null?0:running.key;}
    static String caption(Context c){
        if(running!=null)return running.message;
        return prefs(c).getString("shortcutResult","PadLink");
    }
    static int nextKey(Context c){
        return (activeKey()==30||(activeKey()==0&&prefs(c).getBoolean("lastOn",false)))?31:30;
    }
    static void refresh(Context c){
        PadWidget.refresh(c);Quick.refresh();
    }
    static void result(Context c,String text){
        String event=android.text.format.DateFormat.format("HH:mm",System.currentTimeMillis())+" "+
            (text.contains("실패")?"FAIL":text.contains("시간 초과")?"TIMEOUT":text.contains("전송됨")?"SENT":text.contains("잠금")?"LOCKED":"STATE");
        String[] previous=prefs(c).getString("events210","").split("\\n");
        StringBuilder recentEvents=new StringBuilder(event);
        for(int j=0;j<Math.min(9,previous.length);j++)if(!previous[j].isEmpty())recentEvents.append('\n').append(previous[j]);
        prefs(c).edit().putString("events210",recentEvents.toString()).apply();
        SharedPreferences p=prefs(c);
        long now=System.currentTimeMillis();
        StringBuilder history=new StringBuilder(now+" "+text);
        int count=1;
        for(String row:p.getString("log","").split("\n")){
            if(row.isEmpty()||count>=5)break;
            if(count==1&&row.endsWith(" "+text)&&now-p.getLong("resultTime",0)<500)continue;
            history.append('\n').append(row);count++;
        }
        p.edit().putString("log",history.toString()).putString("shortcutResult",text).putLong("resultTime",now).apply();refresh(c);
    }
    static void error(Context c,String text){Plus.feedback(c,false);
        result(c,text);Toast.makeText(c,Lang.t(c,text),Toast.LENGTH_SHORT).show();
    }
    static void sent(Context c,int k){Smart.sent(c,k);Usage.command(c,k);
        prefs(c).edit().putBoolean("appOwner",k==30&&c instanceof HotspotService&&((HotspotService)c).byApp).putBoolean("lastOn",k==30).apply();
        if(k==30)AutoMonitor.scheduleAutoOff(c);else AutoMonitor.cancelAutoOff(c);
        result(c,k==30?"켜기 전송됨":"끄기 전송됨");
    }
    static void reset(Context c){
        prefs(c).edit().remove("lastOn").remove("shortcutResult").remove("resultTime").remove("events210").remove("log").apply();
        AutoMonitor.cancelAutoOff(c);refresh(c);
    }
    boolean doubleSend(){return prefs(this).getBoolean("doubleSend",false);}
    boolean notifControls(){return prefs(this).getBoolean("notifControls",true);}
    static int actionFlags(){return PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE;}
    public IBinder onBind(Intent intent){return null;}
    Notification notification(){
        Notification.Builder b=new Notification.Builder(this,CHANNEL).setSmallIcon(R.drawable.tile)
            .setContentTitle("PadLink").setContentText(Lang.t(this,message)).setOnlyAlertOnce(true)
            .setOngoing(true).setCategory(Notification.CATEGORY_SERVICE);
        if(notifControls()){
            PendingIntent off=PendingIntent.getService(this,31,intent(this,31),actionFlags());
            PendingIntent on=PendingIntent.getService(this,30,intent(this,30),actionFlags());
            Icon icon=Icon.createWithResource(this,R.drawable.tile);
            b.addAction(new Notification.Action.Builder(icon,Lang.t(this,"끄기"),off).build());
            b.addAction(new Notification.Action.Builder(icon,Lang.t(this,"다시 켜기"),on).build());
        }
        return b.build();
    }
    boolean canReadWifi(){
        LocationManager lm=getSystemService(LocationManager.class);
        return !ssid.isEmpty()&&lm!=null&&lm.isLocationEnabled()
                &&checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED;
    }
    boolean byApp;
    public int onStartCommand(Intent i,int flags,int id){
        int k=i==null?0:i.getIntExtra("key",0);
        if(running==this){
            if(waiting&&(k==31||k==30)){
                handler.removeCallbacksAndMessages(null);
                byApp=false;waiting=false;transmitting=false;key=k;
                status(k==30?"켜기 전송 중":"끄기 전송 중");
                if(hid!=null&&registered){handler.postDelayed(()->finish(k==30?"켜기 전송 시간 초과":"끄기 전송 시간 초과",true),18000);transmit();}
                else if(AutoMonitor.sharedHid()!=null)adoptShared();
                else begin();
            }else Toast.makeText(this,Lang.t(this,"이미 처리 중입니다."),Toast.LENGTH_SHORT).show();
            return START_NOT_STICKY;
        }
        byApp=i!=null&&i.getBooleanExtra("byApp",false);ended=false;key=k;running=this;
        message="아이폰 연결 중";
        try{
            ssid=prefs(this).getString("hotspot","");
            NotificationManager nm=getSystemService(NotificationManager.class);
            if(nm!=null)nm.createNotificationChannel(new NotificationChannel(CHANNEL,Lang.t(this,"핫스팟 제어"),NotificationManager.IMPORTANCE_LOW));
            startForegroundSafe();
            if(k!=30&&k!=31){finish("잘못된 요청",true);return START_NOT_STICKY;}
            KeyguardManager km=getSystemService(KeyguardManager.class);
            if(km!=null&&km.isDeviceLocked()){finish("잠금을 해제하세요",true);return START_NOT_STICKY;}
            if(prefs(this).getString("lastHidAddress","").isEmpty()){finish("앱에서 아이폰을 먼저 선택하세요",true);return START_NOT_STICKY;}
            if(Build.VERSION.SDK_INT>=31&&checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED){
                finish("주변 기기 권한 필요",true);return START_NOT_STICKY;
            }
            refresh(this);
            Home h=home.get();
            if(h!=null&&h.sending){finish("단축키 전송 중",true);return START_NOT_STICKY;}
            if(AutoMonitor.sharedHid()!=null){
                if(h!=null)h.closeKeys();
                adoptShared();
            }else if(h!=null&&(h.hid!=null||h.pending)){h.closeKeys();handler.postDelayed(this::begin,400);}
            else begin();
        }catch(RuntimeException e){finish("실행 제한 · 권한 확인",true);}
        return START_NOT_STICKY;
    }
    void startForegroundSafe(){
        int type=ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE;
        location=key==30&&canReadWifi();
        try{
            if(Build.VERSION.SDK_INT>=34){
                try{startForeground(ID,notification(),type|(location?ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION:0));}
                catch(SecurityException e){
                    location=false;
                    try{startForeground(ID,notification(),type);}
                    catch(SecurityException ignored){try{startForeground(ID,notification());}catch(SecurityException quiet){}}
                }
            }else if(Build.VERSION.SDK_INT>=29){
                if(location){
                    try{startForeground(ID,notification(),ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);}
                    catch(SecurityException e){location=false;try{startForeground(ID,notification());}catch(SecurityException quiet){}}
                }else try{startForeground(ID,notification());}catch(SecurityException quiet){}
            }else{
                startForeground(ID,notification());
            }
        }catch(RuntimeException e){
            try{startForeground(ID,notification());}catch(RuntimeException ignored){}
        }
    }
    void adoptShared(){
        if(ended)return;
        BluetoothHidDevice shared=AutoMonitor.sharedHid();
        BluetoothDevice sharedPhone=AutoMonitor.sharedPhone();
        if(shared==null){borrowed=false;begin();return;}
        hid=shared;phone=sharedPhone;registered=true;borrowed=true;
        if(sharedPhone!=null&&AutoMonitor.sharedConnected()){transmit();return;}
        AutoMonitor.nudgeShared();
        status("아이폰 연결 중");
        waitShared(SystemClock.elapsedRealtime());
    }
    void waitShared(long start){
        if(ended)return;
        BluetoothHidDevice shared=AutoMonitor.sharedHid();
        BluetoothDevice sharedPhone=AutoMonitor.sharedPhone();
        if(shared==null){borrowed=false;hid=null;registered=false;begin();return;}
        hid=shared;if(sharedPhone!=null)phone=sharedPhone;registered=true;borrowed=true;
        if(sharedPhone!=null&&AutoMonitor.sharedConnected()){transmit();return;}
        if(SystemClock.elapsedRealtime()-start>=18000){finish("아이폰 연결 시간 초과",true);return;}
        handler.postDelayed(()->waitShared(start),500);
    }
    void status(String label){
        message=label;refresh(this);
        NotificationManager nm=getSystemService(NotificationManager.class);
        if(nm!=null)nm.notify(ID,notification());
    }
    void begin(){
        if(ended)return;
        try{
            BluetoothManager manager=getSystemService(BluetoothManager.class);
            adapter=manager==null?null:manager.getAdapter();
            if(adapter==null||!adapter.isEnabled()){finish("블루투스를 켜세요",true);return;}
            String address=prefs(this).getString("lastHidAddress","");
            phone=null;
            for(BluetoothDevice d:adapter.getBondedDevices())if(d.getAddress().equals(address)){phone=d;break;}
            if(phone==null){finish("아이폰 재등록 필요",true);return;}
            if(!adapter.getProfileProxy(this,this,BluetoothProfile.HID_DEVICE)){finish("HID 장치 모드 미지원 · 기기 제조사가 Bluetooth HID 프로파일을 비활성화했을 수 있습니다.",true);return;}
            handler.postDelayed(()->finish(hid==null?"HID 장치 모드 미지원 · 기기 제조사가 Bluetooth HID 프로파일을 비활성화했을 수 있습니다.":"아이폰 연결 시간 초과",true),18000);
        }catch(RuntimeException e){finish("블루투스 확인 필요",true);}
    }
    public void onServiceConnected(int id,BluetoothProfile p){
        if(ended||waiting){
            if(adapter!=null)try{adapter.closeProfileProxy(id,p);}catch(RuntimeException ignored){}
            return;
        }
        hid=(BluetoothHidDevice)p;
        try{
            BluetoothHidDeviceAppSdpSettings info=new BluetoothHidDeviceAppSdpSettings("PadLink","Shortcut keypad","PadLink",(byte)64,Home.DESCRIPTOR);
            if(!hid.registerApp(info,null,null,getMainExecutor(),new BluetoothHidDevice.Callback(){
                public void onAppStatusChanged(BluetoothDevice d,boolean ok){
                    if(hid!=p||ended)return;
                    if(!ok){lost();return;}
                    registered=true;
                    try{
                        int state=hid.getConnectionState(phone);
                        if(state==BluetoothProfile.STATE_CONNECTED)transmit();
                        else if(state!=BluetoothProfile.STATE_CONNECTING&&!hid.connect(phone))finish("아이폰 연결 실패",true);
                    }catch(RuntimeException e){finish("아이폰 연결 실패",true);}
                }
                public void onConnectionStateChanged(BluetoothDevice d,int state){
                    if(p!=hid||ended||!phone.equals(d))return;
                    if(state==BluetoothProfile.STATE_CONNECTED&&registered)transmit();
                    else if(state==BluetoothProfile.STATE_DISCONNECTED&&registered)lost();
                }
            }))finish("키보드 등록 실패",true);
        }catch(RuntimeException e){finish("키보드 등록 제한",true);}
    }
    public void onServiceDisconnected(int id){if(hid!=null&&!ended)lost();}
    void lost(){
        if(waiting)releaseHid();else finish("키보드 연결 끊김",true);
    }
    static boolean gesture(BluetoothHidDevice device,BluetoothDevice host,int command){
        try{
            byte[] mod={3,0,0,0,0,0,0,0};
            if(!device.sendReport(host,1,mod))return false;
            SystemClock.sleep(40);
            if(!device.sendReport(host,1,new byte[]{3,0,(byte)command,0,0,0,0,0}))return false;
            SystemClock.sleep(85);
            if(!device.sendReport(host,1,mod))return false;
            SystemClock.sleep(35);
            return device.sendReport(host,1,new byte[8]);
        }catch(RuntimeException e){return false;}
    }
    void transmit(){
        if(ended||transmitting||waiting)return;
        transmitting=true;
        final BluetoothHidDevice device=hid;
        final BluetoothDevice host=phone;
        final int command=key;
        final boolean twice=doubleSend();
        status(command==30?"켜기 전송 중":"끄기 전송 중");
        sendingGesture=true;
        new Thread(()->{
            boolean ok=false;
            try{
                SystemClock.sleep(180);
                ok=gesture(device,host,command);
                for(int j=1;ok&&twice&&j<prefs(this).getInt("repeat",2);j++){SystemClock.sleep(800);ok=gesture(device,host,command);}
            }catch(RuntimeException ignored){ok=false;}
            finally{
                try{ok&=device.sendReport(host,1,new byte[8]);}catch(RuntimeException e){ok=false;}
                sendingGesture=false;
                final boolean success=ok;
                handler.post(()->{
                    if(ended)return;
                    if(device==hid){afterSend(success);return;}
                    transmitting=false;
                    finish("키보드 연결이 변경됐습니다",true);
                });
            }
        },"PadLink HID").start();
    }
    void afterSend(boolean success){
        handler.removeCallbacksAndMessages(null);transmitting=false;
        if(!success){finish("단축키 전송 실패",true);return;}
        sent(this,key);
        if(key==31){finish("끄기 전송됨",false);return;}
        if(ssid.isEmpty()){finish("켜기 전송 · Wi-Fi 미등록",false);return;}
        if(!location){finish("켜기 전송 · Wi-Fi 확인 불가",false);return;}
        waiting=true;deadline=SystemClock.elapsedRealtime()+prefs(this).getInt("waitSec",90)*1000L;
        status("Wi-Fi 연결 대기");
        if(!prefs(this).getBoolean("closeOnWifi",false))releaseHid();
        check();
    }
    @SuppressWarnings("deprecation")
    void check(){
        if(!waiting||ended)return;
        if(!ssid.equals(prefs(this).getString("hotspot",""))||!canReadWifi()){
            finish("Wi-Fi 확인 중단",false);return;
        }
        try{
            WifiInfo info=getSystemService(WifiManager.class).getConnectionInfo();
            if(info!=null&&info.getNetworkId()>=0&&info.getIpAddress()!=0&&
               info.getSupplicantState()==SupplicantState.COMPLETED&&("\""+ssid+"\"").equals(info.getSSID())){
                finish("Wi-Fi 연결 확인됨",false);return;
            }
        }catch(RuntimeException e){finish("Wi-Fi 확인 불가",false);return;}
        if(SystemClock.elapsedRealtime()>=deadline){finish("Wi-Fi 대기 시간 초과",false);return;}
        handler.postDelayed(this::check,1500);
    }
    void releaseHid(){
        BluetoothHidDevice old=hid;hid=null;registered=false;
        if(borrowed){borrowed=false;return;}
        if(old!=null){
            try{old.unregisterApp();}catch(RuntimeException ignored){}
            try{adapter.closeProfileProxy(BluetoothProfile.HID_DEVICE,old);}catch(RuntimeException ignored){}
        }
    }
    void finish(String label,boolean failed){
        if(ended)return;
        ended=true;waiting=false;transmitting=false;handler.removeCallbacksAndMessages(null);
        releaseHid();running=null;
        if(failed)error(this,label);else result(this,label);
        Home h=home.get();if(h!=null)h.onServiceFinished();
        stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();
    }
    public void onDestroy(){
        if(running==this){ended=true;running=null;handler.removeCallbacksAndMessages(null);releaseHid();result(this,"제어 종료");}
        super.onDestroy();
    }
}
