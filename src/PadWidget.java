package com.ukbuild.padlink;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;
import android.util.SizeF;
import android.util.TypedValue;
import java.util.LinkedHashMap;

public final class PadWidget extends AppWidgetProvider {
    private static PendingIntent command(Context c,int key){
        return PendingIntent.getForegroundService(c,key,HotspotService.intent(c,key),
                PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
    }
    static RemoteViews views(Context c){
        LinkedHashMap<SizeF,RemoteViews> layouts=new LinkedHashMap<>();
        for(int width:new int[]{150,328}){
            for(int height:new int[]{84,118,146}){
                layouts.put(new SizeF(width,height),layout(c,width==328,height,false));
            }
        }
        return new RemoteViews(layouts);
    }
    static RemoteViews layout(Context c,boolean wide,int height,boolean preview){
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget);
        int dp=TypedValue.COMPLEX_UNIT_DIP;
        if(wide)v.setViewLayoutWidth(R.id.pl_shell,328,dp);else v.setViewLayoutWidth(R.id.pl_shell,-1,TypedValue.COMPLEX_UNIT_PX);
        v.setViewLayoutHeight(R.id.launch_app,height==84?34:44,dp);
        v.setViewLayoutHeight(R.id.pl_controls,height==84?40:height==118?64:92,dp);
        if(!preview){
        v.setOnClickPendingIntent(R.id.enable,command(c,30));
        v.setOnClickPendingIntent(R.id.disable,command(c,31));
        v.setOnClickPendingIntent(R.id.launch_app,PendingIntent.getActivity(c,0,new Intent(c,Home.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
        }
        HotspotService service=preview?null:HotspotService.running;
        int key=preview?0:HotspotService.activeKey();
        v.setTextViewText(R.id.open,preview?"PadLink":Lang.t(c,HotspotService.caption(c)));
        v.setTextViewText(R.id.enable,Lang.t(c,key==30?(service!=null&&service.waiting?"연결 대기":"켜는 중…"):"켜기"));
        v.setTextViewText(R.id.disable,Lang.t(c,key==31?"끄는 중…":"끄기"));
        v.setContentDescription(R.id.launch_app,Lang.t(c,"PadLink 열기"));
        int style=HotspotService.prefs(c).getInt("widgetStyle",0);
        int opacity=HotspotService.prefs(c).getInt("widgetOpacity",85);
        float density=c.getResources().getDisplayMetrics().density;
        int inset=Math.round((height==146?18:height==118?6:0)*density);
        int side=Math.round(4*density);
        for(int id:new int[]{R.id.enable,R.id.disable}){
            int pad=(id==R.id.enable?key==30:key==31)?0:inset;
            v.setViewPadding(id,side,pad,side,pad);
        }
        paintButton(v,R.id.enable,R.id.on_bg,true,key==30,style,opacity,height);
        paintButton(v,R.id.disable,R.id.off_bg,false,key==31,style,opacity,height);
        return v;
    }
    private static void paintButton(RemoteViews views,int label,int background,boolean on,boolean active,int style,int opacity,int height){
        int surface=on?R.drawable.pl_glass_on:R.drawable.pl_glass_off;
        if(style==1)surface=R.drawable.pl_ink;
        if(style==2)surface=on?R.drawable.pl_bold_on:R.drawable.pl_bold_off;
        if(active)surface=R.drawable.pl_busy;
        views.setImageViewResource(background,surface);
        views.setInt(background,"setAlpha",active?255:Math.round(255*opacity/100f));
        boolean light=style==0&&!active;
        int symbol=on?(light?R.drawable.pl_on:R.drawable.pl_on_white)
                     :(light?R.drawable.pl_off:R.drawable.pl_off_white);
        views.setTextViewCompoundDrawables(label,0,height==84||active?0:symbol,0,0);
        views.setTextColor(label,light?(on?0xff002c30:0xff4b190e):0xffffffff);
    }
    static void refresh(Context c){
        AppWidgetManager m=AppWidgetManager.getInstance(c);
        if(m!=null)m.updateAppWidget(new ComponentName(c,PadWidget.class),views(c));
    }
    public void onUpdate(Context c,AppWidgetManager m,int[] ids){m.updateAppWidget(ids,views(c));}
    public void onReceive(Context c,Intent intent){
        super.onReceive(c,intent);
        if(Intent.ACTION_MY_PACKAGE_REPLACED.equals(intent.getAction()))refresh(c);
    }
}
