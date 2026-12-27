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
    private float index=-1,stretch;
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
        setWillNotDraw(false);setOrientation(HORIZONTAL);
        int inset=Math.round(4*unit);setPadding(inset,inset,inset,inset);
        setOutlineProvider(new ViewOutlineProvider(){
            public void getOutline(View v,Outline o){o.setRoundRect(0,0,v.getWidth(),v.getHeight(),v.getHeight()/2f);}
        });
        setElevation(7*unit);setOutlineSpotShadowColor(0xff111111);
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
            else if(!dragging && !touchExploration()){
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
    private void slide(boolean hide){
        hidden=hide;
        travel=0;
        animate().cancel();
        setVisibility(VISIBLE);
        float offset=((View)getParent()).getHeight()-getTop()+margin;
        animate().translationY(hide?offset:0).setDuration(Smart.p(getContext()).getInt("dockMs",hide?200:230))
            .setInterpolator(new PathInterpolator(.2f,0f,0f,1f))
            .setUpdateListener(a->invalidate())
            .withEndAction(()->{if(hidden)setVisibility(INVISIBLE);}).start();
    }
    private int current;
    private float startX;
    private boolean dragging;
    private float position(float x){
        float width=(getWidth()-2f*getPaddingLeft())/Home.TABS.length;
        return Math.max(0,Math.min(Home.TABS.length-1,(x-getPaddingLeft())/width-.5f));
    }
    @Override public boolean onInterceptTouchEvent(MotionEvent e){
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                startX=e.getX();dragging=false;break;
            case MotionEvent.ACTION_MOVE:
                if(Math.abs(e.getX()-startX)>ViewConfiguration.get(getContext()).getScaledTouchSlop()){
                    if(motion!=null)motion.cancel();
                    dragging=true;index=position(e.getX());stretch=.45f;invalidate();
                    return true;
                }
        }
        return false;
    }
    @Override public boolean onTouchEvent(MotionEvent e){
        if(!dragging)return super.onTouchEvent(e);
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_MOVE:
                index=position(e.getX());invalidate();break;
            case MotionEvent.ACTION_UP:
                dragging=false;
                int next=Math.round(position(e.getX()));
                if(next==current)select(current);else getChildAt(next).performClick();
                break;
            case MotionEvent.ACTION_CANCEL:
                dragging=false;select(current);break;
        }
        return true;
    }
    void select(int target){
        current=target;
        if(motion!=null)motion.cancel();
        if(index<0||index==target){index=target;stretch=0;invalidate();return;}
        float from=index;
        motion=ValueAnimator.ofFloat(0f,1f);motion.setDuration(260);
        motion.setInterpolator(new PathInterpolator(.2f,.76f,.22f,1f));
        motion.addUpdateListener(a->{
            float f=(float)a.getAnimatedValue();
            index=from+(target-from)*f;stretch=(float)Math.sin(Math.PI*f);invalidate();
        });
        motion.start();
    }
    @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){
        super.onSizeChanged(w,h,oldW,oldH);
        bounds.set(0,0,w,h);clip.reset();clip.addRoundRect(bounds,h/2f,h/2f,Path.Direction.CW);
        if(backdrop!=null)backdrop.setPosition(0,0,w+2*margin,h+2*margin);
        if(optics!=null){optics.setFloatUniform("extent",(float)w,(float)h);optics.setFloatUniform("pad",(float)margin);}
        invalidateOutline();
    }
    private void fill(Canvas c,RectF rect,int... colors){
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new LinearGradient(rect.left,rect.top,rect.right,rect.bottom,colors,null,Shader.TileMode.CLAMP));
        c.drawRoundRect(rect,rect.height()/2,rect.height()/2,paint);paint.setShader(null);
    }
    private void rim(Canvas c,RectF rect,float thickness){
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(unit*thickness);
        paint.setShader(new LinearGradient(0,rect.top,0,rect.bottom,
            dark?new int[]{0x66ffffff,0x19ffffff,0x08ffffff,0x35ffffff}:new int[]{0xffffffff,0x55ffffff,0x23000000,0xe6ffffff},null,Shader.TileMode.CLAMP));
        c.drawRoundRect(rect,rect.height()/2,rect.height()/2,paint);paint.setShader(null);
    }
    @Override protected void onDraw(Canvas canvas){
        int w=getWidth(),h=getHeight();
        float inset=getPaddingLeft(),cell=(w-inset*2)/Home.TABS.length,mid=inset+cell*(index+.5f);
        int save=canvas.save();canvas.clipPath(clip);
        if(Build.VERSION.SDK_INT>=31&&backdrop!=null&&canvas.isHardwareAccelerated()&&source.getChildCount()>0){
            RecordingCanvas rc=backdrop.beginRecording();
            try{
                rc.drawColor(dark?0xff10242d:0xffb6ddfa);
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
        }else canvas.drawColor(0xffdeeff4);
        if(dark)fill(canvas,bounds,0xd41d2a3a,0xb4152130,0xd6192635);
        else fill(canvas,bounds,0xcaffffff,0x80e3f4ff,0x90dcf9f8,0xcaffffff);
        float half=cell*(.5f+.09f*stretch);
        lens.set(mid-half,inset+stretch*unit*2,mid+half,h-inset-stretch*unit*2);
        if(dark)fill(canvas,lens,0x44ffffff,0x31ffffff,0x20ffffff);
        else fill(canvas,lens,0xffffffff,0xeaffffff,0xcfffffff);
        if(badge){
            paint.setStyle(Paint.Style.FILL);paint.setColor(0xfff04e57);
            canvas.drawCircle(inset+2.5f*cell+10*unit,h*.5f-10*unit,3*unit,paint);
        }
        RectF line=new RectF(bounds);line.inset(unit,unit);rim(canvas,line,0.85f);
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
