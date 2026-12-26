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
            p.edit().putLong("seen",System.currentTimeMillis()).apply();speed="—";
        }else if(elapsed<950)return;
        else{
            long dr=down-rx,dt=up-tx;
            speed=String.format(Locale.ROOT,"↓ %.2f   ↑ %.2f MB/s",dr*1000.0/elapsed/MB,dt*1000.0/elapsed/MB);
            if(day==now){
                long bytes=sum(p,now)+dr+dt;
                String k=slot(now);
                if(dr+dt>0)p.edit().putLong(k+"date",now).putLong(k,bytes).apply();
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
        if(h.chart!=null)h.chart.invalidate();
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
                    brush.setColor(i==6?h.TEAL:0xff75bdb6);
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
    static void reset(Home h){
        SharedPreferences.Editor e=Smart.p(h).edit().remove("seen").remove("alertDay");
        for(int i=0;i<7;i++)e.remove("daily"+i).remove("daily"+i+"date");
        e.apply();last=0;network="";speed="—";
    }
}