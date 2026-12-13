package com.yedidyabc1000.tipuach;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import java.util.List;

public class ProgressChartView extends View {
    private final List<AppDb.ExercisePoint> points;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);

    public ProgressChartView(Context context,List<AppDb.ExercisePoint> values) {
        super(context);
        points=values;
        setMinimumHeight((int)(160*getResources().getDisplayMetrics().density));
    }

    private float d(float v) { return v*getResources().getDisplayMetrics().density; }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float width=getWidth(), height=getHeight();
        float left=d(34), right=width-d(10), top=d(14), bottom=height-d(34);
        paint.setColor(Color.rgb(105,119,132));
        paint.setTextSize(d(9));
        paint.setStyle(Paint.Style.FILL);
        if(points==null || points.size()==0) {
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("אין עדיין נתונים לתרגיל זה",width/2,height/2,paint);
            return;
        }
        double max=1;
        for(AppDb.ExercisePoint p:points) max=Math.max(max,p.maxWeight);
        max=Math.ceil(max/5.0)*5.0;
        if(max<5)max=5;
        paint.setStrokeWidth(d(1));
        paint.setColor(Color.rgb(220,228,235));
        for(int i=0;i<=4;i++) {
            float y=bottom-(bottom-top)*i/4f;
            canvas.drawLine(left,y,right,y,paint);
            paint.setTextAlign(Paint.Align.RIGHT);
            paint.setColor(Color.rgb(105,119,132));
            canvas.drawText(String.valueOf(Math.round(max*i/4.0)),left-d(5),y+d(3),paint);
            paint.setColor(Color.rgb(220,228,235));
        }
        float step=points.size()==1?0:(right-left)/(points.size()-1);
        Path path=new Path();
        paint.setColor(Color.rgb(47,105,151));
        paint.setStrokeWidth(d(2.5f));
        paint.setStyle(Paint.Style.STROKE);
        for(int i=0;i<points.size();i++) {
            float x=points.size()==1?(left+right)/2:left+i*step;
            float y=bottom-(float)(points.get(i).maxWeight/max)*(bottom-top);
            if(i==0)path.moveTo(x,y);else path.lineTo(x,y);
        }
        canvas.drawPath(path,paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(44,151,103));
        for(int i=0;i<points.size();i++) {
            float x=points.size()==1?(left+right)/2:left+i*step;
            float y=bottom-(float)(points.get(i).maxWeight/max)*(bottom-top);
            canvas.drawCircle(x,y,d(3.5f),paint);
            if(points.size()<=6 || i==0 || i==points.size()-1 || i%2==0) {
                paint.setTextAlign(Paint.Align.CENTER);
                paint.setTextSize(d(8));
                paint.setColor(Color.rgb(105,119,132));
                String date=points.get(i).day;
                String label=date.length()>=10?date.substring(5):date;
                canvas.drawText(label,x,bottom+d(15),paint);
                paint.setColor(Color.rgb(44,151,103));
            }
        }
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTextSize(d(9));
        paint.setColor(Color.rgb(44,151,103));
        canvas.drawText("משקל מרבי (ק״ג)",left,top-d(3),paint);
    }
}
