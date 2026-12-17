package com.exteragram.messenger.utils.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.Shader;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

import com.exteragram.messenger.ExteraConfig;

/** Rainbow sheen on message bubbles that moves when the phone is tilted. */
public final class HolographicEffect implements SensorEventListener {

    private static final HolographicEffect INSTANCE = new HolographicEffect();
    private static final int[] COLORS = {0xFFFF5FA2, 0xFFFFC857, 0xFF5CFFB1, 0xFF5CC8FF, 0xFFB36BFF, 0xFFFF5FA2};
    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Matrix matrix = new Matrix();
    private static final LinearGradient shader = new LinearGradient(0, 0, 1, 1, COLORS, null, Shader.TileMode.MIRROR);

    private static boolean running;
    private static float tiltX, tiltY;
    private static boolean changed;
    private static SensorManager manager;

    static {
        paint.setShader(shader);
        paint.setStyle(Paint.Style.FILL);
        paint.setAlpha(70);
    }

    /** Returns true when the sensor was started and stop() has to be called later. */
    public static boolean start(Context context) {
        if (running || context == null || !ExteraConfig.getHolographicMessages()) {
            return false;
        }
        manager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        Sensor sensor = manager != null ? manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) : null;
        if (sensor == null) {
            return false;
        }
        running = manager.registerListener(INSTANCE, sensor, SensorManager.SENSOR_DELAY_UI);
        return running;
    }

    public static void stop() {
        if (running && manager != null) {
            manager.unregisterListener(INSTANCE);
        }
        running = false;
    }

    public static boolean consumeChanged() {
        final boolean value = changed;
        changed = false;
        return value;
    }

    public static void draw(Canvas canvas, Path path, Rect bounds) {
        if (!running || path == null || bounds.width() <= 0 || bounds.height() <= 0) {
            return;
        }
        final float w = bounds.width(), h = bounds.height();
        final float shift = tiltX * 0.9f + tiltY * 0.4f;
        matrix.setScale(w * 1.6f, h * 1.6f);
        matrix.postTranslate(bounds.left + shift * w, bounds.top + shift * h * 0.5f);
        shader.setLocalMatrix(matrix);
        canvas.drawPath(path, paint);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        final float x = Math.max(-1f, Math.min(1f, event.values[0] / 9.8f));
        final float y = Math.max(-1f, Math.min(1f, event.values[1] / 9.8f));
        if (Math.abs(x - tiltX) > 0.01f || Math.abs(y - tiltY) > 0.01f) {
            tiltX += (x - tiltX) * 0.2f;
            tiltY += (y - tiltY) * 0.2f;
            changed = true;
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}
