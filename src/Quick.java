package com.ukbuild.padlink;
import android.app.PendingIntent;
import android.content.Intent;
import android.service.quicksettings.TileService;
public final class Quick extends TileService {
    public void onClick() {
        startActivityAndCollapse(PendingIntent.getActivity(this,0,
            new Intent(this,Home.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
    }
}
