package com.ukbuild.padlink;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.time.LocalDate;
import java.util.Locale;

final class Usage {
    private static long last,rx,tx,day;
    private static String network="",speed="—";
    private static final long MB=1048576L;
    static long today(){return LocalDate.now().toEpochDay();}
    static String slot(long date){return "daily"+Math.floorMod(date,7L);}
    static long sum(SharedPreferences p,long date){
        String k=slot(date);
        return p.getLong(k+"date",-1)==date?p.getLong(k,0):0;
    }
    static boolean newWindow(boolean changed,long previous,long elapsed,long oldRx,long oldTx,long down,long up){
        return changed||previous==0||elapsed>95000||elapsed<0||oldRx>down||oldTx>up;
    }
    static synchronized void sample(Context c,String name,long at,long down,long up){
        SharedPreferences p=Smart.p(c);
        if(name.isEmpty()||down<0||up<0){network="";speed="—";last=0;return;}
        long now=today(),elapsed=at-last;
        if(newWindow(!network.equals(name),last,elapsed,rx,tx,down,up)){
            idleSince=at;speed="—";
        }else if(elapsed<950)return;
        else{
            long dr=down-rx,dt=up-tx;
            speed=String.format(Locale.ROOT,"↓ %.2f   ↑ %.2f MB/s",dr*1000.0/elapsed/MB,dt*1000.0/elapsed/MB);
            if(day==now){
                long bytes=sum(p,now)+dr+dt;
                String k=slot(now);
                if(dr+dt>0)p.edit().putLong(k+"date",now).putLong(k,bytes).apply();
                record(c,p,now,dr+dt,elapsed,at);
                int goal=p.getInt("goal",0);
                if(goal>0&&bytes>=goal*MB&&p.getLong("alertDay",-1)!=now)alert(c,p,now,goal);
            }
        }
        last=at;rx=down;tx=up;day=now;network=name;
    }
    static void alert(Context c,SharedPreferences p,long now,int goal){
        NotificationManager nm=c.getSystemService(NotificationManager.class);
        if(nm==null||!nm.areNotificationsEnabled())return;
        try{
            nm.createNotificationChannel(new NotificationChannel("traffic",Lang.t(c,"사용량"),NotificationManager.IMPORTANCE_DEFAULT));
            nm.notify(7834,new Notification.Builder(c,"traffic").setSmallIcon(android.R.drawable.stat_notify_sync)
                .setContentTitle("PadLink · "+goal+" MB").setContentText(Lang.t(c,"목표 사용량에 도달했습니다.")).setAutoCancel(true).build());
            p.edit().putLong("alertDay",now).apply();
        }catch(RuntimeException ignored){}
    }
    static void render(Home h){
        if(h.meter==null)return;
        SharedPreferences p=Smart.p(h);
        long t=p.getLong("seen",0);
        h.meter.setText(Lang.t(h,"오늘")+String.format(Locale.ROOT,"  %.1f MB\n",sum(p,today())/(double)MB)+speed+"\n"+Lang.t(h,"마지막 연결")+"  "+(t==0?"—":android.text.format.DateFormat.format("MM-dd HH:mm",t)));
        if(h.chart!=null)h.chart.invalidate();if(h.month!=null)h.month.setText(summary(h));if(h.trend!=null)h.trend.invalidate();
    }
    static void panel(Home h,LinearLayout c){
        h.meter=h.text(c,"",15,h.INK,true,10);
        h.text(c,Lang.t(h,"7일 추정 사용량"),14,h.INK,true,12);
        h.chart=new View(h){
            final Paint brush=new Paint(Paint.ANTI_ALIAS_FLAG);
            protected void onDraw(Canvas canvas){
                long date=today(),max=1;
                SharedPreferences p=Smart.p(h);
                for(int i=0;i<7;i++)max=Math.max(max,sum(p,date-i));
                float w=getWidth()/7f,base=getHeight()-h.dp(22);
                brush.setTextAlign(Paint.Align.CENTER);brush.setTextSize(Math.min(h.dp(11),w/4));
                for(int i=0;i<7;i++){
                    long d=date-6+i,n=sum(p,d);
                    float x=w*(i+.5f),y=base-(base-h.dp(22))*n/max;
                    brush.setColor(i==6?h.TEAL:h.dark?0xff848484:0xff999999);
                    canvas.drawRoundRect(x-w*.29f,Math.min(y,base-2),x+w*.29f,base,6,6,brush);
                    brush.setColor(h.INK);
                    canvas.drawText(""+LocalDate.ofEpochDay(d).getDayOfMonth(),x,base+h.dp(16),brush);
                    canvas.drawText(n<MB&&n>0?"<1":""+n/MB,x,y-h.dp(5),brush);
                }
            }
        };
        c.addView(h.chart,new LinearLayout.LayoutParams(-1,h.dp(115)));
        h.text(c,"MB · "+Lang.t(h,"모니터링 중인 구간만 집계합니다."),12,h.MUTED,false,3);
        render(h);
        int goal=Smart.p(h).getInt("goal",0);
        h.add(c,h.button(Lang.t(h,"하루 사용량 알림")+" · "+(goal==0?"—":goal+" MB"),h.INK,0xffe6ecf2,()->{
            int[] goals={0,100,500,1024,2048,5120,10240};
            new AlertDialog.Builder(h).setItems(new String[]{Lang.t(h,"사용 안 함"),"100 MB","500 MB","1 GB","2 GB","5 GB","10 GB"},(d,i)->{
                Smart.p(h).edit().putInt("goal",goals[i]).apply();
                if(i!=0&&!h.notificationGranted())h.requestNotifications();
                AutoMonitor.sync(h);h.show(0);
            }).show();
        }),8);
    }
    static final float[] history=new float[40];
    static long idleSince;
    static void command(Context c,int key){
        SharedPreferences p=Smart.p(c);
        if(key==30&&!p.getString("hotspot","").isEmpty()){
            p.edit().putLong("connectAt",System.currentTimeMillis()).putInt("tries",p.getInt("tries",0)+1).apply();
        }else p.edit().remove("connectAt").apply();
    }
    static void confirm(Context c,boolean connected){
        SharedPreferences p=Smart.p(c);long now=System.currentTimeMillis();
        if(connected&&!p.getBoolean("observed",false))p.edit().putLong("seen",now).putBoolean("observed",true).apply();
        else if(!connected&&p.getBoolean("observed",false))p.edit().remove("observed").apply();
        long start=p.getLong("connectAt",0);
        if(start==0)return;
        long elapsed=Math.max(0,now-start);
        if(!connected&&elapsed<p.getInt("waitSec",90)*1000L)return;
        SharedPreferences.Editor e=p.edit().remove("connectAt");
        connected=connected&&elapsed<=p.getInt("waitSec",90)*1000L+5000;
        if(connected)e.putInt("success",p.getInt("success",0)+1).putLong("took",elapsed).putLong("duration",p.getLong("duration",0)+elapsed);
        e.apply();
        Plus.feedback(c,connected);
        NotificationManager nm=c.getSystemService(NotificationManager.class);
        if(p.getBoolean("notifyLink",false)&&nm!=null&&nm.areNotificationsEnabled())try{
            nm.createNotificationChannel(new NotificationChannel("link3","PadLink",3));
            nm.notify(7835,new Notification.Builder(c,"link3").setSmallIcon(android.R.drawable.stat_notify_sync)
                .setContentTitle("PadLink").setContentText(connected?Lang.t(c,"핫스팟 연결됨")+" · "+elapsed/1000+" s":Lang.t(c,"시간 초과")).build());
        }catch(RuntimeException ignored){}
    }
    static String rate(Context c){
        String info=Session.read(c);long since=Smart.p(c).getLong("since",0);
        return since>0&&!network.isEmpty()?Math.max(0,SystemClock.elapsedRealtime()-since)/60000+" min · "+speed:info;
    }
    static long cycle(LocalDate d,int reset){
        LocalDate first=d.withDayOfMonth(Math.min(reset,d.lengthOfMonth()));
        if(first.isAfter(d)){LocalDate previous=d.minusMonths(1);first=previous.withDayOfMonth(Math.min(reset,previous.lengthOfMonth()));}
        return first.toEpochDay();
    }
    static long value(SharedPreferences p,long d,String key){
        String k="m"+Math.floorMod(d,62L);
        return p.getLong(k+"date",0)==d?p.getLong(k+key,0):0;
    }
    static void record(Context c,SharedPreferences p,long d,long bytes,long duration,long at){
        String k="m"+Math.floorMod(d,62L);
        p.edit().putLong(k+"bytes",value(p,d,"bytes")+bytes).putLong(k+"time",value(p,d,"time")+duration).putLong(k+"date",d).apply();
        System.arraycopy(history,1,history,0,39);history[39]=bytes*1000f/duration/MB;
        idleSince=bytes>0||idleSince==0?at:idleSince;
        int idle=p.getInt("idle",0),goal=p.getInt("goal",0);
        boolean reached=p.getBoolean("goalOff",false)&&goal>0&&sum(p,d)>=goal*MB;
        if((reached||idle>0&&at-idleSince>=idle*60000L)&&at-p.getLong("limitTry",0)>60000&&p.getBoolean("lastOn",false)){
            p.edit().putLong("limitTry",at).apply();Plus.safeOff(c);
        }
    }
    static String summary(Context c){
        SharedPreferences p=Smart.p(c);long bytes=0;
        for(long i=cycle(LocalDate.now(),p.getInt("resetDay",1));i<=today();i++)bytes+=value(p,i,"bytes");
        int n=p.getInt("success",0),tries=p.getInt("tries",0);
        return Lang.t(c,"월간 추정량")+String.format(Locale.ROOT,"  %.1f MB",bytes/(double)MB)+" · "+Lang.t(c,"오늘")+" "+value(p,today(),"time")/60000+" min\n"+
            Lang.t(c,"연결 성공률")+" "+(tries>0?100L*n/tries+"% ("+n+"/"+tries+")":"—")+"\n"+
            Lang.t(c,"최근 / 평균")+" "+(n>0?p.getLong("took",0)/1000+" / "+p.getLong("duration",0)/1000/n+" s":"—");
    }
    static void more(Home h,LinearLayout c){
        h.month=h.text(c,summary(h),14,h.INK,true,12);
        h.trend=new View(h){
            final Paint line=new Paint(1);
            protected void onDraw(Canvas canvas){
                float peak=.01f;
                for(float f:history)peak=Math.max(peak,f);
                line.setColor(h.TEAL);line.setStrokeWidth(h.dp(2));
                for(int i=1;i<40;i++)canvas.drawLine((i-1)*getWidth()/39f,getHeight()-3-history[i-1]/peak*(getHeight()-6),i*getWidth()/39f,getHeight()-3-history[i]/peak*(getHeight()-6),line);
            }
        };
        c.addView(h.trend,new LinearLayout.LayoutParams(-1,h.dp(54)));
        h.text(c,"↓ + ↑ · MB/s",12,h.MUTED,false,3);
        int[] days=new int[31];for(int i=0;i<31;i++)days[i]=i+1;
        Plus.choice(h,c,"월간 시작일","resetDay",1,days,"");
        h.add(c,h.button(Lang.t(h,"월간 그래프")+" · CSV",h.INK,0xffe6ecf2,()->{
            SharedPreferences p=Smart.p(h);
            StringBuilder csv=new StringBuilder("date,bytes,seconds\\n".replace("\\n","\n"));
            StringBuilder chart=new StringBuilder();
            long start=cycle(LocalDate.now(),p.getInt("resetDay",1)),max=1;
            for(long i=start;i<=today();i++)max=Math.max(max,value(p,i,"bytes"));
            for(long i=start;i<=today();i++){
                long n=value(p,i,"bytes"),sec=value(p,i,"time")/1000;
                csv.append(LocalDate.ofEpochDay(i)+","+n+","+sec+"\n");
                chart.append(LocalDate.ofEpochDay(i).getDayOfMonth()+"  ");
                for(int j=0;j<12*n/max;j++)chart.append("▮");
                chart.append("  "+n/MB+" MB · "+sec/60+" min\n");
            }
            new AlertDialog.Builder(h).setTitle(Lang.t(h,"월간 그래프")).setMessage(chart)
              .setNegativeButton(android.R.string.cancel,null).setPositiveButton("CSV",(d,i)->{
                try{h.startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("text/csv").putExtra(Intent.EXTRA_TITLE,"PadLink.csv"),765);}
                catch(RuntimeException e){h.toast("CSV");}
              }).show();
            h.csv=csv.toString();
        }),8);
    }
    static void reset(Home h){
        for(int i=0;i<62;i++)Smart.p(h).edit().remove("m"+i+"date").remove("m"+i+"bytes").remove("m"+i+"time").apply();
        Smart.p(h).edit().remove("connectAt").remove("success").remove("tries").remove("duration").remove("observed").apply();
        java.util.Arrays.fill(history,0);
        SharedPreferences.Editor e=Smart.p(h).edit().remove("seen").remove("alertDay");
        for(int i=0;i<7;i++)e.remove("daily"+i).remove("daily"+i+"date");
        e.apply();last=0;network="";speed="—";
    }
}