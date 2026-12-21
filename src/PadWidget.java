package com.ukbuild.padlink;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;
import android.graphics.*;

public final class PadWidget extends AppWidgetProvider {
    private static PendingIntent command(Context c,int key){
        return PendingIntent.getForegroundService(c,key,HotspotService.intent(c,key),
                PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
    }
    static RemoteViews views(Context c){
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget);
        v.setOnClickPendingIntent(R.id.enable,command(c,30));
        v.setOnClickPendingIntent(R.id.disable,command(c,31));
        v.setOnClickPendingIntent(R.id.launch_app,PendingIntent.getActivity(c,0,new Intent(c,Home.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
        HotspotService service=HotspotService.running;
        int key=HotspotService.activeKey();
        v.setTextViewText(R.id.open,Lang.t(c,HotspotService.caption(c)));
        v.setTextViewText(R.id.enable,Lang.t(c,key==30?(service!=null&&service.waiting?"연결 대기":"켜는 중…"):"켜기"));
        v.setTextViewText(R.id.disable,Lang.t(c,key==31?"끄는 중…":"끄기"));
        v.setContentDescription(R.id.launch_app,Lang.t(c,"PadLink 열기"));
        int style=HotspotService.prefs(c).getInt("widgetStyle",0);
        int opacity=HotspotService.prefs(c).getInt("widgetOpacity",85);
        paintButton(v,R.id.enable,R.id.on_bg,true,key==30,style,opacity);
        paintButton(v,R.id.disable,R.id.off_bg,false,key==31,style,opacity);
        return v;
    }
    private static void paintButton(RemoteViews views,int label,int background,boolean on,boolean active,int style,int opacity){
        Bitmap bitmap=Bitmap.createBitmap(240,112,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(bitmap);
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        int start=on?0xffc2faff:0xfffff0d4;
        int end=on?0xff93f8cd:0xffffc8ba;
        if(style==1)start=end=0xff122943;
        if(style==2)start=end=on?0xff056c66:0xff983e26;
        if(active){start=0xff155ac7;end=0xff005983;}
        p.setShader(new LinearGradient(0,0,210,112,start,end,Shader.TileMode.CLAMP));
        p.setAlpha(active?255:Math.round(255*opacity/100f));
        int radius=style==1?54:30;
        canvas.drawRoundRect(2,2,238,110,radius,radius,p);
        p.setShader(null);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);
        p.setColor(active?Color.WHITE:0x9affffff);
        canvas.drawRoundRect(2,2,238,110,radius,radius,p);
        views.setImageViewBitmap(background,bitmap);
        boolean darkText=!active&&style==0;
        views.setTextColor(label,darkText?(on?0xff002727:0xff3b160b):Color.WHITE);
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
