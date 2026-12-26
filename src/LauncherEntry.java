package com.ukbuild.padlinklab;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/** Keep the switchable launcher alias out of the main task's base intent.
 * Android can remove a task when its launcher component is disabled. */
public final class LauncherEntry extends Activity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        startActivity(new Intent(this, Home.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP));
        finish();
    }
}
