package org.telegram.ui.Components.Premium;

import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Shader;


import org.telegram.ui.ActionBar.Theme;

public class PremiumGradient {

    private final PremiumGradientTools mainGradient = new PremiumGradientTools(Theme.key_premiumGradient1, Theme.key_premiumGradient2, Theme.key_premiumGradient3, Theme.key_premiumGradient4);
//    private final GradientTools grayGradient = new GradientTools(Theme.key_windowBackgroundWhiteGrayText7, Theme.key_windowBackgroundWhiteGrayText7, Theme.key_windowBackgroundWhiteGrayText7);
    Paint lockedPremiumPaint;

    private final static int size = 100;
    private final static int sizeHalf = 100 >> 1;

    private static PremiumGradient instance;

    // LoogriGram: the Premium stars drawn beside names and in menus, the golden
    // one included, went with everything that drew them. createGradientDrawable
    // and its InternalDrawable, which tinted the doubled-limits sheet's icons,
    // went with that sheet.

    public static PremiumGradient getInstance() {
        if (instance == null) {
            instance = new PremiumGradient();
        }
        return instance;
    }

    private PremiumGradient() {
        mainGradient.chekColors();
    }

    public void updateMainGradientMatrix(int x, int y, int width, int height, float xOffset, float yOffset) {
        mainGradient.gradientMatrix(x, y, width, height, xOffset, yOffset);
    }

    public Paint getPremiumLocakedPaint() {
        if (lockedPremiumPaint == null) {
            lockedPremiumPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        }
        lockedPremiumPaint.setColor(Theme.getColor(Theme.key_featuredStickers_addButton));
        return lockedPremiumPaint;
    }

    // LoogriGram: the Premium gradient is the plain button colour, for everyone.
    public Paint getMainGradientPaint() {
        return getPremiumLocakedPaint();
    }

    //help with update colors and position
    public static class PremiumGradientTools {

        private final Theme.ResourcesProvider resourcesProvider;

        public float cx = 0.5f;
        public float cy = 0.5f;
        Shader shader;
        final Matrix matrix = new Matrix();
        public final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        final int colorKey1, colorKey2, colorKey3, colorKey4, colorKey5;
        final int colors[] = new int[5];
        public boolean exactly;
        // LoogriGram: darkColors went - only the removed GradientHeaderActivity (Premium/boost
        // headers) set it; colours are never darkened.

        public float x1 = 0f, y1 = 1f, x2 = 1.5f, y2 = 0f;

        // LoogriGram: the 3-argument PremiumGradientTools constructor deleted - uncalled since
        // emoji statuses stopped being drawn.

        public PremiumGradientTools(int colorKey1, int colorKey2, int colorKey3, int colorKey4) {
            this(colorKey1, colorKey2, colorKey3, colorKey4, -1);
        }

        public PremiumGradientTools(int colorKey1, int colorKey2, int colorKey3, int colorKey4, int colorKey5) {
            this(colorKey1, colorKey2, colorKey3, colorKey4, -1, null);
        }

        public PremiumGradientTools(int colorKey1, int colorKey2, int colorKey3, int colorKey4, int colorKey5, Theme.ResourcesProvider resourcesProvider) {
            this.resourcesProvider = resourcesProvider;
            this.colorKey1 = colorKey1;
            this.colorKey2 = colorKey2;
            this.colorKey3 = colorKey3;
            this.colorKey4 = colorKey4;
            this.colorKey5 = colorKey5;
        }

        // LoogriGram: gradientMatrix() deleted - the "+N" Premium badge of AvatarsImageView,
        // deleted, was the last to call it.

        public void gradientMatrix(int x, int y, int x1, int y1, float xOffset, float yOffset) {
            chekColors();
            if (exactly) {
                int height = y1 - y;
                float sx = (x1 - x) / (float) size;
                float sy = height / (float) size;

                matrix.reset();
                matrix.postScale(sx, sy, 100 * cx, 100 * cy);
                matrix.postTranslate(xOffset, yOffset);
                shader.setLocalMatrix(matrix);
            } else {
                int height = y1 - y;
                int gradientHeight = height + height;
                float sx = (x1 - x) / (float) size;
                float sy = gradientHeight / (float) size;

                chekColors();
                matrix.reset();
                matrix.postScale(sx, sy, 75, sizeHalf);
                matrix.postTranslate(xOffset, -gradientHeight + yOffset);
                shader.setLocalMatrix(matrix);
            }
        }

        protected int getThemeColorByKey(int key) {
            return Theme.getColor(key, resourcesProvider);
        }

        private void chekColors() {
            int c1 = getThemeColorByKey(colorKey1);
            int c2 = getThemeColorByKey(colorKey2);
            int c3 = colorKey3 < 0 ? 0 : getThemeColorByKey(colorKey3);
            int c4 = colorKey4 < 0 ? 0 : getThemeColorByKey(colorKey4);
            int c5 = colorKey5 < 0 ? 0 : getThemeColorByKey(colorKey5);
            if (shader == null || colors[0] != c1 || colors[1] != c2 || colors[2] != c3 || colors[3] != c4 || colors[4] != c5) {
                colors[0] = c1;
                colors[1] = c2;
                colors[2] = c3;
                colors[3] = c4;
                colors[4] = c5;
                if (c3 == 0) {
                    shader = new LinearGradient(size * x1, size * y1, size * x2, size * y2, new int[]{colors[0], colors[1]}, new float[]{0, 1f}, Shader.TileMode.CLAMP);
                } else if (c4 == 0) {
                    shader = new LinearGradient(size * x1, size * y1, size * x2, size * y2, new int[]{colors[0], colors[1], colors[2]}, new float[]{0, 0.5f, 1f}, Shader.TileMode.CLAMP);
                } else if (c5 == 0) {
                    shader = new LinearGradient(size * x1, size * y1, size * x2, size * y2, new int[]{colors[0], colors[1], colors[2], colors[3]}, new float[]{0, 0.5f, 0.78f, 1f}, Shader.TileMode.CLAMP);
                } else {
                    shader = new LinearGradient(size * x1, size * y1, size * x2, size * y2, new int[]{colors[0], colors[1], colors[2], colors[3], colors[4]}, new float[]{0, 0.425f, 0.655f, 0.78f, 1f}, Shader.TileMode.CLAMP);
                }
                shader.setLocalMatrix(matrix);
                paint.setShader(shader);
            }
        }
    }
}
