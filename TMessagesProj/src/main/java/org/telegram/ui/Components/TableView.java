package org.telegram.ui.Components;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;


import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.Emoji;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.browser.Browser;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.SimpleTextView;
import org.telegram.ui.ActionBar.TextViewWithLoading;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.SessionCell;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.Components.spoilers.SpoilersTextView;
import org.telegram.ui.LaunchActivity;
import org.telegram.ui.Stories.recorder.HintView2;

import java.util.ArrayList;
import java.util.HashMap;

public class TableView extends TableLayout {

    // LoogriGram: moved out of StarsIntroActivity.StarsTransactionView, the
    // Stars transaction list, which is deleted; addRowUser still draws a
    // platform icon with it. The gift sheet's rows (a wallet address, a user
    // with their emoji status, a date) went with that sheet.
    public static HashMap<String, CombinedDrawable> cachedPlatformDrawables;
    public static CombinedDrawable getPlatformDrawable(String platform) {
        return getPlatformDrawable(platform, 44);
    }
    public static CombinedDrawable getPlatformDrawable(String platform, int sz) {
        if (sz != 44) return SessionCell.createDrawable(sz, platform);
        if (cachedPlatformDrawables == null) {
            cachedPlatformDrawables = new HashMap<>();
        }
        CombinedDrawable drawable = cachedPlatformDrawables.get(platform);
        if (drawable == null) {
            cachedPlatformDrawables.put(platform, drawable = SessionCell.createDrawable(44, platform));
        }
        return drawable;
    }

    private final Theme.ResourcesProvider resourcesProvider;

    private final Path path = new Path();
    private final float[] radii = new float[8];
    private final Paint backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final float w = Math.max(1, dp(.66f));
    private final float hw = w / 2f;

    public TableView(Context context, Theme.ResourcesProvider resourcesProvider) {
        super(context);
        this.resourcesProvider = resourcesProvider;
        setClipToPadding(false);
        setColumnStretchable(1, true);
    }

    public void clear() {
        removeAllViews();
    }

    public TableRow addRow(CharSequence title, View content) {
        TableRow row = new TableRow(getContext());
        TableRow.LayoutParams lp;
        lp = new TableRow.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT);
        row.addView(new TableRowTitle(this, title), lp);
        lp = new TableRow.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        row.addView(new TableRowContent(this, content), lp);
        addView(row);
        return row;
    }

    public TableRow addRowUnpadded(CharSequence title, View content) {
        TableRow row = new TableRow(getContext());
        TableRow.LayoutParams lp;
        lp = new TableRow.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT);
        row.addView(new TableRowTitle(this, title), lp);
        lp = new TableRow.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        row.addView(new TableRowContent(this, content, true), lp);
        addView(row);
        return row;
    }

    // LoogriGram: addRowMonospaced() and addRowLink() deleted - unused since the Stars and TON
    // wallet went.
    // LoogriGram: addRowUser() deleted - unused since the gift sheet and gift data went.

    public TableRow addRow(CharSequence title, CharSequence text) {
        return addRow(title, text, null);
    }

    public TableRow addRow(CharSequence title, CharSequence text, ButtonSpan.TextViewButtons[] textViewRef) {
        return addRow(title, text, null, textViewRef);
    }

    public TableRow addRow(CharSequence title, CharSequence text, TableRowTitle[] titleRef, ButtonSpan.TextViewButtons[] textViewRef) {
        ButtonSpan.TextViewButtons textView = new ButtonSpan.TextViewButtons(getContext());
        textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider));
        textView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        textView.setText(Emoji.replaceEmoji(text, textView.getPaint().getFontMetricsInt(), false));
        NotificationCenter.listenEmojiLoading(textView);

        TableRow row = new TableRow(getContext());
        TableRow.LayoutParams lp;
        lp = new TableRow.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT);
        TableRowTitle tableRowTitle = new TableRowTitle(this, title);
        if (titleRef != null) {
            titleRef[0] = tableRowTitle;
        }

        row.addView(tableRowTitle, lp);
        lp = new TableRow.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        row.addView(new TableRowContent(this, textView), lp);
        addView(row);

        if (textViewRef != null) {
            textViewRef[0] = textView;
        }

        return row;
    }

    public TableRow addRow(CharSequence title, CharSequence text, CharSequence buttonText, Runnable buttonOnClick) {
        return addRow(title, text, buttonText, buttonOnClick, null);
    }

    public TableRow addRow(CharSequence title, CharSequence text, CharSequence buttonText, Runnable buttonOnClick, Integer buttonColor) {
        final ButtonSpan.TextViewButtons textView = new ButtonSpan.TextViewButtons(getContext());
        textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider));
        textView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        final SpannableStringBuilder ssb = new SpannableStringBuilder(Emoji.replaceEmoji(text, textView.getPaint().getFontMetricsInt(), false));
        if (buttonText != null) {
            ssb.append(" ").append(ButtonSpan.make(buttonText, buttonOnClick, resourcesProvider, buttonColor));
        }
        textView.setText(ssb);
        NotificationCenter.listenEmojiLoading(textView);

        final TableRow row = new TableRow(getContext());
        TableRow.LayoutParams lp;
        lp = new TableRow.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT);
        row.addView(new TableRowTitle(this, title), lp);
        lp = new TableRow.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        row.addView(new TableRowContent(this, textView), lp);
        addView(row);

        return row;
    }

    public TableRowFullContent addFullRow(CharSequence text) {
        SpoilersTextView textView = new SpoilersTextView(getContext());
        textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider));
        textView.setLinkTextColor(Theme.getColor(Theme.key_chat_messageLinkIn, resourcesProvider));
        textView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        text = Emoji.replaceEmoji(text, textView.getPaint().getFontMetricsInt(), false);
        textView.setText(text);
        NotificationCenter.listenEmojiLoading(textView);
        textView.setPadding(dp(12.66f), dp(9.33f), dp(12.66f), dp(9.33f));

        final TableRow row = new TableRow(getContext());
        TableRow.LayoutParams lp;
        lp = new TableRow.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT);
        lp.span = 2;
        final TableRowFullContent cell = new TableRowFullContent(this, textView, true);
        row.addView(cell, lp);
        addView(row);
        return cell;
    }

    public void addFullRow(CharSequence text, ArrayList<TLRPC.MessageEntity> entities) {
        AnimatedEmojiSpan.TextViewEmojis textView = new AnimatedEmojiSpan.TextViewEmojis(getContext());
        textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider));
        textView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        text = new SpannableStringBuilder(text);
        MessageObject.addEntitiesToText(text, entities, false, false, false, false);
        text = Emoji.replaceEmoji(text, textView.getPaint().getFontMetricsInt(), false);
        text = MessageObject.replaceAnimatedEmoji(text, entities, textView.getPaint().getFontMetricsInt());
        textView.setText(text);
        NotificationCenter.listenEmojiLoading(textView);

        TableRow row = new TableRow(getContext());
        TableRow.LayoutParams lp;
        lp = new TableRow.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT);
        lp.span = 2;
        row.addView(new TableRowFullContent(this, textView), lp);
        addView(row);
    }

    public static class TableRowTitle extends TextView {

        private final TableView table;
        private final Theme.ResourcesProvider resourcesProvider;

        public TableRowTitle(TableView table, CharSequence title) {
            super(table.getContext());
            this.table = table;
            this.resourcesProvider = table.resourcesProvider;

            setPadding(dp(12.66f), dp(9.33f), dp(12.66f), dp(9.33f));
            setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider));
            setTypeface(AndroidUtilities.bold());
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            setText(title);
        }

        private boolean first, last;

        public void setFirstLast(boolean first, boolean last) {
            if (this.first != first || this.last != last) {
                this.first = first;
                this.last = last;
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (first || last) {
                final float r = dp(10);
                table.radii[0] = table.radii[1] = first ? r : 0; // top left
                table.radii[2] = table.radii[3] = 0; // top right
                table.radii[4] = table.radii[5] = 0; // bottom right
                table.radii[6] = table.radii[7] = last ? r : 0; // bottom left
                table.path.rewind();
                AndroidUtilities.rectTmp.set(table.hw, table.hw, getWidth() + table.hw, getHeight() + table.hw * dp(last ? -1 : +1));
                table.path.addRoundRect(AndroidUtilities.rectTmp, table.radii, Path.Direction.CW);
                canvas.drawPath(table.path, table.backgroundPaint);
                canvas.drawPath(table.path, table.borderPaint);
            } else {
                canvas.drawRect(table.hw, table.hw, getWidth() + table.hw, getHeight() + table.hw, table.backgroundPaint);
                canvas.drawRect(table.hw, table.hw, getWidth() + table.hw, getHeight() + table.hw, table.borderPaint);
            }
            super.onDraw(canvas);
        }
    }

    public static class TableRowFullContent extends FrameLayout {

        private final TableView table;
        private final Theme.ResourcesProvider resourcesProvider;
        private boolean filled;

        public TableRowFullContent(TableView table, View content) {
            this(table, content, false);
        }

        public TableRowFullContent(TableView table, View content, boolean unpadded) {
            super(table.getContext());
            this.table = table;
            this.resourcesProvider = table.resourcesProvider;

            setWillNotDraw(false);
            if (!unpadded) {
                setPadding(dp(12.66f), dp(9.33f), dp(12.66f), dp(9.33f));
            }
            addView(content, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        }

        private boolean first, last;

        public void setFirstLast(boolean first, boolean last) {
            if (this.first != first || this.last != last) {
                this.first = first;
                this.last = last;
                invalidate();
            }
        }

        public void setFilled(boolean filled) {
            this.filled = filled;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (first || last) {
                final float r = dp(10);
                table.radii[0] = table.radii[1] = first ? r : 0; // top left
                table.radii[2] = table.radii[3] = first ? r : 0; // top right
                table.radii[4] = table.radii[5] = last ? r : 0; // bottom right
                table.radii[6] = table.radii[7] = last ? r : 0; // bottom left
                table.path.rewind();
                AndroidUtilities.rectTmp.set(table.hw, table.hw, getWidth() - table.hw, getHeight() + table.hw * dp(last ? -1f : +1f));
                table.path.addRoundRect(AndroidUtilities.rectTmp, table.radii, Path.Direction.CW);
                if (filled) canvas.drawPath(table.path, table.backgroundPaint);
                canvas.drawPath(table.path, table.borderPaint);
            } else {
                if (filled) canvas.drawRect(table.hw, table.hw, getWidth() + table.hw, getHeight() + table.hw, table.backgroundPaint);
                canvas.drawRect(table.hw, table.hw, getWidth() - table.hw, getHeight() + table.hw, table.borderPaint);
            }
            super.onDraw(canvas);
        }
    }

    public static class TableRowContent extends FrameLayout {

        private final TableView table;
        private final Theme.ResourcesProvider resourcesProvider;

        public TableRowContent(TableView table, View content) {
            this(table, content, false);
        }

        public TableRowContent(TableView table, View content, boolean unpadded) {
            super(table.getContext());
            this.table = table;
            this.resourcesProvider = table.resourcesProvider;

            setWillNotDraw(false);
            if (!unpadded) {
                setPadding(dp(12.66f), dp(9.33f), dp(12.66f), dp(9.33f));
            }
            addView(content, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        }

        private boolean first, last;
        private boolean left = false, right = true;

        public void setFirstLast(boolean first, boolean last) {
            if (this.first != first || this.last != last) {
                this.first = first;
                this.last = last;
                invalidate();
            }
        }

        public void setLeftRight(boolean left, boolean right) {
            if (this.left != left || this.right != right) {
                this.left = left;
                this.right = right;
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (first || last) {
                final float r = dp(10);
                table.radii[0] = table.radii[1] = first && left ? r : 0; // top left
                table.radii[2] = table.radii[3] = first && right ? r : 0; // top right
                table.radii[4] = table.radii[5] = last && right ? r : 0; // bottom right
                table.radii[6] = table.radii[7] = last && left ? r : 0; // bottom left
                table.path.rewind();
                AndroidUtilities.rectTmp.set(table.hw, table.hw, getWidth() - table.hw, getHeight() + table.hw * dp(last ? -1f : +1f));
                if (!right) {
                    AndroidUtilities.rectTmp.right += table.w;
                }
                table.path.addRoundRect(AndroidUtilities.rectTmp, table.radii, Path.Direction.CW);
                canvas.drawPath(table.path, table.borderPaint);
            } else {
                canvas.drawRect(table.hw, table.hw, getWidth() - table.hw, getHeight() + table.hw, table.borderPaint);
            }
            super.onDraw(canvas);
        }
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);

        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(w);
        borderPaint.setColor(Theme.getColor(Theme.key_table_border, resourcesProvider));
        backgroundPaint.setStyle(Paint.Style.FILL);
        backgroundPaint.setColor(Theme.getColor(Theme.key_table_background, resourcesProvider));

        final int height = getChildCount();
        for (int y = 0; y < height; ++y) {
            if (!(getChildAt(y) instanceof TableRow))
                continue;
            TableRow row = (TableRow) getChildAt(y);
            final int width = row.getChildCount();
            for (int x = 0; x < width; ++x) {
                View child = row.getChildAt(x);
                if (child instanceof TableRowTitle) {
                    ((TableRowTitle) child).setFirstLast(y == 0, y == height - 1);
                } else if (child instanceof TableRowContent) {
                    ((TableRowContent) child).setFirstLast(y == 0, y == height - 1);
                    ((TableRowContent) child).setLeftRight(x == 0, x == width - 1);
                } else if (child instanceof TableRowFullContent) {
                    ((TableRowFullContent) child).setFirstLast(y == 0, y == height - 1);
                }
            }
        }
    }

}
