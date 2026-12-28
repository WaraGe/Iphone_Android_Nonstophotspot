package com.ukbuild.padlink;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.widget.*;
import java.util.*;
import java.io.*;
import org.json.*;

public final class Planner extends BroadcastReceiver {
    static String id(int key){return "plan"+key;}
    static final String[] days={"일","월","화","수","목","금","토"};
    static String fmt(int minute){return String.format(Locale.ROOT,"%02d:%02d",minute/60,minute%60);}
    static String summary(Context c,int key){
        int min=Smart.p(c).getInt(id(key),-1),mask=Smart.p(c).getInt(id(key)+"days",0);
        if(min<0||mask==0)return Lang.t(c,"미사용");
        String out=fmt(min)+"  ";
        for(int i=0;i<7;i++)if((mask&(1<<i))!=0)out+=Lang.t(c,days[i]);
        return out;
    }
    static void restore(Context c){plan(c,30);plan(c,31);}
    static void plan(Context c,int key){
        SharedPreferences p=Smart.p(c);
        int min=p.getInt(id(key),-1),mask=p.getInt(id(key)+"days",0);
        AlarmManager am=c.getSystemService(AlarmManager.class);
        PendingIntent pi=PendingIntent.getBroadcast(c,800+key,new Intent(c,Planner.class).putExtra("key",key),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        am.cancel(pi);
        if(min<0||mask==0)return;
        Calendar at=Calendar.getInstance();
        at.set(Calendar.HOUR_OF_DAY,min/60);at.set(Calendar.MINUTE,min%60);at.set(Calendar.SECOND,0);at.set(Calendar.MILLISECOND,0);
        for(int j=0;j<=7;j++,at.add(Calendar.DATE,1)){
            if(at.getTimeInMillis()>System.currentTimeMillis()&&(mask&(1<<(at.get(Calendar.DAY_OF_WEEK)-1)))!=0){
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at.getTimeInMillis(),pi);return;
            }
        }
    }
    public void onReceive(Context c,Intent in){
        if(!in.hasExtra("key")){restore(c);return;}
        int key=in.getIntExtra("key",0);if(key!=30&&key!=31)return;
        plan(c,key);
        if(Smart.p(c).getInt(id(key),-1)<0||Smart.paused(c)||key==30&&Smart.blocked(c))return;
        run(c,key);
    }
    static void run(Context c,int key){
        if(Smart.p(c).getString("lastHidAddress","").isEmpty())return;
        if(key==31){Smart.off(c);return;}
        if(key==30){
            AutoMonitor m=AutoMonitor.running;
            String name=m!=null?m.currentWifi():"";
            if(!name.isEmpty()&&Smart.p(c).getStringSet("trusted",Collections.emptySet()).contains(name))return;
        }
        try{c.startForegroundService(HotspotService.intent(c,key));}
        catch(RuntimeException e){HotspotService.error(c,Lang.t(c,"백그라운드 실행 제한 · 위젯을 이용하세요"));}
    }
    static String[] localDays(Home h){String[] out=days.clone();for(int i=0;i<7;i++)out[i]=Lang.t(h,out[i]);return out;}
    static void edit(Home h,int key){
        String k=id(key);SharedPreferences p=Smart.p(h);boolean[] use=new boolean[7];
        for(int i=0;i<7;i++)use[i]=(p.getInt(k+"days",62)&1<<i)!=0;
        new AlertDialog.Builder(h).setTitle(key==30?Lang.t(h,"켜기 요일"):Lang.t(h,"끄기 요일")).setMultiChoiceItems(localDays(h),use,(d,i,on)->use[i]=on)
          .setNeutralButton(Lang.t(h,"예약 삭제"),(d,i)->{p.edit().remove(k).remove(k+"days").apply();plan(h,key);h.show(3);})
          .setPositiveButton(Lang.t(h,"시간 선택"),(d,i)->{
            int min=p.getInt(k,key==30?480:1080);
            new TimePickerDialog(h,(v,hr,m)->{
                int mask=0;for(int a=0;a<7;a++)if(use[a])mask|=1<<a;
                if(p.getInt(id(61-key),-1)==hr*60+m&&(mask&p.getInt(id(61-key)+"days",0))!=0){h.toast(Lang.t(h,"같은 요일과 시간에 켜기와 끄기를 함께 예약할 수 없습니다."));return;}
                if(mask==0){h.toast(Lang.t(h,"요일을 선택하세요."));return;}
                p.edit().putInt(k,hr*60+m).putInt(k+"days",mask).apply();plan(h,key);h.show(3);
            },min/60,min%60,true).show();
          }).show();
    }
    static final String[] flags="haptic autoReconnect autoOnPower autoOnScreen autoOnBoot wifiRecover closeOnWifi doubleSend keepAlive live notifControls roam safeWifi hideFromRecents".split(" ");
    static final String[] ints="theme language widgetDesign widgetOpacity widgetSize widgetStyle interval waitSec limit repeat hold sleep autoOffMinutes plan30 plan31 plan30days plan31days dockMs shellAlpha goal".split(" ");
    static final int[] lo={0,-1,0,0,0,0,10,15,0,2,0,0,0,0,0,1,1,0,0,0};
    static final int[] hi={2,4,1,100,3,2,60,120,10,3,120,30,720,1439,1439,127,127,450,100,10240};
    // Optional fields keep backups written before Mono compatible.
    static final String[] displayFlags={"buzz","firstUsage","hideUsage","hideWifi","widgetRate","swap"};
    static final String[] displayInts={"blur","barOpacity","threshold"};
    static final int[][] choices={{2,4,8,12,16},{65,75,85,100},{8,16,32,48}};
    static final int[] defaults={8,100,16};
    static boolean validChoice(int index,int value){
        for(int n:choices[index])if(n==value)return true;
        return false;
    }
    static void file(Home h,int code,Uri uri){file(h,code,uri,null);}
    static void file(Home h,int code,Uri uri,char[] password){
        if(uri==null||!"content".equals(uri.getScheme())){
            if(password!=null)Arrays.fill(password,'\0');
            return;
        }
        new Thread(()->{
            try{
                SharedPreferences p=Smart.p(h);
                if(code==761||code==763){
                    JSONObject o=new JSONObject().put("PadLink",1).put("autoDock",p.getBoolean("autoDock",true));
                    for(String k:flags)o.put(k,p.getBoolean(k,k.equals("notifControls")));
                    for(String k:ints)if(p.contains(k))o.put(k,p.getInt(k,0));
                    for(String k:displayFlags)o.put(k,p.getBoolean(k,false));
                    for(int i=0;i<displayInts.length;i++)o.put(displayInts[i],p.getInt(displayInts[i],defaults[i]));
                    byte[] payload=o.toString(2).getBytes("UTF-8");
                    if(code==763)payload=Vault.crypt(payload,password,true);
                    try(OutputStream out=h.getContentResolver().openOutputStream(uri,"wt")){out.write(payload);}
                    h.runOnUiThread(()->h.toast(Lang.t(h,"설정을 저장했습니다.")));
                }else{
                    ByteArrayOutputStream bytes=new ByteArrayOutputStream();
                    try(InputStream in=h.getContentResolver().openInputStream(uri)){
                        byte[] buf=new byte[2048];int n;
                        while((n=in.read(buf))!=-1){if(bytes.size()+n>32768)throw new IOException();bytes.write(buf,0,n);}
                    }
                    JSONObject o=new JSONObject(code==764?new String(Vault.crypt(bytes.toByteArray(),password,false),"UTF-8"):bytes.toString("UTF-8"));if(!Integer.valueOf(1).equals(o.get("PadLink")))throw new IOException();
                    Set<String> allowed=new HashSet<>(Arrays.asList(flags));allowed.addAll(Arrays.asList(ints));
                    allowed.addAll(Arrays.asList(displayFlags));
                    allowed.addAll(Arrays.asList(displayInts));
                    allowed.add("PadLink");allowed.add("autoDock");
                    for(Iterator<String> it=o.keys();it.hasNext();)if(!allowed.contains(it.next()))throw new IOException();
                    for(String flag:flags)if(!(o.get(flag) instanceof Boolean))throw new IOException();
                    for(String k:ints)if(o.has(k)&&!(o.get(k) instanceof Integer))throw new IOException();
                    if(o.has("autoDock")&&!(o.get("autoDock") instanceof Boolean))throw new IOException();
                    for(String k:new String[]{"plan30","plan31"})if(o.has(k)!=o.has(k+"days"))throw new IOException();
                    if(o.optInt("plan30",-1)>=0&&o.optInt("plan30",-1)==o.optInt("plan31",-1)&&(o.optInt("plan30days",0)&o.optInt("plan31days",0))!=0)throw new IOException();
                    SharedPreferences.Editor e=p.edit();
                    for(String k:displayFlags)if(o.has(k)){
                        if(!(o.get(k) instanceof Boolean))throw new IOException();
                        e.putBoolean(k,o.getBoolean(k));
                    }
                    for(int i=0;i<displayInts.length;i++){
                        String k=displayInts[i];if(!o.has(k))continue;
                        if(!(o.get(k) instanceof Integer)||!validChoice(i,o.getInt(k)))throw new IOException();
                        e.putInt(k,o.getInt(k));
                    }
                    e.putBoolean("autoDock",o.optBoolean("autoDock",true));
                    for(String k:flags)e.putBoolean(k,o.getBoolean(k));
                    for(int i=0;i<ints.length;i++){
                        String k=ints[i];if(!o.has(k)){e.remove(k);continue;}
                        int n=o.getInt(k);if(n<lo[i]||n>hi[i])throw new IOException();e.putInt(k,n);
                    }
                    h.runOnUiThread(()->{
                        if(h.isFinishing()||h.isDestroyed())return;
                        new AlertDialog.Builder(h).setTitle(Lang.t(h,"설정을 복원할까요?")).setMessage(Lang.t(h,"현재 자동화와 예약이 백업 내용으로 바뀝니다. 신뢰하는 파일만 복원하세요.")).setNegativeButton(Lang.t(h,"취소"),null).setPositiveButton(Lang.t(h,"복원"),(d,i)->{
                            e.apply();Smart.sleep(h,false);AutoMonitor.cancelAutoOff(h);restore(h);AutoMonitor.sync(h);PadWidget.refresh(h);h.recreate();
                        }).show();
                    });
                }
            }catch(Exception e){h.runOnUiThread(()->h.toast(Lang.t(h,"파일을 읽거나 쓸 수 없습니다. PadLink 설정 파일을 확인하세요.")));}
            finally{if(password!=null)Arrays.fill(password,'\0');}
        }).start();
    }
    static void picker(Home h,int code){
        Intent i=new Intent((code==761||code==763)?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(code>=763?(code==764?"*/*":"application/octet-stream"):"application/json");
        if(code==763)i.putExtra(Intent.EXTRA_TITLE,"PadLink.pl3");
        if(code==761)i.putExtra(Intent.EXTRA_TITLE,"PadLink-settings.json");
        try{h.startActivityForResult(i,code);}catch(RuntimeException e){h.toast(Lang.t(h,"파일 앱을 사용할 수 없습니다."));}
    }
    static void panel(Home h){
        LinearLayout c=h.card();
        h.text(c,Lang.t(h,"요일별 예약"),18,h.INK,true,0);
        h.text(c,Lang.t(h,"켜기와 끄기를 한 건씩 등록합니다. 절전 모드에서는 실행이 늦어질 수 있습니다."),13,h.MUTED,false,6);
        for(int key:new int[]{30,31})h.add(c,h.button((key==30?Lang.t(h,"켜기"):Lang.t(h,"끄기"))+"   ·   "+summary(h,key),h.INK,0xffe6ecf2,()->edit(h,key)),10);
        c=h.card();h.text(c,Lang.t(h,"설정 백업"),18,h.INK,true,0);
        h.text(c,Lang.t(h,"화면·위젯 옵션과 자동화·예약을 저장합니다. 기기 주소, Wi-Fi 이름, 글꼴 파일, 연결 코드와 기록은 제외합니다."),13,h.MUTED,false,6);
        LinearLayout row=h.box(true);h.add(c,row,10);
        h.half(row,h.button(Lang.t(h,"내보내기"),h.WHITE,h.TEAL,()->picker(h,761)),0);
        h.half(row,h.button(Lang.t(h,"복원"),h.INK,0xffe6ecf2,()->picker(h,762)),8);
        h.add(c,h.button(Lang.t(h,"암호화 백업"),h.INK,0xffe6ecf2,()->picker(h,763)),8);
        h.add(c,h.button(Lang.t(h,"암호화 복원"),h.INK,0xffe6ecf2,()->picker(h,764)),8);
        c=h.card();h.text(c,"Tasker · MacroDroid",18,h.INK,true,0);
        Plus.expire(h);
        Plus.choice(h,c,"연동 코드 유효기간","tokenDays",0,new int[]{0,1,7,30,90}," d");
        String code=Smart.p(h).getString("bridge","");
        h.text(c,Lang.t(h,"명시적 브로드캐스트로 켜기·끄기를 요청합니다. 연결 코드는 신뢰하는 앱에만 입력하세요."),13,h.MUTED,false,6);
        if(!code.isEmpty())h.add(c,h.button(Lang.t(h,"연동 정보 보기"),h.INK,0xffe6ecf2,()->{
            TextView info=new TextView(h);info.setTextIsSelectable(true);info.setPadding(32,24,32,24);
            String pkg=h.getPackageName();
            String header="Package  "+pkg+"\nClass  "+pkg+".Bridge\nAction  "+pkg+".ON\n"+pkg+".OFF\nString extra  token\n";
            info.setText(header+"••••••••");
            AlertDialog dialog=new AlertDialog.Builder(h).setView(info).setNeutralButton(Lang.t(h,"코드 표시"),null).setPositiveButton(Lang.t(h,"닫기"),null).create();
            dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
            dialog.show();
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v->{
                info.setText(header+code);v.setEnabled(false);
                info.postDelayed(()->{info.setText(header+"••••••••");v.setEnabled(true);},15000);
            });
        }),10);
        if(!code.isEmpty())h.add(c,h.button(Lang.t(h,"코드 재발급"),h.INK,0xffe6ecf2,()->{
            new AlertDialog.Builder(h).setMessage(Lang.t(h,"기존 코드가 즉시 폐기됩니다.")).setNegativeButton(android.R.string.cancel,null)
                .setPositiveButton(android.R.string.ok,(d,i)->{Smart.p(h).edit().putLong("tokenBorn",System.currentTimeMillis()).putString("bridge",UUID.randomUUID().toString()).apply();h.show(3);}).show();
        }),8);
        h.add(c,h.button(code.isEmpty()?Lang.t(h,"연동 켜기"):Lang.t(h,"연동 해제 및 코드 폐기"),h.WHITE,h.TEAL,()->{
            Smart.p(h).edit().putLong("tokenBorn",System.currentTimeMillis()).putString("bridge",code.isEmpty()?UUID.randomUUID().toString():"").apply();h.show(3);
        }),10);
    }
}
