package com.ukbuild.padlinklab;

import android.app.ActivityManager;
import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;

/** Optional "hide from recent apps" support, applied dynamically per task. */
final class Recents {
    static final String PREFS="updates", KEY="hideFromRecents";
    static final int UNAVAILABLE=-1, EMPTY=0;

    /** Task handle kept minimal so the update logic can run in plain JVM tests. */
    interface Task { void setExcludeFromRecents(boolean exclude); }
    interface Source { List<Task> appTasks(); }

    static boolean enabled(SharedPreferences p){
        return p!=null&&p.getBoolean(KEY,false);
    }

    static void setEnabled(SharedPreferences p,boolean on){
        if(p!=null)p.edit().putBoolean(KEY,on).apply();
    }

    /**
     * Applies [exclude] to every task returned by [source].
     * Returns the number of tasks updated, 0 when no task was available, or UNAVAILABLE
     * when the task list could not be read (null source or a ROM SecurityException).
     */
    static int apply(Source source,boolean exclude){
        if(source==null)return UNAVAILABLE;
        final List<Task> tasks;
        try{tasks=source.appTasks();}
        catch(RuntimeException e){return UNAVAILABLE;}
        if(tasks==null||tasks.isEmpty())return EMPTY;
        int updated=0;
        for(Task task:tasks){
            if(task==null)continue;
            try{task.setExcludeFromRecents(exclude);updated++;}
            catch(RuntimeException ignored){}
        }
        return updated;
    }

    /** Task source backed by ActivityManager for the current app, or null when unavailable. */
    static Source source(final Context c){
        if(c==null)return null;
        final ActivityManager am;
        try{am=c.getSystemService(ActivityManager.class);}
        catch(RuntimeException e){return null;}
        if(am==null)return null;
        return new Source(){
            public List<Task> appTasks(){
                List<ActivityManager.AppTask> raw=am.getAppTasks();
                List<Task> tasks=new ArrayList<>();
                if(raw==null)return tasks;
                for(ActivityManager.AppTask task:raw){
                    if(task!=null)tasks.add(task::setExcludeFromRecents);
                }
                return tasks;
            }
        };
    }

    /** Reads the saved preference and applies it to the app's tasks. Never throws. */
    static int applySaved(Context c){
        final boolean on;
        try{on=enabled(c==null?null:c.getSharedPreferences(PREFS,0));}
        catch(RuntimeException e){return UNAVAILABLE;}
        return apply(source(c),on);
    }
}
