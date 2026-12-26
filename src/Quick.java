package com.ukbuild.padlinklab;
import android.os.Build;
import android.service.quicksettings.*;
import java.lang.ref.WeakReference;

public final class Quick extends TileService {
    static WeakReference<Quick> visible=new WeakReference<>(null);
    public void onStartListening(){visible=new WeakReference<>(this);render();}
    public void onStopListening(){if(visible.get()==this)visible.clear();}
    static void refresh(){Quick q=visible.get();if(q!=null)q.render();}
    void render(){
        Tile t=getQsTile();if(t==null)return;
        int key=HotspotService.activeKey();
        String hint=key!=0?HotspotService.caption(this):HotspotService.nextKey(this)==31?"핫스팟 끄기":"핫스팟 켜기";
        hint=Lang.t(this,hint);t.setLabel("PadLink");if(Build.VERSION.SDK_INT>=29)t.setSubtitle(hint);t.setContentDescription("PadLink "+hint);
        t.setState(key!=0?Tile.STATE_ACTIVE:Tile.STATE_INACTIVE);t.updateTile();
    }
    public void onClick(){
        if(isLocked()){unlockAndRun(this::request);return;}
        request();
    }
    private void request(){
        try{startForegroundService(HotspotService.intent(this,HotspotService.nextKey(this)));}
        catch(RuntimeException e){HotspotService.error(this,"제어센터 실행 제한 · 위젯을 이용하세요");}
    }
}
