package com.dsh.deltawheel;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
public final class WheelView extends View {
    private ValueAnimator animator;
    private float centerX;
    private float centerY;
    private final Path clipPath;
    private final Paint deltaPaint;
    private final float density;
    private float downX;
    private float downY;
    private final float dp;
    private final Paint highlightPaint;
    private final Paint hubPaint;
    private float hubRadius;
    private final Paint hubRingPaint;
    private final List<WheelItem> items;
    private final Paint labelPaint;
    private final Paint labelShadowPaint;
    private OnSpinnerListener listener;
    private final RectF oval;
    private final Paint platePaint;
    private final Paint plateStrokePaint;
    private final Paint pointerOutlinePaint;
    private final Paint pointerPaint;
    private final Path pointerPath;
    private float radius;
    private final SecureRandom random;
    private float rotationDeg;
    private final float scaledDensity;
    private final Paint sectorPaint;
    private int selectedIndex;
    private final Paint separatorPaint;
    private boolean spinEnabled;
    private int spinToken;
    private boolean spinning;

    public interface OnSpinnerListener {
        void onSpinFinished(int i, WheelItem wheelItem);

        void onSpinStarted();
    }
    public static float normalize(float f) {
        float f2 = f % 360.0f;
        return f2 < 0.0f ? f2 + 360.0f : f2;
    }

    public WheelView(Context context) {
        super(context);
        this.sectorPaint = new Paint(1);
        this.separatorPaint = new Paint(1);
        this.labelPaint = new Paint(1);
        this.labelShadowPaint = new Paint(1);
        this.platePaint = new Paint(1);
        this.plateStrokePaint = new Paint(1);
        this.hubPaint = new Paint(1);
        this.hubRingPaint = new Paint(1);
        this.deltaPaint = new Paint(1);
        this.pointerPaint = new Paint(1);
        this.pointerOutlinePaint = new Paint(1);
        this.highlightPaint = new Paint(1);
        this.clipPath = new Path();
        this.pointerPath = new Path();
        this.oval = new RectF();
        this.random = new SecureRandom();
        this.items = new ArrayList();
        this.selectedIndex = -1;
        this.spinEnabled = true;
        float f = context.getResources().getDisplayMetrics().density;
        this.density = f;
        this.scaledDensity = context.getResources().getDisplayMetrics().scaledDensity;
        this.dp = f;
        init();
    }

    private void init() {
        setClickable(true);
        setFocusable(true);
        setContentDescription("随机转盘");
        this.sectorPaint.setStyle(Paint.Style.FILL);
        this.separatorPaint.setStyle(Paint.Style.STROKE);
        this.separatorPaint.setColor(1191182335);
        this.separatorPaint.setStrokeWidth(dp(0.55f));
        this.labelPaint.setColor(-218103809);
        this.labelPaint.setTypeface(Typeface.create("sans-serif-medium", 0));
        this.labelPaint.setTextAlign(Paint.Align.CENTER);
        this.labelShadowPaint.setColor(-1275068416);
        this.labelShadowPaint.setTypeface(Typeface.create("sans-serif-medium", 0));
        this.labelShadowPaint.setTextAlign(Paint.Align.CENTER);
        this.platePaint.setStyle(Paint.Style.FILL);
        this.platePaint.setColor(-15985647);
        this.plateStrokePaint.setStyle(Paint.Style.STROKE);
        this.plateStrokePaint.setColor(-14009036);
        this.plateStrokePaint.setStrokeWidth(dp(1.1f));
        this.hubPaint.setStyle(Paint.Style.FILL);
        this.hubPaint.setColor(-15919342);
        this.hubRingPaint.setStyle(Paint.Style.STROKE);
        this.hubRingPaint.setColor(Palette.ACCENT);
        this.hubRingPaint.setStrokeWidth(dp(2.1f));
        this.deltaPaint.setColor(Palette.ACCENT);
        this.deltaPaint.setTypeface(Typeface.create("sans-serif", 1));
        this.deltaPaint.setTextAlign(Paint.Align.CENTER);
        this.pointerPaint.setStyle(Paint.Style.FILL);
        this.pointerPaint.setColor(Palette.ACCENT);
        this.pointerOutlinePaint.setStyle(Paint.Style.STROKE);
        this.pointerOutlinePaint.setColor(-12571374);
        this.pointerOutlinePaint.setStrokeWidth(dp(1.2f));
        this.highlightPaint.setStyle(Paint.Style.STROKE);
        this.highlightPaint.setColor(-335544321);
        this.highlightPaint.setStrokeWidth(dp(2.0f));
        this.highlightPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    public void setOnSpinnerListener(OnSpinnerListener onSpinnerListener) {
        this.listener = onSpinnerListener;
    }

    public void setItems(List<? extends WheelItem> list) {
        String str;
        if (this.spinning) {
            return;
        }
        this.items.clear();
        this.items.addAll(list);
        this.selectedIndex = -1;
        this.rotationDeg = this.items.isEmpty() ? 0.0f : (weightOf(this.items.get(0)) * (-180.0f)) / totalWeight();
        if (this.items.isEmpty()) {
            str = "随机转盘";
        } else {
            str = "随机转盘，当前 " + this.items.size() + " 项";
        }
        setContentDescription(str);
        invalidate();
    }

    public boolean isSpinning() {
        return this.spinning;
    }

    public void setSpinEnabled(boolean z) {
        this.spinEnabled = z;
    }

    public void cancelSpin() {
        this.spinToken++;
        this.spinning = false;
        ValueAnimator valueAnimator = this.animator;
        if (valueAnimator != null) {
            this.animator = null;
            valueAnimator.cancel();
        }
    }

    @Override
    protected void onMeasure(int i, int i2) {
        int size = View.MeasureSpec.getSize(i);
        int mode = View.MeasureSpec.getMode(i2);
        int iMin = Math.min(size, (int) dp(440.0f));
        if (mode == 1073741824) {
            iMin = View.MeasureSpec.getSize(i2);
        }
        setMeasuredDimension(size, iMin);
    }

    @Override
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        this.centerX = i / 2.0f;
        this.centerY = (i2 / 2.0f) + dp(2.0f);
        float fMin = (Math.min(i, i2) / 2.0f) - dp(20.0f);
        this.radius = fMin;
        if (fMin < dp(60.0f)) {
            this.radius = dp(60.0f);
        }
        this.hubRadius = Math.max(dp(28.0f), this.radius * 0.2f);
        RectF rectF = this.oval;
        float f = this.radius;
        rectF.set(-f, -f, f, f);
        this.clipPath.reset();
        this.clipPath.addCircle(0.0f, 0.0f, this.radius, Path.Direction.CW);
        float fDp = (-this.radius) - dp(16.0f);
        this.pointerPath.reset();
        this.pointerPath.moveTo(-dp(8.5f), fDp);
        this.pointerPath.lineTo(dp(8.5f), fDp);
        this.pointerPath.lineTo(0.0f, (-this.radius) + dp(3.0f));
        this.pointerPath.close();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        boolean z;
        super.onDraw(canvas);
        canvas.save();
        canvas.translate(this.centerX, this.centerY);
        canvas.drawCircle(0.0f, 0.0f, this.radius + dp(10.0f), this.platePaint);
        canvas.drawCircle(0.0f, 0.0f, this.radius + dp(10.0f), this.plateStrokePaint);
        canvas.drawCircle(0.0f, 0.0f, this.radius + dp(6.5f), this.plateStrokePaint);
        int size = this.items.size();
        if (size == 0) {
            this.sectorPaint.setColor(Palette.SURFACE_HIGH);
            canvas.drawCircle(0.0f, 0.0f, this.radius, this.sectorPaint);
            z = true;
        } else {
            drawWheel(canvas, size);
            z = false;
        }
        canvas.drawCircle(0.0f, 0.0f, this.hubRadius, this.hubPaint);
        this.hubRingPaint.setColor(z ? Palette.OUTLINE : Palette.ACCENT);
        this.hubRingPaint.setStrokeWidth(dp(2.1f));
        canvas.drawCircle(0.0f, 0.0f, this.hubRadius, this.hubRingPaint);
        this.hubRingPaint.setColor(z ? 1191182335 : 1777513562);
        this.hubRingPaint.setStrokeWidth(dp(1.0f));
        canvas.drawCircle(0.0f, 0.0f, this.hubRadius * 0.76f, this.hubRingPaint);
        this.deltaPaint.setColor(z ? Palette.TEXT_FAINT : Palette.ACCENT);
        this.deltaPaint.setTextSize(this.hubRadius * (z ? 0.82f : 0.94f));
        Paint.FontMetrics fontMetrics = this.deltaPaint.getFontMetrics();
        canvas.drawText(z ? "?" : "Δ", 0.0f, (-(fontMetrics.ascent + fontMetrics.descent)) / 2.0f, this.deltaPaint);
        canvas.save();
        canvas.translate(dp(1.2f), dp(2.0f));
        this.pointerPaint.setColor(1509949440);
        canvas.drawPath(this.pointerPath, this.pointerPaint);
        canvas.restore();
        this.pointerPaint.setColor(z ? Palette.TEXT_FAINT : Palette.ACCENT);
        canvas.drawPath(this.pointerPath, this.pointerPaint);
        canvas.drawPath(this.pointerPath, this.pointerOutlinePaint);
        canvas.restore();
    }

    private void drawWheel(Canvas canvas, int i) {
        int i2;
        List<WheelItem> list;
        float f = totalWeight();
        canvas.save();
        canvas.clipPath(this.clipPath);
        float fWeightOf = 0.0f;
        canvas.rotate(this.rotationDeg, 0.0f, 0.0f);
        int i3 = 0;
        float f2 = -90.0f;
        for (int i4 = 0; i4 < i; i4++) {
            WheelItem wheelItem = this.items.get(i4);
            this.sectorPaint.setColor(Palette.shade(Palette.kindColor(wheelItem.kind), (i4 & 1) == 0 ? 1.0f : 0.84f));
            float fWeightOf2 = (360.0f * weightOf(wheelItem)) / f;
            canvas.drawArc(this.oval, f2 - 0.02f, 0.04f + fWeightOf2, true, this.sectorPaint);
            f2 += fWeightOf2;
        }
        float fWeightOf3 = -90.0f;
        for (int i5 = 0; i5 < i; i5++) {
            canvas.save();
            canvas.rotate(fWeightOf3, 0.0f, 0.0f);
            canvas.drawLine(this.hubRadius * 0.86f, 0.0f, this.radius, 0.0f, this.separatorPaint);
            canvas.restore();
            fWeightOf3 += (weightOf(this.items.get(i5)) * 360.0f) / f;
        }
        drawLabels(canvas, i, f);
        int i6 = this.selectedIndex;
        if (i6 >= 0 && i6 < i && !this.spinning) {
            while (true) {
                i2 = this.selectedIndex;
                list = this.items;
                if (i3 >= i2) {
                    break;
                }
                fWeightOf += weightOf(list.get(i3));
                i3++;
            }
            canvas.drawArc(this.oval, 0.15f + (((fWeightOf * 360.0f) / f) - 90.0f), Math.max(1.2f, ((weightOf(list.get(i2)) * 360.0f) / f) - 0.3f), false, this.highlightPaint);
        }
        canvas.restore();
    }

    private void drawLabels(Canvas canvas, int i, float f) {
        float f2;
        if (i > 45) {
            f2 = 8.0f;
        } else if (i > 30) {
            f2 = 9.0f;
        } else if (i > 18) {
            f2 = 10.5f;
        } else if (i > 10) {
            f2 = 12.5f;
        } else {
            f2 = i > 5 ? 14.5f : 16.0f;
        }
        float f3 = f2 * this.scaledDensity;
        this.labelPaint.setTextSize(f3);
        this.labelPaint.setLetterSpacing(0.015f);
        this.labelShadowPaint.setTextSize(f3);
        this.labelShadowPaint.setLetterSpacing(0.015f);
        Paint.FontMetrics fontMetrics = this.labelPaint.getFontMetrics();
        float f4 = 0.5f;
        float fDp = (this.radius - ((fontMetrics.descent - fontMetrics.ascent) * 0.5f)) - dp(6.0f);
        float f5 = (-(fontMetrics.ascent + fontMetrics.descent)) / 2.0f;
        int i2 = 0;
        float f6 = -90.0f;
        while (true) {
            float fMax = 1.0f;
            if (i2 < i) {
                WheelItem wheelItem = this.items.get(i2);
                String str = wheelItem.name;
                float fWeightOf = (weightOf(wheelItem) * 360.0f) / f;
                float f7 = (fWeightOf * f4) + f6;
                f6 += fWeightOf;
                this.labelPaint.setTextScaleX(1.0f);
                this.labelShadowPaint.setTextScaleX(1.0f);
                float fMeasureText = this.labelPaint.measureText(str);
                int i3 = i2;
                float fDp2 = ((float) ((((double) fDp) * 6.283185307179586d) * (((double) fWeightOf) / 360.0d))) - dp(4.0f);
                if (fMeasureText > fDp2 && fMeasureText > 0.0f) {
                    fMax = Math.max(0.45f, fDp2 / fMeasureText);
                }
                this.labelPaint.setTextScaleX(fMax);
                this.labelShadowPaint.setTextScaleX(fMax);
                canvas.save();
                canvas.rotate(f7, 0.0f, 0.0f);
                canvas.translate(fDp, 0.0f);
                float fNormalize = normalize(f7 + this.rotationDeg);
                if (fNormalize > 0.0f && fNormalize < 180.0f) {
                    canvas.rotate(-90.0f, 0.0f, 0.0f);
                } else {
                    canvas.rotate(90.0f, 0.0f, 0.0f);
                }
                canvas.drawText(str, 0.0f, dp(0.45f) + f5, this.labelShadowPaint);
                canvas.drawText(str, 0.0f, f5, this.labelPaint);
                canvas.restore();
                i2 = i3 + 1;
                f4 = 0.5f;
            } else {
                this.labelPaint.setTextScaleX(1.0f);
                this.labelShadowPaint.setTextScaleX(1.0f);
                return;
            }
        }
    }

    public void startSpin() {
        if (this.spinning || !this.spinEnabled || this.items.isEmpty()) {
            return;
        }
        this.spinning = true;
        this.selectedIndex = -1;
        final int i = this.spinToken + 1;
        this.spinToken = i;
        float f = totalWeight();
        float fNextDouble = (float) (this.random.nextDouble() * ((double) f));
        int targetIndex = this.items.size() - 1;
        int i2 = 0;
        float f2 = 0.0f;
        while (true) {
            if (i2 >= this.items.size()) {
                f2 = 0.0f;
                break;
            }
            float fWeightOf = weightOf(this.items.get(i2)) + f2;
            if (fNextDouble < fWeightOf) {
                targetIndex = i2;
                break;
            } else {
                i2++;
                f2 = fWeightOf;
            }
        }
        final int size = targetIndex;
        float fNormalize = normalize(normalize(360.0f - (((f2 + (weightOf(this.items.get(size)) * 0.5f)) * 360.0f) / f)) - normalize(this.rotationDeg));
        final float f3 = this.rotationDeg;
        final float fNextInt = ((this.random.nextInt(2) + 3) * 360.0f) + f3 + fNormalize;
        OnSpinnerListener onSpinnerListener = this.listener;
        if (onSpinnerListener != null) {
            onSpinnerListener.onSpinStarted();
        }
        invalidate();
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
        this.animator = valueAnimatorOfFloat;
        valueAnimatorOfFloat.setDuration(this.random.nextInt(700) + 3200);
        this.animator.setInterpolator(new DecelerateInterpolator(2.2f));
        this.animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                WheelView.this.onSpinAnimationUpdate(f3, fNextInt, valueAnimator);
            }
        });
        this.animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animator) {
                if (i == WheelView.this.spinToken) {
                    WheelView.this.spinning = false;
                    WheelView.this.rotationDeg = WheelView.normalize(fNextInt);
                    WheelView.this.selectedIndex = size;
                    WheelView.this.animator = null;
                    WheelView.this.invalidate();
                    WheelView.this.performHapticFeedback(0);
                    if (WheelView.this.listener != null) {
                        WheelView.this.listener.onSpinFinished(size, (WheelItem) WheelView.this.items.get(size));
                    }
                }
            }
        });
        this.animator.start();
    }
    void onSpinAnimationUpdate(float f, float f2, ValueAnimator valueAnimator) {
        this.rotationDeg = f + ((f2 - f) * ((Float) valueAnimator.getAnimatedValue()).floatValue());
        invalidate();
    }

    private static float weightOf(WheelItem wheelItem) {
        return Math.max(1.0E-4f, wheelItem.weight);
    }

    private float totalWeight() {
        Iterator<WheelItem> it = this.items.iterator();
        float fWeightOf = 0.0f;
        while (it.hasNext()) {
            fWeightOf += weightOf(it.next());
        }
        return Math.max(1.0E-4f, fWeightOf);
    }

    private float dp(float f) {
        return f * this.density;
    }

    @Override
    public boolean onTouchEvent(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            this.downX = motionEvent.getX();
            this.downY = motionEvent.getY();
            if (getParent() != null) {
                getParent().requestDisallowInterceptTouchEvent(true);
            }
        } else if (actionMasked == 1) {
            if (getParent() != null) {
                getParent().requestDisallowInterceptTouchEvent(false);
            }
            if (Math.hypot(motionEvent.getX() - this.downX, motionEvent.getY() - this.downY) < dp(12.0f)) {
                performClick();
            }
        } else if (actionMasked != 2) {
            if (actionMasked == 3) {
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
            } else {
                return super.onTouchEvent(motionEvent);
            }
        } else if (Math.hypot(motionEvent.getX() - this.downX, motionEvent.getY() - this.downY) > dp(5.0f) && getParent() != null) {
            getParent().requestDisallowInterceptTouchEvent(false);
        }
        return true;
    }

    @Override
    public boolean performClick() {
        super.performClick();
        startSpin();
        return true;
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelSpin();
        super.onDetachedFromWindow();
    }
}
