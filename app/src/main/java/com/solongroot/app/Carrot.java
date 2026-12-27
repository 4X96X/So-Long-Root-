package com.solongroot.app;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.OvershootInterpolator;

/** The icon on the left. Melts from one shape into the next, and moves while root is being looked for or removed. */
public final class Carrot extends View {
    static final int CARROT = 0, PULL = 1, TICK = 2, RESTART = 3, LOOK = 4;

    private static final int POINTS = 240, MORPH = 800, TICK_STAYS = 2200;
    private static final OvershootInterpolator EASE = new OvershootInterpolator(1);
    // What the last numbers of a shape mean.
    private static final int TURN = 0, DOWN = 1, SOIL = 2, MARKS = 3, GLASS_X = 4, GLASS_Y = 5;

    // A shape is its green outline, its orange outline and those numbers. All in the server icon's size, 1024, with 0,0 in the middle.
    private final float[][][] shapes = {
        {sample(jaw()), sample(body()), {42, 0, 0, 1, 700, 700}},
        {sample(jaw()), sample(body()), {0, 190, 1, 1, 700, 700}},
        {sample(line(-250, 10, -80, 180)), sample(line(-80, 180, 260, -190)), {0, 0, 0, 0, 700, 700}},
        {sample(arrow(195)), sample(arrow(15)), {0, 0, 0, 0, 700, 700}},
        {sample(jaw()), sample(body()), {42, 0, 0, 1, 0, 0}},
    };
    private float[][] from = copy(shapes[CARROT]), to = from, now = copy(from);
    private int shape = CARROT;
    private long started;
    private float lift, lifted;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path(), circle = new Path(), marks = new Path(), glass = new Path();

    public Carrot(Context context, AttributeSet attributes) {
        super(context, attributes);
        circle.addCircle(0, 0, 512, Path.Direction.CW);
        glass.addCircle(0, 0, 200, Path.Direction.CW);
        marks.moveTo(-167, 51);
        marks.lineTo(-42, 51);
        marks.moveTo(163, 143);
        marks.lineTo(44, 143);
        marks.moveTo(-123, 238);
        marks.lineTo(-20, 238);
    }

    void show(int next) {
        if (next == shape) return;
        from = copy(now);
        to = new float[][] {align(from[0], shapes[next][0]), align(from[1], shapes[next][1]), shapes[next][2]};
        if (shape == RESTART) {
            // Keep spinning the same way until it's the right way up.
            from[2][TURN] %= 360;
            if (from[2][TURN] > to[2][TURN]) from[2][TURN] -= 360;
        }
        shape = next;
        lift = lifted = 0;
        started = SystemClock.uptimeMillis();
        invalidate();
    }

    /** A tick first, then on to the next one. */
    void done(int next) {
        show(TICK);
        postDelayed(() -> {
            if (shape == TICK) show(next);
        }, TICK_STAYS);
    }

    /** Starts on a shape instead of melting into it. */
    void start(int first) {
        show(first);
        started -= MORPH;
    }

    /** Pulls it out of the ground a bit more. */
    void pull() {
        lift += (1 - lift) * 0.05f;
        invalidate();
    }

    private void picture(Canvas canvas, float[] pose) {
        canvas.save();
        canvas.translate(0, pose[DOWN]);
        canvas.rotate(pose[TURN]);
        paint.setStyle(Paint.Style.FILL);
        fill(canvas, now[0], 0xFF3E7D45);
        fill(canvas, now[1], 0xFFE2711D);
        canvas.clipPath(path);
        stroke(33, 0xFFA94A0C);
        paint.setAlpha((int) (255 * Math.max(0, Math.min(1, pose[MARKS]))));
        canvas.drawPath(marks, paint);
        canvas.restore();
    }

    private void stroke(int width, int colour) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(colour);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        // Off if animations are switched off in the headset's settings.
        boolean moves = ValueAnimator.areAnimatorsEnabled();
        long time = SystemClock.uptimeMillis() - started;
        float t = moves ? Math.min(1, time / (float) MORPH) : 1, eased = EASE.getInterpolation(t);
        for (int i = 0; i < now.length; i++) {
            for (int j = 0; j < now[i].length; j++) now[i][j] = from[i][j] + (to[i][j] - from[i][j]) * eased;
        }
        float[] pose = now[2];
        if (shape == PULL) {
            // Two tugs with a wiggle, then a rest.
            float tug = moves ? (float) Math.max(0, Math.sin(time / 260.0)) * t : 0;
            lifted += (lift - lifted) * (moves ? 0.06f : 1);
            pose[TURN] += tug * 7 * (float) Math.sin(time / 65.0);
            pose[DOWN] -= tug * 45 + lifted * 200;
        } else if (shape == RESTART && moves) {
            pose[TURN] += time * 0.3f;
        } else if (shape == LOOK && moves) {
            // A figure of eight over the carrot, which has a look around too.
            pose[GLASS_X] += t * 230 * (float) Math.sin(time / 520.0);
            pose[GLASS_Y] += t * 170 * (float) Math.sin(time / 260.0);
            pose[TURN] += t * 6 * (float) Math.sin(time / 520.0 + 1);
        }

        canvas.scale(getWidth() / 1024f, getHeight() / 1024f);
        canvas.translate(512, 512);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFF3E9D2);
        canvas.drawPath(circle, paint);
        canvas.clipPath(circle);
        picture(canvas, pose);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF6B4A35);
        canvas.drawOval(-760, 560 - pose[SOIL] * 390, 760, 1400, paint);

        // The magnifying glass. Off to the side when it isn't needed.
        canvas.translate(pose[GLASS_X], pose[GLASS_Y]);
        stroke(60, 0xFF4A4744);
        canvas.drawLine(165, 165, 300, 300, paint);
        canvas.save();
        canvas.clipPath(glass);
        canvas.drawColor(0xFFFFFFFF);
        canvas.scale(1.6f, 1.6f);
        canvas.translate(-pose[GLASS_X], -pose[GLASS_Y]);
        picture(canvas, pose);
        canvas.restore();
        stroke(38, 0xFF4A4744);
        canvas.drawPath(glass, paint);

        if (moves && (t < 1 || shape == PULL || shape == RESTART || shape == LOOK)) postInvalidateOnAnimation();
    }

    /** Leaves the outline in path. */
    private void fill(Canvas canvas, float[] outline, int colour) {
        path.rewind();
        path.moveTo(outline[0], outline[1]);
        for (int i = 2; i < outline.length; i += 2) path.lineTo(outline[i], outline[i + 1]);
        path.close();
        paint.setColor(colour);
        canvas.drawPath(path, paint);
    }

    // Same two as in drawable/carrot.xml.
    private static Path jaw() {
        Path p = new Path();
        p.moveTo(586, 106);
        p.cubicTo(655, 133, 700, 197, 700, 272);
        p.cubicTo(700, 346, 660, 402, 602, 432);
        p.lineTo(590, 470);
        p.lineTo(434, 470);
        p.lineTo(422, 432);
        p.cubicTo(364, 402, 324, 346, 324, 272);
        p.cubicTo(324, 197, 369, 133, 438, 106);
        p.lineTo(438, 266);
        p.lineTo(512, 322);
        p.lineTo(586, 266);
        return centre(p);
    }

    private static Path body() {
        Path p = new Path();
        p.moveTo(512, 418);
        p.cubicTo(586, 410, 646, 446, 644, 522);
        p.cubicTo(640, 650, 578, 838, 536, 930);
        p.cubicTo(526, 952, 498, 952, 488, 930);
        p.cubicTo(446, 838, 384, 650, 380, 522);
        p.cubicTo(378, 446, 438, 410, 512, 418);
        return centre(p);
    }

    private static Path centre(Path p) {
        android.graphics.Matrix m = new android.graphics.Matrix();
        m.setTranslate(-512, -520);
        m.postScale(1.1f, 1.1f);
        p.transform(m);
        return p;
    }

    private static Path line(float x1, float y1, float x2, float y2) {
        Path p = new Path();
        p.moveTo(x1, y1);
        p.lineTo(x2, y2);
        return outline(p, 125);
    }

    /** Half of a circle, with an arrow at the end. */
    private static Path arrow(float start) {
        Path p = new Path(), head = new Path();
        p.addArc(-270, -270, 270, 270, start, 118);
        p = outline(p, 95);
        double end = Math.toRadians(start + 112), tip = Math.toRadians(start + 156);
        head.moveTo((float) Math.cos(end) * 135, (float) Math.sin(end) * 135);
        head.lineTo((float) Math.cos(end) * 405, (float) Math.sin(end) * 405);
        head.lineTo((float) Math.cos(tip) * 275, (float) Math.sin(tip) * 275);
        head.close();
        p.op(head, Path.Op.UNION);
        return p;
    }

    private static Path outline(Path line, float width) {
        Paint pen = new Paint();
        pen.setStyle(Paint.Style.STROKE);
        pen.setStrokeWidth(width);
        pen.setStrokeCap(Paint.Cap.ROUND);
        Path p = new Path();
        pen.getFillPath(line, p);
        return p;
    }

    /** The same number of points for every outline, evenly spread and all going the same way round, so any two can melt into each other. */
    private static float[] sample(Path p) {
        PathMeasure measure = new PathMeasure(p, true);
        float[] points = new float[POINTS * 2], point = new float[2];
        float area = 0;
        for (int i = 0; i < POINTS; i++) {
            measure.getPosTan(measure.getLength() * i / POINTS, point, null);
            points[i * 2] = point[0];
            points[i * 2 + 1] = point[1];
            if (i > 0) area += points[i * 2 - 2] * point[1] - point[0] * points[i * 2 - 1];
        }
        area += point[0] * points[1] - points[0] * point[1];
        if (area > 0) return points;
        float[] turned = new float[POINTS * 2];
        for (int i = 0; i < POINTS; i++) System.arraycopy(points, i * 2, turned, (POINTS - 1 - i) * 2, 2);
        return turned;
    }

    /** Starts the outline at whichever point is the shortest way from the old one, or it would twist on the way. */
    private static float[] align(float[] old, float[] points) {
        int best = 0;
        float least = Float.MAX_VALUE;
        for (int shift = 0; shift < points.length; shift += 2) {
            float far = 0;
            for (int i = 0; i < points.length; i++) {
                float d = old[i] - points[(i + shift) % points.length];
                far += d * d;
            }
            if (far < least) {
                least = far;
                best = shift;
            }
        }
        float[] moved = new float[points.length];
        for (int i = 0; i < points.length; i++) moved[i] = points[(i + best) % points.length];
        return moved;
    }

    private static float[][] copy(float[][] shape) {
        return new float[][] {shape[0].clone(), shape[1].clone(), shape[2].clone()};
    }
}
