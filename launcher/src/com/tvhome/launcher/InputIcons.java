package com.tvhome.launcher;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/** The TV and settings symbols, drawn in code. */
final class InputIcons {
    private InputIcons() { }

    static Drawable create(final String key) {
        return new Drawable() {
            private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

            @Override public void draw(Canvas c) {
                float w = getBounds().width(), h = getBounds().height();
                c.save();
                c.translate(getBounds().left, getBounds().top);
                if ("gear".equals(key)) gear(c, w, h); else tv(c, w, h);
                c.restore();
            }

            private void gear(Canvas c, float w, float h) {
                p.setStyle(Paint.Style.STROKE);
                p.setColor(0xFFFFFFFF);
                p.setStrokeCap(Paint.Cap.ROUND);
                p.setStrokeWidth(w * 0.12f);
                c.drawCircle(w / 2, h / 2, w * 0.24f, p);
                p.setStrokeWidth(w * 0.14f);
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI / 4 * i;
                    float cs = (float) Math.cos(a), sn = (float) Math.sin(a);
                    c.drawLine(w / 2 + cs * w * 0.34f, h / 2 + sn * w * 0.34f, w / 2 + cs * w * 0.44f, h / 2 + sn * w * 0.44f, p);
                }
            }

            private void tv(Canvas c, float w, float h) {
                // flat-screen TV: white outline screen on a stand
                p.setStyle(Paint.Style.STROKE);
                p.setColor(0xFFFFFFFF);
                p.setStrokeWidth(w * 0.09f);
                p.setStrokeCap(Paint.Cap.ROUND);
                c.drawRoundRect(new RectF(w * 0.05f, h * 0.14f, w * 0.95f, h * 0.73f), w * 0.09f, w * 0.09f, p);
                c.drawLine(w * 0.32f, h * 0.9f, w * 0.68f, h * 0.9f, p);
            }

            @Override public void setAlpha(int a) { p.setAlpha(a); }
            @Override public void setColorFilter(ColorFilter f) { p.setColorFilter(f); }
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        };
    }
}
