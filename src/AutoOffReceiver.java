package com.ukbuild.padlinklab;

import android.content.*;

/** Fires when the auto-off timer scheduled after a successful key=30 reaches its time. */
public final class AutoOffReceiver extends BroadcastReceiver {
    static final String ACTION="com.ukbuild.padlinklab.action.AUTO_OFF";
    public void onReceive(Context c,Intent intent){
        if(intent==null||!ACTION.equals(intent.getAction()))return;
        AutoMonitor.fireAutoOff(c);
    }
}
