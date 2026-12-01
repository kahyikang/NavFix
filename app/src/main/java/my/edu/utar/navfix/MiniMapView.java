package my.edu.utar.navfix;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

/** "Floor overview": the whole floor with a box showing the part visible in the main map. */
public class MiniMapView extends View {

    private FloorMapView map;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF viewport = new RectF();
    private float s, ox, oy;

    public MiniMapView(Context c) { super(c); }
    public MiniMapView(Context c, AttributeSet a) { super(c, a); }
    public MiniMapView(Context c, AttributeSet a, int d) { super(c, a, d); }

    public void setMap(FloorMapView map) {
        this.map = map;
        map.setViewportListener(this::invalidate);
    }

    private void computeTransform() {
        s = Math.min(getWidth() / map.getMapWidth(), getHeight() / map.getMapHeight());
        ox = (getWidth() - map.getMapWidth() * s) / 2f;
        oy = (getHeight() - map.getMapHeight() * s) / 2f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (map == null) return;
        computeTransform();
        map.drawMap(canvas, s, ox, oy, false);

        map.getViewport(viewport);
        float l = ox + viewport.left * s, t = oy + viewport.top * s;
        float r = ox + viewport.right * s, b = oy + viewport.bottom * s;
        fill.setColor(0x333B5BDB);
        canvas.drawRect(l, t, r, b, fill);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(3f);
        stroke.setColor(0xFF3B5BDB);
        canvas.drawRect(l, t, r, b, stroke);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (map == null) return false;
        int a = e.getActionMasked();
        if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_MOVE) {
            if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
            computeTransform();
            map.centerOnPoint((e.getX() - ox) / s, (e.getY() - oy) / s);
            return true;
        }
        return a == MotionEvent.ACTION_UP;
    }
}
