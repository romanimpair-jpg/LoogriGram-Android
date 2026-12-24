package org.telegram.messenger;

import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;

import org.telegram.tgnet.tl.TL_stars;
import org.telegram.ui.Components.ColoredImageSpan;


/**
 * LoogriGram: writing an amount of Stars, TON or diamonds as text.
 *
 * These lived as static members of StarsIntroActivity - a screen, and one of
 * the screens the money removal is working towards deleting. Nothing about
 * them belongs to a screen: they take a CharSequence and swap a currency
 * placeholder for the glyph that stands for it, or turn a StarsAmount into
 * digits. Ordinary message rendering needs that and will go on needing it:
 * MessageObject, the chat and the chat list still format amounts that arrive
 * in server text, though nothing here sends, buys or shows a gift - a gift
 * message is held unshown (LoogriGramHidden). The same reasoning once moved the currency
 * half of Play Billing out to CurrencyFormat, deleted in the leftovers sweep
 * (2026-12-24) when nothing formatted a price any more.
 *
 * The logic is upstream's, unchanged. The one edit is the currency constant,
 * which was read from StarsController - that controller is part of what goes,
 * so the string is kept here instead. It is the TL currency code for Stars,
 * not a setting, and it appears in server-sent strings as a placeholder.
 */
public class StarsFormat {

    /** Upstream's StarsController.currency, kept here so this outlives it. */
    public static final String currency = "XTR";

    private StarsFormat() {
    }

    public static SpannableStringBuilder replaceStars(TL_stars.StarsAmount amount, CharSequence cs) {
        return replaceStars(amount instanceof TL_stars.TL_starsTonAmount, cs, 1.13f);
    }

    public static SpannableStringBuilder replaceStars(boolean ton, CharSequence cs) {
        return replaceStars(ton, cs, 1.13f);
    }

    public static SpannableStringBuilder replaceStars(CharSequence cs) {
        return replaceStars(cs, 1.13f);
    }

    public static SpannableStringBuilder replaceStars(boolean ton, CharSequence cs, final float scale) {
        return replaceStars(ton, cs, scale, null);
    }

    public static SpannableStringBuilder replaceStars(TL_stars.StarsAmount amount, CharSequence cs, final float scale) {
        return replaceStars(amount instanceof TL_stars.TL_starsTonAmount, cs, scale, null);
    }

    public static SpannableStringBuilder replaceStars(CharSequence cs, final float scale) {
        return replaceStars(cs, scale, null);
    }

    public static SpannableStringBuilder replaceStars(boolean ton, CharSequence cs, final float scale, ColoredImageSpan[] cache) {
        return replaceStars(ton, cs, scale, cache, 0, 0, 1.0f);
    }

    public static SpannableStringBuilder replaceStars(TL_stars.StarsAmount amount, CharSequence cs, final float scale, ColoredImageSpan[] cache) {
        return replaceStars(amount instanceof TL_stars.TL_starsTonAmount, cs, scale, cache, 0, 0, 1.0f);
    }

    public static SpannableStringBuilder replaceStars(CharSequence cs, final float scale, ColoredImageSpan[] cache) {
        return replaceStars(cs, scale, cache, 0, 0, 1.0f);
    }

    public static SpannableStringBuilder replaceStars(CharSequence cs, final float scale, ColoredImageSpan[] cache, final float tx, final float ty, final float sx) {
        return replaceStars(false, cs, scale, cache, tx, ty, sx);
    }

    public static SpannableStringBuilder replaceStars(TL_stars.StarsAmount amount, CharSequence cs, final float scale, ColoredImageSpan[] cache, final float tx, final float ty, final float sx) {
        return replaceStars(amount instanceof TL_stars.TL_starsTonAmount, cs, scale, cache, tx, ty, sx);
    }

    public static SpannableStringBuilder replaceStars(boolean ton, CharSequence cs, final float scale, ColoredImageSpan[] cache, final float tx, final float ty, final float sx) {
        if (cs == null) return null;
        SpannableStringBuilder ssb;
        if (!(cs instanceof SpannableStringBuilder)) {
            ssb = new SpannableStringBuilder(cs);
        } else {
            ssb = (SpannableStringBuilder) cs;
        }
        final String symbol = ton ? "TON" : "⭐";
        SpannableString spacedStar = new SpannableString(symbol + " ");
        ColoredImageSpan span;
        if (cache != null && cache[0] != null) {
            span = cache[0];
        } else {
            span = new ColoredImageSpan(ton ? R.drawable.mini_gram_72 : R.drawable.msg_premium_liststar);
            if (cache != null) {
                cache[0] = span;
            }
        }
        span.translate(tx, ty);
        span.spaceScaleX = sx;
        if (ton) {
            span.setScale(scale * 0.2f, scale * 0.2f);
        } else {
            span.setScale(scale, scale);
        }
        spacedStar.setSpan(span, 0, spacedStar.length() - 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        AndroidUtilities.replaceMultipleCharSequence("⭐️", ssb, "⭐");
        AndroidUtilities.replaceMultipleCharSequence("⭐ ", ssb, "⭐");
        AndroidUtilities.replaceMultipleCharSequence("⭐", ssb, spacedStar);
        AndroidUtilities.replaceMultipleCharSequence(currency + " ", ssb, currency);
        AndroidUtilities.replaceMultipleCharSequence(currency, ssb, spacedStar);
        return ssb;
    }

    // LoogriGram: replaceDiamond() deleted - unused since staked dice went.

    public static SpannableStringBuilder replaceStars(CharSequence cs, ColoredImageSpan[] spanRef) {
        return replaceStars(false, cs, spanRef);
    }

    public static SpannableStringBuilder replaceStars(boolean ton, CharSequence cs, ColoredImageSpan[] spanRef) {
        if (cs == null) return null;
        SpannableStringBuilder ssb;
        if (!(cs instanceof SpannableStringBuilder)) {
            ssb = new SpannableStringBuilder(cs);
        } else {
            ssb = (SpannableStringBuilder) cs;
        }
        ColoredImageSpan span;
        if (spanRef != null && spanRef[0] != null) {
            span = spanRef[0];
        } else {
            span = new ColoredImageSpan(ton ? R.drawable.mini_gram_72 : R.drawable.msg_premium_liststar);
            span.setScale(ton ? 0.222f : 1.13f, ton ? 0.222f : 1.13f);
        }
        if (spanRef != null) {
            spanRef[0] = span;
        }
        SpannableString spacedStar = new SpannableString("⭐ ");
        spacedStar.setSpan(span, 0, spacedStar.length() - 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        AndroidUtilities.replaceMultipleCharSequence("⭐️", ssb, "⭐");
        AndroidUtilities.replaceMultipleCharSequence("⭐ ", ssb, "⭐");
        AndroidUtilities.replaceMultipleCharSequence("⭐", ssb, spacedStar);
        AndroidUtilities.replaceMultipleCharSequence(currency + " ", ssb, currency);
        AndroidUtilities.replaceMultipleCharSequence(currency, ssb, spacedStar);
        return ssb;
    }

    // LoogriGram: replaceStarsWithPlain() deleted - unused since the gift sheet and gift data went;
    // formatTON() since staked dice went; formatStarsAmount() since the Stars and TON wallet went;
    // formatStarsAmountShort() since affiliate programs went; and floatFormat and floatFormat2,
    // which only those formatters used.
}
