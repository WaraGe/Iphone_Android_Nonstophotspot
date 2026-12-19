package com.ukbuild.padlink;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;

public final class PadWidget extends AppWidgetProvider {
    private static PendingIntent command(Context c,int key){
        return PendingIntent.getForegroundService(c,key,HotspotService.intent(c,key),
                PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
    }
    static RemoteViews views(Context c){
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget);
        v.setOnClickPendingIntent(R.id.open,PendingIntent.getActivity(c,0,
                new Intent(c,Home.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
        v.setOnClickPendingIntent(R.id.enable,command(c,30));
        v.setOnClickPendingIntent(R.id.disable,command(c,31));
        int key=HotspotService.activeKey();
        v.setTextViewText(R.id.open,HotspotService.caption(c));
        v.setTextViewText(R.id.enable,key==30?"켜는 중…":"켜기");
        v.setTextViewText(R.id.disable,key==31?"끄는 중…":"끄기");
        v.setInt(R.id.enable,"setBackgroundResource",key==30?R.drawable.enable:R.drawable.disable);
        v.setInt(R.id.disable,"setBackgroundResource",key==31?R.drawable.enable:R.drawable.disable);
        v.setTextColor(R.id.enable,key==30?0xff102837:0xffffffff);
        v.setTextColor(R.id.disable,key==31?0xff102837:0xffffffff);
        return v;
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
