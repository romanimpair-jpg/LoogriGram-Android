package org.telegram.ui.bots;

import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.util.SparseIntArray;

import androidx.core.graphics.ColorUtils;

import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.Theme;

// LoogriGram: moved out of BotWebViewMenuContainer, which nothing ever created
// (upstream neither) and which is deleted; BotWebViewSheet and ChatAttachAlert
// use it. Only the three colours something reads are kept: the submenu and
// dialog-selector ones fed only upstream's commented-out popup colouring.
public class ActionBarColorsAnimating {

    private final SparseIntArray fromColors = new SparseIntArray();
    private final SparseIntArray toColors = new SparseIntArray();

    private final int[] colorKeys = new int[]{
            Theme.key_windowBackgroundWhiteBlackText,
            Theme.key_actionBarWhiteSelector,
            Theme.key_sheet_scrollUp
    };

    private float progress;

    public void setFrom(int actionBarColor, Theme.ResourcesProvider resourcesProvider) {
        updateColors(fromColors, actionBarColor, resourcesProvider);
    }

    public void setTo(int actionBarColor, Theme.ResourcesProvider resourcesProvider) {
        updateColors(toColors, actionBarColor, resourcesProvider);
    }

    private void updateColors(SparseIntArray colors, int actionBarColor, Theme.ResourcesProvider resourcesProvider) {
        if (actionBarColor == 0) {
            for (int i = 0; i < colorKeys.length; i++) {
                int key = colorKeys[i];
                colors.put(key, Theme.getColor(key, resourcesProvider));
            }
        } else {
            int color = ColorUtils.calculateLuminance(actionBarColor) < 0.5f ? Color.WHITE : Color.BLACK;
            for (int i = 0; i < colorKeys.length; i++) {
                int key = colorKeys[i];
                if (key == Theme.key_sheet_scrollUp) {
                    colors.put(key, ColorUtils.blendARGB(actionBarColor, color, 0.5f));
                } else if (key == Theme.key_actionBarWhiteSelector) {
                    colors.put(key, ColorUtils.setAlphaComponent(color, 60));
                } else {
                    colors.put(key, color);
                }
            }
        }
    }

    public int getColor(int key) {
        return ColorUtils.blendARGB(fromColors.get(key), toColors.get(key), progress);
    }

    public void updateActionBar(ActionBar actionBar, float progress) {
        this.progress = progress;
        actionBar.setTitleColor(getColor(Theme.key_windowBackgroundWhiteBlackText));
        actionBar.setSubtitleColor(Theme.multAlpha(getColor(Theme.key_windowBackgroundWhiteBlackText), .45f));
        actionBar.setItemsColor(getColor(Theme.key_windowBackgroundWhiteBlackText), false);
        if (actionBar.backButtonImageView != null) {
            actionBar.backButtonImageView.setColorFilter(new PorterDuffColorFilter(getColor(Theme.key_windowBackgroundWhiteBlackText), PorterDuff.Mode.SRC_IN));
        }
        actionBar.setItemsBackgroundColor(getColor(Theme.key_actionBarWhiteSelector), false);
    }
}
