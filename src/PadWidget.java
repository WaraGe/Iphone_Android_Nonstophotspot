package com.ukbuild.padlink;
import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;

public final class PadWidget extends AppWidgetProvider {
    static PendingIntent launch(Context c,int key){
        Intent i=new Intent(c,Home.class);
        if(key!=0)i.setClassName(c,c.getPackageName()+".WidgetAction");
        i.putExtra("shortcut",key).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return PendingIntent.getActivity(c,key,i,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
    }
    public void onUpdate(Context c,AppWidgetManager m,int[] ids){
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget);
        v.setOnClickPendingIntent(R.id.open,launch(c,0));
        v.setOnClickPendingIntent(R.id.enable,launch(c,30));
        v.setOnClickPendingIntent(R.id.disable,launch(c,31));
        m.updateAppWidget(ids,v);
    }
}
