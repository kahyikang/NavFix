package my.edu.utar.navfix;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import my.edu.utar.navfix.navigation.NavigationNode;

/**
 * Zoomable, pannable floor plan image. Tap a room to select it; matching rooms get a red outline.
 * Room rectangles are in plan-image pixels (see RoomRepository).
 */
public class FloorMapView extends View {

    public interface OnRoomTappedListener { void onRoomTapped(Room room); }

    private static final float DEFAULT_ZOOM = 1f, MAX_ZOOM = 5f;
    private static final int NAVY = 0xFF0E3A82, RED = 0xFFE53935, ISSUE = 0xFFC0504D;

    private Bitmap plan;
    private float mapW = 1000f, mapH = 250f;
    private List<Room> rooms = new ArrayList<>();
    private final Set<String> highlights = new HashSet<>();
    private List<NavigationNode> route = new ArrayList<>();
    private int routeFloor = -1;
    private final Paint routeBorder = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint routeLine = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint routeArrow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint routeArrowBorder = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint routeMarker = new Paint(Paint.ANTI_ALIAS_FLAG);
    private String selectedId;
    private OnRoomTappedListener tapListener;
    private Runnable viewportListener;

    private float zoom = DEFAULT_ZOOM, tx, ty;
    private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private ScaleGestureDetector scaleDetector;
    private GestureDetector gestureDetector;

    public FloorMapView(Context c) { super(c); init(c); }
    public FloorMapView(Context c, AttributeSet a) { super(c, a); init(c); }
    public FloorMapView(Context c, AttributeSet a, int s) { super(c, a, s); init(c); }

    private void init(Context c) {
        fill.setStyle(Paint.Style.FILL);
        stroke.setStyle(Paint.Style.STROKE);
        routeBorder.setStyle(Paint.Style.STROKE);
        routeBorder.setStrokeJoin(Paint.Join.ROUND);
        routeBorder.setStrokeCap(Paint.Cap.ROUND);
        routeBorder.setColor(0xFFFFFFFF);
        routeLine.setStyle(Paint.Style.STROKE);
        routeLine.setStrokeJoin(Paint.Join.ROUND);
        routeLine.setStrokeCap(Paint.Cap.ROUND);
        routeLine.setColor(0xFFE23D3D);
        routeArrow.setColor(0xFFE23D3D);
        routeArrow.setStyle(Paint.Style.FILL);
        routeArrowBorder.setColor(0xFFFFFFFF);
        routeArrowBorder.setStyle(Paint.Style.STROKE);
        routeArrowBorder.setStrokeWidth(2.5f);
        routeArrowBorder.setStrokeJoin(Paint.Join.ROUND);

        scaleDetector = new ScaleGestureDetector(c, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(ScaleGestureDetector d) {
                float newZoom = Math.max(1f, Math.min(MAX_ZOOM, zoom * d.getScaleFactor()));
                float f = newZoom / zoom;
                tx = d.getFocusX() - (d.getFocusX() - tx) * f;
                ty = d.getFocusY() - (d.getFocusY() - ty) * f;
                zoom = newZoom;
                clampAndRedraw();
                return true;
            }
        });
        gestureDetector = new GestureDetector(c, new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onDown(MotionEvent e) { return true; }

            @Override
            public boolean onScroll(MotionEvent e1, MotionEvent e2, float dx, float dy) {
                if (scaleDetector.isInProgress()) return false;
                tx -= dx;
                ty -= dy;
                clampAndRedraw();
                return true;
            }

            @Override
            public boolean onSingleTapUp(MotionEvent e) {
                float s = scale();
                if (s <= 0) return false;
                float mx = (e.getX() - tx) / s, my = (e.getY() - ty) / s;
                for (Room r : rooms) {
                    if (r.contains(mx, my)) {
                        if (tapListener != null) tapListener.onRoomTapped(r);
                        return true;
                    }
                }
                return true;
            }
        });
    }

    // ---------- public API ----------

    public void setOnRoomTappedListener(OnRoomTappedListener l) { tapListener = l; }

    /** Called whenever the visible area changes (used by the overview map). */
    public void setViewportListener(Runnable r) { viewportListener = r; }

    /** Shows one floor: the plan image and the tappable rooms drawn on it. */
    public void setFloor(Bitmap planImage, List<Room> floorRooms) {
        plan = planImage;
        mapW = planImage.getWidth();
        mapH = planImage.getHeight();
        rooms = floorRooms;
        selectedId = null;
        resetView();
        invalidate();
    }

    public float getMapWidth() { return mapW; }
    public float getMapHeight() { return mapH; }

    // Draw only the route portion belonging to the currently displayed floor.
    public void setRoute(List<NavigationNode> nodes, int floor) {
        route = nodes == null ? new ArrayList<>() : new ArrayList<>(nodes);
        routeFloor = floor;
        invalidate();
    }

    public void setHighlights(Collection<String> ids) {
        highlights.clear();
        highlights.addAll(ids);
        invalidate();
    }

    public void setSelected(String roomId) {
        selectedId = roomId;
        invalidate();
    }

    public void centerOn(Room room) { centerOn(room, 0.5f); }

    /** @param yFraction where the room's centre should sit vertically (0 = top, 1 = bottom) */
    public void centerOn(Room room, float yFraction) {
        if (getWidth() == 0) return;
        zoom = room.w < 60f ? 3f : 1.6f;      // small office cells need more zoom to be readable
        float s = scale();
        tx = getWidth() / 2f - (room.x + room.w / 2f) * s;
        ty = getHeight() * yFraction - (room.y + room.h / 2f) * s;
        clampAndRedraw();
    }

    public void centerOnPoint(float mapX, float mapY) {
        float s = scale();
        tx = getWidth() / 2f - mapX * s;
        ty = getHeight() / 2f - mapY * s;
        clampAndRedraw();
    }

    /** Visible part of the map, in plan pixels. */
    public void getViewport(RectF out) {
        float s = scale();
        if (s <= 0) { out.set(0, 0, mapW, mapH); return; }
        out.set(Math.max(0, -tx / s), Math.max(0, -ty / s),
                Math.min(mapW, (getWidth() - tx) / s), Math.min(mapH, (getHeight() - ty) / s));
    }

    // ---------- transform ----------

    private float scale() {
        if (getWidth() == 0 || getHeight() == 0) return 0f;
        // zoom 1 = the plan fills the map box (like "centre crop"); pinch to zoom in further
        return Math.max(getWidth() / mapW, getHeight() / mapH) * zoom;
    }

    private void resetView() {
        if (getWidth() == 0) return;
        zoom = DEFAULT_ZOOM;
        float s = scale();
        tx = 0;                                   // start at the left end of the building
        ty = (getHeight() - mapH * s) / 2f;
        clamp();
        notifyViewport();
    }

    private void clamp() {
        float s = scale();
        float mw = mapW * s, mh = mapH * s;
        tx = mw <= getWidth() ? (getWidth() - mw) / 2f : Math.min(0, Math.max(getWidth() - mw, tx));
        ty = mh <= getHeight() ? (getHeight() - mh) / 2f : Math.min(0, Math.max(getHeight() - mh, ty));
    }

    private void clampAndRedraw() {
        clamp();
        invalidate();
        notifyViewport();
    }

    private void notifyViewport() {
        if (viewportListener != null) viewportListener.run();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        resetView();
    }

    // ---------- drawing ----------

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        drawMap(canvas, scale(), tx, ty, true);
    }

    /** Draws the plan and the room overlays; also used by the overview map (detailed = false). */
    void drawMap(Canvas canvas, float s, float ox, float oy, boolean detailed) {
        if (s <= 0 || plan == null) return;
        rect.set(ox, oy, ox + mapW * s, oy + mapH * s);
        canvas.drawBitmap(plan, null, rect, bitmapPaint);

        for (Room r : rooms) {
            boolean hl = highlights.contains(r.id);
            boolean sel = r.id.equals(selectedId);
            rect.set(ox + r.x * s, oy + r.y * s, ox + (r.x + r.w) * s, oy + (r.y + r.h) * s);

            if (hl || sel) {
                fill.setColor(sel ? 0x333B5BDB : 0x22E53935);
                canvas.drawRect(rect, fill);
                stroke.setColor(hl ? RED : NAVY);
                stroke.setStrokeWidth(detailed ? 5f : 2f);
                canvas.drawRect(rect, stroke);
            }
            if (RoomRepository.getIssueCount(r.id) > 0) {
                fill.setColor(ISSUE);
                float rad = detailed ? Math.max(6f, Math.min(12f, 4f * s)) : 3f;
                canvas.drawCircle(rect.right - rad * 1.8f, rect.bottom - rad * 1.8f, rad, fill);
            }
        }
        drawRoute(canvas, s, ox, oy, detailed);
    }

    // Paint the route after room overlays so the highlighted corridor is clearly visible.
    private void drawRoute(Canvas canvas, float s, float ox, float oy, boolean detailed) {
        if (route.isEmpty() || routeFloor < 0) return;
        Path segment = new Path();
        boolean hasSegment = false;
        List<float[]> directionRuns = new ArrayList<>();
        for (int i = 0; i < route.size() - 1; i++) {
            NavigationNode from = route.get(i);
            NavigationNode to = route.get(i + 1);
            if (from.getFloor() != routeFloor || to.getFloor() != routeFloor) continue;
            float x1 = ox + from.getX() * s;
            float y1 = oy + from.getY() * s;
            float x2 = ox + to.getX() * s;
            float y2 = oy + to.getY() * s;
            segment.moveTo(x1, y1);
            segment.lineTo(x2, y2);
            hasSegment = true;

            // Join consecutive, similarly directed segments into one arrow run.
            // This avoids putting a separate arrow on every corridor graph node.
            float[] last = directionRuns.isEmpty() ? null : directionRuns.get(directionRuns.size() - 1);
            if (last != null && sameDirection(last, x1, y1, x2, y2)) {
                last[2] = x2;
                last[3] = y2;
            } else {
                directionRuns.add(new float[]{x1, y1, x2, y2});
            }
        }
        if (hasSegment) {
            float width = detailed ? 7f : 2.5f;
            routeBorder.setStrokeWidth(width + (detailed ? 5f : 2f));
            routeLine.setStrokeWidth(width);
            canvas.drawPath(segment, routeBorder);
            canvas.drawPath(segment, routeLine);
        }

        // Draw filled red arrowheads above the route, pointing towards the destination.
        if (detailed && hasSegment) {
            float[] longestRun = null;
            float longestDistance = 0f;
            boolean drewArrow = false;
            for (float[] run : directionRuns) {
                float distance = (float) Math.hypot(run[2] - run[0], run[3] - run[1]);
                if (distance > longestDistance) {
                    longestDistance = distance;
                    longestRun = run;
                }
                if (distance >= 45f) {
                    drawDirectionArrow(canvas, run);
                    drewArrow = true;
                }
            }
            if (!drewArrow && longestRun != null && longestDistance > 4f) {
                drawDirectionArrow(canvas, longestRun);
            }
        }
        if (detailed) drawRouteMarkers(canvas, s, ox, oy);
    }

    // Mark the beginning, destination and floor-changing points on the route.
    // Keep the proposed red arrow line visible underneath these small markers.
    private void drawRouteMarkers(Canvas canvas, float s, float ox, float oy) {
        if (route.isEmpty()) return;
        NavigationNode start = route.get(0);
        NavigationNode end = route.get(route.size() - 1);

        for (int i = 0; i < route.size() - 1; i++) {
            NavigationNode from = route.get(i);
            NavigationNode to = route.get(i + 1);
            if (from.getFloor() == to.getFloor()) continue;
            if (from.getFloor() == routeFloor) {
                drawRouteMarker(canvas, ox + from.getX() * s,
                        oy + from.getY() * s, 0xFFA95300);
            }
            if (to.getFloor() == routeFloor) {
                drawRouteMarker(canvas, ox + to.getX() * s,
                        oy + to.getY() * s, 0xFFA95300);
            }
        }
        if (start.getFloor() == routeFloor) {
            drawRouteMarker(canvas, ox + start.getX() * s,
                    oy + start.getY() * s, 0xFF087848);
        }
        if (end.getFloor() == routeFloor) {
            drawRouteMarker(canvas, ox + end.getX() * s,
                    oy + end.getY() * s, 0xFF174CA1);
        }
    }

    private void drawRouteMarker(Canvas canvas, float x, float y, int colour) {
        routeMarker.setStyle(Paint.Style.FILL);
        routeMarker.setColor(0xFFFFFFFF);
        canvas.drawCircle(x, y, 12f, routeMarker);
        routeMarker.setColor(colour);
        canvas.drawCircle(x, y, 8f, routeMarker);
    }

    // Check whether adjoining route edges follow the same direction.
    private static boolean sameDirection(float[] run, float x1, float y1, float x2, float y2) {
        if (Math.hypot(run[2] - x1, run[3] - y1) > 2f) return false;
        float ax = run[2] - run[0];
        float ay = run[3] - run[1];
        float bx = x2 - x1;
        float by = y2 - y1;
        float al = (float) Math.hypot(ax, ay);
        float bl = (float) Math.hypot(bx, by);
        return al > 0.01f && bl > 0.01f
                && (ax * bx + ay * by) / (al * bl) >= 0.985f;
    }

    // Paint a triangular arrowhead near the end of a route segment.
    private void drawDirectionArrow(Canvas canvas, float[] run) {
        float dx = run[2] - run[0];
        float dy = run[3] - run[1];
        float length = (float) Math.hypot(dx, dy);
        if (length < 0.01f) return;
        float unitX = dx / length;
        float unitY = dy / length;
        float tipX = run[0] + 0.82f * dx;
        float tipY = run[1] + 0.82f * dy;
        float baseX = tipX - 17f * unitX;
        float baseY = tipY - 17f * unitY;
        float perpendicularX = -unitY * 8.5f;
        float perpendicularY = unitX * 8.5f;
        Path arrow = new Path();
        arrow.moveTo(tipX, tipY);
        arrow.lineTo(baseX + perpendicularX, baseY + perpendicularY);
        arrow.lineTo(baseX - perpendicularX, baseY - perpendicularY);
        arrow.close();
        canvas.drawPath(arrow, routeArrowBorder);
        canvas.drawPath(arrow, routeArrow);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
        scaleDetector.onTouchEvent(e);
        gestureDetector.onTouchEvent(e);
        return true;
    }
}