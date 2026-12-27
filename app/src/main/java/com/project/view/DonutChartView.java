package com.project.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

// Biểu đồ tròn dạng vành khuyên, vẽ bằng Canvas (không cần thư viện ngoài)
public class DonutChartView extends View {

    private static final int[] PALETTE = {
            0xFF2563EB, 0xFF16A34A, 0xFFEA580C, 0xFF9333EA, 0xFFDC2626,
            0xFF0891B2, 0xFFCA8A04, 0xFFDB2777, 0xFF4F46E5, 0xFF65A30D
    };

    // Lỗ tròn ở giữa bằng 1/2 bán kính ngoài
    private static final float HOLE_RATIO = 0.5f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private long[] values = new long[0];

    public DonutChartView(Context context) {
        this(context, null);
    }

    public DonutChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        paint.setStyle(Paint.Style.STROKE);
    }

    // Màu của phần thứ index (dùng chung cho biểu đồ và chú giải)
    public static int colorAt(int index) {
        if (index < PALETTE.length) return PALETTE[index];
        // Nhiều danh mục hơn bảng màu: tự sinh màu, mỗi màu lệch nhau 137,5 độ trên vòng màu
        float hue = (index * 137.5f) % 360f;
        return Color.HSVToColor(new float[]{hue, 0.55f, 0.75f});
    }

    public void setValues(long[] newValues) {
        values = newValues != null ? newValues : new long[0];
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        long total = 0;
        for (long v : values) total += v;
        if (total <= 0) return;

        float width = getWidth() - getPaddingLeft() - getPaddingRight();
        float height = getHeight() - getPaddingTop() - getPaddingBottom();
        float outer = Math.min(width, height) / 2f;
        float stroke = outer * (1 - HOLE_RATIO);
        float radius = outer - stroke / 2f; // nét vẽ nằm giữa vành khuyên
        float cx = getPaddingLeft() + width / 2f;
        float cy = getPaddingTop() + height / 2f;
        oval.set(cx - radius, cy - radius, cx + radius, cy + radius);
        paint.setStrokeWidth(stroke);

        float start = -90f; // bắt đầu từ vị trí 12 giờ
        for (int i = 0; i < values.length; i++) {
            float sweep = (float) (values[i] * 360.0 / total);
            paint.setColor(colorAt(i));
            canvas.drawArc(oval, start, sweep, false, paint);
            start += sweep;
        }
    }
}
