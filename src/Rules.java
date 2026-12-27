package com.ukbuild.padlink;

import android.app.*;
import android.app.usage.*;
import android.bluetooth.*;
import android.content.*;
import android.content.pm.*;
import android.os.*;
import android.widget.*;
import java.util.*;

final class Rules {
    static String key(Context c,String name){return "profile"+Smart.p(c).getInt("profile",2)+"."+name;}
    static Set<String> apps(Context c){return Smart.p(c).getStringSet(key(c,"apps"),Collections.emptySet());}
    static String device(Context c){return Smart.p(c).getString(key(c,"device"),"");}
    static boolean active(Context c){return !apps(c).isEmpty()||!device(c).isEmpty()||Smart.p(c).getInt("goal",0)>0;}
    static boolean powerBlocked(Context c){
        BatteryManager b=c.getSystemService(BatteryManager.class);
        if(b==null)return false;
        int level=b.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        return blockPower(Smart.p(c).getBoolean(key(c,"low"),false),level,
            Smart.p(c).getBoolean(key(c,"charge"),false),b.isCharging());
    }
    static boolean blockPower(boolean low,int level,boolean charge,boolean charging){
        return low&&level>=0&&level<=20||charge&&!charging;
    }
    static boolean access(Context c){
        AppOpsManager a=c.getSystemService(AppOpsManager.class);
        return a!=null&&a.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,android.os.Process.myUid(),c.getPackageName())==AppOpsManager.MODE_ALLOWED;
    }
    static void changed(Home h){
        Smart.p(h).edit().remove("appOwner").apply();
        AutoMonitor.sync(h);h.show(3);
    }
    static void panel(Home h){
        LinearLayout c=h.card();
        String[] labels={"집","회사","외출","차량"};
        for(int i=0;i<4;i++)labels[i]=Lang.t(h,labels[i]);
        int profile=Smart.p(h).getInt("profile",2);
        h.add(c,h.button(Lang.t(h,"상황별 프로필")+"  ·  "+labels[profile],h.WHITE,h.TEAL,()->{
            new AlertDialog.Builder(h).setSingleChoiceItems(labels,profile,(d,i)->{
                Smart.p(h).edit().putInt("profile",i).apply();d.dismiss();changed(h);
            }).show();
        }),0);
        h.text(c,Lang.t(h,"자동화 조건과 기기·앱 선택은 프로필별로 저장됩니다."),13,h.MUTED,false,8);
        h.text(c,Lang.t(h,"자동 켜기 조건"),17,h.INK,true,14);
        h.add(c,h.toggleRow(Lang.t(h,"배터리 20% 이하에서 자동 켜기 중지"),null,key(h,"low"),false,null),8);
        h.add(c,h.toggleRow(Lang.t(h,"충전 중에만 자동 켜기"),null,key(h,"charge"),false,null),8);
        String current=Smart.p(h).getString(key(h,"label"),Lang.t(h,"선택 안 함"));
        h.add(c,h.button(Lang.t(h,"블루투스 연결 시 켜기")+" · "+current,h.INK,0xffe6ecf2,()->chooseDevice(h)),10);
        h.text(c,Lang.t(h,"앱별 자동화"),17,h.INK,true,16);
        h.text(c,Lang.t(h,"선택한 앱이 열리면 켜고 나가면 30초 뒤 끕니다. PadLink가 켠 경우에만 끕니다."),13,h.MUTED,false,6);
        h.text(c,Lang.t(h,"앱 사용 기록은 기기에서만 확인하며 저장하지 않습니다."),13,h.MUTED,false,6);
        h.add(c,h.button(Lang.t(h,"앱 사용 기록 권한")+" · "+(access(h)?"✓":"—"),h.INK,0xffe6ecf2,()->{
            try{h.startActivity(new Intent(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS));}
            catch(RuntimeException e){h.toast(Lang.t(h,"앱 사용 기록 권한"));}
        }),8);
        h.add(c,h.button(Lang.t(h,"앱 목록")+" · "+apps(h).size(),h.INK,0xffe6ecf2,()->chooseApps(h)),8);
    }
    static void chooseDevice(Home h){
        if(!h.bluetoothGranted()){h.requestPermissions(new String[]{"android.permission.BLUETOOTH_CONNECT"},916);return;}
        ArrayList<String> names=new ArrayList<>(),addresses=new ArrayList<>();
        names.add(Lang.t(h,"선택 안 함"));addresses.add("");
        try{
            if(h.adapter!=null)for(BluetoothDevice d:h.adapter.getBondedDevices()){
                if(d.getAddress().equals(h.savedAddress()))continue;
                addresses.add(d.getAddress());names.add(d.getName()==null?"Bluetooth "+addresses.size():d.getName());
            }
        }catch(SecurityException ignored){}
        new AlertDialog.Builder(h).setItems(names.toArray(new String[0]),(d,i)->{
            Smart.p(h).edit().putString(key(h,"device"),addresses.get(i)).putString(key(h,"label"),names.get(i)).apply();changed(h);
        }).show();
    }
    static void chooseApps(Home h){
        PackageManager pm=h.getPackageManager();
        Map<String,String> labels=new LinkedHashMap<>();
        for(String pkg:apps(h))labels.put(pkg,pkg);
        for(ResolveInfo r:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){
            String pkg=r.activityInfo.packageName;
            if(!pkg.equals(h.getPackageName())&&r.activityInfo.exported)labels.put(pkg,r.loadLabel(pm).toString());
        }
        List<String> ids=new ArrayList<>(labels.keySet());
        Collections.sort(ids,(a,b)->labels.get(a).compareToIgnoreCase(labels.get(b)));
        boolean[] check=new boolean[ids.size()];String[] names=new String[ids.size()];
        for(int i=0;i<names.length;i++){names[i]=labels.get(ids.get(i));check[i]=apps(h).contains(ids.get(i));}
        new AlertDialog.Builder(h).setTitle(Lang.t(h,"앱 목록")).setMultiChoiceItems(names,check,(d,i,on)->check[i]=on)
            .setNegativeButton(android.R.string.cancel,null).setPositiveButton(android.R.string.ok,(d,k)->{
                HashSet<String> chosen=new HashSet<>();
                for(int i=0;i<names.length;i++)if(check[i])chosen.add(ids.get(i));
                if(!chosen.isEmpty()&&!access(h)){h.toast(Lang.t(h,"앱 사용 기록 권한"));return;}
                Smart.p(h).edit().putStringSet(key(h,"apps"),chosen).apply();changed(h);
            }).show();
    }

    private final AutoMonitor m;
    private boolean listening,selected;
    private long cursor,exit,retryAt;
    private int retries;
    void wake(){if(!apps(m).isEmpty()){m.handler.removeCallbacks(tick);m.handler.postDelayed(tick,800);}}
    Rules(AutoMonitor service){m=service;}
    final BroadcastReceiver bt=new BroadcastReceiver(){
        public void onReceive(Context c,Intent i){
            if(BluetoothAdapter.ACTION_STATE_CHANGED.equals(i.getAction())){
                if(i.getIntExtra(BluetoothAdapter.EXTRA_STATE,-1)==BluetoothAdapter.STATE_ON&&Smart.p(m).getBoolean("btResume",false))
                    m.handler.postDelayed(()->{if(!m.ending&&Smart.p(m).getBoolean("btResume",false)&&Smart.p(m).getBoolean("lastOn",false)&&!Smart.wifi(m))m.autoOn();},5000);
                return;
            }
            BluetoothDevice d=i.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
            if(d==null)return;
            boolean connected=BluetoothDevice.ACTION_ACL_CONNECTED.equals(i.getAction());
            if(Smart.p(m).getBoolean("profilesAuto",false)&&d.getAddress().equals(Smart.p(m).getString("profile3.device",""))){
                Smart.p(m).edit().putBoolean("carConnected",connected).apply();Plus.autoProfile(m);
            }
            if(connected&&d.getAddress().equals(device(m))&&!d.getAddress().equals(Smart.p(m).getString("lastHidAddress","")))m.autoOn();
        }
    };
    void stop(){
        m.handler.removeCallbacks(tick);
        if(listening){try{m.unregisterReceiver(bt);}catch(RuntimeException ignored){}listening=false;}
    }
    void configure(){
        stop();
        if(!device(m).isEmpty()||Smart.p(m).getBoolean("profilesAuto",false)||Smart.p(m).getBoolean("btResume",false))try{
            IntentFilter f=new IntentFilter(BluetoothDevice.ACTION_ACL_CONNECTED);
            f.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED);f.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
            if(Build.VERSION.SDK_INT>=33)m.registerReceiver(bt,f,Context.RECEIVER_EXPORTED);
            else m.registerReceiver(bt,f);
            listening=true;
        }catch(RuntimeException ignored){}
        selected=false;exit=0;retries=0;cursor=System.currentTimeMillis();
        if(!apps(m).isEmpty())m.handler.postDelayed(tick,3500);
    }
    final Runnable tick=new Runnable(){
        public void run(){
            if(m.ending||apps(m).isEmpty())return;
            boolean awake=m.getSystemService(PowerManager.class).isInteractive()&&!m.getSystemService(KeyguardManager.class).isDeviceLocked();
            long now=System.currentTimeMillis();
            if(awake&&access(m)&&!Smart.paused(m)){
                try{sample(now);}catch(RuntimeException ignored){exit=0;}
            }else{exit=0;selected=false;}
            if(awake)cursor=now;
            m.handler.postDelayed(this,awake?(selected||exit>0?5000:10000):60000);
        }
    };
    void sample(long now){
        UsageEvents events=m.getSystemService(UsageStatsManager.class).queryEvents(Math.max(cursor,now-300000),now);
        if(events==null)return;
        UsageEvents.Event e=new UsageEvents.Event();
        String top=null;
        while(events.hasNextEvent()){
            events.getNextEvent(e);
            if(e.getEventType()==UsageEvents.Event.MOVE_TO_FOREGROUND)top=e.getPackageName();
        }
        SharedPreferences p=Smart.p(m);
        if(top!=null){
            boolean next=apps(m).contains(top);
            if(next&&!selected){retries=0;retryAt=0;}
            selected=next;
        }
        if(selected&&!p.getBoolean("lastOn",false)&&!Smart.wifi(m)&&!Smart.blocked(m)&&retries<3&&now>=retryAt){
            m.autoOn(true);retries++;retryAt=now+95000;
        }
        if(selected||!p.getBoolean("appOwner",false)){exit=0;return;}
        if(top!=null&&exit==0)exit=SystemClock.elapsedRealtime();
        if(exit>0&&SystemClock.elapsedRealtime()-exit>=30000&&HotspotService.running==null){
            exit=0;
            if(p.getBoolean("lastOn",false)&&!m.currentWifi().isEmpty()&&m.currentWifi().equals(p.getString("hotspot","")))Smart.off(m);
        }
    }
}