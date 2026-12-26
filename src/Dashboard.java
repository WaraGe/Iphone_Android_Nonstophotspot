package com.ukbuild.padlinklab;

import android.content.*;
import android.provider.Settings;
import android.widget.*;
import android.view.*;
import java.util.*;

final class Dashboard {
    final Home h;
    final TextView state,info,next,badge;
    int mode;
    Dashboard(Home home){
        h=home;
        LinearLayout panel=h.card();
        panel.setBackground(h.glass(h.dark?0xff102c43:0xff173a61,h.dark?0xff114442:0xff036763,27));
        LinearLayout top=h.box(true);top.setGravity(Gravity.CENTER_VERTICAL);h.add(panel,top,0);
        TextView logo=h.label("PADLINK    /    2.0",12,0xffaef1df,true);
        logo.setLetterSpacing(.11f);h.half(top,logo,0);
        badge=h.label("",12,0xffd9ffef,true);badge.setGravity(Gravity.END);h.half(top,badge,4);
        state=h.text(panel,"",25,h.WHITE,true,18);
        info=h.text(panel,"",14,0xffd1e8f0,false,6);
        next=h.button("",0xff073639,0xffcbf6eb,this::act);
        next.setTextColor(0xff073639);
        next.setBackground(h.glass(0xffd1fff0,0xffa5ebdf,16));h.add(panel,next,18);
        LinearLayout links=h.box(true);h.add(h.body,links,12);
        h.half(links,h.button("자동화",h.INK,0xffe6ecf2,()->{h.section=1;h.show(3);}),0);
        h.half(links,h.button(Lang.t(h,"일시정지"),h.INK,0xffe6ecf2,()->Smart.pause(h)),8);
        h.half(links,h.button(Lang.t(h,"연결 진단"),h.INK,0xffe6ecf2,()->{h.section=2;h.show(3);}),8);
        update();
    }
    void update(){
        SharedPreferences p=Smart.p(h);
        long until=Math.max(p.getLong("pauseUntil",0),p.getLong("holdUntil",0));
        badge.setText(until>System.currentTimeMillis()?(Smart.paused(h)?Lang.t(h,"일시정지 "):Lang.t(h,"자동 켜기 중지 "))+android.text.format.DateFormat.format("HH:mm",until):AutoMonitor.running!=null?Lang.t(h,"●  모니터 실행 중"):Lang.t(h,"수동 제어"));
        String wifi=h.currentWifi();
        boolean linked=!wifi.isEmpty()&&wifi.equals(h.savedHotspot());
        boolean trusted=p.getStringSet("trusted",Collections.emptySet()).contains(wifi);
        boolean asked=p.getBoolean("lastOn",false);
        mode=linked?0:h.savedAddress().isEmpty()||!h.bluetoothGranted()?1:h.adapter==null||!h.adapter.isEnabled()?2:trusted?3:asked?4:5;
        String[] titles={Lang.t(h,"핫스팟 연결됨"),Lang.t(h,"아이폰을 연결하세요"),Lang.t(h,"블루투스 확인"),Lang.t(h,"등록한 Wi-Fi 사용 중"),Lang.t(h,"켜기 명령 전송됨"),Lang.t(h,"핫스팟 연결 준비")};
        String[] actions={Lang.t(h,"핫스팟 끄기"),Lang.t(h,"아이폰 선택"),Lang.t(h,"블루투스 설정 열기"),Lang.t(h,"Wi-Fi 설정 보기"),Lang.t(h,"Wi-Fi에서 아이폰 선택"),Lang.t(h,"핫스팟 켜기")};
        state.setText(Lang.t(h,titles[mode]));next.setText(Lang.t(h,actions[mode])+"    ›");
        info.setText(Session.read(h)+(mode==4?Lang.t(h,"\n실제 켜짐 여부는 아이폰에서 확인하세요."):""));
        next.setEnabled(!h.sending&&!h.pending);
    }
    void act(){
        int previous=mode; update();
        if(previous!=mode)return;
        switch(mode){
            case 0:h.shortcutRequest(31);break;
            case 1:h.changeDevice();break;
            case 2:h.startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));break;
            case 3:case 4:h.openWifi();break;
            default:h.shortcutRequest(30);
        }
    }
    static void sections(Home h){
        LinearLayout r=h.box(true);h.add(h.body,r,12);
        String[] labels={Lang.t(h,"기본 동작"),Lang.t(h,"스마트"),Lang.t(h,"예약·연동")};
        for(int j=0;j<3;j++){
            final int id=j;
            boolean selected=h.group==id;
            TextView tab=h.button(labels[j],selected?h.WHITE:h.INK,selected?h.TEAL:0xffe6ecf2,()->{h.group=id;h.show(3);});
            tab.setSelected(selected);tab.setTextSize(13);h.half(r,tab,j==0?0:6);
        }
    }
}
