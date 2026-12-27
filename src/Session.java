package com.ukbuild.padlink;

import android.content.*;
import android.net.*;
import android.os.*;
import android.widget.*;
import java.util.Locale;

final class Session {
    static boolean enabled(Context c){return Smart.p(c).getBoolean("live",false);}
    static String read(Context c){
        Home h=c instanceof Home?(Home)c:HomeRef.get();
        AutoMonitor m=AutoMonitor.running;
        String name=h!=null?h.currentWifi():m!=null?m.currentWifi():"";
        SharedPreferences p=Smart.p(c);
        String hot=p.getString("hotspot","");
        boolean hid=(h!=null&&h.linked)||AutoMonitor.sharedConnected();
        boolean wifi=false,valid=false;
        ConnectivityManager cm=c.getSystemService(ConnectivityManager.class);
        Network n=cm==null?null:cm.getActiveNetwork();
        NetworkCapabilities caps=n==null?null:cm.getNetworkCapabilities(n);
        boolean vpn=caps!=null&&caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN);
        wifi=caps!=null&&caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
        if(vpn&&!name.isEmpty())wifi=true;
        valid=wifi&&caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        boolean connected=!name.isEmpty()&&name.equals(hot);
        Usage.confirm(c,connected);
        String bt=(vpn?"VPN · ":"")+(hid?Lang.t(c,"BT 연결"):Lang.t(c,"BT 대기"));
        String signal=wifi?(valid?Lang.t(c,"인터넷 확인"):Lang.t(c,"Wi-Fi · 확인 중")):Lang.t(c,"Wi-Fi 없음");
        long t=SystemClock.elapsedRealtime(),rx=TrafficStats.getTotalRxBytes(),tx=TrafficStats.getTotalTxBytes();
        Usage.sample(c,wifi&&!vpn&&connected?name:"",t,rx,tx);
        if(vpn&&connected)return bt+" · "+Lang.t(c,"핫스팟 연결됨")+" · "+Lang.t(c,"측정 불가");
        long start=p.getLong("since",0),base=p.getLong("bytes",0);
        if(!wifi||name.isEmpty()||!name.equals(hot)){
            if(start!=0)p.edit().remove("since").remove("bytes").apply();
            return bt+" · "+signal+"\n"+(hot.isEmpty()?Lang.t(c,"핫스팟 미등록"):name.isEmpty()?Lang.t(c,"핫스팟 미확인"):Lang.t(c,"다른 Wi-Fi"));
        }
        if(start==0||t<start||rx+tx<base||!hot.equals(p.getString("sessionName",""))){
            start=t;base=rx+tx;
            p.edit().putLong("since",t).putLong("bytes",base).putString("sessionName",hot).apply();
        }
        long mins=(t-start)/60000;
        return bt+" · "+(valid?Lang.t(c,"인터넷 확인"):Lang.t(c,"인터넷 미확인"))+Lang.t(c,"\n핫스팟 ")+mins+Lang.t(c,"분 · ")+(rx<0||tx<0?Lang.t(c,"측정 불가"):String.format(Locale.ROOT,Lang.t(c,"약 %.1f MB"),(rx+tx-base)/1048576.0));
    }
    static java.lang.ref.WeakReference<Home> HomeRef=new java.lang.ref.WeakReference<>(null);
    static void panel(Home h){
        LinearLayout c=h.card();
        h.text(c,Lang.t(h,"위젯과 사용량"),18,h.INK,true,0);
        
        h.text(c,Lang.t(h,"등록한 Wi-Fi를 처음 확인한 시점부터 태블릿 전체 송수신량을 추정합니다. 통신사 사용량과 다를 수 있습니다."),13,h.MUTED,false,9);
        Usage.panel(h,c);Usage.more(h,c);
        h.add(c,h.toggleRow(Lang.t(h,"위젯 실시간 표시"),Lang.t(h,"모니터 실행 중 약 30초마다 갱신합니다. 배터리 사용량이 늘 수 있습니다."),"live",false,()->{
            AutoMonitor.sync(h);PadWidget.refresh(h);
        }),10);
        h.add(c,h.button(Lang.t(h,"측정 초기화"),h.INK,0xffe6ecf2,()->{
            new android.app.AlertDialog.Builder(h).setTitle(Lang.t(h,"측정 초기화")).setMessage(Lang.t(h,"7일 추정 사용량")+" · "+Lang.t(h,"측정 초기화")+"?")
                .setNegativeButton(android.R.string.cancel,null).setPositiveButton(android.R.string.ok,(d,i)->{
                    Usage.reset(h);Smart.p(h).edit().remove("since").remove("bytes").apply();if(h.dashboard!=null)h.dashboard.update();Usage.render(h);PadWidget.refresh(h);
                }).show();
        }),8);
    }
}
