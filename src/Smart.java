package com.ukbuild.padlink;

import android.app.*;
import android.content.*;
import android.net.*;
import android.os.*;
import android.widget.*;
import java.util.*;

public final class Smart extends BroadcastReceiver {
    static SharedPreferences p(Context c){return HotspotService.prefs(c);}
    static boolean extra(Context c){
        return Rules.active(c)||Session.enabled(c)||p(c).getInt("sleep",0)>0||p(c).getBoolean("roam",false);
    }
    static boolean wifi(Context c){
        ConnectivityManager cm=c.getSystemService(ConnectivityManager.class);
        if(cm!=null)for(Network n:cm.getAllNetworks()){
            NetworkCapabilities cap=cm.getNetworkCapabilities(n);
            if(cap!=null&&cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI))return true;
        }
        return false;
    }
    static boolean paused(Context c){return p(c).getLong("pauseUntil",0)>System.currentTimeMillis();}
    static boolean blocked(Context c){
        SharedPreferences q=p(c);
        return Rules.powerBlocked(c)||paused(c)||q.getLong("holdUntil",0)>System.currentTimeMillis()
            ||(q.getBoolean("safeWifi",false)&&wifi(c));
    }
    static void sent(Context c,int k){
        SharedPreferences q=p(c);
        q.edit().putLong("holdUntil",k==31?System.currentTimeMillis()+60000L*q.getInt("hold",30):0).apply();
        if(k==31)sleep(c,false);
    }
    static void sleep(Context c,boolean start){
        AlarmManager am=c.getSystemService(AlarmManager.class);
        PendingIntent pi=PendingIntent.getBroadcast(c,710,new Intent(c,Smart.class),PendingIntent.FLAG_IMMUTABLE);
        am.cancel(pi);
        int min=p(c).getInt("sleep",0);
        long due=start&&min>0&&p(c).getBoolean("lastOn",false)?System.currentTimeMillis()+60000L*min:0;
        p(c).edit().putLong("sleepDue",due).apply();
        if(due>0)am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,due,pi);
    }
    public void onReceive(Context c,Intent intent){
        long due=p(c).getLong("sleepDue",0);
        if(due<=0||System.currentTimeMillis()<due||c.getSystemService(PowerManager.class).isInteractive())return;
        sleep(c,false);
        if(!paused(c)&&p(c).getBoolean("lastOn",false)&&HotspotService.running==null)off(c);
    }
    static void off(Context c){
        if(c.getSystemService(KeyguardManager.class).isDeviceLocked()){AutoMonitor.notifyAutoOff(c);return;}
        try{c.startForegroundService(HotspotService.intent(c,31));}
        catch(RuntimeException e){AutoMonitor.notifyAutoOff(c);}
    }
    static void net(AutoMonitor m){
        if(m.ending||!p(m).getBoolean("roam",false))return;
        String ssid=m.currentWifi(),hot=p(m).getString("hotspot","");
        if(hot.isEmpty())return;
        boolean known=p(m).getStringSet("trusted",Collections.emptySet()).contains(ssid);
        if(known&&!ssid.isEmpty()&&!ssid.equals(hot)){
            m.wasTrusted=true;
            if(!paused(m)&&!ssid.equals(hot)&&p(m).getBoolean("lastOn",false)&&HotspotService.running==null)off(m);
        }else if(m.wasTrusted&&!wifi(m)){
            m.wasTrusted=false;
            if(!blocked(m))m.autoOn();
        }else if(!ssid.isEmpty())m.wasTrusted=false;
    }
    static void choice(Home h,LinearLayout c,String title,String key,int def,int[] values,String unit){
        int value=p(h).getInt(key,def);
        String[] labels=new String[values.length];
        for(int i=0;i<values.length;i++)labels[i]=values[i]==0?("limit".equals(key)?Lang.t(h,"무제한"):Lang.t(h,"사용 안 함")):values[i]+Lang.t(h,unit);
        String label=value==0?labels[0]:value+Lang.t(h,unit);
        h.add(c,h.button(Lang.t(h,title)+"   ·   "+label,h.INK,0xffdff3fa,()->{
            new AlertDialog.Builder(h).setTitle(title).setItems(labels,(d,i)->{
                p(h).edit().putInt(key,values[i]).apply();
                if(key.equals("sleep"))sleep(h,false);
                AutoMonitor.sync(h);h.show(3);
            }).show();
        }),9);
    }
    static void pause(Home h){
        new AlertDialog.Builder(h).setTitle(Lang.t(h,"자동화 일시정지")).setItems(new String[]{Lang.t(h,"바로 재개"),Lang.t(h,"30분"),Lang.t(h,"1시간"),Lang.t(h,"오늘 자정까지")},(d,i)->{
            Calendar cal=Calendar.getInstance();cal.add(Calendar.DATE,1);cal.set(Calendar.HOUR_OF_DAY,0);cal.set(Calendar.MINUTE,0);cal.set(Calendar.SECOND,0);
            long end=i==0?0:i==3?cal.getTimeInMillis():System.currentTimeMillis()+i*1800000L;
            p(h).edit().putLong("pauseUntil",end).remove("holdUntil").apply();
            h.show(h.page);
        }).show();
    }
    static void panel(Home h){
        LinearLayout c=h.card();
        h.text(c,Lang.t(h,"스마트 자동화"),18,h.INK,true,0);
        h.add(c,h.toggleRow(Lang.t(h,"다른 Wi-Fi 사용 중 자동 켜기 차단"),Lang.t(h,"수동 버튼은 언제든 사용할 수 있습니다."),"safeWifi",false,null),8);
        h.add(c,h.toggleRow(Lang.t(h,"집·회사 Wi-Fi 전환"),Lang.t(h,"등록한 Wi-Fi를 떠나면 켜기를 요청하고 돌아오면 끄기를 요청합니다. 아이폰과 핫스팟을 먼저 등록하세요."),"roam",false,()->AutoMonitor.sync(h)),10);
        Set<String> names=new HashSet<>(p(h).getStringSet("trusted",Collections.emptySet()));
        if(!names.isEmpty())h.add(c,h.button(Lang.t(h,"등록 목록 관리"),h.INK,0xffe6ecf2,()->{String[] ss=names.toArray(new String[0]);new AlertDialog.Builder(h).setTitle(Lang.t(h,"해제할 Wi-Fi 선택")).setItems(ss,(d,j)->{names.remove(ss[j]);p(h).edit().putStringSet("trusted",names).apply();AutoMonitor.sync(h);h.show(3);}).show();}),8);
        h.text(c,names.isEmpty()?Lang.t(h,"등록한 Wi-Fi 없음"):android.text.TextUtils.join(" · ",names),13,h.MUTED,false,8);
        h.add(c,h.button(Lang.t(h,"현재 Wi-Fi 등록 / 해제"),h.WHITE,h.TEAL,()->{
            String name=h.currentWifi();
            if(name.isEmpty()||name.equals(h.savedHotspot())){h.toast(Lang.t(h,"위치 권한을 확인하고 집·회사 Wi-Fi에 연결하세요."));return;}
            if(!names.remove(name))names.add(name);
            p(h).edit().putStringSet("trusted",names).apply();AutoMonitor.sync(h);h.show(3);
        }),10);
        h.add(c,h.button(paused(h)?Lang.t(h,"자동화 일시정지 중 · 재개"):Lang.t(h,"일시정지 / 자동 켜기 재개"),h.INK,0xffe6ecf2,()->pause(h)),10);
        h.text(c,Lang.t(h,"일시정지는 자동 켜기·복구와 화면·Wi-Fi 전환에 적용됩니다. 기존 자동 끄기 타이머는 유지됩니다."),13,h.MUTED,false,8);
        choice(h,c,Lang.t(h,"화면을 끈 뒤 종료"),"sleep",0,new int[]{0,5,10,30},Lang.t(h,"분"));
        choice(h,c,Lang.t(h,"끄기 전송 후 자동 켜기 차단"),"hold",30,new int[]{0,15,30,60,120},Lang.t(h,"분"));
        choice(h,c,Lang.t(h,"연결 유지 신호 간격"),"interval",20,new int[]{10,20,30,60},Lang.t(h,"초"));
        choice(h,c,Lang.t(h,"연결 유지 재시도"),"limit",0,new int[]{0,3,5,10},Lang.t(h,"회"));
        choice(h,c,"Wi-Fi 연결 대기","waitSec",90,new int[]{15,30,60,90,120},Lang.t(h,"초"));
        h.add(c,h.button(Lang.t(h,"자동 끄기 시간 직접 입력"),h.INK,0xffe6ecf2,()->{
            EditText input=new EditText(h);input.setInputType(2);input.setHint(Lang.t(h,"1~720분"));
            new AlertDialog.Builder(h).setTitle(Lang.t(h,"다음 켜기부터 적용")).setView(input).setPositiveButton(Lang.t(h,"저장"),(d,i)->{
                try{int n=Integer.parseInt(input.getText().toString());if(n<1||n>720)throw new NumberFormatException();
                    p(h).edit().putInt("autoOffMinutes",n).apply();h.show(3);
                }catch(NumberFormatException e){h.toast(Lang.t(h,"1~720분을 입력하세요."));}
            }).show();
        }),9);
    }
}
