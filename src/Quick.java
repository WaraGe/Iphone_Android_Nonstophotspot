package com.ukbuild.padlink;
import android.service.quicksettings.*;
public final class Quick extends TileService {
    public void onStartListening(){
        Tile tile=getQsTile();
        if(tile!=null){
            tile.setLabel("PadLink");tile.setSubtitle("핫스팟 열기");
            tile.setState(Tile.STATE_INACTIVE);tile.updateTile();
        }
    }
    public void onClick(){startActivityAndCollapse(PadWidget.launch(this,0));}
}
