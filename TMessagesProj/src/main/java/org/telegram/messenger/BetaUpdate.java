package org.telegram.messenger;

import androidx.annotation.Nullable;

public class BetaUpdate {

    public final String version;
    public final int versionCode;

    @Nullable
    public final String changelog;

    public BetaUpdate(String version, int versionCode, String changelog) {
        this.version = version;
        this.versionCode = versionCode;
        this.changelog = changelog;
    }

    // LoogriGram: higherThan() deleted - unused since Telegram's updater went.

}
