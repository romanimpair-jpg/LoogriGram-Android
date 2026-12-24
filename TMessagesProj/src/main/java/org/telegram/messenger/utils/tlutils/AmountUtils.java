package org.telegram.messenger.utils.tlutils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.math.MathUtils;

import org.telegram.tgnet.tl.TL_stars;

import java.math.BigDecimal;
import java.math.MathContext;

public class AmountUtils {
    public enum Currency { STARS, TON }

    public static class Amount {
        public final Currency currency;
        private final long nanos;

        private Amount(@NonNull Currency currency, long nanos) {
            this.currency = currency;
            this.nanos = nanos;
        }

        public long asDecimal() {
            return nanos / getDecimals(currency);
        }

        public long asNano() {
            return nanos;
        }

        public double asDouble() {
            return (double) nanos / getDecimals(currency);
        }

        // todo rename: asPlainString
        public String asDecimalString() {
            return new BigDecimal(asNano())
                .divide(BigDecimal.valueOf(getDecimals(currency)), MathContext.UNLIMITED)
                .stripTrailingZeros()
                .toPlainString();
        }

        // LoogriGram: asFormatString() deleted - unused since held money messages stopped building
        // text.

        public boolean isZero() {
            return nanos == 0;
        }

        public boolean isRound() {
            return nanos % getDecimals(currency) == 0;
        }

        // LoogriGram: formatAsDecimalSpaced() deleted - unused since priced suggested posts went.



        @Override
        public boolean equals(Object o) {
            if (this == o) return true;

            if (o instanceof Amount) {
                return equals(this, (Amount) o);
            }
            return false;
        }

        // LoogriGram: applyPerMille() deleted - unused since gift sales went.

        public Amount round(int decimals) {
            final long nano = asNano();

            final long d = getTenPow(currency) - decimals;
            if (d <= 0) {
                return this;
            }

            long r = 1;
            for (int a = 0; a < d; a++) {
                r *= 10;
            }

            return fromNano((nano / r) * r, currency);
        }

        public TL_stars.StarsAmount toTl() {
            if (currency == AmountUtils.Currency.STARS) {
                final TL_stars.StarsAmount amount = new TL_stars.TL_starsAmount();
                final long decimals = getDecimals(currency);
                amount.amount = nanos / decimals;
                amount.nanos = (int) (nanos % decimals);
                return amount;
            }

            if (currency == AmountUtils.Currency.TON) {
                final TL_stars.StarsAmount amount = new TL_stars.TL_starsTonAmount();
                amount.amount = nanos;
                return amount;
            }

            return null;
        }

        public static Amount fromNano(long nanos, Currency currency) {
            if (currency == null) {
                return null;
            }

            return new Amount(currency, nanos);
        }

        public static Amount fromDecimal(long decimal, Currency currency) {
            if (currency == null) {
                return null;
            }

            return new Amount(currency, decimal * getDecimals(currency));
        }

        public static Amount fromDecimal(double decimal, Currency currency) {
            if (currency == null) {
                return null;
            }

            return new Amount(currency, (long) (decimal * getDecimals(currency)));
        }

        @Nullable
        public static Amount fromDecimal(String string, Currency currency) {
            try {
                final BigDecimal nanosBig = new BigDecimal(string)
                        .multiply(BigDecimal.valueOf(getDecimals(currency)));
                if (nanosBig.compareTo(BigDecimal.valueOf(Long.MAX_VALUE)) > 0) {
                    return null;
                }

                final long nanos = nanosBig.longValue();
                return fromNano(nanos, currency);
            } catch (NumberFormatException e) {
                return null;
            }
        }

        public static Amount of(TL_stars.StarsAmount amount) {
            if (amount instanceof TL_stars.TL_starsAmount) {
                return fromNano(amount.amount * getDecimals(Currency.STARS) + amount.nanos, Currency.STARS);
            } else if (amount instanceof TL_stars.TL_starsTonAmount) {
                return fromNano(amount.amount, Currency.TON);
            }

            return null;
        }

        // LoogriGram: ofSafe() deleted - unused since held money messages stopped building text.

        public static boolean equals(TL_stars.StarsAmount a, TL_stars.StarsAmount b) {
            return equals(Amount.of(a), Amount.of(b));
        }

        public static boolean equals(Amount a, Amount b) {
            if (a == b) {
                return true;
            }
            if (a == null || b == null) {
                return false;
            }

            return a.currency == b.currency && a.nanos == b.nanos;
        }


        private static int getTenPow(Currency ignoredCurrency) {
            return 9;
        }

        private static long getDecimals(Currency ignoredCurrency) {
            return 1_000_000_000;
        }
    }



    private static class AmountLimit {
        private final Amount min;
        private final Amount max;

        public AmountLimit(Amount min, Amount max) {
            this.min = min;
            this.max = max;
        }
    }

    // LoogriGram: AmountLimits deleted - unused since gift offers went.
}
