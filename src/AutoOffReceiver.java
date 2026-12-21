package com.ukbuild.padlink;

import android.content.*;

/** Fires when the auto-off timer scheduled after a successful key=30 reaches its time. */
public final class AutoOffReceiver extends BroadcastReceiver {
    static final String ACTION="com.ukbuild.padlink.action.AUTO_OFF";
    public void onReceive(Context c,Intent intent){
        if(intent==null||!ACTION.equals(intent.getAction()))return;
        HotspotService.prefs(c).edit().remove("autoOffAt").apply();
        try{c.startForegroundService(HotspotService.intent(c,31));}
        catch(RuntimeException e){AutoMonitor.notifyAutoOff(c);}
    }
}
