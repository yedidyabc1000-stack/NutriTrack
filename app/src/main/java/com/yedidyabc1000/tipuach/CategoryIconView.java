package com.yedidyabc1000.tipuach;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;

public class CategoryIconView extends View {
    private final String name;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;
    private int blue = Color.rgb(47,105,151);
    private int green = Color.rgb(44,151,103);

    public CategoryIconView(Context context,String categoryName) {
        super(context);
        name = categoryName == null ? "" : categoryName;
        density = getResources().getDisplayMetrics().density;
        setLayerType(View.LAYER_TYPE_SOFTWARE,null);
    }

    private float d(float value) { return value*density; }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w=getWidth(), h=getHeight();
        float cx=w/2f, cy=h/2f, r=Math.min(w,h)*0.46f;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(232,242,250));
        canvas.drawCircle(cx,cy,r,paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(d(1));
        paint.setColor(Color.rgb(202,222,237));
        canvas.drawCircle(cx,cy,r,paint);
        paint.setColor(blue);
        paint.setStrokeWidth(d(2.1f));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStyle(Paint.Style.STROKE);
        float u=Math.min(w,h)*0.30f;

        if(name.contains("פה")) drawToothbrush(canvas,cx,cy,u);
        else if(name.contains("פנים") || name.contains("עור")) drawFace(canvas,cx,cy,u);
        else if(name.contains("שיער") || name.contains("זקן")) drawHair(canvas,cx,cy,u);
        else if(name.contains("היגיינה")) drawBottle(canvas,cx,cy,u);
        else if(name.contains("תחזוקה")) drawNails(canvas,cx,cy,u);
        else if(name.contains("קריאה")) drawBook(canvas,cx,cy,u);
        else if(name.contains("אנגלית")) drawLetters(canvas,cx,cy,u);
        else if(name.contains("לימוד")) drawNotebook(canvas,cx,cy,u);
        else if(name.contains("ספורט")) drawSport(canvas,cx,cy,u);
        else drawGeneric(canvas,cx,cy,u);
    }

    private void line(Canvas c,float x1,float y1,float x2,float y2) { c.drawLine(x1,y1,x2,y2,paint); }

    private void drawToothbrush(Canvas c,float x,float y,float u) {
        paint.setStyle(Paint.Style.STROKE);
        c.drawRoundRect(new RectF(x-u*0.48f,y-u*0.1f,x+u*0.39f,y+u*0.1f),d(4),d(4),paint);
        line(c,x-u*0.38f,y+u*0.01f,x+u*0.25f,y+u*0.01f);
        line(c,x+u*0.36f,y-u*0.10f,x+u*0.50f,y-u*0.10f);
        line(c,x+u*0.39f,y-u*0.10f,x+u*0.39f,y-u*0.27f);
        line(c,x+u*0.45f,y-u*0.10f,x+u*0.45f,y-u*0.27f);
        line(c,x+u*0.51f,y-u*0.10f,x+u*0.51f,y-u*0.27f);
    }

    private void drawFace(Canvas c,float x,float y,float u) {
        c.drawOval(new RectF(x-u*0.36f,y-u*0.48f,x+u*0.36f,y+u*0.48f),paint);
        paint.setStyle(Paint.Style.FILL);
        c.drawCircle(x-u*0.13f,y-u*0.08f,d(1.7f),paint);
        c.drawCircle(x+u*0.13f,y-u*0.08f,d(1.7f),paint);
        paint.setStyle(Paint.Style.STROKE);
        Path p=new Path(); p.moveTo(x-u*0.16f,y+u*0.12f); p.quadTo(x,y+u*0.30f,x+u*0.16f,y+u*0.12f); c.drawPath(p,paint);
    }

    private void drawHair(Canvas c,float x,float y,float u) {
        Path p=new Path();
        p.moveTo(x-u*0.42f,y+u*0.27f); p.cubicTo(x-u*0.53f,y-u*0.2f,x-u*0.2f,y-u*0.48f,x+u*0.03f,y-u*0.32f);
        p.cubicTo(x+u*0.27f,y-u*0.55f,x+u*0.55f,y-u*0.12f,x+u*0.39f,y+u*0.28f);
        c.drawPath(p,paint);
        Path q=new Path(); q.moveTo(x-u*0.22f,y-u*0.13f); q.quadTo(x,y-u*0.34f,x+u*0.22f,y-u*0.12f); c.drawPath(q,paint);
        Path z=new Path(); z.moveTo(x-u*0.19f,y+u*0.05f); z.quadTo(x,y-u*0.12f,x+u*0.18f,y+u*0.05f); c.drawPath(z,paint);
    }

    private void drawBottle(Canvas c,float x,float y,float u) {
        c.drawRoundRect(new RectF(x-u*0.28f,y-u*0.26f,x+u*0.28f,y+u*0.43f),d(4),d(4),paint);
        c.drawRect(new RectF(x-u*0.13f,y-u*0.43f,x+u*0.13f,y-u*0.26f),paint);
        line(c,x-u*0.13f,y+u*0.01f,x+u*0.13f,y+u*0.01f);
        paint.setColor(green);
        Path p=new Path(); p.moveTo(x+u*0.42f,y-u*0.12f); p.quadTo(x+u*0.68f,y+u*0.16f,x+u*0.42f,y+u*0.30f);
        p.quadTo(x+u*0.18f,y+u*0.16f,x+u*0.42f,y-u*0.12f); c.drawPath(p,paint);
    }

    private void drawNails(Canvas c,float x,float y,float u) {
        c.drawRoundRect(new RectF(x-u*0.43f,y-u*0.14f,x+u*0.43f,y+u*0.20f),d(4),d(4),paint);
        c.drawRoundRect(new RectF(x-u*0.12f,y-u*0.43f,x+u*0.12f,y-u*0.06f),d(3),d(3),paint);
        line(c,x-u*0.30f,y+u*0.20f,x-u*0.30f,y+u*0.38f);
        line(c,x+u*0.30f,y+u*0.20f,x+u*0.30f,y+u*0.38f);
    }

    private void drawBook(Canvas c,float x,float y,float u) {
        Path left=new Path(); left.moveTo(x,y-u*0.31f); left.quadTo(x-u*0.35f,y-u*0.43f,x-u*0.47f,y-u*0.24f);
        left.lineTo(x-u*0.47f,y+u*0.31f); left.quadTo(x-u*0.20f,y+u*0.16f,x,y+u*0.34f); left.close(); c.drawPath(left,paint);
        Path right=new Path(); right.moveTo(x,y-u*0.31f); right.quadTo(x+u*0.35f,y-u*0.43f,x+u*0.47f,y-u*0.24f);
        right.lineTo(x+u*0.47f,y+u*0.31f); right.quadTo(x+u*0.20f,y+u*0.16f,x,y+u*0.34f); right.close(); c.drawPath(right,paint);
        line(c,x,y-u*0.30f,x,y+u*0.32f);
        paint.setColor(green); line(c,x-u*0.34f,y-u*0.08f,x-u*0.12f,y-u*0.02f); line(c,x+u*0.12f,y-u*0.02f,x+u*0.34f,y-u*0.08f);
    }

    private void drawLetters(Canvas c,float x,float y,float u) {
        paint.setStyle(Paint.Style.FILL); paint.setTypeface(Typeface.create(Typeface.DEFAULT,Typeface.BOLD));
        paint.setTextSize(u*0.88f); paint.setTextAlign(Paint.Align.CENTER);
        c.drawText("A",x-u*0.10f,y+u*0.28f,paint);
        paint.setColor(green); paint.setTextSize(u*0.55f); c.drawText("b",x+u*0.34f,y+u*0.28f,paint);
        paint.setStyle(Paint.Style.STROKE); paint.setTypeface(Typeface.DEFAULT);
    }

    private void drawNotebook(Canvas c,float x,float y,float u) {
        c.drawRoundRect(new RectF(x-u*0.35f,y-u*0.43f,x+u*0.35f,y+u*0.43f),d(3),d(3),paint);
        line(c,x-u*0.18f,y-u*0.20f,x+u*0.18f,y-u*0.20f);
        line(c,x-u*0.18f,y,x+u*0.18f,y);
        line(c,x-u*0.18f,y+u*0.20f,x+u*0.08f,y+u*0.20f);
        line(c,x-u*0.47f,y-u*0.28f,x-u*0.47f,y-u*0.16f);
        line(c,x-u*0.47f,y+u*0.04f,x-u*0.47f,y+u*0.16f);
    }

    private void drawSport(Canvas c,float x,float y,float u) {
        c.drawRoundRect(new RectF(x-u*0.43f,y-u*0.12f,x-u*0.28f,y+u*0.22f),d(3),d(3),paint);
        c.drawRoundRect(new RectF(x+u*0.28f,y-u*0.12f,x+u*0.43f,y+u*0.22f),d(3),d(3),paint);
        line(c,x-u*0.28f,y+u*0.05f,x+u*0.28f,y+u*0.05f);
        paint.setColor(green); c.drawCircle(x,y-u*0.27f,u*0.16f,paint);
        paint.setColor(blue); line(c,x-u*0.12f,y-u*0.39f,x+u*0.12f,y-u*0.15f);
    }

    private void drawGeneric(Canvas c,float x,float y,float u) {
        Path p=new Path();
        for(int i=0;i<10;i++) {
            double a=-Math.PI/2+i*Math.PI/5;
            float rad=(i%2==0)?u*0.43f:u*0.20f;
            float px=x+(float)Math.cos(a)*rad, py=y+(float)Math.sin(a)*rad;
            if(i==0)p.moveTo(px,py); else p.lineTo(px,py);
        }
        p.close(); c.drawPath(p,paint);
        paint.setColor(green); c.drawCircle(x,y,d(2.2f),paint);
    }
}
