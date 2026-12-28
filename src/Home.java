package com.ukbuild.padlink;

import android.Manifest;
import android.app.*;
import android.bluetooth.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.io.*;
import java.util.concurrent.*;

public final class Home extends Activity implements BluetoothProfile.ServiceListener {
    int INK=0xff0f2c4c,MUTED=0xff455f7b,FAINT=0xff52708c,TEAL=0xff0a63ae,WHITE=0xffffffff;
    static final String[] TABS={"핫스팟","사용법","업데이트","설정"};
    static final String[] SETTING_TABS={"화면 · 테마","동작 · 자동화","연결 확인","빠른 실행"};
    String lastRow;
    float lastLens;
    LinearLayout body;
    View chart,trend;
    TextView month;
    String csv="";
    android.widget.ProgressBar downloadBar;
    final PhoneReply reply=new PhoneReply(this);
    GlassBar nav;
    ScrollView scroll;
    TextView status,banner,versionInfo,action,check;
    Updates updates;
    int page;
    int section;
    boolean checking(){return page==3&&section==2;}
    String connection="아이폰을 연결하세요";
    BluetoothAdapter adapter;
    BluetoothHidDevice hid;
    BluetoothDevice target;
    boolean active,registered,pending,linked;
    boolean borrowed,waitingShared;
    boolean hidUnsupported,manualDisconnect;
    boolean keyboardPaused; // "키보드 종료" was pressed; keep-alive must wait for an explicit connect request
    int reconnectTries;
    static final int MAX_RECONNECT=3;
    final Runnable reconnectTask=()->attemptReconnect();
    final Runnable serviceReconnect=()->{if(!autoReconnect()||manualDisconnect||!active||pending||hid!=null||this.queuedKey!=0||savedAddress().isEmpty())return;manualSelection=false;startKeys();};
    final Runnable sharedWaitTimeout=()->{if(waitingShared&&!linked){waitingShared=false;queuedKey=0;note("연결 시간 초과 · 아이폰의 블루투스를 확인하세요.");}};
    final Runnable keepHandover=()->handToKeepAlive();
    volatile boolean sending;
    final ExecutorService keys=Executors.newSingleThreadExecutor();
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    boolean bluetoothGranted(){
        return Build.VERSION.SDK_INT<31||checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)==PackageManager.PERMISSION_GRANTED;
    }
    boolean ignoringBattery(){
        PowerManager pm=getSystemService(PowerManager.class);
        return pm!=null&&pm.isIgnoringBatteryOptimizations(getPackageName());
    }
    boolean notificationGranted(){
        if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return false;
        NotificationManager nm=getSystemService(NotificationManager.class);
        return nm==null||nm.areNotificationsEnabled();
    }
    boolean autoReconnect(){return updates.prefs.getBoolean("autoReconnect",false);}
    void applySystemBars(){
        if(Build.VERSION.SDK_INT>=30){
            WindowInsetsController bars=root.getWindowInsetsController();
            if(bars!=null)bars.setSystemBarsAppearance(dark?0:24,24);
        }else{
            View decor=getWindow().getDecorView();
            int flags=decor.getSystemUiVisibility();
            flags=dark?(flags&~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR):(flags|View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            flags=dark?(flags&~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR):(flags|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
            decor.setSystemUiVisibility(flags);
        }
    }
    GradientDrawable glass(int a,int b,int radius){
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{a,b});
        d.setCornerRadius(dp(radius));d.setStroke(dp(1),dark?0x42ffffff:0xe0ffffff);return d;
    }
    int dividerColor(){return dark?0x24ffffff:0x16245a8a;}
    LinearLayout box(boolean horizontal){
        LinearLayout l=new LinearLayout(this);l.setOrientation(horizontal?0:1);return l;
    }
    void add(LinearLayout l,View v,int top){
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.topMargin=dp(top);l.addView(v,lp);
    }
    void half(LinearLayout l,View v,int margin){
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
        lp.leftMargin=dp(margin);l.addView(v,lp);
    }
    TextView label(String s,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(Lang.t(this,s));t.setTextColor(color);t.setTextSize(size);
        t.setTypeface(appFont==null?Typeface.DEFAULT:appFont,bold?Typeface.BOLD:Typeface.NORMAL);
        t.setLineSpacing(dp(2),1);return t;
    }
    TextView text(LinearLayout l,String s,int size,int c,boolean bold,int margin){
        TextView v=label(s,size,c,bold);add(l,v,margin);return v;
    }
    TextView button(String s,int color,int bg,Runnable click){
        TextView t=label(s,15,color,true);t.setGravity(Gravity.CENTER);t.setMinHeight(dp(48));
        t.setPadding(dp(10),dp(10),dp(10),dp(10));
        boolean primary=bg==TEAL||bg==INK;
        int start=dark?(primary?0xff1d6ca6:0xff2a3c52):(primary?0xff145ab0:0xbfe7f3ff);
        int end=dark?(primary?0xff0f7b80:0xff223347):(primary?0xff006d6a:0xb9daf5f5);
        int disabled=color==WHITE?0x80ffffff:(dark?0x70a9b7c7:0x7080a0bd);
        t.setTextColor(new android.content.res.ColorStateList(new int[][]{{-android.R.attr.state_enabled},{}},new int[]{disabled,color}));
        t.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(dark?0x40a8efe0:0x3343acaa),glass(start,end,26),null));
        t.setFocusable(true);t.setOnClickListener(v->{if(updates.prefs.getBoolean("haptic",false))v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);click.run();});return t;
    }
    LinearLayout card(){
        LinearLayout c=box(false);c.setBackground(dark?glass(0xe5223042,0xc5121d2c,28):glass(0xeaffffff,0xaffaffff,28));c.setPadding(dp(20),dp(18),dp(20),dp(18));
        if(!dark){
            c.setElevation(dp(2));
            c.setOutlineSpotShadowColor(0xff468acb);
            c.setOutlineAmbientShadowColor(0xff6ca2c7);
        }
        add(body,c,16);return c;
    }
    void divider(LinearLayout card,int top){
        View line=new View(this);line.setBackgroundColor(dividerColor());
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,Math.max(1,dp(1)));lp.topMargin=dp(Math.max(top,0));
        card.addView(line,lp);
    }
    Switch toggleControl(String desc){
        Switch sw=new Switch(this);
        sw.setText(null);sw.setShowText(false);
        sw.setContentDescription(Lang.t(this,desc));
        int on=dark?0xff82e3d2:0xff0a63ae;
        GradientDrawable thumbOff=new GradientDrawable();thumbOff.setShape(GradientDrawable.OVAL);
        thumbOff.setColor(dark?0xff8d9db0:0xfff6fafd);thumbOff.setStroke(dp(1),dark?0xff5f7184:0xff9db2c7);thumbOff.setSize(dp(24),dp(24));
        GradientDrawable thumbOn=new GradientDrawable();thumbOn.setShape(GradientDrawable.OVAL);
        thumbOn.setColor(on);thumbOn.setStroke(dp(1),on);thumbOn.setSize(dp(24),dp(24));
        StateListDrawable thumb=new StateListDrawable();thumb.addState(new int[]{android.R.attr.state_checked},thumbOn);thumb.addState(new int[]{},thumbOff);
        GradientDrawable trackOff=new GradientDrawable();trackOff.setCornerRadius(dp(14));
        trackOff.setColor(dark?0xff2f3f52:0xffc9d8e6);trackOff.setSize(dp(48),dp(28));
        GradientDrawable trackOn=new GradientDrawable();trackOn.setCornerRadius(dp(14));
        trackOn.setColor(dark?0xff215750:0xffa5e6db);trackOn.setSize(dp(48),dp(28));
        StateListDrawable track=new StateListDrawable();track.addState(new int[]{android.R.attr.state_checked},trackOn);track.addState(new int[]{},trackOff);
        sw.setThumbDrawable(new InsetDrawable(thumb,dp(2)));sw.setTrackDrawable(track);
        sw.setGravity(Gravity.CENTER_VERTICAL);
        sw.setSwitchMinWidth(dp(48));sw.setMinHeight(dp(48));
        sw.setTextColor(INK);sw.setTypeface(appFont);
        return sw;
    }
    LinearLayout rowWithSwitch(String title,String subtitle,Switch sw){
        LinearLayout row=box(true);row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0,dp(8),0,dp(8));
        LinearLayout copy=box(false);
        copy.addView(label(title,15,INK,true),new LinearLayout.LayoutParams(-1,-2));
        if(subtitle!=null){
            TextView sub=label(subtitle,13,MUTED,false);
            LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.topMargin=dp(3);
            copy.addView(sub,sp);
        }
        row.addView(copy,new LinearLayout.LayoutParams(0,-2,1));
        LinearLayout.LayoutParams swp=new LinearLayout.LayoutParams(-2,-2);swp.leftMargin=dp(12);
        row.addView(sw,swp);
        row.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(dark?0x22ffffff:0x140a63ae),null,null));
        row.setOnClickListener(v->{sw.toggle();if(updates.prefs.getBoolean("haptic",false))v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);});
        return row;
    }
    LinearLayout toggleRow(String title,String subtitle,String key,boolean fallback,Runnable after){
        Switch sw=toggleControl(title);
        sw.setChecked(updates.prefs.getBoolean(key,fallback));
        sw.setOnCheckedChangeListener((v,on)->{updates.prefs.edit().putBoolean(key,on).apply();if(after!=null)after.run();});
        return rowWithSwitch(title,subtitle,sw);
    }
    @Override public void onCreate(Bundle b){
        super.onCreate(b);updates=new Updates(this);Recents.applySaved(this);
        if(installedFont().isFile())try{appFont=loadFont(installedFont());}catch(Exception ignored){installedFont().delete();}
        BluetoothManager bluetooth=getSystemService(BluetoothManager.class);
        adapter=bluetooth==null?null:bluetooth.getAdapter();
        if(Build.VERSION.SDK_INT>=30)getWindow().setDecorFitsSystemWindows(false);
        root=new FrameLayout(this);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xffbcece0,0xffeaf4fa,0xffcedaf7}));
        if(Build.VERSION.SDK_INT>=30)root.setOnApplyWindowInsetsListener((v,insets)->{
            Insets i=insets.getInsetsIgnoringVisibility(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            int bottom=Math.max(i.bottom,insets.getInsets(WindowInsets.Type.mandatorySystemGestures()|WindowInsets.Type.tappableElement()).bottom);
            // Some tablet taskbars float over the app while reporting a zero bottom inset.
            if(Build.VERSION.SDK_INT>=32 && getResources().getConfiguration().smallestScreenWidthDp>=600 && bottom<dp(32))
                bottom=dp(72);
            v.setPadding(i.left+dp(16),i.top+dp(6),i.right+dp(16),bottom+dp(10));return insets;
        });
        else root.setPadding(dp(16),dp(6),dp(16),dp(10));
        
        scroll=new ScrollView(this);scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{0xffbcece0,0xffeaf4fa,0xffcedaf7}));
        body=box(false);body.setPadding(dp(2),dp(8),dp(2),dp(126));scroll.addView(body);
        nav=new GlassBar(this,scroll);
        root.addView(scroll,new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER_HORIZONTAL));
        FrameLayout.LayoutParams dock=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
        dock.bottomMargin=dp(10);root.addView(nav,dock);
        nav.addOnLayoutChangeListener((v,l,t,r,bottom,ol,ot,or,ob)->{
            int gap=bottom-t+dp(32);
            if(body.getPaddingBottom()!=gap)body.setPadding(dp(2),dp(8),dp(2),gap);
        });
        root.addOnLayoutChangeListener((v,l,t,r,bt,ol,ot,or,ob)->{
            int available=r-l-v.getPaddingLeft()-v.getPaddingRight();
            for(View item:new View[]{scroll,nav}){
                int width=item==nav?Math.min(dp(400),Math.max(0,available-dp(24))):Math.min(dp(Plus.wide(this)&&page==0?1130:660),available);
                if(width<=0||item.getLayoutParams().width==width)continue;
                ViewGroup.LayoutParams p=item.getLayoutParams();p.width=width;item.setLayoutParams(p);
            }
        });
        group=b==null?0:b.getInt("group",0);setContentView(root);page=b==null?getIntent().getIntExtra("page",0):b.getInt("page",0);section=b==null?getIntent().getIntExtra("section",0):b.getInt("section");
        if(page<0||page>=TABS.length)page=0;
        if(section<0||section>=SETTING_TABS.length)section=0;
        applyTheme(false);
        root.post(this::applySystemBars);

        Plus.expire(this);
        if(!updates.prefs.contains("wizard3")){
            updates.prefs.edit().putBoolean("wizard3",true).apply();
            if(savedAddress().isEmpty()&&getIntent().getIntExtra("page",0)==0)body.post(()->Plus.wizard(this,0));
        }
        if(updates.auto())updates.check();
    }
    protected void onSaveInstanceState(Bundle out){out.putInt("group",group);out.putInt("page",page);out.putInt("section",section);super.onSaveInstanceState(out);}
    void show(int index){
        nav.resetDock();
        meter=null;chart=null;trend=null;month=null;dashboard=null;body.removeCallbacks(refresh);page=index;nav.removeAllViews();body.removeAllViews();status=null;wifiCard=null;banner=null;versionInfo=null;
        for(int i=0;i<TABS.length;i++){
            final int id=i;
            int color=dark?(i==page?WHITE:0xffc8c9ce):(i==page?TEAL:0xff52708c);
            TextView tab=label(TABS[i],11,color,true);
            tab.setGravity(Gravity.CENTER);
            tab.setSingleLine(true);
            tab.setEllipsize(android.text.TextUtils.TruncateAt.END);
            tab.setAutoSizeTextTypeUniformWithConfiguration(9,11,1,android.util.TypedValue.COMPLEX_UNIT_SP);
            GlassBar.Symbol icon=new GlassBar.Symbol(new int[]{0,1,2,4}[i],color);
            icon.setBounds(0,0,dp(22),dp(22));
            tab.setCompoundDrawables(null,icon,null,null);
            tab.setCompoundDrawablePadding(dp(3));
            tab.setContentDescription(Lang.t(this,TABS[i]));tab.setTooltipText(Lang.t(this,TABS[i]));
            tab.setSelected(i==page);tab.setFocusable(true);
            tab.setOnClickListener(v->{if(id!=page)show(id);else scroll.smoothScrollTo(0,0);});
            nav.addView(tab,new LinearLayout.LayoutParams(0,dp(56),1));
        }
        nav.select(index);
        nav.setAlpha(updates.prefs.getInt("barOpacity",100)/100f);
        if(root!=null&&root.getWidth()>0){
            int width=root.getWidth()-root.getPaddingLeft()-root.getPaddingRight();
            if(width>0){ViewGroup.LayoutParams lp=scroll.getLayoutParams();lp.width=Math.min(width,dp(index==0&&Plus.wide(this)?1130:660));scroll.setLayoutParams(lp);}
        }
        scroll.setFillViewport(page==0);
        body.setGravity(Gravity.TOP);
        if(page!=0)text(body,new String[]{"","처음 연결하기","앱 업데이트","설정"}[page],26,INK,true,12);
        if(page!=2){banner=button("새 버전 보기",WHITE,TEAL,()->show(2));add(body,banner,10);}
        if(page==0)controls();else if(page==1)guide();else if(page==2)updatePanel();else settingsPanel();
        updateStatus();scroll.scrollTo(0,0);nav.post(nav::invalidate);
    }
    FrameLayout root;
    boolean dark;
    int mode(){return updates.prefs.getInt("theme",0);}
    boolean systemDark(){
        return (getResources().getConfiguration().uiMode&android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                ==android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }
    public void onConfigurationChanged(android.content.res.Configuration config){
        super.onConfigurationChanged(config);
        nav.resetDock();
        if(page==0)show(0);
        else if(page==3){
            int y=scroll.getScrollY();
            show(3);
            scroll.post(()->{scroll.scrollTo(0,y);nav.resetDock();});
        }
        if(prompt!=null)prompt.fit();
        if(mode()==0&&dark!=systemDark())applyTheme(true);
    }
    void applyTheme(boolean animate){
        dark=mode()==1||(mode()==0&&systemDark());
        INK=dark?0xfff3f6fa:0xff0f2c4c;
        MUTED=dark?0xffb9c5d4:0xff455f7b;
        FAINT=dark?0xff8fa0b3:0xff52708c;
        TEAL=dark?0xff82e3d2:0xff0a63ae;
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            dark?new int[]{0xff0b1825,0xff0c1920,0xff0d2025}:new int[]{0xffd6eeef,0xfff5f8fc,0xffdce8fc}));
        scroll.setBackground(null);
        if(!dark){
            GradientDrawable mint=new GradientDrawable(GradientDrawable.Orientation.TR_BL,
                new int[]{0xffc2f2df,0x00dffff3,0x00ffffff});
            root.setBackground(new LayerDrawable(new Drawable[]{root.getBackground(),mint}));
        }
        if(dark&&updates.prefs.getBoolean("oled",false))root.setBackgroundColor(0xff000000);
        nav.dark=dark;
        applySystemBars();
        show(page);
        if(animate){body.setAlpha(.65f);body.animate().alpha(1).setDuration(200).start();}
    }
    Typeface appFont,previewFont;
    File previewFile;
    String previewName;
    boolean loadingFont,resumed;
    static String prompted;
    Sheet prompt;
    final class Sheet extends Dialog {
        final LinearLayout content=box(false);
        final ScrollView viewport=new ScrollView(Home.this);
        Sheet(int icon,String title,String subtitle){
            super(Home.this,android.R.style.Theme_Material_Dialog_NoActionBar);
            requestWindowFeature(Window.FEATURE_NO_TITLE);
            setTitle(title);
            Window w=getWindow();
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setDimAmount(.38f);
            w.setElevation(dp(16));
            setCanceledOnTouchOutside(true);
            viewport.setVerticalScrollBarEnabled(false);
            viewport.setBackground(dark?glass(0xff1e2b3b,0xff162130,32):glass(0xfff7fffd,WHITE,32));
            viewport.setClipToOutline(true);
            viewport.setOverScrollMode(View.OVER_SCROLL_NEVER);
            content.setPadding(dp(24),dp(26),dp(24),dp(22));
            viewport.addView(content);
            setContentView(viewport);
            ImageView mark=new ImageView(Home.this);
            mark.setImageDrawable(new GlassBar.Symbol(icon,TEAL));
            mark.setScaleType(ImageView.ScaleType.FIT_CENTER);
            mark.setPadding(dp(13),dp(13),dp(13),dp(13));
            mark.setBackground(dark?glass(0xff1f4441,0xff193433,28):glass(0xffccf6eb,0xffe4f7f5,28));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(54),dp(54));
            lp.gravity=Gravity.CENTER_HORIZONTAL;content.addView(mark,lp);
            text(content,title,22,INK,true,14).setGravity(Gravity.CENTER);
            if(subtitle!=null)text(content,subtitle,15,MUTED,false,8).setGravity(Gravity.CENTER);
            setOnDismissListener(d->{if(prompt==this){prompt=null;body.post(Home.this::promptUpdate);}});
        }
        TextView pill(String title,boolean primary,Runnable click){
            TextView t=button(title,primary?(dark?0xff102920:WHITE):INK,0xffeff3f5,click);
            int start=primary?(dark?0xff91edd4:0xff1664d1):(dark?0xff2c3e53:0xffeaf5ff);
            int end=primary?(dark?0xff6dd9c5:0xff0077ae):(dark?0xff253548:0xffe1f2ff);
            t.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x27808080),glass(start,end,100),null));
            t.setMinHeight(dp(52));
            return t;
        }
        void actions(String no,String yes,Runnable run){
            TextView left=pill(no,false,this::cancel);
            if(yes==null){add(content,left,18);return;}
            TextView right=pill(yes,true,()->{dismiss();run.run();});
            if(getResources().getConfiguration().fontScale>1.4f||getResources().getConfiguration().screenWidthDp<340){
                add(content,right,22);add(content,left,8);
            }else{
                LinearLayout row=box(true);add(content,row,22);
                half(row,left,0);half(row,right,10);
            }
        }
        void fit(){
            int width=Build.VERSION.SDK_INT>=30
                ?Home.this.getWindowManager().getCurrentWindowMetrics().getBounds().width()
                :getResources().getDisplayMetrics().widthPixels;
            getWindow().setLayout(Math.min(dp(392),width-dp(36)),ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        void open(){
            if(prompt!=null)prompt.cancel();
            prompt=this;show();fit();
        }
    }
    String versionName(){
        try{return getPackageManager().getPackageInfo(getPackageName(),0).versionName;}
        catch(Exception e){return "2.0.0";}
    }
    void promptUpdate(){
        if(prompt!=null||(queuedKey!=0&&SystemClock.elapsedRealtime()<expires)||!resumed||isFinishing()||isDestroyed()||!updates.available||updates.running||
           updates.waiting||updates.version==null||updates.version.equals(prompted))return;
        if(updates.version.equals(updates.prefs.getString("deferVersion",""))&&System.currentTimeMillis()<updates.prefs.getLong("deferUntil",0))return;
        prompted=updates.version;
        Sheet sheet=new Sheet(2,"새 업데이트가 있어요",null);
        TextView version=label("PadLink  "+versionName()+"   →   "+updates.version,14,TEAL,true);
        version.setGravity(Gravity.CENTER);
        version.setPadding(dp(14),dp(6),dp(14),dp(6));
        version.setBackground(dark?glass(0xff204642,0xff204642,40):glass(0xffe4f6f1,0xffe4f6f1,40));
        LinearLayout.LayoutParams chip=new LinearLayout.LayoutParams(-2,-2);
        chip.topMargin=dp(10);chip.gravity=Gravity.CENTER_HORIZONTAL;
        sheet.content.addView(version,chip);
        text(sheet.content,"파일을 내려받아 확인한 뒤\nAndroid 설치 화면을 열어요.",15,MUTED,false,14).setGravity(Gravity.CENTER);
        if(!updates.notes.isEmpty())text(sheet.content,updates.notes,14,INK,false,10);
        sheet.setOnCancelListener(d->{prompted=null;updates.prefs.edit().putString("deferVersion",updates.version).putLong("deferUntil",System.currentTimeMillis()+3600000L*updates.prefs.getInt("laterHours",6)).apply();});
        sheet.actions("나중에","업데이트",()->{show(2);updates.download();});
        sheet.open();
    }
    File installedFont(){return new File(getFilesDir(),"user.font");}
    Typeface loadFont(File file)throws IOException{
        try(DataInputStream in=new DataInputStream(new FileInputStream(file))){
            int header=in.readInt();
            if(header!=0x00010000&&header!=0x4f54544f&&header!=0x74727565)throw new IOException();
        }
        if(Build.VERSION.SDK_INT>=29){
            android.graphics.fonts.Font f=new android.graphics.fonts.Font.Builder(file).build();
            return new Typeface.CustomFallbackBuilder(new android.graphics.fonts.FontFamily.Builder(f).build())
                    .setSystemFallback("sans-serif").build();
        }
        Typeface fallback=Typeface.createFromFile(file);
        if(fallback==null)throw new IOException();
        return fallback;
    }
    void fontPanel(){
        LinearLayout c=card();
        text(c,"글꼴",18,INK,true,0);
        text(c,"사용 중인 글꼴",13,FAINT,false,10);
        text(c,appFont==null?"시스템 기본":updates.prefs.getString("fontName","사용자 글꼴"),17,INK,true,4);
        text(c,"PadLink에만 적용됩니다. 한글이 없는 글꼴은 시스템 글꼴로 보완합니다.",13,MUTED,false,8);
        TextView pick=button(loadingFont?"읽는 중…":"글꼴 파일 선택",WHITE,TEAL,()->{
            try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),73);}
            catch(ActivityNotFoundException e){toast("파일 앱을 열 수 없습니다.");}
        });
        pick.setEnabled(!loadingFont);add(c,pick,14);
        text(c,"TTF 또는 OTF  ·  최대 32 MB",12,FAINT,false,8);
        c=card();text(c,previewFont==null?"미리보기":previewName,13,TEAL,true,0);
        TextView sample=text(c,Lang.t(this,"아이폰을 연결하세요")+"\nPadLink   0123456789",21,INK,false,12);
        if(previewFont!=null){
            sample.setTypeface(previewFont);
            add(c,button("이 글꼴 적용",WHITE,TEAL,()->{
                if(!previewFile.renameTo(installedFont())){toast("글꼴을 저장하지 못했습니다.");return;}
                appFont=previewFont;previewFont=null;previewFile=null;
                updates.prefs.edit().putString("fontName",previewName).apply();show(3);
            }),14);
        }
        if(appFont!=null||previewFont!=null)add(c,button("시스템 기본으로 복원",INK,0xffedf1f3,()->{
            if(installedFont().exists()&&!installedFont().delete()){toast("글꼴을 삭제하지 못했습니다.");return;}
            if(previewFile!=null)previewFile.delete();
            previewFile=null;appFont=null;previewFont=null;updates.prefs.edit().remove("fontName").apply();show(3);
        }),10);
    }
    void toast(String s){Toast.makeText(this,Lang.t(this,s),Toast.LENGTH_LONG).show();}
    protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==765&&result==RESULT_OK&&data!=null&&data.getData()!=null&&!csv.isEmpty()){
            final String report=csv;
            new Thread(()->{try(java.io.OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){
                out.write(report.getBytes("UTF-8"));runOnUiThread(()->toast("CSV ✓"));
            }catch(Exception e){runOnUiThread(()->toast("CSV ×"));}}).start();return;
        }
        if((request==763||request==764)&&result==RESULT_OK&&data!=null){Vault.ask(this,request,data.getData());return;}
        if((request==761||request==762)&&result==RESULT_OK&&data!=null){Planner.file(this,request,data.getData());return;}
        if(request!=73||result!=RESULT_OK||data==null||data.getData()==null)return;
        android.net.Uri uri=data.getData();
        if(!"content".equals(uri.getScheme()))return;
        loadingFont=true;show(3);
        new Thread(()->{
            File tmp=null;
            try{
                String name="사용자 글꼴";
                try(android.database.Cursor cursor=getContentResolver().query(uri,new String[]{"_display_name"},null,null,null)){
                    if(cursor!=null&&cursor.moveToFirst()&&cursor.getString(0)!=null)name=cursor.getString(0);
                }
                final String title=name;
                tmp=File.createTempFile("preview",".font",getCacheDir());
                try(InputStream in=getContentResolver().openInputStream(uri);FileOutputStream out=new FileOutputStream(tmp)){
                    byte[] b=new byte[32768];int n,total=0;
                    while((n=in.read(b))!=-1){
                        if((total+=n)>32*1024*1024)throw new IOException();
                        out.write(b,0,n);
                    }
                }
                final File file=tmp;
                Typeface font=loadFont(file);
                runOnUiThread(()->{
                    if(isDestroyed()||isFinishing()){file.delete();return;}
                    if(previewFile!=null)previewFile.delete();
                    previewFile=file;previewFont=font;previewName=title;loadingFont=false;
                    if(page==3&&section==0)show(3);
                });
            }catch(Exception e){
                if(tmp!=null)tmp.delete();
                runOnUiThread(()->{if(!isDestroyed()){loadingFont=false;if(page==3&&section==0)show(3);toast("32 MB 이하의 올바른 TTF 또는 OTF 파일을 선택하세요.");}});
            }
        }).start();
    }
    final Runnable refreshWidget=()->PadWidget.refresh(this);
    void widgetOptions(LinearLayout panel,String key,int value,String... names){
        GlassBar row=GlassBar.menu(this,panel,10,key);
        for(int i=0;i<names.length;i++){
            int id=i;
            boolean selected=id==value;
            TextView choice=button(names[i],selected?WHITE:INK,selected?TEAL:0xffe6ecf2,()->{
                if(selected)return;
                updates.prefs.edit().putInt(key,id).apply();
                PadWidget.refresh(this);
                int y=scroll.getScrollY();
                show(3);scroll.post(()->{scroll.scrollTo(0,y);nav.resetDock();});
            });
            row.option(choice,selected);
        }
    }
    void launchOptions(){
        LinearLayout c=card();
        text(c,"제어센터",18,INK,true,0);
        text(c,"타일을 누르면 마지막으로 보낸 명령에 따라 핫스팟 켜기와 끄기를 번갈아 요청합니다.",13,MUTED,false,6);
        add(c,button("제어센터에 추가",INK,0xffe8f1f4,()->{
            if(Build.VERSION.SDK_INT<33){toast("제어센터 편집에서 PadLink를 추가하세요.");return;}
            try{
                getSystemService(android.app.StatusBarManager.class).requestAddTileService(
                    new ComponentName(this,Quick.class),"PadLink",Icon.createWithResource(this,R.drawable.tile),
                    getMainExecutor(),r->toast(r==android.app.StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED?"제어센터에 추가했습니다.":
                    r==android.app.StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED?"이미 추가되어 있습니다.":"제어센터 편집에서 PadLink를 추가하세요."));
            }catch(RuntimeException e){toast("제어센터 편집에서 PadLink를 추가하세요.");}
        }),14);
        c=card();
        text(c,"홈 화면 위젯",18,INK,true,0);
        text(c,"앱을 열지 않고 위젯에서 켜기와 끄기를 직접 선택하세요.",13,MUTED,false,6);
        add(c,button("홈 화면 위젯 추가",INK,0xffe8f1f4,()->{
            try{
                android.appwidget.AppWidgetManager m=android.appwidget.AppWidgetManager.getInstance(this);
                if(m.isRequestPinAppWidgetSupported()&&m.requestPinAppWidget(new ComponentName(this,PadWidget.class),null,null))return;
            }catch(RuntimeException ignored){}
            toast("홈 화면을 길게 누른 후 위젯에서 PadLink를 추가하세요.");
        }),8);
        LinearLayout style=card();text(style,"위젯 스타일",18,INK,true,0);
        FrameLayout sample=new FrameLayout(this);
        sample.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        GradientDrawable aurora=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff419bfa,0xff8ceace,0xffffbb78});
        aurora.setCornerRadius(dp(24));sample.setBackground(aurora);
        int size=PadWidget.size(this);
        int width=Math.min(PadWidget.capWidth(size),Math.max(140,getResources().getConfiguration().screenWidthDp-108));
        sample.addView(PadWidget.layout(this,width,146,true).apply(this,sample),
            new FrameLayout.LayoutParams(dp(width),dp(182),Gravity.CENTER));
        add(style,sample,12);
        boolean liquid=PadWidget.liquid(this);
        widgetOptions(style,"widgetDesign",liquid?0:1,"리퀴드 글래스","클래식");
        if(!liquid)widgetOptions(style,"widgetStyle",updates.prefs.getInt("widgetStyle",0),"글래스","미니멀","선명");
        text(style,"위젯 크기",15,INK,true,16);
        widgetOptions(style,"widgetSize",size,"자동","작게","보통","크게");
        text(style,"홈 화면에서 위젯을 길게 눌러 공간을 넓히면 더 크게 표시됩니다.",13,MUTED,false,8);
        TextView opacity=text(style,"",14,INK,true,14);
        SeekBar slider=new SeekBar(this);
        slider.setMin(55);slider.setMax(100);
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onStartTrackingTouch(SeekBar b){}
            public void onStopTrackingTouch(SeekBar b){PadWidget.refresh(Home.this);}
            public void onProgressChanged(SeekBar b,int value,boolean user){
                opacity.setText(Lang.t(Home.this,"버튼 불투명도")+"  "+value+"%");
                b.setContentDescription(opacity.getText());
                if(user){
                    updates.prefs.edit().putInt("widgetOpacity",value).apply();
                    for(int id:new int[]{R.id.on_bg,R.id.off_bg})
                        ((ImageView)sample.findViewById(id)).setImageAlpha(Math.round(255*value/100f));
                    body.removeCallbacks(refreshWidget);
                    body.postDelayed(refreshWidget,180);
                }
            }
        });
        slider.setProgress(updates.prefs.getInt("widgetOpacity",85));
        opacity.setText(Lang.t(this,"버튼 불투명도")+"  "+slider.getProgress()+"%");
        slider.setMinimumHeight(dp(48));add(style,slider,4);
        TextView backgroundLabel=text(style,"",14,INK,true,12);
        SeekBar bg=new SeekBar(this);bg.setMax(100);
        bg.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar v,int n,boolean user){
                backgroundLabel.setText(Lang.t(Home.this,"위젯 배경 불투명도")+"  "+n+"%");
                v.setContentDescription(backgroundLabel.getText());
                if(user){
                    updates.prefs.edit().putInt("shellAlpha",n).apply();
                    ((ImageView)sample.findViewById(R.id.shell_image)).setImageAlpha(Math.round(2.55f*n));
                    body.removeCallbacks(refreshWidget);body.postDelayed(refreshWidget,180);
                }
            }
            public void onStartTrackingTouch(SeekBar v){}
            public void onStopTrackingTouch(SeekBar v){PadWidget.refresh(Home.this);}
        });
        bg.setProgress(updates.prefs.getInt("shellAlpha",100));
        backgroundLabel.setText(Lang.t(this,"위젯 배경 불투명도")+"  "+bg.getProgress()+"%");
        add(style,bg,6);
        Plus.toggle(this,style,"위젯 속도 표시","widgetRate");
        Plus.toggle(this,style,"위젯 버튼 순서 바꾸기","swap");
        text(body,"핫스팟 탭에서 Wi-Fi를 등록하면 켜기 요청 후 최대 90초 동안 연결을 기다립니다.",13,FAINT,false,16);
    }
    TextView deviceButton,deviceLabel;
    boolean manualSelection;
    int attempt;
    String savedAddress(){return updates.prefs.getString("lastHidAddress","");}
    String savedName(){return updates.prefs.getString("lastHidName","아이폰");}
    void refreshDevice(){
        boolean saved=!savedAddress().isEmpty();
        if(deviceButton!=null)deviceButton.setText(Lang.t(this,!saved?"아이폰 선택":linked?"기기 변경":"바로 연결"));
        if(deviceLabel!=null)deviceLabel.setText(Lang.t(this,"가상 블루투스 키보드")+(saved?"  ·  "+savedName():""));
    }
    void rememberConnected(){
        if(!linked||target==null)return;
        try{
            if(target.getBondState()!=BluetoothDevice.BOND_BONDED)return;
            String address=target.getAddress();
            String name=target.getName();
            Plus.switchPhone(this,address,name==null?"iPhone":name);
            updates.prefs.edit().putString("lastHidAddress",address)
                    .putString("lastHidName",name==null?"아이폰":name).apply();
            refreshDevice();
            if(updates.prefs.getBoolean("keepAlive",false)){
                body.removeCallbacks(keepHandover);
                body.postDelayed(keepHandover,300);
            }
        }catch(RuntimeException ignored){}
    }
    void handToKeepAlive(){
        if(!active||!AutoMonitor.isKeepAlive(this))return;
        if(sending){body.postDelayed(keepHandover,350);return;}
        if(!borrowed&&(hid!=null||pending||registered))closeKeys();
        if(active)note("가상 키보드 준비 중…");
        keyboardPaused=false;
        AutoMonitor.resume(this);
    }
    void disconnectManually(){
        manualDisconnect=true;keyboardPaused=true;reconnectTries=0;
        body.removeCallbacks(reconnectTask);body.removeCallbacks(serviceReconnect);
        queuedKey=0;closeKeys();
        if(AutoMonitor.isKeepAlive(this))AutoMonitor.suspendShared(this);
    }
    void onServiceFinished(){
        if(!autoReconnect()||manualDisconnect||!active||pending||hid!=null||queuedKey!=0||savedAddress().isEmpty())return;
        reconnectTries=0;
        body.removeCallbacks(serviceReconnect);
        body.postDelayed(serviceReconnect,700);
    }
    void scheduleReconnect(String why){
        if(!autoReconnect()||manualDisconnect||!active||hid==null||!registered||pending)return;
        if(savedAddress().isEmpty()||reconnectTries>=MAX_RECONNECT)return;
        note(why);
        body.removeCallbacks(reconnectTask);
        body.postDelayed(reconnectTask,2500L<<Math.min(3,reconnectTries));
    }
    void attemptReconnect(){
        if(!autoReconnect()||manualDisconnect||!active||hid==null||!registered||pending||linked||!bluetoothGranted()||adapter==null||!adapter.isEnabled())return;
        String address=savedAddress();
        if(address.isEmpty())return;
        if(reconnectTries>=MAX_RECONNECT){note("자동 재연결 실패 · 아이폰을 다시 선택하세요.");return;}
        reconnectTries++;
        BluetoothDevice device=null;
        if(target!=null&&address.equals(target.getAddress()))device=target;
        else if(adapter!=null&&bluetoothGranted()){
            try{
                for(BluetoothDevice d:adapter.getBondedDevices())if(address.equals(d.getAddress())){device=d;break;}
            }catch(RuntimeException ignored){}
        }
        if(device==null){note("자동 재연결 실패 · 아이폰을 다시 선택하세요.");return;}
        connectDevice(device);
        if(reconnectTries<MAX_RECONNECT&&active&&!linked)body.postDelayed(reconnectTask,6000L<<Math.max(0,Math.min(2,reconnectTries-1)));
    }
    boolean canAdvertise(){
        return Build.VERSION.SDK_INT<31||checkSelfPermission(Manifest.permission.BLUETOOTH_ADVERTISE)==PackageManager.PERMISSION_GRANTED;
    }
    void makeDiscoverable(){
        if(adapter==null){toast("이 기기는 블루투스를 지원하지 않습니다.");return;}
        if(!canAdvertise()){requestPermissions(new String[]{Manifest.permission.BLUETOOTH_ADVERTISE},7);return;}
        try{startActivity(new Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION,300));}
        catch(ActivityNotFoundException|SecurityException e){toast("블루투스 설정에서 기기 표시를 켜세요.");}
    }
    void requestBatteryExemption(){
        try{
            if(!ignoringBattery()){
                try{
                    if(Build.VERSION.SDK_INT>=23){startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,android.net.Uri.parse("package:"+getPackageName())));return;}
                }catch(RuntimeException ignored){}
            }
            startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
        }catch(RuntimeException e){toast("배터리 최적화 설정을 열 수 없습니다.");}
    }
    void requestNotifications(){
        if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},6);return;
        }
        try{startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName()));}
        catch(RuntimeException e){toast("알림 설정을 열 수 없습니다.");}
    }
    void hidUnavailable(){
        pending=false;registered=false;queuedKey=0;hidUnsupported=true;
        BluetoothHidDevice old=hid;hid=null;
        if(old!=null){
            try{old.unregisterApp();}catch(RuntimeException ignored){}
            try{adapter.closeProfileProxy(BluetoothProfile.HID_DEVICE,old);}catch(RuntimeException ignored){}
        }
        refreshDevice();
        note("Bluetooth HID 장치 모드를 사용할 수 없습니다. 제조사가 프로파일을 비활성화했을 수 있습니다.");
    }
    void forget(){
        manualDisconnect=true;keyboardPaused=false;reconnectTries=0;body.removeCallbacks(reconnectTask);body.removeCallbacks(serviceReconnect);
        queuedKey=0;manualSelection=false;closeKeys();
        if(HotspotService.running!=null)HotspotService.running.finish("제어 종료",false);
        HotspotService.reset(this);
        reply.stop();reply.clear();
        android.content.SharedPreferences.Editor forgotten=updates.prefs.edit();
        for(String a:updates.prefs.getStringSet("phones",java.util.Collections.emptySet()))forgotten.remove("net"+a).remove("name"+a);
        forgotten.remove("phones").remove("replyKey").remove("lastHidAddress").remove("lastHidName").apply();
        AutoMonitor.sync(this);
        show(page);toast("저장한 아이폰을 지웠습니다. 블루투스 페어링은 유지됩니다.");
    }
    void changeDevice(){
        queuedKey=0;manualSelection=true;startKeys();
    }
    void shortcutRequest(int key){
        if(sending)return;
        if(linked){send(key);return;}
        manualSelection=false;queueShortcut(key);startKeys();
    }
    void connectDevice(BluetoothDevice device){
        if(hid==null||!active){queuedKey=0;return;}
        manualDisconnect=false;keyboardPaused=false;
        final int id=++attempt;
        borrowed=false;setWatch(false);
        if(target!=null&&!target.equals(device)&&linked){try{hid.disconnect(target);}catch(RuntimeException ignored){}}
        target=device;linked=false;
        int state=BluetoothProfile.STATE_DISCONNECTED;
        try{state=hid.getConnectionState(device);}catch(RuntimeException e){
            queuedKey=0;target=null;note("연결 실패 · 설정에서 기기를 변경할 수 있어요.");return;
        }
        if(state==BluetoothProfile.STATE_CONNECTED){
            linked=true;reconnectTries=0;body.removeCallbacks(reconnectTask);rememberConnected();note("가상 키보드 연결됨");
            if(queuedKey==0){
                setWatch(autoClose()&&!matches(savedHotspot(),currentWifi()));checkWifi();
            }
            deliver();return;
        }
        boolean requested=false;
        if(state!=BluetoothProfile.STATE_CONNECTING){
            try{requested=hid.connect(device);}catch(RuntimeException ignored){}
        }
        if(state!=BluetoothProfile.STATE_CONNECTING&&!requested){
            queuedKey=0;target=null;note("연결 실패 · 설정에서 기기를 변경할 수 있어요.");return;
        }
        note("아이폰 연결 중…");
        body.postDelayed(()->{
            if(id==attempt&&!linked&&device.equals(target)){
                closeKeys();note("연결 시간 초과 · 아이폰의 블루투스를 확인하세요.");
            }
        },15000);
    }
    int queuedKey;
    long expires;
    void queueShortcut(int key){
        queuedKey=key;expires=SystemClock.elapsedRealtime()+30000;
        body.postDelayed(()->{if(queuedKey!=0&&SystemClock.elapsedRealtime()>=expires){queuedKey=0;promptUpdate();}},30050);
    }
    protected void onNewIntent(Intent i){
        super.onNewIntent(i);setIntent(i);queuedKey=0;show(0);
    }
    void deliver(){
        if(queuedKey==0||!linked||!active)return;
        int k=queuedKey;queuedKey=0;
        if(SystemClock.elapsedRealtime()<expires){send(k);body.postDelayed(this::promptUpdate,600);}
        else note("연결됨 · 단축키를 다시 누르세요.");
    }
    static final String[] ICON_NAMES={"오로라 링크", "블루 웨이브", "블랙 체인", "펄 화이트", "블랙 루프", "실버 체인", "민트 라임", "코랄 선셋", "네온 퍼플", "미드나잇 블루", "아쿠아 블루"};
    static final int[] ICONS={R.mipmap.aurora,R.mipmap.link1,R.mipmap.link2,R.mipmap.link3,R.mipmap.link4,R.mipmap.link5,
            R.mipmap.link6,R.mipmap.link7,R.mipmap.link8,R.mipmap.link9,R.mipmap.link10};
    // Preserve existing launcher component IDs when inserting a new first choice.
    static final int[] LAUNCHER_IDS={1,11,2,3,4,5,6,7,8,9,10};
    ComponentName launcher(int i){return new ComponentName(this,getPackageName()+".Launcher"+LAUNCHER_IDS[i]);}
    int selectedIcon(){
        for(int i=0;i<ICONS.length;i++){
            int state=getPackageManager().getComponentEnabledSetting(launcher(i));
            if(state==PackageManager.COMPONENT_ENABLED_STATE_ENABLED||
               (state==PackageManager.COMPONENT_ENABLED_STATE_DEFAULT&&i==0))return i;
        }
        return -1;
    }
    void setLauncher(int index){
        if(index==selectedIcon())return;
        try{
            if(Build.VERSION.SDK_INT>=34){
                ArrayList<PackageManager.ComponentEnabledSetting> changes=new ArrayList<>();
                for(int i=0;i<ICONS.length;i++){
                    int state=i==index?PackageManager.COMPONENT_ENABLED_STATE_ENABLED:PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
                    changes.add(new PackageManager.ComponentEnabledSetting(launcher(i),state,PackageManager.DONT_KILL_APP));
                }
                getPackageManager().setComponentEnabledSettings(changes);
            }else{
                getPackageManager().setComponentEnabledSetting(launcher(index),PackageManager.COMPONENT_ENABLED_STATE_ENABLED,PackageManager.DONT_KILL_APP);
                for(int i=0;i<ICONS.length;i++){
                    if(i!=index)getPackageManager().setComponentEnabledSetting(launcher(i),PackageManager.COMPONENT_ENABLED_STATE_DISABLED,PackageManager.DONT_KILL_APP);
                }
            }
            if(selectedIcon()!=index)throw new IllegalStateException();
        }catch(RuntimeException e){
            toast("아이콘 변경에 실패했습니다. 다시 시도하세요.");return;
        }
        show(3);
        Sheet done=new Sheet(0,"아이콘 변경 완료",Lang.t(this,ICON_NAMES[index])+"\n"+Lang.t(this,"홈 화면에 반영되기까지 잠시 걸릴 수 있어요."));
        ImageView preview=(ImageView)done.content.getChildAt(0);
        preview.setImageResource(ICONS[index]);preview.setBackground(null);preview.setPadding(0,0,0,0);
        done.actions("확인",null,null);done.open();
    }
    void iconPanel(){
        LinearLayout c=card();
        text(c,"앱 아이콘",18,INK,true,0);
        text(c,"홈 화면에 사용할 아이콘을 선택하세요. 기본은 오로라 링크입니다.",13,MUTED,false,6);
        int current=selectedIcon();
        int width=getResources().getConfiguration().screenWidthDp;
        float scale=getResources().getConfiguration().fontScale;
        int cols=width>=640&&scale<=1.1f?5:width>=420&&scale<=1.4f?3:2;
        LinearLayout row=null;
        for(int i=0;i<((ICONS.length+cols-1)/cols)*cols;i++){
            if(i%cols==0){row=box(true);add(c,row,12);}
            if(i>=ICONS.length){half(row,new Space(this),8);continue;}
            final int id=i;
            boolean on=current==i;
            LinearLayout tile=box(false);tile.setGravity(Gravity.CENTER);tile.setPadding(dp(4),dp(12),dp(4),dp(10));
            GradientDrawable bg=dark?glass(0xff223246,0xff1c2a3b,20):glass(0xfff3f6f9,0xffeaf0f4,20);
            if(on){bg.setColor(dark?0xff1e4440:0xffdff7f1);bg.setStroke(dp(2),TEAL);}
            tile.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x3042c5a3),bg,null));
            ImageView image=new ImageView(this);image.setImageResource(ICONS[i]);image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            tile.addView(image,new LinearLayout.LayoutParams(-1,dp(60)));
            TextView caption=text(tile,ICON_NAMES[i],13,on?TEAL:INK,true,8);
            caption.setGravity(Gravity.CENTER);
            caption.setMinLines(2);
            if(on)caption.setText(Lang.t(this,ICON_NAMES[i])+"\n✓");
            tile.setContentDescription(Lang.t(this,"아이콘")+" "+Lang.t(this,ICON_NAMES[i]));tile.setSelected(on);tile.setFocusable(true);
            tile.setOnClickListener(v->setLauncher(id));half(row,tile,i%cols==0?0:8);
        }
    }
    void settingsPanel(){
        if(section<0||section>3)section=0;
        boolean compact=getResources().getConfiguration().screenWidthDp<420||getResources().getConfiguration().fontScale>1.15f;
        LinearLayout wrap=box(false);
        if(compact){settingTabs(wrap,0,2);settingTabs(wrap,2,4);}
        else settingTabs(wrap,0,4);
        add(body,wrap,16);
        switch(section){
            case 1: automationPanel();break;
            case 2: diagnostics();break;
            case 3: launchOptions();break;
            default: appearancePanel();
        }
    }
    void settingTabs(LinearLayout wrap,int from,int to){
        GlassBar row=GlassBar.menu(this,wrap,from==0?0:4,"section"+from);
        for(int i=from;i<to;i++){
            final int id=i;
            boolean selected=section==id;
            TextView tab=label(SETTING_TABS[i],14,selected?TEAL:MUTED,selected);
            tab.setGravity(Gravity.CENTER);
            tab.setMaxLines(2);tab.setHorizontallyScrolling(false);
            tab.setAutoSizeTextTypeUniformWithConfiguration(10,14,1,android.util.TypedValue.COMPLEX_UNIT_SP);
            tab.setMinHeight(dp(46));
            tab.setPadding(dp(4),0,dp(4),0);
            tab.setOnClickListener(v->{if(section!=id){section=id;show(3);}});
            row.option(tab,selected);
        }
    }
    void appearancePanel(){
        LinearLayout c=card();
        text(c,"테마 선택",18,INK,true,0);
        text(c,mode()==0?"시스템 설정에 따라 전환합니다.":"시스템 설정과 관계없이 선택한 모드를 유지합니다.",13,MUTED,false,5);
        GlassBar row=GlassBar.menu(this,c,14,"theme");
        String[] choices={"자동","켜기","끄기"};
        for(int i=0;i<3;i++){
            final int id=i;
            boolean chosen=mode()==id;
            TextView t=button(choices[i],chosen?WHITE:INK,chosen?TEAL:0xffe6ecf2,()->{
                if(mode()==id)return;
                updates.prefs.edit().putInt("theme",id).apply();applyTheme(true);
            });
            row.option(t,chosen);
        }
        text(c,Lang.t(this,"현재 화면")+"   ·   "+Lang.t(this,dark?"다크":"라이트"),13,TEAL,true,14);
        LinearLayout dock=card();
        add(dock,toggleRow(Lang.t(this,"하단 바 자동 숨김"),null,"autoDock",true,nav::resetDock),0);
        Smart.choice(this,dock,Lang.t(this,"애니메이션 시간"),"dockMs",200,new int[]{0,120,200,300,450}," ms");
        Plus.appearance(this);
        fontPanel();
        iconPanel();
        languagePanel();
    }
    void languagePanel(){
        LinearLayout language=card();
        text(language,"언어",18,INK,true,0);
        String[] names={"시스템 자동","한국어","English","简体中文","日本語","Русский"};
        GlassBar choicesRow=null;
        for(int i=0;i<names.length;i++){
            final int id=i-1;
            boolean selected=Lang.selection(this)==id;
            if(i%2==0){choicesRow=GlassBar.menu(this,language,10,"language"+i);}
            TextView t=button(names[i],selected?WHITE:INK,selected?TEAL:0xffe6ecf2,()->{
                if(Lang.selection(Home.this)==id)return;
                updates.prefs.edit().putInt("language",id).apply();
                int y=scroll.getScrollY();show(3);scroll.post(()->{scroll.scrollTo(0,y);nav.resetDock();});
                PadWidget.refresh(Home.this);Quick.refresh();
            });
            choicesRow.option(t,selected);
        }
    }
    void applyHideFromRecents(){
        boolean on=Recents.enabled(updates.prefs);
        int result=Recents.applySaved(this);
        if(on&&result<=0){
            Recents.setEnabled(updates.prefs,false);
            toast("이 기기에서는 최근 앱 숨기기를 적용할 수 없습니다.");
            show(3);
            return;
        }
        if(!on&&result<=0)recreateRecentsTask();
    }
    /** Rebuilds the task when the old hidden task can no longer be reached to clear its flag. */
    void recreateRecentsTask(){
        final Context app=getApplicationContext();
        final Intent next=new Intent(app,Home.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            .putExtra("page",3).putExtra("section",1);
        try{finishAndRemoveTask();}
        catch(RuntimeException e){finish();}
        new Handler(getMainLooper()).postDelayed(()->{
            try{app.startActivity(next);}catch(RuntimeException ignored){}
        },350);
    }
    void automationPanel(){
        final Runnable monitor=()->AutoMonitor.sync(this);
        Dashboard.sections(this);if(group==1){Rules.panel(this);Plus.automation(this);Smart.panel(this);return;}if(group==2){Planner.panel(this);return;}
        LinearLayout behavior=card();
        text(behavior,"동작",18,INK,true,0);
        add(behavior,toggleRow("햅틱 피드백","버튼을 누를 때 짧게 진동합니다.","haptic",false,null),8);
        divider(behavior,12);
        add(behavior,toggleRow("자동 재연결","연결이 끊기면 마지막 아이폰에 자동으로 다시 연결합니다.","autoReconnect",false,()->{
            if(autoReconnect())manualDisconnect=false;
            else{reconnectTries=0;body.removeCallbacks(reconnectTask);body.removeCallbacks(serviceReconnect);}
        }),12);
        LinearLayout recents=card();
        text(recents,"최근 앱에서 숨기기",18,INK,true,0);
        add(recents,toggleRow("최근 앱에서 PadLink 숨기기","최근 앱(작업 전환) 화면에서 숨겨 실수로 밀어 끄는 걸 줄여 줍니다. 일부 기기는 앱을 완전히 닫거나 알림·위젯으로 열어야 할 수 있으며, 백그라운드 유지를 위해 배터리 최적화 제외·자동 실행 허용을 함께 권장합니다.","hideFromRecents",false,this::applyHideFromRecents),8);
        LinearLayout notify=card();
        text(notify,"알림 · 단축키",18,INK,true,0);
        add(notify,toggleRow("알림 제어 버튼","알림에 끄기와 다시 켜기 버튼을 표시합니다.","notifControls",true,null),8);
        divider(notify,12);
        Smart.choice(this,notify,"반복 사용 시 전송 횟수","repeat",2,new int[]{2,3},"회");
        add(notify,toggleRow("단축키 반복 전송","아래 설정에서 반복 횟수를 선택하세요.","doubleSend",false,null),12);
        LinearLayout auto=card();
        text(auto,"자동 켜기 · 복구",18,INK,true,0);
        add(auto,toggleRow("충전 시작 시 자동 켜기","충전을 시작하면 핫스팟을 켭니다.","autoOnPower",false,monitor),8);
        divider(auto,12);
        add(auto,toggleRow("화면 켜짐 시 자동 켜기","화면을 켜면 핫스팟을 켭니다. 잠금 해제 상태에서만 동작합니다.","autoOnScreen",false,monitor),12);
        divider(auto,12);
        add(auto,toggleRow("Wi-Fi 끊김 시 자동 복구","핫스팟 연결이 끊기면 2분 간격으로 다시 켜기를 시도합니다.","wifiRecover",false,monitor),12);
        divider(auto,12);
        add(auto,toggleRow("재부팅 시 자동 실행","재부팅하면 핫스팟을 켜고, 켜 둔 자동화를 다시 시작합니다.","autoOnBoot",false,null),12);
        LinearLayout keep=card();
        text(keep,"스마트 잠금 연결 유지 (Keep-Alive)",18,INK,true,0);
        Switch keepSwitch=toggleControl("스마트 잠금 연결 유지");
        keepSwitch.setChecked(updates.prefs.getBoolean("keepAlive",false));
        keepSwitch.setOnCheckedChangeListener((v,on)->{
            if(on){
                if(savedAddress().isEmpty()){v.setChecked(false);toast("앱에서 아이폰을 먼저 선택하세요");return;}
                if(!bluetoothGranted()){requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT},8);return;}
                updates.prefs.edit().putBoolean("keepAlive",true).apply();
                handToKeepAlive();
            }else{
                updates.prefs.edit().putBoolean("keepAlive",false).apply();
                AutoMonitor.reload(Home.this);
            }
        });
        add(keep,rowWithSwitch("스마트 잠금 연결 유지","기본값은 꺼짐입니다. 블루투스 연결이 자주 끊기는 기기(예: Alldocube iPlay)에서만 켜세요. Oppo·ColorOS처럼 정상 유지되는 기기에서는 꺼 두세요. 켜면 화면이 꺼져도 아이폰과 가상 키보드 연결을 유지하도록 20초마다 빈 신호를 보내고, 끊기면 3초 → 10초 → 30초 간격으로 다시 연결합니다. 배터리 최적화 예외를 권장합니다.",keepSwitch),8);
        LinearLayout timer=card();
        text(timer,Lang.t(Home.this,"자동 끄기 타이머 · ")+updates.prefs.getInt("autoOffMinutes",0)+Lang.t(Home.this,"분"),18,INK,true,0);
        text(timer,"핫스팟을 켠 뒤 선택한 시간이 지나면 자동으로 끕니다.",13,MUTED,false,5);
        int[] minutes={0,30,60,120};
        String[] minuteLabels={"끄기","30분","1시간","2시간"};
        int currentMinutes=updates.prefs.getInt("autoOffMinutes",0);
        GlassBar minuteRow=GlassBar.menu(this,timer,14,"timer");
        for(int i=0;i<minutes.length;i++){
            final int value=minutes[i];
            boolean chosen=currentMinutes==value;
            TextView t=button(minuteLabels[i],chosen?WHITE:INK,chosen?TEAL:0xffe6ecf2,()->{
                updates.prefs.edit().putInt("autoOffMinutes",value).apply();
                if(value==0)AutoMonitor.cancelAutoOff(this);
                int y=scroll.getScrollY();show(3);scroll.post(()->{scroll.scrollTo(0,y);nav.resetDock();});
            });
            minuteRow.option(t,chosen);
        }
        text(body,"자동 켜기는 잠금 해제 상태에서만 동작하며 90초 안에 반복하지 않습니다.",13,FAINT,false,16);
    }
    TextView summary,details,advice;
    final Runnable refresh=this::inspect;
    // Read only the currently associated Wi-Fi network. Never scan or store passwords.
    boolean wifiAccess(){
        android.location.LocationManager lm=getSystemService(android.location.LocationManager.class);
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED
                &&lm!=null&&lm.isLocationEnabled();
    }
    String savedHotspot(){return updates.prefs.getString("hotspot","");}
    boolean autoClose(){return updates.prefs.getBoolean("closeOnWifi",false)&&!savedHotspot().isEmpty();}
    @SuppressWarnings("deprecation")
    String currentWifi(){
        try{
            if(!wifiAccess())return "";
            android.net.wifi.WifiInfo info=getApplicationContext().getSystemService(android.net.wifi.WifiManager.class).getConnectionInfo();
            if(info==null||info.getNetworkId()<0||info.getSupplicantState()!=android.net.wifi.SupplicantState.COMPLETED
                    ||info.getIpAddress()==0)return "";
            String ssid=info.getSSID();
            if(ssid==null||ssid.equals(android.net.wifi.WifiManager.UNKNOWN_SSID))return "";
            if(ssid.length()>1&&ssid.startsWith("\"")&&ssid.endsWith("\""))return ssid.substring(1,ssid.length()-1);
        }catch(RuntimeException ignored){}
        return "";
    }
    static boolean matches(String saved,String now){
        return !saved.isEmpty()&&saved.equals(now);
    }
    long wifiUntil; boolean watching;
    void setWatch(boolean enabled){
        watching=enabled;
        wifiUntil=enabled?SystemClock.elapsedRealtime()+updates.prefs.getInt("waitSec",90)*1000L:0;
    }
    final Runnable wifiCheck=this::checkWifi;
    void checkWifi(){
        body.removeCallbacks(wifiCheck);
        if(!active||!watching||!autoClose()||!linked||!wifiAccess())return;
        if(SystemClock.elapsedRealtime()>=wifiUntil){setWatch(false);note("Wi-Fi 대기 시간 초과");return;}
        if(!sending&&matches(savedHotspot(),currentWifi())){
            closeKeys();note("핫스팟 연결됨 · 키보드 종료");
            if(checking())inspect();
            return;
        }
        body.postDelayed(wifiCheck,1500);
    }
    void openWifi(){
        if(Build.VERSION.SDK_INT>=29){
            try{startActivity(new Intent(Settings.Panel.ACTION_WIFI));return;}
            catch(RuntimeException ignored){}
        }
        try{startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));}
        catch(ActivityNotFoundException e){toast("Wi-Fi 설정을 열 수 없습니다.");}
    }
    void selectWifi(){
        if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,Manifest.permission.ACCESS_FINE_LOCATION},41);return;
        }
        if(!wifiAccess()){toast("이 기기의 위치 기능을 켜고 다시 시도하세요.");return;}
        String name=currentWifi();
        if(name.isEmpty()){toast("먼저 아이폰 핫스팟에 연결한 다음 다시 등록하세요.");return;}
        Sheet sheet=new Sheet(0,"이 Wi-Fi를 등록할까요?",name);
        text(sheet.content,"아이폰 핫스팟 이름을 확인하세요. 이 이름의 Wi-Fi에 연결되면 PadLink 가상 키보드만 종료합니다. 기기의 블루투스는 켜져 있습니다.",15,MUTED,false,14).setGravity(Gravity.CENTER);
        sheet.actions("취소","등록",()->{
            updates.prefs.edit().putString("hotspot",name).putBoolean("closeOnWifi",true).apply();
            refreshWifiCard();setWatch(linked);checkWifi();AutoMonitor.sync(this);
        });
        sheet.open();
    }
    LinearLayout wifiCard;
    void refreshWifiCard(){
        if(page!=0||wifiCard==null)return;
        LinearLayout c=wifiCard;
        c.removeAllViews();
        text(c,"핫스팟 연결 시 키보드 자동 종료",18,INK,true,0);
        if(savedHotspot().isEmpty()){
            text(c,"아이폰 핫스팟에 연결한 뒤 현재 Wi-Fi를 등록하세요. 다음에 연결되면 가상 키보드만 종료합니다. Wi-Fi 이름 확인에는 정확한 위치 권한과 위치 기능이 필요합니다.",13,MUTED,false,6);
        }
        if(!savedHotspot().isEmpty()){
            Switch sw=toggleControl("핫스팟 연결 시 키보드 자동 종료");
            sw.setChecked(autoClose());
            sw.setOnCheckedChangeListener((v,on)->{
                updates.prefs.edit().putBoolean("closeOnWifi",on).apply();
                setWatch(on&&linked);
                if(on&&!wifiAccess())toast("정확한 위치 권한과 위치 기능을 확인하세요.");
                checkWifi();
            });add(c,rowWithSwitch(savedHotspot(),null,sw),6);
            if(!wifiAccess())text(c,"Wi-Fi 확인 중지 · 위치 권한과 위치 기능을 확인하세요.",13,MUTED,false,4);
        }
        LinearLayout row=box(true);add(c,row,12);
        half(row,button("Wi-Fi 선택",INK,0xffe8f1f4,this::openWifi),0);
        half(row,button("현재 Wi-Fi 등록",WHITE,TEAL,this::selectWifi),8);
        if(!savedHotspot().isEmpty())add(c,button("등록 삭제",INK,0xffe8f1f4,()->{
            setWatch(false);updates.prefs.edit().remove("hotspot").remove("closeOnWifi").apply();body.removeCallbacks(wifiCheck);refreshWifiCard();AutoMonitor.sync(this);
        }),8);
    }
    String logStamp(long time){
        Date d=new Date(time);
        Calendar a=Calendar.getInstance(),b=Calendar.getInstance();a.setTime(d);
        boolean today=a.get(Calendar.YEAR)==b.get(Calendar.YEAR)&&a.get(Calendar.DAY_OF_YEAR)==b.get(Calendar.DAY_OF_YEAR);
        return new java.text.SimpleDateFormat(today?"HH:mm:ss":"MM-dd HH:mm",Locale.getDefault()).format(d);
    }
    List<String> recentLogs(){
        List<String> rows=new ArrayList<>();
        long when=updates.prefs.getLong("resultTime",0);
        String log=updates.prefs.getString("log","");
        if(log.isEmpty()&&when>0)log=when+" "+updates.prefs.getString("shortcutResult","PadLink");
        for(String entry:log.split("\n")){
            int sep=entry.indexOf(' ');
            if(sep<1)continue;
            try{rows.add(logStamp(Long.parseLong(entry.substring(0,sep)))+"  ·  "+Lang.t(this,entry.substring(sep+1)));}
            catch(NumberFormatException ignored){}
        }
        return rows;
    }
    void diagnostics(){
        LinearLayout c=card();
        text(c,"BLUETOOTH   /   연결 상태",12,TEAL,true,0);
        summary=text(c,"확인 중…",20,INK,true,8);
        advice=text(c,connection,14,MUTED,false,8);

        c=card();
        text(c,"연결 세부 정보",18,INK,true,0);
        details=text(c,"",15,INK,false,14);
        details.setLineSpacing(dp(6),1);
        add(c,button("진단 정보 복사",INK,0xffe2f2f5,()->{
            StringBuilder report=new StringBuilder("PadLink ").append(versionName()).append(" / Android ").append(Build.VERSION.RELEASE).append('\n').append(summary.getText())
                .append('\n').append(Lang.t(this,"주변 기기 권한")).append(" : ").append(bluetoothGranted())
                .append('\n').append(Lang.t(this,"가상 키보드 연결")).append(" : ").append(linked)
                .append('\n').append(Lang.t(this,"배터리 최적화")).append(" : ").append(ignoringBattery()?Lang.t(this,"예외"):Lang.t(this,"최적화 활성"))
                .append('\n').append(Lang.t(this,"알림 권한")).append(" : ").append(notificationGranted()?Lang.t(this,"허용됨"):Lang.t(this,"미허용"))
                .append('\n').append(Lang.t(this,"자동화")).append(" : ")
                .append(Lang.t(this,"알림 제어 버튼")).append('=').append(updates.prefs.getBoolean("notifControls",true))
                .append(", ").append(Lang.t(this,"단축키 2연타 전송")).append('=').append(updates.prefs.getBoolean("doubleSend",false))
                .append(", ").append(Lang.t(this,"충전 시작 시 자동 켜기")).append('=').append(updates.prefs.getBoolean("autoOnPower",false))
                .append(", ").append(Lang.t(this,"화면 켜짐 시 자동 켜기")).append('=').append(updates.prefs.getBoolean("autoOnScreen",false))
                .append(", ").append(Lang.t(this,"Wi-Fi 끊김 시 자동 복구")).append('=').append(updates.prefs.getBoolean("wifiRecover",false))
                .append(", ").append(Lang.t(this,"재부팅 시 자동 실행")).append('=').append(updates.prefs.getBoolean("autoOnBoot",false))
                .append(", ").append(Lang.t(this,"자동 끄기 타이머")).append('=').append(updates.prefs.getInt("autoOffMinutes",0))
                .append(", ").append(Lang.t(this,"자동 재연결")).append('=').append(autoReconnect())
                .append(", ").append(Lang.t(this,"스마트 잠금 연결 유지")).append('=').append(updates.prefs.getBoolean("keepAlive",false))
                .append(", ").append(Lang.t(this,"최근 앱에서 숨기기")).append('=').append(Recents.enabled(updates.prefs))
                .append(", ").append(Lang.t(this,"핫스팟 연결 시 키보드 자동 종료")).append('=').append(autoClose())
                .append('\n').append(Lang.t(this,"최근 실행 기록")).append(" :\n");
            List<String> rows=recentLogs();
            if(rows.isEmpty())report.append(Lang.t(this,"기록 없음"));
            else for(int i=0;i<rows.size();i++){if(i>0)report.append('\n');report.append(rows.get(i));}
            getSystemService(android.content.ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("PadLink",report.toString()));toast("진단 정보를 복사했습니다.");
        }),10);
        add(c,button(Lang.t(this,"연결 복구"),WHITE,TEAL,()->{
            if(pending||sending||HotspotService.running!=null){note("빠른 실행 처리 중입니다.");return;}
            if(bluetoothGranted()&&adapter!=null&&!adapter.isEnabled()){startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));return;}
            if(linked){openWifi();return;}
            body.removeCallbacks(reconnectTask);body.removeCallbacks(serviceReconnect);
            reconnectTries=0;queuedKey=0;manualDisconnect=false;manualSelection=false;startKeys();
        }),8);
        add(c,button(Lang.t(this,"익명 진단 공유"),INK,0xffe2f2f5,()->{
            String report="PadLink "+versionName()+" / API "+Build.VERSION.SDK_INT+
                "\nBT permission="+bluetoothGranted()+" HID="+linked+" attempts="+reconnectTries+
                "\nMonitor="+(AutoMonitor.running!=null)+" powerBlocked="+Rules.powerBlocked(this)+
                "\nNotifications="+notificationGranted()+" updatePending="+updates.available+
                "\n"+updates.prefs.getString("events210","");
            startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,report),"PadLink"));
        }),8);
        Plus.choice(this,c,"기록 보관 기간","logDays",7,new int[]{1,3,7,14,30}," d");
        LinearLayout background=card();
        text(background,"백그라운드 실행",18,INK,true,0);
        text(background,"핫스팟 단축키와 화면이 꺼진 상태에서도 연결이 유지되도록 배터리 최적화 예외와 알림 권한을 확인하세요.",13,MUTED,false,6);
        add(background,button(ignoringBattery()?"배터리 최적화 예외됨":"배터리 최적화 예외",INK,0xffe2f2f5,this::requestBatteryExemption),12);
        if(Build.VERSION.SDK_INT>=33)add(background,button(notificationGranted()?"알림 설정 열기":"알림 권한 허용",notificationGranted()?INK:TEAL,0xffe2f2f5,this::requestNotifications),8);
        text(background,"Oppo·ColorOS에서는 설정 → 앱 → 앱 관리 → PadLink → 배터리 사용량에서 백그라운드 활동 허용과 자동 실행 허용을 켜야 장시간 연결이 유지됩니다. 최근 앱 화면에서 PadLink를 잠그는 것도 도움이 됩니다.",13,MUTED,false,10);
        text(background,"Alldocube iPlay처럼 화면이 꺼질 때 블루투스가 끊기는 기기는 설정 → 동작 · 자동화에서 스마트 잠금 연결 유지(Keep-Alive)를 켜 보세요. 정상 동작하는 기기에서는 꺼 두는 것이 좋습니다.",13,MUTED,false,6);
        LinearLayout history=card();text(history,"최근 실행 기록",18,INK,true,0);
        List<String> recent=recentLogs();
        if(recent.isEmpty())text(history,"기록 없음",14,MUTED,false,8);
        else for(String row:recent)text(history,row,14,MUTED,false,8);
        add(history,button("기록 지우기",INK,0xffe2f2f5,()->{updates.prefs.edit().remove("resultTime").remove("shortcutResult").remove("events210").remove("log").apply();PadWidget.refresh(this);show(3);}),8);
        LinearLayout bt=box(true);add(c,bt,16);
        half(bt,button("블루투스 설정",INK,0xffe2f2f5,()->startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS))),0);
        half(bt,button("검색 가능 (300초)",INK,0xffe2f2f5,this::makeDiscoverable),10);
        if(!savedAddress().isEmpty()){
            LinearLayout saved=card();
            text(saved,Lang.t(this,"기억한 아이폰  ·  ").trim()+"  "+savedName(),16,INK,true,0);
            LinearLayout actions=box(true);add(saved,actions,10);
            half(actions,button("기기 변경",INK,0xffe8f1f4,this::changeDevice),0);
            half(actions,button("기억 지우기",INK,0xffe8f1f4,this::forget),8);
        }
        text(body,"가상 키보드 연결은 단축키를 보낼 준비가 됐다는 뜻입니다. 핫스팟이 켜졌는지는 아이폰에서 확인하세요.",13,FAINT,false,16);
        inspect();
    }
    void inspect(){
        body.removeCallbacks(refresh);
        if(!checking())return;
        if(active)body.postDelayed(refresh,2000);
        boolean permission=bluetoothGranted();
        try{
            boolean enabled=permission&&adapter!=null&&adapter.isEnabled();
            BluetoothDevice d=enabled?target:null;
            String name=d==null?"선택 안 됨":d.getName();
            boolean bonded=d!=null&&d.getBondState()==BluetoothDevice.BOND_BONDED;
            boolean keyboard=enabled&&registered&&hid!=null;
            int state=keyboard&&d!=null?hid.getConnectionState(d):BluetoothProfile.STATE_DISCONNECTED;
            boolean ready=state==BluetoothProfile.STATE_CONNECTED;
            boolean connecting=state==BluetoothProfile.STATE_CONNECTING;
            if(ready)linked=true;
            summary.setText(Lang.t(this,ready?"단축키 전송 준비 완료":!permission?"주변 기기 권한 필요":adapter==null?"블루투스 미지원":!enabled?"블루투스 꺼짐":hidUnsupported?"HID 장치 모드 미지원":pending?"가상 키보드 준비 중":connecting?"아이폰 연결 중":d==null?(connection.equals("핫스팟 연결됨 · 키보드 종료")?"키보드 자동 종료됨":"연결 대기 중"):"키보드 연결 끊김"));
            advice.setText(Lang.t(this,!permission?"핫스팟 탭에서 ‘아이폰 선택’을 눌러 권한을 허용하세요.":
                adapter==null?"이 기기는 블루투스를 지원하지 않습니다.":
                !enabled?"이 기기에서 블루투스를 켜세요.":
                hidUnsupported?"기기 제조사가 Bluetooth HID 장치 프로파일을 비활성화했을 수 있습니다. 다른 블루투스 키보드 앱도 같은 제한을 받습니다.":
                ready?"핫스팟 탭에서 켜기 또는 끄기를 누르세요.":
                pending||connecting?"잠시 기다려 주세요.":"핫스팟 탭에서 아이폰을 선택하세요."));
            details.setText((Lang.t(this,"주변 기기 권한")+"    ·    ")+(permission?Lang.t(this,"허용됨"):Lang.t(this,"미허용"))+
                ("\n"+Lang.t(this,"블루투스")+"    ·    ")+(!permission?Lang.t(this,"확인 불가"):enabled?Lang.t(this,"켜짐"):Lang.t(this,"사용 불가"))+
                ("\n"+Lang.t(this,"선택 기기")+"    ·    ")+(name==null?Lang.t(this,"이름 없음"):name)+
                ("\n"+Lang.t(this,"페어링")+"    ·    ")+(d==null?Lang.t(this,"확인 대기"):bonded?Lang.t(this,"완료"):Lang.t(this,"안 됨"))+
                ("\n"+Lang.t(this,"가상 키보드 등록")+"    ·    ")+(keyboard?Lang.t(this,"완료"):pending?Lang.t(this,"준비 중"):Lang.t(this,"대기"))+
                ("\n"+Lang.t(this,"가상 키보드 연결")+"    ·    ")+(ready?Lang.t(this,"연결됨"):connecting?Lang.t(this,"연결 중"):Lang.t(this,"연결 안 됨"))+
                ("\n"+Lang.t(this,"HID 장치 모드")+"    ·    ")+(hidUnsupported?Lang.t(this,"미지원"):registered?Lang.t(this,"사용 가능"):pending?Lang.t(this,"준비 중"):Lang.t(this,"확인 전"))+
                ("\n"+Lang.t(this,"배터리 최적화")+"    ·    ")+(ignoringBattery()?Lang.t(this,"예외"):Lang.t(this,"최적화 활성"))+
                ("\n"+Lang.t(this,"알림 권한")+"    ·    ")+(notificationGranted()?Lang.t(this,"허용됨"):Lang.t(this,"미허용")));
        }catch(RuntimeException e){
            summary.setText(Lang.t(this,"연결 확인 실패"));details.setText(Lang.t(this,"블루투스 상태를 읽을 수 없습니다."));advice.setText(Lang.t(this,"권한과 블루투스 설정을 확인하세요."));
        }
    }
    View shortcut(boolean on){
        int fg=dark?(on?0xff91ffeb:0xffffcc9f):(on?0xff005257:0xff843707);
        GradientDrawable surface=on?
            (dark?glass(0xff134652,0xff123f3a,22):glass(0xffa8eaff,0xffa1f7da,22)):
            (dark?glass(0xff4a3328,0xff3a2a26,22):glass(0xffffefcd,0xffffcfb9,22));
        LinearLayout tile=box(false);
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(6),dp(18),dp(6),dp(18));
        tile.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x330c5268),surface,null));
        ImageView icon=new ImageView(this);
        icon.setImageDrawable(new GlassBar.Symbol(on?0:5,fg));
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        tile.addView(icon,new LinearLayout.LayoutParams(dp(30),dp(30)));
        String title=on?"켜기":"끄기";
        String keys="Ctrl + Shift + "+(on?"1":"2");
        text(tile,title,19,fg,true,6).setGravity(Gravity.CENTER);
        text(tile,keys,13,fg,false,3).setGravity(Gravity.CENTER);
        tile.setContentDescription(Lang.t(this,"핫스팟")+" "+Lang.t(this,title)+", "+keys);
        tile.setFocusable(true);
        tile.setOnClickListener(v->{if(updates.prefs.getBoolean("haptic",false))v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);shortcutRequest(on?30:31);});
        return tile;
    }
    Dashboard dashboard; int group=0;
    TextView meter;
    final Runnable pulse=new Runnable(){
        public void run(){
            if(!resumed)return;
            reply.refresh();if(page==0&&dashboard!=null){dashboard.update();Usage.render(Home.this);}
            body.postDelayed(this,page==0&&updates.prefs.getLong("since",0)!=0?2000:10000);
        }
    };
    void controls(){
        int startIndex=body.getChildCount();dashboard=new Dashboard(this);
        LinearLayout c=card();
        boolean wide=getResources().getConfiguration().screenWidthDp>=500&&getResources().getConfiguration().fontScale<1.6f;
        LinearLayout top=box(wide);top.setGravity(Gravity.CENTER_VERTICAL);add(c,top,0);
        LinearLayout info=box(true);info.setGravity(Gravity.CENTER_VERTICAL);
        if(wide)half(top,info,0);else add(top,info,0);
        ImageView bt=new ImageView(this);bt.setImageDrawable(new GlassBar.Symbol(3,TEAL));
        bt.setScaleType(ImageView.ScaleType.FIT_CENTER);bt.setPadding(dp(10),dp(10),dp(10),dp(10));
        bt.setBackground(dark?glass(0xff173a36,0xff1c302f,22):glass(0xffceebff,0xffbaf6ec,22));
        info.addView(bt,new LinearLayout.LayoutParams(dp(44),dp(44)));
        LinearLayout copy=box(false);half(info,copy,12);
        deviceLabel=text(copy,"가상 블루투스 키보드",13,MUTED,false,0);
        status=text(copy,connection,18,INK,true,3);
        TextView choose=deviceButton=button("아이폰 선택",WHITE,INK,()->{queuedKey=0;manualSelection=linked;startKeys();});
        refreshDevice();
        if(wide){choose.setMinWidth(dp(130));top.addView(choose);}else add(top,choose,14);
        c=card();
        text(c,"핫스팟 단축키",18,INK,true,0);
        LinearLayout row=box(true);add(c,row,14);
        half(row,shortcut(true),0);half(row,shortcut(false),12);
        text(c,"단축키를 보내면 아이폰이 단축어를 실행합니다. 실제 상태는 아이폰에서 확인하세요.",13,MUTED,false,14).setGravity(Gravity.CENTER);
        View line=new View(this);
        line.setBackgroundColor(dividerColor());
        add(c,line,18);line.getLayoutParams().height=Math.max(1,dp(1));
        row=box(true);add(c,row,12);
        half(row,button("블루투스 설정",INK,0xffeff3f5,()->startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS))),0);
        half(row,button("검색 가능 (300초)",INK,0xffeff3f5,this::makeDiscoverable),10);
        add(c,button("키보드 종료",INK,0xffeff3f5,this::disconnectManually),10);
        Plus.phones(this,c);
        int usageIndex=body.getChildCount();Session.panel(this);
        int wifiIndex=body.getChildCount();wifiCard=card();refreshWifiCard();reply.panel();
        Plus.arrange(this,startIndex,usageIndex,wifiIndex);
    }
    void step(String title,String content){
        LinearLayout c=card();
        if(title.matches("[0-9]{2} +.*")){
            LinearLayout row=box(true);row.setGravity(Gravity.CENTER_VERTICAL);add(c,row,0);
            TextView number=label(title.substring(0,2),14,TEAL,true);
            number.setGravity(Gravity.CENTER);
            number.setBackground(dark?glass(0xff173a36,0xff1c302f,18):glass(0xffceebff,0xffbaf6ec,18));
            row.addView(number,new LinearLayout.LayoutParams(dp(40),dp(36)));
            half(row,label(title.substring(2).trim(),18,INK,true),12);
        }else text(c,title,18,TEAL,true,0);
        text(c,content,14,MUTED,false,10).setLineSpacing(dp(4),1);
    }
    void shortcutCode(boolean on){
        String url="https://www.icloud.com/shortcuts/"+(on?"b7cc111f6c814d4a82384d76876b9125":"1b438c12e0ba418ab6820beef6da96b5");
        String title=on?"개인용 핫스팟 켬":"개인용 핫스팟 끔";
        Sheet sheet=new Sheet(0,title,"아이폰 카메라로 스캔한 뒤 단축어를 추가하세요.");
        ImageView code=new ImageView(this);
        code.setImageResource(on?R.drawable.hotspot_on:R.drawable.hotspot_off);
        code.setContentDescription(Lang.t(this,on?"켬 QR 코드":"끔 QR 코드"));
        code.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,dp(240));
        params.topMargin=dp(12);
        sheet.content.addView(code,params);
        sheet.actions("닫기","링크 공유",()->{
            Intent send=new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,url);
            startActivity(Intent.createChooser(send,Lang.t(this,title)));
        });
        sheet.open();
    }
    void guide(){
        LinearLayout advanced=card();add(advanced,button(Lang.t(this,"아이폰 응답 설정 안내"),INK,0xffe6ecf2,()->github(Updates.REPO+"/blob/main/docs/phone.md")),0);
        LinearLayout c=card();
        text(c,"01    아이폰에 단축어 추가",18,INK,true,0);
        text(c,"안드로이드 스마트폰이나 태블릿이 가상 블루투스 키보드로 단축키를 보내면 아이폰이 단축어를 실행합니다. 아래 QR 코드를 하나씩 열어 아이폰 카메라로 스캔하세요.",14,MUTED,false,10);
        LinearLayout codes=box(true);add(c,codes,14);
        half(codes,button("켬 QR 코드",WHITE,TEAL,()->shortcutCode(true)),0);
        half(codes,button("끔 QR 코드",INK,0xffeff3f5,()->shortcutCode(false)),8);
        text(c,"두 단축어를 아이폰에서 직접 실행해 보세요. 링크가 열리지 않으면 단축어 앱에서 ‘개인용 핫스팟 설정’ 동작으로 켬과 끔을 각각 만드세요.",13,MUTED,false,12);
        step("02    전체 키보드 접근 켜기","설정 → 손쉬운 사용 → 키보드 및 입력 → 전체 키보드 접근을 켜세요. 파란 테두리가 불편하면 모양에서 자동 가리기 시간을 줄이세요.");
        step("03    두 기기 연결하기","먼저 블루투스로 페어링하세요. 핫스팟 탭에서 아이폰 선택을 누르고 주변 기기 권한을 허용한 다음 아이폰을 선택하세요. 한 번 연결하면 다음부터 켜기·끄기로 바로 연결됩니다. 설정 → 연결 확인에서 기기를 바꾸거나 기억을 지울 수 있습니다.");
        step("04    키 등록하기","아이폰 전체 키보드 접근 → 명령 → 단축어에서 ‘개인용 핫스팟 켬’을 선택하세요. 키 입력 대기 중 PadLink에서 켜기를 누르고 완료하세요. ‘개인용 핫스팟 끔’에는 끄기 버튼을 등록하세요.\n\n켜기    Ctrl + Shift + 1\n끄기    Ctrl + Shift + 2");
        step("05    인터넷 연결하기","아이폰 잠금을 풀고 먼저 시험하세요. 켜기를 누른 뒤 핫스팟 탭의 Wi-Fi 선택에서 아이폰에 연결하세요. 현재 Wi-Fi를 등록하면 다음 연결부터 키보드가 자동으로 종료됩니다. 앱을 벗어나면 키보드 연결이 해제될 수 있습니다.");
        step("06    앱을 열지 않고 사용하기","설정 → 빠른 실행에서 제어센터 타일이나 홈 화면 위젯을 추가하세요. 위젯에서는 켜기와 끄기를 따로 선택할 수 있습니다.");
        add(body,button("핫스팟으로 돌아가기",WHITE,TEAL,()->show(0)),16);
    }
    void github(String path){
        try{
            startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://github.com/"+path)));
        }catch(ActivityNotFoundException e){
            Toast.makeText(this,Lang.t(this,"링크를 열 수 있는 브라우저가 없습니다."),Toast.LENGTH_LONG).show();
        }
    }
    void updatePanel(){
        LinearLayout c=card();text(c,"PadLink   ·   "+versionName()+"   (50)",13,TEAL,true,0);
        versionInfo=text(c,updates.state,18,INK,true,8);
        downloadBar=new android.widget.ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        downloadBar.setMax(100);downloadBar.setVisibility(View.GONE);add(c,downloadBar,8);
        action=button("업데이트 설치",WHITE,TEAL,()->updates.download());add(c,action,12);
        check=button("업데이트 확인",INK,0xffe0eff4,()->updates.check(true));add(c,check,8);
        Switch toggle=toggleControl("앱을 열 때 자동 확인");
        toggle.setChecked(updates.auto());
        toggle.setOnCheckedChangeListener((v,x)->{updates.prefs.edit().putBoolean("auto",x).apply();if(x)updates.check();});
        divider(c,8);
        add(c,rowWithSwitch("앱을 열 때 자동 확인",null,toggle),8);
        Plus.toggle(this,c,"베타 업데이트 포함","beta");
        Plus.choice(this,c,"다시 알림","laterHours",6,new int[]{1,6,12,24}," h");
        LinearLayout changes=card();text(changes,"변경 내역",18,INK,true,0);
        text(changes,"3.0.0",15,TEAL,true,10);text(changes,Lang.t(this,"아이폰 응답, 자동화 조건, 월간 통계 및 암호화 백업"),14,MUTED,false,6);
        text(changes,"2.1.0",15,TEAL,true,10);text(changes,Lang.t(this,"자동화 프로필, 사용량 통계와 하단 바 설정을 추가했습니다."),14,MUTED,false,6);
        text(changes,"2.0.1",15,TEAL,true,10);text(changes,"아래로 스크롤하면 하단 바가 숨고 위로 스크롤하면 다시 나타납니다.",14,MUTED,false,6);
        text(changes,"2.0.0",15,TEAL,true,10);text(changes,"연결 상태에 맞는 동작을 첫 화면에 표시하고 자동화 설정을 세 그룹으로 나눴습니다.",14,MUTED,false,6);
        text(changes,"1.9.0",15,TEAL,true,10);text(changes,"요일별 예약, 설정 백업과 복원, Tasker·MacroDroid 연동을 추가했습니다.",14,MUTED,false,6);
        text(changes,"1.8.0",15,TEAL,true,10);text(changes,"위젯과 앱에서 연결 시간 및 예상 사용량을 확인할 수 있습니다.",14,MUTED,false,6);
        text(changes,"1.7.0",15,TEAL,true,10);text(changes,"집·회사 Wi-Fi 전환, 화면 꺼짐 종료, 자동화 일시정지와 연결 간격 설정을 추가했습니다.",14,MUTED,false,6);
        text(changes,"1.6.0",15,TEAL,true,10);text(changes,"설정 → 동작 · 자동화에서 최근 앱 목록에 PadLink를 숨길 수 있습니다.",14,MUTED,false,6);
        text(changes,"1.5.0",15,TEAL,true,10);text(changes,"화면이 꺼졌을 때 블루투스 연결을 유지하는 옵션을 추가했습니다.",14,MUTED,false,6);
        text(changes,"1.4.0",15,TEAL,true,10);text(changes,"설정 탭을 정리하고 글꼴, 스위치, 다크 모드 가독성을 개선했습니다.",14,MUTED,false,6);
        text(changes,"1.3.1",15,TEAL,true,10);text(changes,"자동화와 알림 제어, 자동 끄기 타이머, 최근 실행 기록을 추가했습니다.",13,MUTED,false,6);
        text(changes,"1.3.0",15,TEAL,true,10);text(changes,"Android 9 지원, 자동 재연결, 블루투스 검색 허용 및 연결 진단을 추가했습니다.",13,MUTED,false,6);
        text(changes,"1.2.0",15,TEAL,true,10);
        text(changes,"리퀴드 글래스와 클래식 중 하나를 선택하고 위젯 크기를 조절할 수 있습니다.",13,MUTED,false,6);
        text(changes,"1.1.1",15,TEAL,true,10);
        text(changes,"위젯에 연결·전원 아이콘을 넣고 크기에 맞춰 버튼 높이를 조절했습니다. 빠른 실행에서 위젯을 미리 볼 수 있습니다.",13,MUTED,false,6);
        text(changes,"1.1.0",15,TEAL,true,10);
        text(changes,"5개 언어와 위젯 스타일 3종, 버튼 불투명도, 햅틱, 실행 기록, 진단 정보 복사를 추가했습니다. 글꼴과 아이콘은 설정 → 테마에서 변경하세요.",13,MUTED,false,6);
        add(changes,button("릴리즈 노트 보기",INK,0xffe0eff4,()->github(Updates.REPO+"/releases")),10);
        LinearLayout links=card();
        text(links,"GitHub",18,INK,true,0);
        add(links,button("WaraGe  ·  개발자 프로필  ↗",INK,0xffd7f6ef,()->github("WaraGe")),12);
        add(links,button("PadLink  ·  프로젝트 소개  ↗",INK,0xffe0eff4,()->github(Updates.REPO+"#readme")),8);
        step("설치 안내","새 버전이 있을 때 업데이트 버튼을 누르면 앱 안에서 파일을 받아 검증합니다. 처음에는 PadLink의 ‘이 출처 허용’을 켜고 돌아오세요. 마지막 설치는 안드로이드에서 승인하세요.");
    }
    void updateStatus(){
        promptUpdate();nav.badge=updates.available;nav.invalidate();
        if(banner!=null){
            banner.setVisibility(updates.available?View.VISIBLE:View.GONE);
            banner.setText(Lang.t(this,"새 버전")+"  "+updates.version+"     "+Lang.t(this,"새 버전 보기")+"  →");
        }
        if(versionInfo!=null){
            downloadBar.setVisibility(updates.running&&updates.progress!=-1?View.VISIBLE:View.GONE);
            downloadBar.setIndeterminate(updates.progress==-2);
            if(updates.progress>=0)downloadBar.setProgress(updates.progress);
            versionInfo.setText(Lang.t(this,updates.state));check.setEnabled(!updates.running);
            action.setVisibility(updates.available?View.VISIBLE:View.GONE);
            action.setEnabled(!updates.running);action.setText(updates.ready?Lang.t(this,"설치 계속하기"):"v"+updates.version+" "+Lang.t(this,"업데이트 설치"));
        }
    }
    void note(String s){connection=s;if(status!=null)status.setText(Lang.t(this,s));if(checking()&&summary!=null)inspect();}
    public void onRequestPermissionsResult(int n,String[] p,int[] result){
        super.onRequestPermissionsResult(n,p,result);
        if(n==41){
            if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED)selectWifi();
            else toast("Wi-Fi 이름 확인에는 정확한 위치 권한이 필요합니다.");
            return;
        }
        if(n==8){
            boolean granted=Build.VERSION.SDK_INT<31||checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)==PackageManager.PERMISSION_GRANTED;
            if(granted){
                updates.prefs.edit().putBoolean("keepAlive",true).apply();
                handToKeepAlive();
            }else toast("주변 기기 권한을 허용하세요.");
            show(3);
            return;
        }
        if(n==5 && result.length>0 && result[0]==PackageManager.PERMISSION_GRANTED)startKeys();
        else if(n==5){queuedKey=0;note("주변 기기 권한을 허용하세요.");}
        else if(n==6&&checking())inspect();
        else if(n==7){if(canAdvertise())makeDiscoverable();else toast("주변 기기 권한을 허용하세요.");}
    }
    void startKeys(){
        HotspotService worker=HotspotService.running;
        if(worker!=null){
            if(!worker.waiting){queuedKey=0;note("빠른 실행 처리 중입니다.");return;}
            worker.finish("Wi-Fi 대기 종료",false);
            body.postDelayed(()->{if(active)startKeys();},450);return;
        }
        keyboardPaused=false;
        if(AutoMonitor.isKeepAlive(this)&&(borrowed||(hid==null&&!pending))){
            if(manualSelection){
                if(borrowed)closeKeys();
                manualSelection=true;
                AutoMonitor.suspendShared(this);
                body.postDelayed(this::beginDirectSelection,400);
                return;
            }else{
                if(!bluetoothGranted()){
                    requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT},5);return;
                }
                AutoMonitor.resume(this);
                if(adoptShared()){
                    refreshDevice();
                    waitingShared=false;body.removeCallbacks(sharedWaitTimeout);
                    if(linked){
                        note("가상 키보드 연결됨");setWatch(autoClose()&&!matches(savedHotspot(),currentWifi()));checkWifi();
                        if(queuedKey!=0)deliver();
                    }else{
                        waitingShared=true;note("연결 중…");AutoMonitor.nudgeShared();
                        body.removeCallbacks(sharedWaitTimeout);body.postDelayed(sharedWaitTimeout,15000);
                    }
                    return;
                }
                waitingShared=true;note("가상 키보드 준비 중…");AutoMonitor.nudgeShared();
                body.removeCallbacks(sharedWaitTimeout);body.postDelayed(sharedWaitTimeout,15000);
                return;
            }
        }
        startDirectKeys();
    }
    void beginDirectSelection(){
        if(!active)return;
        if(HotspotService.running!=null||(AutoMonitor.isKeepAlive(this)&&!manualSelection)){startKeys();return;}
        startDirectKeys();
    }
    void startDirectKeys(){
        if(!bluetoothGranted()){
            requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT},5);return;
        }
        if(adapter==null||!adapter.isEnabled()){queuedKey=0;note("블루투스를 켜세요.");return;}
        manualDisconnect=false;body.removeCallbacks(reconnectTask);
        if(registered){choose();return;}
        if(pending)return;
        pending=true;hidUnsupported=false;note("가상 키보드 준비 중…");
        boolean requested;
        try{requested=adapter.getProfileProxy(this,this,BluetoothProfile.HID_DEVICE);}
        catch(RuntimeException e){requested=false;}
        if(!requested){hidUnavailable();return;}
        body.postDelayed(()->{
            if(pending&&!registered){
                boolean bound=hid!=null;
                closeKeys();
                if(bound)note("연결 시간 초과 · 다시 선택하세요.");else hidUnavailable();
            }
        },10000);
    }
    void choose(){
        ArrayList<BluetoothDevice> devices=new ArrayList<>();
        if(adapter!=null&&bluetoothGranted()){
            try{devices.addAll(adapter.getBondedDevices());}catch(RuntimeException ignored){}
        }
        boolean picker=manualSelection;manualSelection=false;
        String address=savedAddress();
        if(!picker&&!address.isEmpty()){
            for(BluetoothDevice d:devices){
                if(address.equals(d.getAddress())){connectDevice(d);return;}
            }
            toast("저장한 아이폰이 페어링 목록에 없습니다. 다시 선택하세요.");
        }
        if(devices.isEmpty()){queuedKey=0;note("블루투스 설정에서 아이폰을 페어링하세요.");return;}
        String[] names=new String[devices.size()];
        for(int i=0;i<devices.size();i++){
            BluetoothDevice d=devices.get(i);
            String name=null;try{name=d.getName();}catch(RuntimeException ignored){}
            names[i]=name==null?d.getAddress():name;
        }
        Sheet sheet=new Sheet(3,queuedKey==0?"아이폰 선택":queuedKey==30?"선택 후 핫스팟 켜기":"선택 후 핫스팟 끄기","페어링된 기기에서 아이폰을 선택하세요.");
        for(int i=0;i<names.length;i++){
            final BluetoothDevice device=devices.get(i);
            add(sheet.content,sheet.pill(names[i],device.getAddress().equals(savedAddress()),()->{
                sheet.dismiss();connectDevice(device);
            }),i==0?18:8);
        }
        sheet.setOnCancelListener(d->{
            queuedKey=0;
            if(AutoMonitor.isKeepAlive(Home.this))handToKeepAlive();
        });
        sheet.actions("취소",null,null);sheet.open();
    }
    static final byte[] DESCRIPTOR={5,1,9,6,(byte)161,1,(byte)133,1,5,7,25,(byte)224,41,(byte)231,21,0,37,1,117,1,(byte)149,8,(byte)129,2,(byte)149,1,117,8,(byte)129,1,(byte)149,6,117,8,21,0,37,101,5,7,25,0,41,101,(byte)129,0,(byte)192};
    public void onServiceConnected(int id,BluetoothProfile profile){
        if(!active||!pending){
            if(adapter!=null)try{adapter.closeProfileProxy(id,profile);}catch(RuntimeException ignored){}
            return;
        }
        hid=(BluetoothHidDevice)profile;
        BluetoothHidDeviceAppSdpSettings info=new BluetoothHidDeviceAppSdpSettings("PadLink","Shortcut keypad","PadLink",(byte)64,DESCRIPTOR);
        if(!hid.registerApp(info,null,null,getMainExecutor(),new BluetoothHidDevice.Callback(){
            public void onAppStatusChanged(BluetoothDevice d,boolean ok){
                if(profile!=hid)return;
                pending=false;registered=ok;
                if(ok&&active)choose();else{closeKeys();note("키보드 등록이 해제됐습니다.");}
            }
            public void onConnectionStateChanged(BluetoothDevice d,int state){
                if(profile!=hid||!d.equals(target))return;
                boolean was=linked;
                linked=state==BluetoothProfile.STATE_CONNECTED;
                if(linked){attempt++;reconnectTries=0;body.removeCallbacks(reconnectTask);rememberConnected();}
                boolean reconnecting=false;
                if(state==BluetoothProfile.STATE_DISCONNECTED){
                    queuedKey=0;attempt++;
                    if(was&&autoReconnect()&&!manualDisconnect&&active&&registered&&hid!=null&&!savedAddress().isEmpty()){
                        reconnecting=true;scheduleReconnect("연결이 끊겨 자동 재연결을 시도합니다.");
                    }
                }
                refreshDevice();
                if(linked)setWatch(autoClose()&&!matches(savedHotspot(),currentWifi()));
                if(linked&&queuedKey==0)body.post(wifiCheck);
                if(linked&&queuedKey!=0){deliver();return;}
                if(!reconnecting)note(linked?"가상 키보드 연결됨":state==BluetoothProfile.STATE_CONNECTING?"연결 중…":"아이폰을 다시 선택하세요.");
            }
        })){closeKeys();note("키보드 등록 실패 · 다른 키보드 앱을 확인하세요.");}
    }
    public void onServiceDisconnected(int id){
        boolean wasPending=pending;
        hid=null;closeKeys();
        if(wasPending)hidUnavailable();
    }
    void send(int key){
        queuedKey=0;
        final BluetoothHidDevice h=hid;final BluetoothDevice d=target;
        if(h==null||d==null||!linked){note("아이폰을 먼저 선택하세요.");return;}
        if(sending)return;
        setWatch(false);sending=true;
        HotspotService.sendingGesture=true;
        final boolean twice=updates.prefs.getBoolean("doubleSend",false);
        keys.execute(()->{
            boolean ok=false;
            try{
                ok=HotspotService.gesture(h,d,key);
                for(int j=1;ok&&twice&&j<updates.prefs.getInt("repeat",2);j++){SystemClock.sleep(800);ok=HotspotService.gesture(h,d,key);}
            }catch(RuntimeException e){ok=false;}
            finally{
                try{ok&=h.sendReport(d,1,new byte[8]);}catch(RuntimeException e){ok=false;}
                HotspotService.sendingGesture=false;
                final boolean sent=ok;sending=false;
                runOnUiThread(()->{
                    if(h!=hid||!d.equals(target))return;
                    note(sent?(key==30?"켜기 단축키 전송됨":"끄기 단축키 전송됨"):"전송 실패 · 다시 연결하세요.");
                    if(sent)HotspotService.sent(this,key);else HotspotService.result(this,"단축키 전송 실패");
                    setWatch(sent&&key==30);
                    if(watching&&autoClose()&&!wifiAccess())toast("자동 종료를 위해 위치 권한과 위치 기능을 확인하세요.");
                    checkWifi();
                });
            }
        });
    }
    boolean adoptShared(){
        BluetoothHidDevice shared=AutoMonitor.sharedHid();
        BluetoothDevice sharedPhone=AutoMonitor.sharedPhone();
        if(shared==null||sharedPhone==null)return false;
        if(hid!=null&&hid!=shared)return false;
        hid=shared;target=sharedPhone;registered=true;pending=false;borrowed=true;hidUnsupported=false;
        linked=AutoMonitor.sharedConnected();
        refreshDevice();
        return true;
    }
    void adoptIfPossible(){
        if(!AutoMonitor.isKeepAlive(this)||hid!=null||pending||sending||manualSelection)return;
        if(adoptShared()){
            if(linked){note("가상 키보드 연결됨");setWatch(autoClose()&&!matches(savedHotspot(),currentWifi()));body.post(wifiCheck);}
            else note("연결이 끊겨 자동 재연결을 시도합니다.");
            if(checking()&&summary!=null)inspect();
        }
    }
    void onKeepAliveState(boolean connected){
        if(!AutoMonitor.isKeepAlive(this)||manualSelection)return;
        if(hid==null||(borrowed&&hid!=AutoMonitor.sharedHid())){
            if(AutoMonitor.sharedHid()==null){
                if(borrowed)closeKeys();
                return;
            }
            if(!adoptShared())return;
        }
        if(!borrowed)return;
        linked=connected;refreshDevice();
        if(connected){
            waitingShared=false;body.removeCallbacks(sharedWaitTimeout);
            note("가상 키보드 연결됨");
            if(queuedKey!=0){deliver();return;}
            setWatch(autoClose()&&!matches(savedHotspot(),currentWifi()));checkWifi();
        }else{
            setWatch(false);body.removeCallbacks(wifiCheck);
            note("연결이 끊겨 자동 재연결을 시도합니다.");
        }
    }
    void onSharedReleased(BluetoothHidDevice old){
        if(borrowed&&(hid==old||hid==null))closeKeys();
    }
    void closeKeys(){
        attempt++;queuedKey=0;manualSelection=false;
        body.removeCallbacks(reconnectTask);
        setWatch(false);body.removeCallbacks(wifiCheck);
        waitingShared=false;body.removeCallbacks(sharedWaitTimeout);
        BluetoothHidDevice old=hid;
        boolean shared=borrowed;
        hid=null;target=null;pending=registered=linked=false;borrowed=false;
        if(old!=null&&!shared){
            try{old.unregisterApp();}catch(RuntimeException ignored){}
            try{adapter.closeProfileProxy(BluetoothProfile.HID_DEVICE,old);}catch(RuntimeException ignored){}
        }
        refreshDevice();note("아이폰을 연결하세요");
    }
    protected void onStart(){super.onStart();active=true;if(checking())inspect();HotspotService.home=new java.lang.ref.WeakReference<>(this);adoptIfPossible();}
    protected void onResume(){super.onResume();nav.resetDock();resumed=true;reply.refresh();Session.HomeRef=new java.lang.ref.WeakReference<>(this);body.removeCallbacks(pulse);body.post(pulse);Recents.applySaved(this);refreshWifiCard();checkWifi();adoptIfPossible();updates.resumed();promptUpdate();}
    protected void onPause(){resumed=false;reply.stop();super.onPause();}
    protected void onStop(){
        Recents.applySaved(this);
        if(HotspotService.home.get()==this)HotspotService.home.clear();
        active=false;queuedKey=0;
        body.removeCallbacks(refresh);body.removeCallbacks(reconnectTask);body.removeCallbacks(serviceReconnect);body.removeCallbacks(sharedWaitTimeout);body.removeCallbacks(keepHandover);
        closeKeys();
        if(AutoMonitor.keepAliveEnabled(updates.prefs,keyboardPaused))AutoMonitor.reload(this);
        super.onStop();
    }
    protected void onDestroy(){
        if(prompt!=null)prompt.dismiss();
        if(previewFile!=null)previewFile.delete();
        body.removeCallbacks(refresh);body.removeCallbacks(reconnectTask);body.removeCallbacks(serviceReconnect);body.removeCallbacks(sharedWaitTimeout);body.removeCallbacks(keepHandover);
        body.removeCallbacks(pulse);keys.shutdown();super.onDestroy();
    }
}
