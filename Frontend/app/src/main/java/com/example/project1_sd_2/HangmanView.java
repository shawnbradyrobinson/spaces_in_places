package com.example.project1_sd_2;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import com.google.android.material.color.MaterialColors;

public class HangmanView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int wrong_count = 0;

    public HangmanView(Context context) {
        super(context);
        init(context);
    }

    public HangmanView(Context context, AttributeSet attributes){
        super(context, attributes);
        init(context);
    }

    private void init(Context context){
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(MaterialColors.getColor(context, com.google.android.material.R.attr.colorOnSurface, Color.BLACK));
    }

    public void setWrongCount(int count){
        wrong_count = count;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas){
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        paint.setStrokeWidth(Math.max(4f, h * 0.02f));

        //I looked up what all the numbers would need to be for each of these shapes - Shawn
        //Gallows always gets drawn
        canvas.drawLine(0.10f * w, 0.95f * h, 0.50f * w, 0.95f * h, paint);   // base
        canvas.drawLine(0.30f * w, 0.95f * h, 0.30f * w, 0.05f * h, paint);   // pole
        canvas.drawLine(0.30f * w, 0.05f * h, 0.70f * w, 0.05f * h, paint);   // beam
        canvas.drawLine(0.70f * w, 0.05f * h, 0.70f * w, 0.14f * h, paint);   // rope

        if (wrong_count >= 1) {
            canvas.drawCircle(0.70f * w, 0.20f * h, 0.06f * h, paint);                       // head
        }
        if (wrong_count >= 2) {
            canvas.drawLine(0.70f * w, 0.26f * h, 0.70f * w, 0.55f * h, paint);              // body
        }
        if (wrong_count >= 3) {
            canvas.drawLine(0.70f * w, 0.33f * h, 0.60f * w, 0.45f * h, paint);              // left arm
        }
        if (wrong_count >= 4) {
            canvas.drawLine(0.70f * w, 0.33f * h, 0.80f * w, 0.45f * h, paint);              // right arm
        }
        if (wrong_count >= 5) {
            canvas.drawLine(0.70f * w, 0.55f * h, 0.60f * w, 0.78f * h, paint);              // left leg
        }
        if (wrong_count >= 6) {
            canvas.drawLine(0.70f * w, 0.55f * h, 0.80f * w, 0.78f * h, paint);              // right leg
        }

    }


}
