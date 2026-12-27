package com.ukbuild.padlink;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.os.Build;
import android.widget.RemoteViews;
import android.util.SizeF;
import android.util.TypedValue;
import java.util.LinkedHashMap;

public final class PadWidget extends AppWidgetProvider {
    private static PendingIntent command(Context c,int key){
        return PendingIntent.getForegroundService(c,key,HotspotService.intent(c,key),
                PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
    }
    static boolean liquid(Context c){
        SharedPreferences p=HotspotService.prefs(c);
        return p.getInt("widgetDesign",p.getInt("widgetStyle",0)==0?0:1)==0;
    }
    static int size(Context c){return HotspotService.prefs(c).getInt("widgetSize",0);}
    static int capWidth(int size){return new int[]{420,224,292,368}[size];}
    static RemoteViews views(Context c){
        if(Build.VERSION.SDK_INT<31)return layout(c,220,110,false);
        LinkedHashMap<SizeF,RemoteViews> layouts=new LinkedHashMap<>();
        int limit=capWidth(size(c));
        for(int width:new int[]{150,224,limit}){
            for(int height:new int[]{84,118,146}){
                layouts.put(new SizeF(width,height),layout(c,width,height,false));
            }
        }
        return new RemoteViews(layouts);
    }
    static RemoteViews layout(Context c,int width,int height,boolean preview){
        boolean glass=liquid(c);
        int size=size(c),limit=capWidth(size);
        if(size==1)height=Math.min(height,104);
        if(size==2)height=Math.min(height,118);
        boolean swap=Smart.p(c).getBoolean("swap",false);
        RemoteViews v=new RemoteViews(c.getPackageName(),swap?(glass?R.layout.liquid_reverse:R.layout.widget_reverse):(glass?R.layout.liquid:R.layout.widget));
        v.setInt(R.id.shell_image,"setAlpha",Math.round(2.55f*HotspotService.prefs(c).getInt("shellAlpha",100)));
        int dp=TypedValue.COMPLEX_UNIT_DIP;
        int header=height==84?34:height==146?50:42;
        int controls=height-header-10;
        if(Build.VERSION.SDK_INT>=31){
            if(width>=limit)v.setViewLayoutWidth(R.id.pl_shell,limit,dp);
            else v.setViewLayoutWidth(R.id.pl_shell,-1,TypedValue.COMPLEX_UNIT_PX);
            v.setViewLayoutHeight(R.id.launch_app,header,dp);
            v.setViewLayoutHeight(R.id.pl_controls,controls,dp);
        }
        v.setTextViewTextSize(R.id.open,TypedValue.COMPLEX_UNIT_SP,height==146?17:14);
        if(!preview){
        v.setOnClickPendingIntent(glass?R.id.tap_on:R.id.enable,command(c,30));
        v.setOnClickPendingIntent(glass?R.id.tap_off:R.id.disable,command(c,31));
        v.setOnClickPendingIntent(R.id.launch_app,PendingIntent.getActivity(c,0,new Intent(c,Home.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
        }
        HotspotService service=preview?null:HotspotService.running;
        int key=preview?0:HotspotService.activeKey();
        v.setTextViewText(R.id.open,preview?"PadLink":key==0&&Session.enabled(c)?(Smart.p(c).getBoolean("widgetRate",false)?Usage.rate(c):Session.read(c)):Lang.t(c,HotspotService.caption(c)));
        v.setTextViewText(R.id.enable,Lang.t(c,key==30?(service!=null&&service.waiting?"연결 대기":"켜는 중…"):"켜기"));
        v.setTextViewText(R.id.disable,Lang.t(c,key==31?"끄는 중…":"끄기"));
        v.setContentDescription(R.id.launch_app,Lang.t(c,"PadLink 열기"));
        int style=HotspotService.prefs(c).getInt("widgetStyle",0);
        int opacity=HotspotService.prefs(c).getInt("widgetOpacity",85);
        if(glass){
            for(boolean on:new boolean[]{true,false}){
                boolean active=key==(on?30:31);
                int bg=on?R.id.on_bg:R.id.off_bg;
                int glyph=on?R.id.glyph_on:R.id.glyph_off;
                int label=on?R.id.enable:R.id.disable;
                v.setImageViewResource(bg,active?R.drawable.liquid_busy:on?R.drawable.liquid_on:R.drawable.liquid_off);
                v.setInt(bg,"setAlpha",active?255:Math.round(255*opacity/100f));
                v.setViewVisibility(glyph,width>=224&&!active?0:8);
                v.setTextColor(label,active?0xffffffff:on?0xff003b40:0xff613014);
            }
            return v;
        }
        float density=c.getResources().getDisplayMetrics().density;
        int inset=Math.round((height==146?16:height==118?6:0)*density);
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
        views.setTextViewCompoundDrawables(label,0,height<118||active?0:symbol,0,0);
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
