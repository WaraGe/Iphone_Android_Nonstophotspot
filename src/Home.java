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
import java.util.concurrent.*;

public final class Home extends Activity implements BluetoothProfile.ServiceListener {
    static final int INK=0xff132f48,MUTED=0xff486079,TEAL=0xff006b62,WHITE=0xffffffff;
    static final String[] TABS={"핫스팟","사용법","업데이트"};
    LinearLayout body;
    GlassBar nav;
    ScrollView scroll;
    TextView status,banner,versionInfo,action,check;
    Updates updates;
    int page;
    String connection="아이폰을 연결하세요";
    BluetoothAdapter adapter;
    BluetoothHidDevice hid;
    BluetoothDevice target;
    boolean active,registered,pending,linked;
    volatile boolean sending;
    final ExecutorService keys=Executors.newSingleThreadExecutor();
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    GradientDrawable glass(int a,int b,int radius){
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{a,b});
        d.setCornerRadius(dp(radius));d.setStroke(dp(1),0xafffffff);return d;
    }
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
        TextView t=new TextView(this);t.setText(s);t.setTextColor(color);t.setTextSize(size);
        t.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));
        t.setLineSpacing(dp(2),1);return t;
    }
    TextView text(LinearLayout l,String s,int size,int c,boolean bold,int margin){
        TextView v=label(s,size,c,bold);add(l,v,margin);return v;
    }
    TextView button(String s,int color,int bg,Runnable click){
        TextView t=label(s,15,color,true);t.setGravity(Gravity.CENTER);t.setMinHeight(dp(50));
        t.setPadding(dp(6),dp(10),dp(6),dp(10));
        int end=bg==TEAL?0xff008476:bg==INK?0xff264968:0x80ffffff;
        t.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x3343acaa),glass(bg,end,18),null));
        t.setFocusable(true);t.setOnClickListener(v->click.run());return t;
    }
    LinearLayout card(){
        LinearLayout c=box(false);c.setBackground(glass(0xf5ffffff,0xaaffffff,24));c.setPadding(dp(20),dp(18),dp(20),dp(18));
        add(body,c,14);return c;
    }
    @Override public void onCreate(Bundle b){
        super.onCreate(b);updates=new Updates(this);
        adapter=getSystemService(BluetoothManager.class).getAdapter();
        getWindow().setDecorFitsSystemWindows(false);
        FrameLayout root=new FrameLayout(this);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xffbcece0,0xffeaf4fa,0xffcedaf7}));
        root.setOnApplyWindowInsetsListener((v,insets)->{
            Insets i=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            v.setPadding(i.left+dp(16),i.top+dp(6),i.right+dp(16),i.bottom+dp(10));return insets;
        });
        
        scroll=new ScrollView(this);scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{0xffbcece0,0xffeaf4fa,0xffcedaf7}));
        body=box(false);body.setPadding(dp(2),dp(8),dp(2),dp(126));scroll.addView(body);
        nav=new GlassBar(this,scroll);
        root.addView(scroll,new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER_HORIZONTAL));
        FrameLayout.LayoutParams dock=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
        dock.bottomMargin=dp(6);root.addView(nav,dock);
        nav.addOnLayoutChangeListener((v,l,t,r,bottom,ol,ot,or,ob)->{
            int gap=bottom-t+dp(32);
            if(body.getPaddingBottom()!=gap)body.setPadding(dp(2),dp(8),dp(2),gap);
        });
        root.addOnLayoutChangeListener((v,l,t,r,bt,ol,ot,or,ob)->{
            int available=r-l-v.getPaddingLeft()-v.getPaddingRight();
            for(View item:new View[]{scroll,nav}){
                int width=item==nav?Math.min(dp(462),available-dp(12)):Math.min(dp(660),available);
                if(width<=0||item.getLayoutParams().width==width)continue;
                ViewGroup.LayoutParams p=item.getLayoutParams();p.width=width;item.setLayoutParams(p);
            }
        });
        setContentView(root);show(b==null?0:b.getInt("page",0));
        root.post(()->{ WindowInsetsController bars=root.getWindowInsetsController(); if(bars!=null)bars.setSystemBarsAppearance(24,24); });
        if(updates.auto())updates.check();
    }
    protected void onSaveInstanceState(Bundle out){out.putInt("page",page);super.onSaveInstanceState(out);}
    void show(int index){
        page=index;nav.removeAllViews();body.removeAllViews();status=null;banner=null;versionInfo=null;
        for(int i=0;i<3;i++){
            final int id=i;
            int color=i==page?0xff003f46:INK;
            TextView tab=label(TABS[i],13,color,i==page);
            GlassBar.Symbol symbol=new GlassBar.Symbol(i,color);
            symbol.setBounds(0,0,dp(22),dp(22));
            tab.setCompoundDrawables(null,symbol,null,null);tab.setCompoundDrawablePadding(dp(3));
            tab.setGravity(Gravity.CENTER);tab.setPadding(0,dp(7),0,dp(7));tab.setMinHeight(dp(56));
            tab.setSelected(i==page);tab.setFocusable(true);tab.setOnClickListener(v->show(id));half(nav,tab,0);
        }
        nav.select(index);
        LinearLayout header=box(true);header.setGravity(Gravity.CENTER_VERTICAL);add(body,header,4);
        half(header,label("PadLink   /   0.4",16,TEAL,true),0);
        if(page==0)header.addView(button("   사용법  ↗   ",INK,0xceffffff,()->show(1)));
        text(body,new String[]{"아이폰 핫스팟","처음 연결하기","앱 업데이트"}[page],29,INK,true,12);
        if(page!=2){banner=button("새 버전 보기",WHITE,TEAL,()->show(2));add(body,banner,10);}
        if(page==0)controls();else if(page==1)guide();else updatePanel();
        updateStatus();scroll.scrollTo(0,0);nav.post(nav::invalidate);
    }
    void controls(){
        LinearLayout c=card();
        text(c,"BLUETOOTH   /   키보드",12,TEAL,true,0);
        status=text(c,connection,19,INK,true,6);
        add(c,button("아이폰 선택",WHITE,INK,this::startKeys),16);
        LinearLayout row=box(true);add(c,row,8);
        half(row,button("블루투스 설정",INK,0xffe2f2f5,()->startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS))),0);
        half(row,button("키보드 종료",INK,0xffe2f2f5,this::closeKeys),8);
        c=card();text(c,"HOTSPOT   /   단축키",12,TEAL,true,0);
        row=box(true);add(c,row,12);
        half(row,button("켜기\nCtrl + Shift + 1",WHITE,TEAL,()->send(30)),0);
        half(row,button("끄기\nCtrl + Shift + 2",WHITE,INK,()->send(31)),10);
        text(c,"단축키 전송 후 아이폰에서 핫스팟 상태를 확인하세요.",14,MUTED,false,14);
        text(body,"  처음이라면 사용법에서 아이폰 단축키를 먼저 등록하세요.",14,MUTED,false,16);
    }
    void step(String title,String content){
        LinearLayout c=card();text(c,title,18,TEAL,true,0);text(c,content,15,INK,false,9);
    }
    void guide(){
        step("01    아이폰 단축어 두 개 만들기","단축어 앱에서 +를 누르고 ‘개인용 핫스팟 설정’을 검색하세요. 켬과 끔을 각각 저장하고 직접 실행해 확인하세요.");
        step("02    전체 키보드 접근 켜기","설정 → 손쉬운 사용 → 키보드 및 입력 → 전체 키보드 접근을 켜세요. 파란 테두리가 불편하면 모양에서 자동 가리기 시간을 줄이세요.");
        step("03    두 기기 연결하기","먼저 블루투스로 페어링하세요. 핫스팟 탭에서 아이폰 선택을 누르고 주변 기기 권한을 허용한 다음 아이폰을 선택하세요. 기존 페어링은 유지하세요.");
        step("04    키 등록하기","아이폰 전체 키보드 접근 → 명령 → 단축어에서 켬을 선택하세요. 키 입력 대기 중 패드에서 켜기를 누르고 완료하세요. 끔도 같은 방식입니다.\n\n켜기    Ctrl + Shift + 1\n끄기    Ctrl + Shift + 2");
        step("05    인터넷 연결하기","아이폰 잠금을 풀고 먼저 시험하세요. 켜기를 누른 뒤 패드 Wi-Fi 목록에서 아이폰을 선택하세요. 앱을 벗어나면 키보드 연결이 해제될 수 있습니다.");
        add(body,button("핫스팟으로 돌아가기",WHITE,TEAL,()->show(0)),16);
    }
    void github(String path){
        try{
            startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://github.com/"+path)));
        }catch(ActivityNotFoundException e){
            Toast.makeText(this,"링크를 열 수 있는 브라우저가 없습니다.",Toast.LENGTH_LONG).show();
        }
    }
    void updatePanel(){
        LinearLayout c=card();text(c,"설치 버전   0.4",14,TEAL,true,0);
        versionInfo=text(c,updates.state,18,INK,true,8);
        action=button("업데이트 설치",WHITE,TEAL,()->updates.download());add(c,action,12);
        check=button("업데이트 확인",INK,0xffe0eff4,()->updates.check());add(c,check,8);
        Switch toggle=new Switch(this);toggle.setText("앱을 열 때 자동 확인");toggle.setTextColor(INK);
        toggle.setChecked(updates.auto());toggle.setMinHeight(dp(48));
        toggle.setOnCheckedChangeListener((v,x)->updates.prefs.edit().putBoolean("auto",x).apply());add(c,toggle,12);
        LinearLayout links=card();
        text(links,"GitHub",19,INK,true,0);
        add(links,button("WaraGe  ·  개발자 프로필  ↗",INK,0xffd7f6ef,()->github("WaraGe")),12);
        add(links,button("PadLink  ·  프로젝트 소개  ↗",INK,0xffe0eff4,()->github(Updates.REPO+"#readme")),8);
        step("설치 안내","새 버전이 있을 때 업데이트 버튼을 누르면 앱 안에서 파일을 받아 검증합니다. 처음에는 PadLink의 ‘이 출처 허용’을 켜고 돌아오세요. 마지막 설치는 안드로이드에서 승인하세요.");
    }
    void updateStatus(){
        nav.invalidate();
        if(banner!=null){
            banner.setVisibility(updates.available?View.VISIBLE:View.GONE);
            banner.setText("새 버전  "+updates.version+"     업데이트 보기  →");
        }
        if(versionInfo!=null){
            versionInfo.setText(updates.state);check.setEnabled(!updates.running);
            action.setVisibility(updates.available?View.VISIBLE:View.GONE);
            action.setEnabled(!updates.running);action.setText(updates.ready?"설치 계속하기":"v"+updates.version+" 업데이트 설치");
        }
    }
    void note(String s){connection=s;if(status!=null)status.setText(s);}
    public void onRequestPermissionsResult(int n,String[] p,int[] result){
        super.onRequestPermissionsResult(n,p,result);
        if(n==5 && result.length>0 && result[0]==PackageManager.PERMISSION_GRANTED)startKeys();
        else note("주변 기기 권한을 허용하세요.");
    }
    void startKeys(){
        if(checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT},5);return;
        }
        if(adapter==null||!adapter.isEnabled()){note("블루투스를 켜세요.");return;}
        if(registered){choose();return;}
        if(pending)return;
        pending=true;note("키보드 준비 중…");
        if(!adapter.getProfileProxy(this,this,BluetoothProfile.HID_DEVICE)){pending=false;note("HID 장치 모드를 사용할 수 없습니다.");}
        body.postDelayed(()->{if(pending&&!registered){closeKeys();note("연결 시간 초과 · 다시 선택하세요.");}},10000);
    }
    void choose(){
        ArrayList<BluetoothDevice> devices=new ArrayList<>(adapter.getBondedDevices());
        if(devices.isEmpty()){note("블루투스 설정에서 아이폰을 페어링하세요.");return;}
        String[] names=new String[devices.size()];
        for(int i=0;i<devices.size();i++){
            BluetoothDevice d=devices.get(i);
            names[i]=d.getName()==null?d.getAddress():d.getName();
        }
        new AlertDialog.Builder(this).setTitle("아이폰 선택").setItems(names,(dialog,i)->{
            if(hid==null)return;
            target=devices.get(i);
            linked=hid.getConnectionState(target)==BluetoothProfile.STATE_CONNECTED;
            note(linked?"키보드 연결됨":hid.connect(target)?"아이폰 연결 중…":"연결 요청 실패");
        }).setNegativeButton("취소",null).show();
    }
    static final byte[] DESCRIPTOR={5,1,9,6,(byte)161,1,(byte)133,1,5,7,25,(byte)224,41,(byte)231,21,0,37,1,117,1,(byte)149,8,(byte)129,2,(byte)149,1,117,8,(byte)129,1,(byte)149,6,117,8,21,0,37,101,5,7,25,0,41,101,(byte)129,0,(byte)192};
    public void onServiceConnected(int id,BluetoothProfile profile){
        if(!active||!pending){adapter.closeProfileProxy(id,profile);return;}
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
                linked=state==BluetoothProfile.STATE_CONNECTED;
                note(linked?"키보드 연결됨":state==BluetoothProfile.STATE_CONNECTING?"연결 중…":"아이폰을 다시 선택하세요.");
            }
        })){closeKeys();note("키보드 등록 실패 · 다른 키보드 앱을 확인하세요.");}
    }
    public void onServiceDisconnected(int id){hid=null;closeKeys();}
    void send(int key){
        final BluetoothHidDevice h=hid;final BluetoothDevice d=target;
        if(h==null||d==null||!linked){note("아이폰을 먼저 선택하세요.");return;}
        if(sending)return;
        sending=true;
        keys.execute(()->{
            boolean ok=false;
            try{
                byte[] mod={3,0,0,0,0,0,0,0};
                if(!h.sendReport(d,1,mod))return;
                SystemClock.sleep(40);
                ok=h.sendReport(d,1,new byte[]{3,0,(byte)key,0,0,0,0,0});
                SystemClock.sleep(85);ok&=h.sendReport(d,1,mod);SystemClock.sleep(35);
            }catch(RuntimeException e){ok=false;}
            finally{
                try{ok&=h.sendReport(d,1,new byte[8]);}catch(RuntimeException e){ok=false;}
                final boolean sent=ok;sending=false;
                runOnUiThread(()->{if(h==hid&&d.equals(target))note(sent?(key==30?"켜기 단축키 전송됨":"끄기 단축키 전송됨"):"전송 실패 · 다시 연결하세요.");});
            }
        });
    }
    void closeKeys(){
        BluetoothHidDevice old=hid;hid=null;target=null;pending=registered=linked=false;
        if(old!=null){
            try{old.unregisterApp();}catch(RuntimeException ignored){}
            adapter.closeProfileProxy(BluetoothProfile.HID_DEVICE,old);
        }
        note("아이폰을 연결하세요");
    }
    protected void onStart(){super.onStart();active=true;}
    protected void onResume(){super.onResume();updates.resumed();}
    protected void onStop(){active=false;closeKeys();super.onStop();}
    protected void onDestroy(){keys.shutdown();super.onDestroy();}
}
