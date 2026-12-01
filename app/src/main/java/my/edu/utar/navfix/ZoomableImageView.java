package my.edu.utar.navfix;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PointF;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;

import androidx.appcompat.widget.AppCompatImageView;

import java.util.ArrayList;
import java.util.List;

public class ZoomableImageView extends AppCompatImageView {

    private final Matrix matrix = new Matrix();

    private ScaleGestureDetector scaleDetector;

    private float lastX;
    private float lastY;

    private float minScale = 1f;
    private float maxScale = 5f;
    private float currentScale = 1f;

    private boolean dragging = false;

    // =================================
    // ROUTE DRAWING VARIABLES
    // =================================

    private final Paint routePaint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint markerPaint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path routePath = new Path();

    private List<List<PointF>> routeSegments = new ArrayList<>();
    private List<PointF> transitions = new ArrayList<>();
    private PointF start;
    private PointF end;

    // =================================
    // CONSTRUCTOR
    // =================================

    public ZoomableImageView(
            Context context,
            AttributeSet attrs) {

        super(context, attrs);

        setScaleType(ScaleType.MATRIX);

        scaleDetector = new ScaleGestureDetector(
                context,
                new ScaleListener()
        );

        // Red route line
        routePaint.setColor(Color.RED);
        routePaint.setStyle(Paint.Style.STROKE);
        routePaint.setStrokeWidth(12f);
        routePaint.setStrokeCap(Paint.Cap.ROUND);
        routePaint.setStrokeJoin(Paint.Join.ROUND);

        // Marker style
        markerPaint.setStyle(Paint.Style.FILL);
    }

    // =================================
    // IMAGE SIZE CHANGED
    // =================================

    @Override
    protected void onSizeChanged(
            int w,
            int h,
            int oldw,
            int oldh) {

        super.onSizeChanged(w, h, oldw, oldh);

        fitImage();
    }

    // =================================
    // SET IMAGE RESOURCE
    // =================================

    @Override
    public void setImageResource(int resId) {

        super.setImageResource(resId);

        post(this::fitImage);
    }

    // =================================
    // FIT IMAGE TO SCREEN
    // =================================

    private void fitImage() {

        Drawable drawable = getDrawable();

        if (drawable == null) return;

        float imageWidth =
                drawable.getIntrinsicWidth();

        float imageHeight =
                drawable.getIntrinsicHeight();

        if (imageWidth <= 0 || imageHeight <= 0) return;

        if (getWidth() <= 0 || getHeight() <= 0) return;

        float scale = Math.min(
                (float) getWidth() / imageWidth,
                (float) getHeight() / imageHeight
        );

        float dx =
                (getWidth() - imageWidth * scale) / 2f;

        float dy =
                (getHeight() - imageHeight * scale) / 2f;

        matrix.reset();

        matrix.postScale(scale, scale);

        matrix.postTranslate(dx, dy);

        currentScale = 1f;
        minScale = 1f;

        setImageMatrix(matrix);

        invalidate();
    }

    // The floor-plan drawables are nodpi, so these coordinates use the source pixels.
    public void setRoute(List<List<PointF>> segments, List<PointF> floorChanges,
                         PointF start, PointF end) {
        routeSegments = segments;
        transitions = floorChanges;
        this.start = start;
        this.end = end;
        invalidate();
    }

    public void clearRoute() {
        setRoute(new ArrayList<>(), new ArrayList<>(), null, null);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (routeSegments.isEmpty() || getDrawable() == null) return;

        canvas.save();
        canvas.concat(getImageMatrix());
        for (List<PointF> segment : routeSegments) {
            routePath.reset();
            PointF first = segment.get(0);
            routePath.moveTo(first.x, first.y);
            for (int i = 1; i < segment.size(); i++) {
                PointF point = segment.get(i);
                routePath.lineTo(point.x, point.y);
            }
            canvas.drawPath(routePath, routePaint);
        }

        for (PointF point : transitions) drawMarker(canvas, point, 0xFFA95300);
        drawMarker(canvas, start, 0xFF087848);
        drawMarker(canvas, end, 0xFF174CA1);
        canvas.restore();
    }

    private void drawMarker(Canvas canvas, PointF point, int color) {
        if (point == null) return;
        markerPaint.setColor(Color.WHITE);
        canvas.drawCircle(point.x, point.y, 23f, markerPaint);
        markerPaint.setColor(color);
        canvas.drawCircle(point.x, point.y, 18f, markerPaint);
    }

    // =================================
    // TOUCH EVENT
    // =================================

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        scaleDetector.onTouchEvent(event);

        switch (event.getActionMasked()) {

            case MotionEvent.ACTION_DOWN:

                lastX = event.getX();
                lastY = event.getY();

                dragging = true;

                break;

            case MotionEvent.ACTION_MOVE:

                if (!scaleDetector.isInProgress()
                        && dragging
                        && event.getPointerCount() == 1) {

                    float dx = event.getX() - lastX;

                    float dy = event.getY() - lastY;

                    matrix.postTranslate(dx, dy);

                    setImageMatrix(matrix);

                    lastX = event.getX();
                    lastY = event.getY();

                    invalidate();
                }

                break;

            case MotionEvent.ACTION_POINTER_UP:

                dragging = false;

                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:

                dragging = false;

                break;
        }

        return true;
    }

    // =================================
    // ZOOM LISTENER
    // =================================

    private class ScaleListener
            extends ScaleGestureDetector.SimpleOnScaleGestureListener {

        @Override
        public boolean onScale(
                ScaleGestureDetector detector) {

            float scaleFactor =
                    detector.getScaleFactor();

            float newScale =
                    currentScale * scaleFactor;

            if (newScale < minScale) {

                scaleFactor =
                        minScale / currentScale;

            } else if (newScale > maxScale) {

                scaleFactor =
                        maxScale / currentScale;
            }

            matrix.postScale(
                    scaleFactor,
                    scaleFactor,
                    detector.getFocusX(),
                    detector.getFocusY()
            );

            currentScale *= scaleFactor;

            setImageMatrix(matrix);

            invalidate();

            return true;
        }
    }
}
