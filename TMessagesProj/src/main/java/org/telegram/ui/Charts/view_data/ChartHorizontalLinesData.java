package org.telegram.ui.Charts.view_data;

import android.graphics.Canvas;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.AnimatedEmojiSpan;

public class ChartHorizontalLinesData {

    public long[] values;
    public CharSequence[] valuesStr;
    public CharSequence[] valuesStr2;
    private StaticLayout[] layouts;
    private StaticLayout[] layouts2;
    public int alpha;

    public int fixedAlpha = 255;

    // LoogriGram: no text paints - they drew the TON and Stars glyphs of earnings amounts, and
    // channel earnings went.
    public ChartHorizontalLinesData(
        long newMaxHeight,
        long newMinHeight,
        boolean useMinHeight,
        float k) {
        if (!useMinHeight) {
            long v = newMaxHeight;
            if (newMaxHeight > 100) {
                v = round(newMaxHeight);
            }

            long step = Math.max(1, (long) Math.ceil(v / 5.0));

            int n;
            if (v < 6) {
                n = (int) Math.max(2, v + 1);
            } else if (v / 2 < 6) {
                n = (int) (v / 2 + 1);
                if (v % 2 != 0) {
                    n++;
                }
            } else {
                n = 6;
            }

            values = new long[n];
            valuesStr = new CharSequence[n];
            layouts = new StaticLayout[n];
            if (k > 0) {
                valuesStr2 = new CharSequence[n];
                layouts2 = new StaticLayout[n];
            }
            boolean skipFloatValues = step / k < 1;
            for (int i = 1; i < n; i++) {
                values[i] = i * step;
                valuesStr[i] = format(values[i]);
                if (k > 0) {
                    float v2 = (values[i] / k);
                    if (skipFloatValues) {
                        if (v2 - ((long) v2) < 0.01f) {
                            valuesStr2[i] = format((long) v2);
                        } else {
                            valuesStr2[i] = "";
                        }
                    } else {
                        valuesStr2[i] = format((long) v2);
                    }
                }
            }
        } else {
            int n;
            long dif = newMaxHeight - newMinHeight;
            float step;
            if (dif == 0) {
                newMinHeight--;
                n = 3;
                step = 1f;
            } else if (dif < 6) {
                n = (int) Math.max(2, dif + 1);
                step = 1f;
            } else if (dif / 2 < 6) {
                n = (int) (dif / 2 + dif % 2 + 1);
                step = 2f;
            } else {
                step = (newMaxHeight - newMinHeight) / 5f;
                if (step <= 0) {
                    step = 1;
                    n = (int) (Math.max(2, newMaxHeight - newMinHeight + 1));
                } else {
                    n = 6;
                }
            }

            values = new long[n];
            valuesStr = new CharSequence[n];
            layouts = new StaticLayout[n];
            if (k > 0) {
                valuesStr2 = new CharSequence[n];
                layouts2 = new StaticLayout[n];
            }
            boolean skipFloatValues = step / k < 1;
            for (int i = 0; i < n; i++) {
                values[i] = newMinHeight + (long) (i * step);
                valuesStr[i] = format(newMinHeight + (long) (i * step));
                if (k > 0) {
                    float v = (values[i] / k);
                    if (skipFloatValues) {
                        if (v - ((long) v) < 0.01f) {
                            valuesStr2[i] = format((long) v);
                        } else {
                            valuesStr2[i] = "";
                        }
                    } else {
                        valuesStr2[i] = format((long) v);
                    }
                }
            }
        }
    }

    // LoogriGram: TON and Stars axes are gone with the revenue graphs.
    public CharSequence format(long v) {
        return AndroidUtilities.formatWholeNumber((int) v, 0);
    }

    public static long lookupHeight(long maxValue) {
        long v = maxValue;
        if (maxValue > 100) {
            v = round(maxValue);
        }

        long step = (long) Math.ceil(v / 5f);
        return step * 5;
    }

    private static long round(long maxValue) {
        float k = maxValue / 5;
        if (k % 10 == 0) return maxValue;
        else return ((maxValue / 10 + 1) * 10);
    }

    public void drawText(Canvas canvas, int a, int i, float x, float y, TextPaint paint) {
        StaticLayout layout = (a == 0 ? layouts : layouts2)[i];
        if (layout == null) {
            CharSequence string = (a == 0 ? valuesStr : valuesStr2)[i];
            (a == 0 ? layouts : layouts2)[i] = layout = new StaticLayout(
                string,
                paint,
                AndroidUtilities.displaySize.x,
                Layout.Alignment.ALIGN_NORMAL,
                1f, 0f, false
            );
        }
        canvas.save();
        canvas.translate(x, y + paint.ascent());
        layout.draw(canvas);
        canvas.restore();
    }

}
