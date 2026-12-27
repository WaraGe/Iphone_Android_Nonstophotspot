package com.ukbuild.padlink;

import android.content.*;

public final class Bridge extends BroadcastReceiver {
    public void onReceive(Context c,Intent in){
        if(in==null||in.getComponent()==null)return;
        Plus.expire(c);
        String token=Smart.p(c).getString("bridge","");
        if(token.isEmpty()||!token.equals(in.getStringExtra("token"))||Smart.paused(c))return;
        String action=in.getAction();
        int k=(c.getPackageName()+".ON").equals(action)?30:(c.getPackageName()+".OFF").equals(action)?31:0;
        if(k==0||HotspotService.running!=null||k==30&&Smart.blocked(c))return;
        Planner.run(c,k);
    }
}
