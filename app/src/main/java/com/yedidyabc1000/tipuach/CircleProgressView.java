package com.yedidyabc1000.tipuach;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

public class CircleProgressView extends View {
    private final Paint trackPaint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint progressPaint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint percentPaint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arcBounds=new RectF();
    private final int target;
    private final int tintColor;
    private final String label;
    private float animated=0f;
    private boolean animationStarted=false;

    public CircleProgressView(Context context,int percent,String caption) {
        this(context,percent,caption,0);
    }

    public CircleProgressView(Context context,int percent,String caption,int tint) {
        super(context);
        tintColor=tint;
        target=Math.max(0,Math.min(100,percent));
        label=caption==null?"":caption;
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeCap(Paint.Cap.ROUND);
        int trackBase=tintColor==0?Color.rgb(226,233,241):tintColor;
        trackPaint.setColor(tintColor==0?trackBase:Color.argb(48,Color.red(trackBase),Color.green(trackBase),Color.blue(trackBase)));
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);
        percentPaint.setColor(tintColor==0?Color.rgb(38,52,71):tintColor);
        percentPaint.setTextAlign(Paint.Align.CENTER);
        percentPaint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        int labelBase=tintColor==0?Color.rgb(111,126,143):tintColor;
        labelPaint.setColor(tintColor==0?labelBase:Color.argb(220,Color.red(labelBase),Color.green(labelBase),Color.blue(labelBase)));
        labelPaint.setTextAlign(Paint.Align.CENTER);
        setLayerType(View.LAYER_TYPE_SOFTWARE,null);
    }

    private float d(float value) {
        return value*getResources().getDisplayMetrics().density;
    }

    private int progressColor(float value) {
        if(tintColor!=0) return tintColor;
        float hue=(float)(120.0*Math.max(0,Math.min(100,value))/100.0);
        return Color.HSVToColor(new float[]{hue,0.68f,0.84f});
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if(animationStarted) return;
        animationStarted=true;
        ValueAnimator animator=ValueAnimator.ofFloat(0f,target);
        animator.setDuration(1100);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(animation->{
            animated=(Float)animation.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float width=getWidth(),height=getHeight();
        float stroke=Math.max(d(5),Math.min(d(10),width*0.095f));
        float radius=Math.min(width,height)/2f-stroke/2f-d(4);
        float cx=width/2f,cy=height/2f;
        trackPaint.setStrokeWidth(stroke);
        progressPaint.setStrokeWidth(stroke);
        arcBounds.set(cx-radius,cy-radius,cx+radius,cy+radius);
        canvas.drawArc(arcBounds,-90,360,false,trackPaint);
        int arcColor=progressColor(animated);
        progressPaint.setColor(arcColor);
        if(tintColor!=0) {
            int light=Color.rgb(
                (int)(Color.red(tintColor)+(255-Color.red(tintColor))*0.28f),
                (int)(Color.green(tintColor)+(255-Color.green(tintColor))*0.28f),
                (int)(Color.blue(tintColor)+(255-Color.blue(tintColor))*0.28f));
            progressPaint.setShader(new LinearGradient(cx-radius,cy-radius,cx+radius,cy+radius,
                light,tintColor,Shader.TileMode.CLAMP));
        } else progressPaint.setShader(null);
        if(animated>0.1f) canvas.drawArc(arcBounds,-90,360*animated/100f,false,progressPaint);
        boolean compact=width<d(92);
        percentPaint.setColor(tintColor==0?Color.rgb(38,52,71):tintColor);
        percentPaint.setTextSize(compact?d(14):d(27));
        canvas.drawText(Math.round(animated)+"%",cx,cy+d(compact?4:8),percentPaint);
        labelPaint.setTextSize(compact?d(9):d(10));
        canvas.drawText(label,cx,cy+d(compact?18:27),labelPaint);
    }
}