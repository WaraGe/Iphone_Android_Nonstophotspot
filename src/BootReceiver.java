package com.ukbuild.padlinklab;

import android.content.*;

/** Restores optional automation after reboot or app update: the monitor and any pending auto-off timer. */
public final class BootReceiver extends BroadcastReceiver {
    public void onReceive(Context c,Intent intent){
        if(intent==null)return;
        String action=intent.getAction();
        boolean boot=Intent.ACTION_BOOT_COMPLETED.equals(action);
        boolean replaced=Intent.ACTION_MY_PACKAGE_REPLACED.equals(action);
        if(!boot&&!replaced)return;
        if(AutoMonitor.active(c)||(boot&&AutoMonitor.bootOn(c))){
            Intent start=new Intent(c,AutoMonitor.class);
            if(boot)start.setAction("boot");
            try{c.startForegroundService(start);}catch(RuntimeException ignored){}
        }
        AutoMonitor.restoreAutoOff(c);Planner.restore(c);
    }
}
