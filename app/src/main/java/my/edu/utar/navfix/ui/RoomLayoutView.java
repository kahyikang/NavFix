package my.edu.utar.navfix.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.core.content.ContextCompat;

import my.edu.utar.navfix.model.Facility;
import my.edu.utar.navfix.model.Room;

public class RoomLayoutView extends View {

    public interface OnFacilityClickListener { void onFacilityClick(Facility f); }

    private Room room;
    private Drawable background;
    private OnFacilityClickListener listener;
    private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);

    public RoomLayoutView(Context c, AttributeSet a) {
        super(c, a);
        dot.setColor(Color.parseColor("#D32F2F"));
    }

    public void setRoom(Room room) {
        this.room = room;
        background = ContextCompat.getDrawable(getContext(), room.drawableRes);
        requestLayout();
        invalidate();
    }

    public void setOnFacilityClickListener(OnFacilityClickListener l) { listener = l; }

    @Override
    protected void onMeasure(int wSpec, int hSpec) {
        int w = MeasureSpec.getSize(wSpec);
        float ratio = 1f;
        if (background != null && background.getIntrinsicHeight() > 0) {
            ratio = (float) background.getIntrinsicWidth() / background.getIntrinsicHeight();
        }
        setMeasuredDimension(w, Math.round(w / ratio));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (background == null) return;
        background.setBounds(0, 0, getWidth(), getHeight());
        background.draw(canvas);
        for (Facility f : room.facilities) {
            if (f.notWorking) {
                float cx = (f.x + f.w / 2f) * getWidth();
                float cy = (f.y + f.h / 2f) * getHeight();
                canvas.drawCircle(cx, cy, getWidth() * 0.015f, dot);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (room == null) return false;
        if (e.getAction() == MotionEvent.ACTION_UP) {
            float nx = e.getX() / getWidth(), ny = e.getY() / getHeight();
            for (Facility f : room.facilities) {
                if (nx >= f.x && nx <= f.x + f.w && ny >= f.y && ny <= f.y + f.h) {
                    performClick();
                    if (listener != null) listener.onFacilityClick(f);
                    return true;
                }
            }
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
