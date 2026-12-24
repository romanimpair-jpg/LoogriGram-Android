package org.telegram.ui.Stories.recorder;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.AndroidUtilities.dpf2;
import static org.telegram.messenger.LocaleController.formatPluralStringComma;
import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.Gravity;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;


import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.Emoji;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.SimpleTextView;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.CheckBox2;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RadioButton;


// LoogriGram: this was the sheet where a story's audience, comments and
// screenshots were chosen before posting or editing. Stories are not posted
// here; what is left is the user row UniversalAdapter lists. The privacy
// model the story viewer read (StoryPrivacy, with its Everyone, Contacts,
// Close Friends and Selected Contacts types) and the row's setType for those
// outlived the viewer; they went with the contacts (2026-12-06).
public class StoryPrivacyBottomSheet {

    public static class UserCell extends FrameLayout {

        private final Theme.ResourcesProvider resourcesProvider;

        private final AvatarDrawable avatarDrawable = new AvatarDrawable();
        private final BackupImageView imageView;

        private final SimpleTextView titleTextView;
        private final SimpleTextView subtitleTextView;

        public final CheckBox2 checkBox;
        public final RadioButton radioButton;

        private final Paint dividerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private boolean sendAs = false;
        private boolean needCheck = true;
        // LoogriGram: drawArrow was cleared only by the removed story audience sheet (when the
        // posting peer couldn't change); always true, so onDraw() no longer tests it.

        public UserCell(Context context, Theme.ResourcesProvider resourcesProvider) {
            super(context);
            this.resourcesProvider = resourcesProvider;

            avatarDrawable.setRoundRadius(AndroidUtilities.dp(40));

            imageView = new BackupImageView(context);
            imageView.setRoundRadius(AndroidUtilities.dp(20));
            addView(imageView);

            titleTextView = new SimpleTextView(context);
            titleTextView.setTypeface(AndroidUtilities.bold());
            titleTextView.setTextSize(16);
            titleTextView.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, resourcesProvider));
            titleTextView.setGravity(LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT);
            NotificationCenter.listenEmojiLoading(titleTextView);
            addView(titleTextView);

            subtitleTextView = new SimpleTextView(context);
            subtitleTextView.setTextSize(14);
            subtitleTextView.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, resourcesProvider));
            subtitleTextView.setGravity(LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT);
            NotificationCenter.listenEmojiLoading(subtitleTextView);
            addView(subtitleTextView);

            checkBox = new CheckBox2(context, 21, resourcesProvider);
            checkBox.setColor(Theme.key_dialogRoundCheckBox, Theme.key_checkboxDisabled, Theme.key_dialogRoundCheckBoxCheck);
            checkBox.setDrawUnchecked(true);
            checkBox.setDrawBackgroundAsArc(10);
            addView(checkBox);
            checkBox.setChecked(false, false);
            checkBox.setVisibility(View.GONE);

            radioButton = new RadioButton(context);
            radioButton.setSize(AndroidUtilities.dp(20));
            radioButton.setColor(Theme.getColor(Theme.key_checkboxDisabled, resourcesProvider), Theme.getColor(Theme.key_dialogRadioBackgroundChecked, resourcesProvider));
            addView(radioButton);
            radioButton.setVisibility(View.GONE);

            updateLayouts();
        }

        private void updateLayouts() {
            imageView.setLayoutParams(LayoutHelper.createFrame(40, 40, Gravity.CENTER_VERTICAL | (LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT), needCheck ? 53 : 16, 0, needCheck ? 53 : 16, 0));
            titleTextView.setLayoutParams(LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL | (LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT), LocaleController.isRTL ? 20 : (needCheck ? 105 : 68), 0, LocaleController.isRTL ? (needCheck ? 105 : 68) : 20, 0));
            subtitleTextView.setLayoutParams(LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL | (LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT), LocaleController.isRTL ? 20 : (needCheck ? 105 : 68), 0, LocaleController.isRTL ? (needCheck ? 105 : 68) : 20, 0));
            checkBox.setLayoutParams(LayoutHelper.createFrame(24, 24, Gravity.CENTER_VERTICAL | (LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT), 13, 0, 14, 0));
            radioButton.setLayoutParams(LayoutHelper.createFrame(22, 22, Gravity.CENTER_VERTICAL | (LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT), 14, 0, 15, 0));
        }

        public void setIsSendAs(boolean isSendAs, boolean needsCheck) {
            sendAs = isSendAs;
            if (needsCheck != needCheck) {
                this.needCheck = needsCheck;
                updateLayouts();
            }
            if (!needCheck) {
                radioButton.setVisibility(View.GONE);
                checkBox.setVisibility(View.GONE);
            }
            setWillNotDraw(!(needDivider || (!needCheck && sendAs)));
        }

        public void setChecked(boolean checked, boolean animated) {
            if (checkBox.getVisibility() == View.VISIBLE) {
                checkBox.setChecked(checked, animated);
            }
            if (radioButton.getVisibility() == View.VISIBLE) {
                radioButton.setChecked(checked, animated);
            }
        }

        public void setCheckboxAlpha(float alpha, boolean animated) {
            if (animated) {
                if (Math.abs(checkBox.getAlpha() - alpha) > .1) {
                    checkBox.animate().cancel();
                    checkBox.animate().alpha(alpha).start();
                }
                if (Math.abs(radioButton.getAlpha() - alpha) > .1) {
                    radioButton.animate().cancel();
                    radioButton.animate().alpha(alpha).start();
                }
            } else {
                checkBox.animate().cancel();
                checkBox.setAlpha(alpha);
                radioButton.animate().cancel();
                radioButton.setAlpha(alpha);
            }
        }

        private boolean[] isOnline = new boolean[1];


        public void set(Object object) {
            if (object instanceof TLRPC.User) {
                titleTextView.setTypeface(AndroidUtilities.bold());
                titleTextView.setTranslationX(0);
                setUser((TLRPC.User) object);
            } else if (object instanceof TLRPC.Chat) {
                titleTextView.setTypeface(AndroidUtilities.bold());
                titleTextView.setTranslationX(0);
                setChat((TLRPC.Chat) object, 0);
            } else if (object instanceof String) {
                titleTextView.setTypeface(null);
                titleTextView.setTranslationX(-dp(52) * (LocaleController.isRTL ? -1 : 1));
                titleTextView.setText((String) object);
            }
        }

        public long dialogId;

        public void setUser(TLRPC.User user) {
            dialogId = user == null ? 0 : user.id;

            avatarDrawable.setInfo(user);
            imageView.setRoundRadius(dp(20));
            imageView.setForUserOrChat(user, avatarDrawable);

            CharSequence text = UserObject.getUserName(user);
            text = Emoji.replaceEmoji(text, titleTextView.getPaint().getFontMetricsInt(), false);
            titleTextView.setText(text);
            isOnline[0] = false;
            if (sendAs) {
                setSubtitle(getString(R.string.VoipGroupPersonalAccount));
                subtitleTextView.setTextColor(Theme.getColor(Theme.key_dialogTextGray3, resourcesProvider));
            } else {
                setSubtitle(LocaleController.formatUserStatus(UserConfig.selectedAccount, user, isOnline));
                subtitleTextView.setTextColor(Theme.getColor(isOnline[0] ? Theme.key_dialogTextBlue2 : Theme.key_dialogTextGray3, resourcesProvider));
            }

            checkBox.setVisibility(needCheck ? View.VISIBLE : View.GONE);
            checkBox.setAlpha(1f);
            radioButton.setVisibility(View.GONE);
        }

        public void setChat(TLRPC.Chat chat, int participants_count) {
            dialogId = chat == null ? 0 : -chat.id;

            avatarDrawable.setInfo(chat);
            imageView.setRoundRadius(dp(ChatObject.isForum(chat) ? 12 : 20));
            imageView.setForUserOrChat(chat, avatarDrawable);

            CharSequence text = chat.title;
            text = Emoji.replaceEmoji(text, titleTextView.getPaint().getFontMetricsInt(), false);
            titleTextView.setText(text);

            isOnline[0] = false;
            String subtitle;
            if (sendAs) {
                if (participants_count <= 0) {
                    participants_count = chat.participants_count;
                }
                boolean isChannel = ChatObject.isChannelAndNotMegaGroup(chat);
                if (participants_count >= 1) {
                    subtitle = LocaleController.formatPluralString(isChannel ? "Subscribers" : "Members", participants_count);
                } else {
                    subtitle = getString(isChannel ? R.string.DiscussChannel : R.string.AccDescrGroup);
                }
            } else if (ChatObject.isChannel(chat) && !chat.megagroup) {
                if (participants_count >= 1) {
                    subtitle = LocaleController.formatPluralStringComma("Subscribers", participants_count - 1);
                } else {
                    if (!ChatObject.isPublic(chat)) {
                        subtitle = getString(R.string.ChannelPrivate).toLowerCase();
                    } else {
                        subtitle = getString(R.string.ChannelPublic).toLowerCase();
                    }
                }
            } else {
                if (participants_count >= 1) {
                    subtitle = LocaleController.formatPluralStringComma("Members", participants_count - 1);
                } else {
                    if (chat.has_geo) {
                        subtitle = getString(R.string.MegaLocation);
                    } else if (!ChatObject.isPublic(chat)) {
                        subtitle = getString(R.string.MegaPrivate).toLowerCase();
                    } else {
                        subtitle = getString(R.string.MegaPublic).toLowerCase();
                    }
                }
            }
            setSubtitle(subtitle);
            subtitleTextView.setTextColor(Theme.getColor(isOnline[0] ? Theme.key_dialogTextBlue2 : Theme.key_dialogTextGray3, resourcesProvider));

            checkBox.setVisibility(needCheck ? View.VISIBLE : View.GONE);
            radioButton.setVisibility(View.GONE);
            setCheckboxAlpha(participants_count > 200 ? .3f : 1f, false);
        }

        private void setSubtitle(CharSequence text) {
            if (text == null) {
                titleTextView.setTranslationY(0);
                subtitleTextView.setVisibility(View.GONE);
            } else {
                titleTextView.setTranslationY(AndroidUtilities.dp(-9));
                subtitleTextView.setTranslationY(AndroidUtilities.dp(12));
                subtitleTextView.setText(text);
                subtitleTextView.setVisibility(View.VISIBLE);
            }
        }

        private boolean needDivider;
        public void setDivider(boolean divider) {
            setWillNotDraw(!((needDivider = divider) || (!needCheck && sendAs)));
        }

        private Path arrowPath;
        private Paint arrowPaint;

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            super.onMeasure(
                MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(sendAs && !needCheck ? 62 : 56), MeasureSpec.EXACTLY)
            );

            if (!needCheck && sendAs) {
                if (arrowPath == null) {
                    arrowPath = new Path();
                } else {
                    arrowPath.rewind();
                }
                final float cx = LocaleController.isRTL ? dp(31) : getMeasuredWidth() - dp(31);
                final float cy = getMeasuredHeight() / 2f;
                final float m = LocaleController.isRTL ? -1 : 1;
                arrowPath.moveTo(cx, cy - dp(6));
                arrowPath.lineTo(cx + m * dp(6), cy);
                arrowPath.lineTo(cx, cy + dp(6));
                if (arrowPaint == null) {
                    arrowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                    arrowPaint.setStyle(Paint.Style.STROKE);
                    arrowPaint.setStrokeCap(Paint.Cap.ROUND);
                }
                arrowPaint.setStrokeWidth(dpf2(1.86f));
                arrowPaint.setColor(Theme.multAlpha(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider), .3f));
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (needDivider) {
                dividerPaint.setColor(Theme.getColor(Theme.key_divider, resourcesProvider));
                if (LocaleController.isRTL) {
                    canvas.drawRect(0, getHeight() - 1, getWidth() - dp(105), getHeight(), dividerPaint);
                } else {
                    canvas.drawRect(dp(105), getHeight() - 1, getWidth(), getHeight(), dividerPaint);
                }
            }
            if (arrowPath != null && arrowPaint != null && !needCheck && sendAs) {
                canvas.drawPath(arrowPath, arrowPaint);
            }
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            try {
                boolean checkboxVisible = checkBox != null && checkBox.getVisibility() == View.VISIBLE;
                boolean radioVisible = radioButton != null && radioButton.getVisibility() == View.VISIBLE;
                if (checkboxVisible || radioVisible) {
                    info.setCheckable(true);
                    info.setChecked(checkboxVisible ? checkBox.isChecked() : radioButton.isChecked());
                    info.setClassName(checkboxVisible ? "android.widget.CheckBox" : "android.widget.RadioButton");
                }
            } catch (Exception ignored) {}
        }
    }
}
