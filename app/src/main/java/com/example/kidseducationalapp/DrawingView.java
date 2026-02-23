package com.example.kidseducationalapp;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.Stack;

public class DrawingView extends View {

    private Canvas drawCanvas;
    private Bitmap bitmap;
    private Paint paint;
    private Path path;

    private boolean isEraser = false;
    private boolean isBucket = false;

    private int touchCount = 0;

    private float brushSize = 20f;
    private float eraserSize = 50f;

    // 🧠 UNDO / REDO STACKS (ADDED)
    private final Stack<Bitmap> undoStack = new Stack<>();
    private final Stack<Bitmap> redoStack = new Stack<>();

    // 🧩 BUCKET TOLERANCE (ADDED)
    private static final int COLOR_TOLERANCE = 20;


    public DrawingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        path = new Path();

        paint = new Paint();
        paint.setColor(Color.RED);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(brushSize);
        paint.setAntiAlias(true);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        // 🎨 smoother rendering
        setLayerType(View.LAYER_TYPE_HARDWARE, null);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        drawCanvas = new Canvas(bitmap);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawBitmap(bitmap, 0, 0, null);
        canvas.drawPath(path, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();

        // 🪣 BUCKET FILL
        if (isBucket && event.getAction() == MotionEvent.ACTION_DOWN) {
            saveState(); // 🧠 save before fill (ADDED)

            int ix = (int) x;
            int iy = (int) y;

            if (ix >= 0 && iy >= 0 && ix < bitmap.getWidth() && iy < bitmap.getHeight()) {
                int targetColor = bitmap.getPixel(ix, iy);
                int newColor = paint.getColor();
                floodFill(ix, iy, targetColor, newColor);
                invalidate();
            }
            return true;
        }

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                saveState(); // 🧠 save before draw (ADDED)
                path.moveTo(x, y);
                break;

            case MotionEvent.ACTION_MOVE:
                path.lineTo(x, y);
                touchCount++;
                break;

            case MotionEvent.ACTION_UP:
                drawCanvas.drawPath(path, paint);
                path.reset();
                break;
        }

        invalidate();
        return true;
    }

    // ================= SAVE STATE (ADDED) =================
    private void saveState() {
        if (bitmap != null) {
            undoStack.push(bitmap.copy(Bitmap.Config.ARGB_8888, true));
            redoStack.clear();
        }
    }

    // ================= UNDO / REDO (ADDED) =================
    public void undo() {
        if (!undoStack.isEmpty()) {
            redoStack.push(bitmap.copy(Bitmap.Config.ARGB_8888, true));
            bitmap = undoStack.pop();
            drawCanvas = new Canvas(bitmap);
            invalidate();
        }
    }

    public void redo() {
        if (!redoStack.isEmpty()) {
            undoStack.push(bitmap.copy(Bitmap.Config.ARGB_8888, true));
            bitmap = redoStack.pop();
            drawCanvas = new Canvas(bitmap);
            invalidate();
        }
    }

    // ================= COLORS =================
    public void setColor(int color) {
        isBucket = false;
        isEraser = false;
        paint.setXfermode(null);
        paint.setColor(color);
        paint.setStrokeWidth(brushSize);
    }

    // ================= BRUSH =================
    public void setBrushSize(float size) {
        brushSize = size;
        if (!isEraser) paint.setStrokeWidth(brushSize);
    }

    // ================= ERASER =================
    public void erase() {
        isBucket = false;
        isEraser = true;
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        paint.setStrokeWidth(eraserSize);
    }

    public void increaseEraserSize() {
        eraserSize += 5;
        if (isEraser) paint.setStrokeWidth(eraserSize);
    }

    public void decreaseEraserSize() {
        eraserSize = Math.max(10, eraserSize - 5);
        if (isEraser) paint.setStrokeWidth(eraserSize);
    }

    public float getEraserSize() {
        return eraserSize;
    }

    // ================= BUCKET =================
    public void enableBucket() {
        isBucket = true;
        isEraser = false;
        paint.setXfermode(null);
    }

    public void disableBucket() {
        isBucket = false;
    }

    // ================= CLEAR =================
    public void clear() {
        drawCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);
        undoStack.clear(); // 🧠 reset history (ADDED)
        redoStack.clear();
        invalidate();
        touchCount = 0;
    }

    // ================= TRACING =================
    public boolean isTracingComplete() {
        return touchCount > 200;
    }

    // ================= FLOOD FILL (IMPROVED) =================
    private void floodFill(int x, int y, int targetColor, int replacementColor) {
        if (isColorSimilar(targetColor, replacementColor)) return;

        int w = bitmap.getWidth();
        int h = bitmap.getHeight();

        int[] stackX = new int[w * h];
        int[] stackY = new int[w * h];
        int stackSize = 0;

        stackX[stackSize] = x;
        stackY[stackSize] = y;
        stackSize++;

        while (stackSize > 0) {
            stackSize--;
            int px = stackX[stackSize];
            int py = stackY[stackSize];

            if (px < 0 || px >= w || py < 0 || py >= h) continue;

            int current = bitmap.getPixel(px, py);
            if (!isColorSimilar(current, targetColor)) continue;

            bitmap.setPixel(px, py, replacementColor);

            stackX[stackSize] = px + 1; stackY[stackSize++] = py;
            stackX[stackSize] = px - 1; stackY[stackSize++] = py;
            stackX[stackSize] = px;     stackY[stackSize++] = py + 1;
            stackX[stackSize] = px;     stackY[stackSize++] = py - 1;
        }
    }

    // 🧩 COLOR SIMILARITY (ADDED)
    private boolean isColorSimilar(int c1, int c2) {
        return Math.abs(Color.red(c1) - Color.red(c2)) < COLOR_TOLERANCE &&
                Math.abs(Color.green(c1) - Color.green(c2)) < COLOR_TOLERANCE &&
                Math.abs(Color.blue(c1) - Color.blue(c2)) < COLOR_TOLERANCE;
    }

    // ================= BASE IMAGE =================
    public void setBaseImage(int resId) {
        Bitmap base = BitmapFactory.decodeResource(getResources(), resId);
        base = Bitmap.createScaledBitmap(base, getWidth(), getHeight(), true);
        drawCanvas.drawBitmap(base, 0, 0, null);
        invalidate();
    }
    public Bitmap getBitmap() {
        return bitmap;
    }

}
