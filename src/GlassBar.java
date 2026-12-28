package com.ukbuild.padlink;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.Build;
import android.view.*;
import android.view.animation.PathInterpolator;
import android.widget.*;

/** Captures only the strip behind the floating bar. The labels stay outside the effect. */
final class GlassBar extends LinearLayout {
    private final ScrollView source;
    private final float unit;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private RenderNode backdrop;
    private final RectF bounds=new RectF(),lens=new RectF();
    private final Path clip=new Path();
    private RuntimeShader optics;
    boolean dark,badge;
    private float index=-1,stretch,grab;
    private float startY;
    private boolean tracking;
    private ValueAnimator pulse;
    private final RectF line=new RectF();
    private final Paint shine=new Paint(Paint.ANTI_ALIAS_FLAG);
    private ValueAnimator motion;
    private final int margin;
    private static final String SHADER=
        "uniform shader image; uniform float2 extent; uniform float pad; uniform float center;"+
        "half4 main(float2 xy){"+
        "float2 p=xy-float2(pad); float2 q=p-extent*0.5; float r=extent.y*0.5;"+
        "float2 n=q-float2(clamp(q.x,-extent.x*0.5+r,extent.x*0.5-r),0.0);"+
        "float edge=smoothstep(0.40,1.0,length(n)/r);"+
        "float2 k=float2(p.x-center,q.y)/float2(extent.x/8.0,r);"+
        "float dome=1.0-smoothstep(0.2,1.0,length(k));"+
        "float2 uv=xy-n*edge*0.39-k*dome*r*0.32;"+
        "half3 rgb=image.eval(uv).rgb;"+
        ""+
        "rgb+=half3(0.09,0.09,0.09)*half(edge*max(0.0,-q.y/r));"+
        "return half4(rgb,1.0);}";
    GlassBar(Context context,ScrollView source){
        super(context);this.source=source;unit=getResources().getDisplayMetrics().density;
        margin=Math.round(14*unit);
        setWillNotDraw(false);setLayoutDirection(LAYOUT_DIRECTION_LTR);setOrientation(HORIZONTAL);
        int inset=Math.round(4*unit);setPadding(inset,inset,inset,inset);
        setOutlineProvider(new ViewOutlineProvider(){
            public void getOutline(View v,Outline o){o.setRoundRect(0,0,v.getWidth(),v.getHeight(),v.getHeight()/2f);}
        });
        if(source==null){
            dark=((Home)context).dark;
            current=-1;
            return;
        }
        setElevation(6*unit);setOutlineSpotShadowColor(0xff111111);
        setOutlineAmbientShadowColor(0xff151515);
        if(Build.VERSION.SDK_INT>=31){
            try{backdrop=new RenderNode("PadLink backdrop");}
            catch(RuntimeException|LinkageError e){backdrop=null;}
        }
        if(Build.VERSION.SDK_INT>=33){
            try{optics=new RuntimeShader(SHADER);}
            catch(IllegalArgumentException|LinkageError e){android.util.Log.w("PadLink","Using blur-only fallback",e);}
        }
        source.setOnScrollChangeListener((v,x,y,oldX,oldY)->{
            if(!Smart.p(getContext()).getBoolean("autoDock",true)||y<=0 || !source.canScrollVertically(-1)) resetDock();
            else if(!tracking && !dragging && !touchExploration()){
                int delta=y-oldY;
                if((travel>0 && delta<0)||(travel<0 && delta>0)) travel=0;
                travel+=delta;
                if(!hidden && travel>=Smart.p(getContext()).getInt("threshold",16)*unit) slide(true);
                else if(hidden && travel<=-6*unit) slide(false);
            }else resetDock();
            if(getVisibility()==VISIBLE) invalidate();
        });
        source.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->invalidate());
    }
    private int travel;
    private boolean hidden;
    private boolean touchExploration(){
        android.view.accessibility.AccessibilityManager a=getContext().getSystemService(android.view.accessibility.AccessibilityManager.class);
        return a!=null && a.isTouchExplorationEnabled();
    }
    void resetDock(){
        travel=0;
        if(hidden) slide(false);
    }
    private int duration(){return Smart.p(getContext()).getInt("dockMs",200);}
    private boolean moving(){return ValueAnimator.areAnimatorsEnabled() && duration()>0;}
    private void slide(boolean hide){
        hidden=hide;
        travel=0;
        animate().cancel();
        setVisibility(VISIBLE);
        float offset=((View)getParent()).getHeight()-getTop()+margin;
        if(!moving()){
            setTranslationY(hide?offset:0);setVisibility(hide?INVISIBLE:VISIBLE);return;
        }
        animate().translationY(hide?offset:0).setDuration(duration())
            .setInterpolator(new PathInterpolator(.2f,0f,0f,1f))
            .setUpdateListener(a->invalidate())
            .withEndAction(()->{if(hidden)setVisibility(INVISIBLE);}).start();
    }
    private final android.animation.ArgbEvaluator colors=new android.animation.ArgbEvaluator();
    private int current;
    private float startX;
    private boolean dragging;
    // A menu uses the same lens and gestures without capturing its own parent.
    private String rowId;
    static GlassBar menu(Home h,LinearLayout parent,int top,String id){
        GlassBar bar=new GlassBar(h,null);
        bar.rowId=id;
        h.add(parent,bar,top);
        return bar;
    }
    private void remember(){
        Home h=(Home)getContext();
        h.lastRow=rowId;h.lastLens=index;
    }
    @Override protected void onAttachedToWindow(){
        super.onAttachedToWindow();
        Home h=(Home)getContext();
        if(rowId!=null && rowId.equals(h.lastRow)){
            float from=h.lastLens;h.lastRow=null;
            post(()->{if(isAttachedToWindow())continueFrom(from);});
        }
    }
    void option(TextView tab,boolean selected){
        tab.setBackground(null);
        tab.setGravity(Gravity.CENTER);
        tab.setMaxLines(2);
        tab.setMinHeight(((Home)getContext()).dp(48));
        tab.setPadding((int)(5*unit),0,(int)(5*unit),0);
        tab.setHorizontallyScrolling(false);
        tab.setAutoSizeTextTypeUniformWithConfiguration(10,14,1,android.util.TypedValue.COMPLEX_UNIT_SP);
        tab.setSelected(selected);
        tab.setFocusable(true);
        if(selected)index=current=getChildCount();
        addView(tab,new LinearLayout.LayoutParams(0,-2,1));
    }
    private float position(float x){
        float width=Math.max(1,(getWidth()-2f*getPaddingLeft())/getChildCount());
        return Math.max(0,Math.min(getChildCount()-1,(x-getPaddingLeft())/width-.5f));
    }
    private void lift(float to){
        if(pulse!=null)pulse.cancel();
        if(!moving()){grab=0;invalidate();return;}
        pulse=ValueAnimator.ofFloat(grab,to);
        pulse.setDuration(to>0?110:190);
        pulse.addUpdateListener(a->{grab=(float)a.getAnimatedValue();invalidate();});
        pulse.start();
    }
    private void release(){
        tracking=dragging=false;
        lift(0);
        if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);
    }
    @Override public boolean dispatchTouchEvent(MotionEvent e){
        int action=e.getActionMasked();
        if(action==MotionEvent.ACTION_DOWN && !touchExploration() && getChildCount()>1){
            startX=e.getX();startY=e.getY();tracking=true;
            if(Math.round(position(startX))==current)lift(1);
        }
        if(action==MotionEvent.ACTION_CANCEL || action==MotionEvent.ACTION_POINTER_DOWN){
            if(tracking){boolean restore=dragging;release();if(restore)select(current);}
        }else if(action==MotionEvent.ACTION_UP && tracking && !dragging){
            if(source==null && Math.round(position(startX))!=current)remember();
            release();
        }
        return super.dispatchTouchEvent(e);
    }
    @Override public boolean onInterceptTouchEvent(MotionEvent e){
        if(!tracking || e.getActionMasked()!=MotionEvent.ACTION_MOVE)return false;
        float dx=Math.abs(e.getX()-startX),dy=Math.abs(e.getY()-startY);
        int slop=ViewConfiguration.get(getContext()).getScaledTouchSlop();
        if(dy>slop && dy>dx){release();return false;}
        if(dx<=slop)return false;
        getParent().requestDisallowInterceptTouchEvent(true);
        if(motion!=null)motion.cancel();
        dragging=true;index=position(e.getX());stretch=0;lift(1);invalidate();
        return true;
    }
    @Override public boolean onTouchEvent(MotionEvent e){
        if(!dragging)return super.onTouchEvent(e);
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_MOVE:
                index=position(e.getX());invalidate();break;
            case MotionEvent.ACTION_UP:
                int next=Math.round(position(e.getX()));
                if(source==null && next!=current)remember();
                release();
                if(next==current || !getChildAt(next).performClick())select(current);
                break;
        }
        return true;
    }
    // Rebuilt menus retain the finger's last position for the settling animation.
    private void continueFrom(float from){
        if(from>=0 && current>=0 && from<getChildCount()){
            index=from;select(current);
        }
    }

    void select(int target){
        current=target;
        if(motion!=null)motion.cancel();
        if(index<0||target<0||index==target||!moving()){
            index=target;stretch=0;invalidate();return;
        }
        float from=index;
        motion=ValueAnimator.ofFloat(0f,1f);
        motion.setDuration(duration());
        motion.setInterpolator(new android.view.animation.OvershootInterpolator(.95f));
        motion.addUpdateListener(a->{
            float f=(float)a.getAnimatedValue();
            index=Math.max(0,Math.min(getChildCount()-1,from+(target-from)*f));
            stretch=(float)Math.sin(Math.PI*Math.min(1,f));invalidate();
        });
        motion.start();
    }
    @Override protected void onDetachedFromWindow(){
        if(motion!=null)motion.cancel();
        if(pulse!=null)pulse.cancel();
        tracking=dragging=false;grab=stretch=0;index=current;
        super.onDetachedFromWindow();
    }
    @Override protected void dispatchDraw(Canvas c){
        Home h=(Home)getContext();
        float power=moving()?Math.max(grab,stretch):0;
        for(int i=0;i<getChildCount();i++){
            View v=getChildAt(i);
            float proximity=index<0?0:Math.max(0,1-Math.abs(index-i));
            float wave=proximity*proximity*(3-2*proximity);

            float scale=1+wave*(source==null?.032f:.09f)*power;
            v.setScaleX(scale);v.setScaleY(scale);
            v.setTranslationY(-wave*power*unit*1.5f);
            int tint=(int)colors.evaluate(wave,h.MUTED,h.TEAL);
            if(v instanceof TextView){
                TextView t=(TextView)v;
                if(t.getCurrentTextColor()!=tint)t.setTextColor(tint);
                Drawable icon=t.getCompoundDrawables()[1];
                if(icon instanceof Symbol)((Symbol)icon).p.setColor(tint);
            }
        }
        super.dispatchDraw(c);
    }
    @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){
        super.onSizeChanged(w,h,oldW,oldH);
        bounds.set(0,0,w,h);
        baseTint=null;
        line.set(bounds);line.inset(unit,unit);
        shine.setShader(new LinearGradient(0,0,0,Math.max(1,h),new int[]{0x70ffffff,0x06ffffff,0x00ffffff,0x21ffffff},null,Shader.TileMode.CLAMP));clip.reset();clip.addRoundRect(bounds,h/2f,h/2f,Path.Direction.CW);
        if(backdrop!=null)backdrop.setPosition(0,0,w+2*margin,h+2*margin);
        if(optics!=null){optics.setFloatUniform("extent",(float)w,(float)h);optics.setFloatUniform("pad",(float)margin);}
        invalidateOutline();
    }
    private Shader baseTint,lensTint,edgeTint;
    private boolean tintDark;
    private void palette(int w,int h){
        tintDark=dark;
        int[] base=source==null
            ?(dark?new int[]{0xff272727,0xff1e1e1e}:new int[]{0xffededed,0xffe6e6e6})
            :(dark?new int[]{0xe3202020,0xda111111}:new int[]{0xeaffffff,0xd9f0f0f0});
        baseTint=new LinearGradient(0,0,w,h,base,null,Shader.TileMode.CLAMP);
        lensTint=new LinearGradient(0,0,0,h,dark?new int[]{0xff555555,0xff363636}:
            new int[]{0xffffffff,0xfffafafa},null,Shader.TileMode.CLAMP);
        edgeTint=new LinearGradient(0,0,0,h,dark?new int[]{0x88ffffff,0x19ffffff,0x08ffffff,0x35ffffff}:
            new int[]{0xffffffff,0x55ffffff,0x23000000,0xe6ffffff},null,Shader.TileMode.CLAMP);
    }
    private void layer(Canvas c,RectF rect,Shader shader,float thickness){
        paint.setStyle(thickness==0?Paint.Style.FILL:Paint.Style.STROKE);
        paint.setStrokeWidth(unit*thickness);
        paint.setShader(shader);
        c.drawRoundRect(rect,rect.height()/2,rect.height()/2,paint);
        paint.setShader(null);
    }
    @Override protected void onDraw(Canvas canvas){
        int w=getWidth(),h=getHeight();
        float inset=getPaddingLeft(),cell=(w-inset*2)/Math.max(1,getChildCount()),mid=inset+cell*(index+.5f);
        int save=canvas.save();canvas.clipPath(clip);
        if(Build.VERSION.SDK_INT>=31&&backdrop!=null&&canvas.isHardwareAccelerated()&&source.getChildCount()>0){
            RecordingCanvas rc=backdrop.beginRecording();
            try{
                rc.drawColor(dark?Color.BLACK:Color.WHITE);
                rc.translate(margin+source.getLeft()-getLeft(),margin+source.getTop()-getY());
                if(source.getBackground()!=null)source.getBackground().draw(rc);
                View body=source.getChildAt(0);
                rc.translate(body.getLeft(),body.getTop()-source.getScrollY());
                body.draw(rc);
            }finally{backdrop.endRecording();}
            float strength=Smart.p(getContext()).getInt("blur",8)*unit;
            RenderEffect blur=RenderEffect.createBlurEffect(strength,strength,Shader.TileMode.CLAMP);
            if(optics!=null){
                optics.setFloatUniform("center",mid);
                backdrop.setRenderEffect(RenderEffect.createChainEffect(RenderEffect.createRuntimeShaderEffect(optics,"image"),blur));
            }else backdrop.setRenderEffect(blur);
            canvas.save();canvas.translate(-margin,-margin);canvas.drawRenderNode(backdrop);canvas.restore();
        }else if(source!=null)canvas.drawColor(dark?0xff222222:0xffebebeb);
        if(baseTint==null||tintDark!=dark)palette(w,h);
        layer(canvas,bounds,baseTint,0);
        if(index>=0){
            float half=cell*.5f+Math.min(cell*.085f,6*unit)*(stretch+grab);
            half=Math.min(half,Math.min(mid,w-mid)-unit);
            float edge=inset-grab*2.8f*unit+stretch*unit;
            lens.set(mid-half,edge,mid+half,h-edge);
            layer(canvas,lens,lensTint,0);
            canvas.drawRoundRect(lens,lens.height()/2,lens.height()/2,shine);
            layer(canvas,lens,edgeTint,1.15f);
        }
        if(badge){
            paint.setStyle(Paint.Style.FILL);paint.setColor(0xff797979);
            canvas.drawCircle(inset+2.5f*cell+10*unit,h*.5f-16*unit,3*unit,paint);
        }
        layer(canvas,line,edgeTint,0.85f);
        canvas.restoreToCount(save);
    }
    static final class Symbol extends Drawable {
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        final int kind;
        Symbol(int kind,int color){this.kind=kind;p.setColor(color);p.setStrokeWidth(1.65f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);}
        public int getIntrinsicWidth(){return 24;}
        public int getIntrinsicHeight(){return 24;}
        public void draw(Canvas c){
            c.save();c.translate(getBounds().left,getBounds().top);
            c.scale(getBounds().width()/24f,getBounds().height()/24f);p.setStyle(Paint.Style.STROKE);
            if(kind==0){
                for(int r:new int[]{6,10})for(int start:new int[]{-48,132})c.drawArc(12-r,12-r,12+r,12+r,start,96,false,p);
                p.setStyle(Paint.Style.FILL);c.drawCircle(12,12,2.5f,p);
            }else if(kind==5){
                c.drawArc(3,3,21,21,-54,288,false,p);
                c.drawLine(12,1.8f,12,11,p);
            }else if(kind==1){
                Path page=new Path();page.moveTo(12,6);page.quadTo(8,3,2,4);page.lineTo(2,18);
                page.quadTo(8,17,12,20);page.quadTo(16,17,22,18);page.lineTo(22,4);
                page.quadTo(16,3,12,6);page.lineTo(12,20);c.drawPath(page,p);
            }else if(kind==3){
                Path bt=new Path();bt.moveTo(5,6);bt.lineTo(18,17);bt.lineTo(12,22);
                bt.lineTo(12,2);bt.lineTo(18,7);bt.lineTo(5,18);c.drawPath(bt,p);
            }else if(kind==4){
                c.drawCircle(12,12,3,p);c.drawCircle(12,12,7.5f,p);
                for(int i=0;i<8;i++){c.drawLine(12,2,12,4,p);c.rotate(45,12,12);}
            }else{
                c.drawLine(12,3,12,15,p);c.drawLine(7,10,12,15,p);c.drawLine(17,10,12,15,p);
                Path tray=new Path();tray.moveTo(3,15);tray.lineTo(3,18);tray.quadTo(3,21,6,21);
                tray.lineTo(18,21);tray.quadTo(21,21,21,18);tray.lineTo(21,15);c.drawPath(tray,p);
            }
            c.restore();
        }
        public void setAlpha(int a){p.setAlpha(a);}
        public void setColorFilter(ColorFilter f){p.setColorFilter(f);}
        public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
}
