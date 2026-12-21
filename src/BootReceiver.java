package com.ukbuild.padlink;

import android.content.*;

/** Restores optional automation after reboot: the monitor and any pending auto-off timer. */
public final class BootReceiver extends BroadcastReceiver {
    public void onReceive(Context c,Intent intent){
        if(intent==null||!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction()))return;
        SharedPreferences p=HotspotService.prefs(c);
        boolean monitor=p.getBoolean("autoOnPower",false)||p.getBoolean("autoOnScreen",false)
            ||(p.getBoolean("wifiRecover",false)&&!p.getString("hotspot","").isEmpty());
        if(monitor||AutoMonitor.bootOn(c)){
            try{c.startForegroundService(new Intent(c,AutoMonitor.class).setAction("boot"));}
            catch(RuntimeException ignored){}
        }
        AutoMonitor.restoreAutoOff(c);
    }
}
