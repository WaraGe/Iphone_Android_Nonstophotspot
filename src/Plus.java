package com.ukbuild.padlink;
import android.app.*;
import android.content.*;
import android.os.*;
import android.widget.*;
import android.view.*;
import java.time.*;
import java.util.*;

final class Plus {
    static void expire(Context c){
        SharedPreferences p=Smart.p(c);
        long now=System.currentTimeMillis();
        int life=p.getInt("tokenDays",0),log=p.getInt("logDays",7);
        if(life>0&&now-p.getLong("tokenBorn",0)>=86400000L*life)p.edit().remove("bridge").apply();
        long cut=now-log*86400000L;
        if(log>0){
            StringBuilder keep=new StringBuilder();
            for(String row:p.getString("log","").split("\n"))try{
                if(Long.parseLong(row.split(" ",2)[0])>=cut)keep.append(row).append('\n');
            }catch(RuntimeException ignored){}
            SharedPreferences.Editor edit=p.edit().putString("log",keep.toString().trim());
            if(p.getLong("resultTime",0)<cut)edit.remove("shortcutResult").remove("resultTime");
            if(p.getLong("eventStart",0)<cut)edit.remove("events210").putLong("eventStart",now);
            edit.apply();
        }
    }
    static void choice(Home h,LinearLayout c,String title,String key,int def,int[] values,String unit){
        int current=Smart.p(h).getInt(key,def);
        String[] labels=new String[values.length];
        for(int i=0;i<values.length;i++)labels[i]=values[i]==0&&!key.startsWith("quiet")?"—":values[i]+unit;
        h.add(c,h.button(Lang.t(h,title)+" · "+(current==0&&!key.startsWith("quiet")?"—":current+unit),h.INK,0xffe6ecf2,()->{
            new AlertDialog.Builder(h).setTitle(Lang.t(h,title)).setItems(labels,(d,i)->{
                SharedPreferences p=Smart.p(h);
                if(key.equals("tokenDays")&&!p.contains("tokenBorn"))p.edit().putLong("tokenBorn",System.currentTimeMillis()).apply();
                p.edit().putInt(key,values[i]).apply();
                expire(h);PadWidget.refresh(h);AutoMonitor.sync(h);h.show(h.page);
            }).show();
        }),8);
    }
    static void toggle(Home h,LinearLayout c,String label,String key){
        h.add(c,h.toggleRow(Lang.t(h,label),null,key,false,()->{
            PadWidget.refresh(h);AutoMonitor.sync(h);
            if(key.equals("oled"))h.applyTheme(false);
            else if(key.equals("beta")){h.updates.available=false;h.updates.check(true);}
        }),8);
    }
    static void appearance(Home h){
        LinearLayout c=h.card();
        toggle(h,c,"OLED 검정 배경","oled");
        choice(h,c,"유리 흐림 강도","blur",8,new int[]{2,4,8,12,16}," dp");
        choice(h,c,"하단 바 불투명도","barOpacity",100,new int[]{65,75,85,100},"%");
        choice(h,c,"숨김 이동 거리","threshold",16,new int[]{8,16,32,48}," dp");
        toggle(h,c,"연결 결과 진동","buzz");
        toggle(h,c,"사용량 카드 먼저 보기","firstUsage");
        toggle(h,c,"사용량 카드 숨기기","hideUsage");
        toggle(h,c,"Wi-Fi 설정 카드 숨기기","hideWifi");
        h.add(c,h.button(Lang.t(h,"처음 설정하기"),h.INK,0xffe6ecf2,()->wizard(h,0)),8);
    }
    static void wizard(Home h,int i){
        if(h.isFinishing()||h.isDestroyed())return;
        String[] steps={"아이폰에 켜기와 끄기 단축어를 추가하세요.","전체 키보드 접근에서 Ctrl + Shift + 1과 2를 지정하세요.","블루투스로 페어링한 뒤 아이폰을 선택하고 Wi-Fi를 등록하세요."};
        new AlertDialog.Builder(h).setTitle("PadLink · "+(i+1)+" / 3").setMessage(Lang.t(h,steps[i]))
            .setNegativeButton(android.R.string.cancel,null).setNeutralButton(Lang.t(h,"사용법"),(d,k)->h.show(1))
            .setPositiveButton(i<2?Lang.t(h,"다음"):Lang.t(h,"아이폰 선택"),(d,k)->{
                if(i<2)wizard(h,i+1);else{h.show(0);h.deviceButton.performClick();}
            }).show();
    }
    static boolean wide(Home h){android.content.res.Configuration c=h.getResources().getConfiguration();return c.screenWidthDp>=820&&c.screenWidthDp>c.screenHeightDp&&c.fontScale<=1.3f;}
    static void arrange(Home h,int start,int usageIndex,int wifiIndex){
        LinearLayout body=h.body;
        ArrayList<View> cards=new ArrayList<>();
        for(int i=start;i<body.getChildCount();i++)cards.add(body.getChildAt(i));
        View usage=body.getChildAt(usageIndex),wifi=body.getChildAt(wifiIndex);
        body.removeViews(start,cards.size());
        SharedPreferences p=Smart.p(h);
        if(p.getBoolean("hideUsage",false))cards.remove(usage);
        else if(p.getBoolean("firstUsage",false)){cards.remove(usage);cards.add(0,usage);}
        if(p.getBoolean("hideWifi",false))cards.remove(wifi);
        if(!wide(h)){for(View v:cards)h.add(body,v,16);return;}
        LinearLayout row=h.box(true),left=h.box(false),right=h.box(false);
        h.add(body,row,0);h.half(row,left,0);h.half(row,right,14);
        for(View v:cards)h.add(v==usage||v==wifi||v==cards.get(cards.size()-1)?right:left,v,16);
    }
    static void feedback(Context c,boolean success){
        if(!Smart.p(c).getBoolean("buzz",false))return;
        Vibrator v=c.getSystemService(Vibrator.class);
        if(v!=null&&v.hasVibrator())try{v.vibrate(VibrationEffect.createWaveform(success?new long[]{0,45}:new long[]{0,60,80,60},-1));}catch(RuntimeException ignored){}
    }
    static boolean quiet(int hour,int from,int to){
        return from<to?hour>=from&&hour<to:from>to&&(hour>=from||hour<to);
    }
    static String reason(Context c){
        SharedPreferences p=Smart.p(c);
        if(Smart.paused(c))return "일시정지";
        if(p.getLong("holdUntil",0)>System.currentTimeMillis())return "수동 끄기 보호";
        if(Rules.powerBlocked(c))return "전원 조건";
        boolean weekend=LocalDate.now().getDayOfWeek().getValue()>=6;
        if(p.getBoolean(weekend?"weekendOff":"weekdayOff",false))return "요일 제한";
        if(quiet(LocalTime.now().getHour(),p.getInt("quietStart",0),p.getInt("quietStop",0)))return "금지 시간";
        if(p.getBoolean("goalOff",false)&&p.getInt("goal",0)>0&&Usage.sum(p,Usage.today())>=1048576L*p.getInt("goal",0))return "하루 사용량 알림";
        if(p.getBoolean("safeWifi",false)&&Smart.wifi(c))return "Wi-Fi";
        return "";
    }
    static boolean extra(Context c){
        SharedPreferences p=Smart.p(c);
        return p.getBoolean("profilesAuto",false)||p.getInt("idle",0)>0||p.getBoolean("unplug",false)||p.getBoolean("btResume",false)||p.getBoolean("notifyLink",false);
    }
    static void autoProfile(AutoMonitor m){
        SharedPreferences p=Smart.p(m);
        if(!p.getBoolean("profilesAuto",false))return;
        String wifi=m.currentWifi();
        int target=p.getBoolean("carConnected",false)?3:!wifi.isEmpty()&&wifi.equals(p.getString("homeSSID",""))?0:!wifi.isEmpty()&&wifi.equals(p.getString("workSSID",""))?1:2;
        if(p.getInt("profile",2)!=target){
            p.edit().putInt("profile",target).remove("appOwner").apply();m.rules.configure();
        }
    }
    static void safeOff(Context c){
        SharedPreferences p=Smart.p(c);
        AutoMonitor m=AutoMonitor.running;
        if(m==null||Smart.paused(c)||!p.getBoolean("lastOn",false)||HotspotService.running!=null)return;
        String hot=p.getString("hotspot","");
        if(!hot.isEmpty()&&hot.equals(m.currentWifi()))Smart.off(c);
    }
    static void automation(Home h){
        LinearLayout c=h.card();
        toggle(h,c,"충전 분리 시 끄기","unplug");
        toggle(h,c,"블루투스 재시작 시 복구","btResume");
        toggle(h,c,"연결 성공·실패 알림","notifyLink");
        choice(h,c,"통신이 없으면 끄기","idle",0,new int[]{0,5,10,20,30,60}," min");
        toggle(h,c,"하루 목표 도달 시 끄기","goalOff");
        toggle(h,c,"평일 자동 켜기 금지","weekdayOff");
        toggle(h,c,"주말 자동 켜기 금지","weekendOff");
        int[] hours=new int[24];for(int i=0;i<24;i++)hours[i]=i;
        choice(h,c,"금지 시작","quietStart",0,hours," h");
        choice(h,c,"금지 종료","quietStop",0,hours," h");
        h.text(c,Lang.t(h,"같은 시각이면 제한 없음. 금지 조건이 켜기 요청보다 우선합니다."),12,h.MUTED,false,6);
        toggle(h,c,"프로필 자동 전환","profilesAuto");
        h.text(c,Lang.t(h,"차량 기기 → 집·회사 Wi-Fi → 외출 순으로 선택합니다."),13,h.MUTED,false,6);
        for(String key:new String[]{"homeSSID","workSSID"}){
            String name=Lang.t(h,key.equals("homeSSID")?"집":"회사");
            h.add(c,h.button(name+" · "+Smart.p(h).getString(key,"Wi-Fi"),h.INK,0xffe6ecf2,()->{
                String wifi=h.currentWifi();
                new AlertDialog.Builder(h).setTitle(name).setMessage(wifi.isEmpty()?"—":wifi)
                .setNeutralButton(Lang.t(h,"선택 안 함"),(d,i)->{Smart.p(h).edit().remove(key).apply();Rules.changed(h);})
                .setPositiveButton(android.R.string.ok,(d,i)->{if(!wifi.isEmpty()&&!wifi.equals(h.savedHotspot())){Smart.p(h).edit().putString(key,wifi).apply();Rules.changed(h);}}).show();
            }),8);
        }
        h.add(c,h.button(Lang.t(h,"자동화 조건 테스트"),h.INK,0xffe6ecf2,()->{
            String s=reason(h);
            if(s.isEmpty()&&(!h.bluetoothGranted()||h.adapter==null||!h.adapter.isEnabled()))s="Bluetooth";
            if(s.isEmpty()&&h.savedAddress().isEmpty())s="아이폰 선택";
            if(s.isEmpty()&&(h.savedHotspot().isEmpty()||!h.wifiAccess()||Smart.p(h).getStringSet("trusted",Collections.emptySet()).contains(h.currentWifi())))s="Wi-Fi";
            h.toast(s.isEmpty()?"✓":Lang.t(h,s));
        }),8);
    }
    static void phones(Home h,LinearLayout c){
        SharedPreferences p=Smart.p(h);
        h.add(c,h.button(Lang.t(h,"아이폰 전환"),h.INK,0xffe6ecf2,()->{
            ArrayList<String> addresses=new ArrayList<>(p.getStringSet("phones",Collections.emptySet()));
            if(!h.savedAddress().isEmpty()&&!addresses.contains(h.savedAddress()))addresses.add(h.savedAddress());
            ArrayList<String> names=new ArrayList<>();
            for(String a:addresses)names.add(p.getString("name"+a,a.equals(h.savedAddress())?h.savedName():"iPhone")+" · "+a.substring(Math.max(0,a.length()-5)));
            names.add("+ iPhone");
            new AlertDialog.Builder(h).setItems(names.toArray(new String[0]),(d,i)->{
                if(h.sending||h.pending||HotspotService.running!=null)return;
                if(i==addresses.size()){h.manualSelection=true;h.queuedKey=0;h.startKeys();return;}
                String a=addresses.get(i);if(a.equals(h.savedAddress()))return;
                h.disconnectManually();switchPhone(h,a,p.getString("name"+a,"iPhone"));h.show(0);
            }).setNegativeButton(android.R.string.cancel,null).show();
        }),8);
    }
    static void switchPhone(Home h,String a,String name){
        SharedPreferences p=Smart.p(h);String old=h.savedAddress();
        Set<String> all=new HashSet<>(p.getStringSet("phones",Collections.emptySet()));
        SharedPreferences.Editor edit=p.edit();
        if(!old.isEmpty()&&!old.equals(a)){
            all.add(old);edit.putString("net"+old,h.savedHotspot()).putString("name"+old,h.savedName());
            edit.putString("hotspot",p.getString("net"+a,"")).remove("replyKey").remove("appOwner");
            h.reply.stop();h.reply.clear();HotspotService.reset(h);
        }
        all.add(a);edit.putStringSet("phones",all).putString("name"+a,name).putString("lastHidAddress",a).putString("lastHidName",name).apply();
    }
}