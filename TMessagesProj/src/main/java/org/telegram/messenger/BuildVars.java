/*
 * This is the source code of Telegram for Android v. 7.x.x.
 * It is licensed under GNU GPL v. 2 or later.
 * You should have received a copy of the license in this archive (see LICENSE).
 *
 * Copyright Nikolai Kudashov, 2013-2020.
 */

package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;



public class BuildVars {

    public static boolean DEBUG_VERSION = BuildConfig.DEBUG_VERSION;
    public static boolean LOGS_ENABLED = BuildConfig.DEBUG_VERSION;
    public static boolean DEBUG_PRIVATE_VERSION = BuildConfig.DEBUG_PRIVATE_VERSION;
    public static boolean USE_CLOUD_STRINGS = true;
    // LoogriGram: no auto-updates. See LaunchActivity.checkAppUpdate, which is
    // also guarded outright - this flag is bypassed on the force path.
    public static boolean CHECK_UPDATES = false;
    public static boolean NO_SCOPED_STORAGE = Build.VERSION.SDK_INT <= 29;
    public static String BUILD_VERSION_STRING = BuildConfig.BUILD_VERSION_STRING;

    public static int APP_ID = 4;
    public static String APP_HASH = "014b35b6184100b085b0d0572f9b5103";

    // LoogriGram: SAFETYNET_KEY and GOOGLE_AUTH_CLIENT_ID are Telegram's own
    // Google credentials, and as of this version nothing in the tree reads
    // either of them - they are dead constants. Emptied rather than left
    // sitting in our source: shipping somebody else's API key is a bad habit
    // even when it is inert, and if a rebase ever wires them up again, empty
    // is the value that disables the Google Identity path.
    public static String SAFETYNET_KEY = "";
    public static String GOOGLE_AUTH_CLIENT_ID = "";

    // LoogriGram: PLAYSTORE_APP_URL and HUAWEI_STORE_URL stood here, the "your
    // client is too old, update it" destinations: the official app's store
    // pages upstream, this repository's page here. Every "Update" in the app
    // runs our own update check now (AlertsCreator.checkForUpdates), so they
    // went with their last readers (2026-12-23), as did isHuaweiStoreApp()
    // below, which only chose between them.

    public static String HUAWEI_APP_ID = "101184875";

    // LoogriGram: IS_BILLING_UNAVAILABLE, upstream's "disable Google Play
    // Billing" fork flag, stood here, always true. Its last reader was the
    // Premium button's shine, which it kept off; the shine is gone.

    // works only on official app ids, disable on your forks
    // LoogriGram: doing as the comment above says. Passkeys need the Google
    // credentials provider anyway, which is not present here.
    public static boolean SUPPORTS_PASSKEYS = false;

    static {
        if (ApplicationLoader.applicationContext != null) {
            SharedPreferences sharedPreferences = ApplicationLoader.applicationContext.getSharedPreferences("systemConfig", Context.MODE_PRIVATE);
            LOGS_ENABLED = DEBUG_VERSION || sharedPreferences.getBoolean("logsEnabled", DEBUG_VERSION);
            if (LOGS_ENABLED) {
                final Thread.UncaughtExceptionHandler pastHandler = Thread.getDefaultUncaughtExceptionHandler();
                Thread.setDefaultUncaughtExceptionHandler((thread, exception) -> {
                    FileLog.fatal(exception, false);
                    if (pastHandler != null) {
                        pastHandler.uncaughtException(thread, exception);
                    }
                });
            }
        }
    }

    // LoogriGram: useInvoiceBilling() stood here, always true: Telegram's own
    // invoices, never Google Play Billing. Its last readers were the deleted
    // Premium screens.

    private static Boolean betaApp;
    public static boolean isBetaApp() {
        if (betaApp == null) {
            betaApp = ApplicationLoader.applicationContext != null && "org.telegram.messenger.beta".equals(ApplicationLoader.applicationContext.getPackageName());
        }
        return betaApp;
    }

    // LoogriGram: isHuaweiStoreApp() stood here; see the store pages above.

    public static String getSmsHash() {
        return ApplicationLoader.isStandaloneBuild() ? "w0lkcmTZkKh" : (DEBUG_VERSION ? "O2P2z+/jBpJ" : "oLeq9AcOZkT");
    }
}
