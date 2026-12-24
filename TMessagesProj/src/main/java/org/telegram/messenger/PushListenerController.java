package org.telegram.messenger;


import androidx.annotation.IntDef;
import androidx.annotation.Keep;

import org.telegram.tgnet.ConnectionsManager;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Keep
public class PushListenerController {
    public static final int PUSH_TYPE_FIREBASE = 2,
        PUSH_TYPE_HUAWEI = 13;

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({
            PUSH_TYPE_FIREBASE,
            PUSH_TYPE_HUAWEI
    })
    public @interface PushType {}

    public static final int NOTIFICATION_ID = 1;

    public static void sendRegistrationToServer(@PushType int pushType, String token) {
        Utilities.stageQueue.postRunnable(() -> {
            ConnectionsManager.setRegId(token, pushType, SharedConfig.pushStringStatus);
            if (token == null) {
                return;
            }
            // LoogriGram: the push-token timing report (help.saveAppLog "fcm_token_request/response")
            // went - SharedConfig.pushStringGetTime* were set only by the Firebase token request,
            // so it never sent; SharedConfig.pushStatSent, which only it read, with it.
            SharedConfig.pushString = token;
            SharedConfig.pushType = pushType;
            for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
                UserConfig userConfig = UserConfig.getInstance(a);
                userConfig.registeredForPush = false;
                userConfig.saveConfig(false);
                if (userConfig.getClientUserId() != 0) {
                    final int currentAccount = a;
                    AndroidUtilities.runOnUIThread(() -> MessagesController.getInstance(currentAccount).registerForPush(pushType, token));
                }
            }
        });
    }

    // LoogriGram: processRemoteMessage(), the Firebase and Huawei push payload parser, deleted with
    // getReactedText(), onDecryptError() and countDownLatch, which only it used - unused since
    // Firebase push went.

    @Keep
    public interface IPushListenerServiceProvider {
        boolean hasServices();
        String getLogTitle();
        void onRequestPushToken();
        @PushType
        int getPushType();
    }

    // LoogriGram: the one and only push provider. There is no Firebase and no
    // Play Services here, so hasServices() is false - and upstream's own
    // no-services path already does the right thing: ApplicationLoader
    // .initPushServices registers a null token, which tells the server there
    // is nothing to push to. Notifications then arrive over the MTProto push
    // connection that the foreground NotificationsService keeps alive.
    //
    // getPushType keeps reporting PUSH_TYPE_FIREBASE because the type is only
    // ever handed to ConnectionsManager.setRegId next to that null token and
    // used to pick a log tag. Inventing a constant would mean teaching the
    // native layer about it for no behavioural difference.
    public final static class NoPushListenerServiceProvider implements IPushListenerServiceProvider {
        public final static NoPushListenerServiceProvider INSTANCE = new NoPushListenerServiceProvider();

        private NoPushListenerServiceProvider() {}

        @Override
        public String getLogTitle() {
            return "LoogriGram push connection";
        }

        @Override
        public int getPushType() {
            return PUSH_TYPE_FIREBASE;
        }

        @Override
        public void onRequestPushToken() {
            // Never reached; hasServices() is false.
        }

        @Override
        public boolean hasServices() {
            return false;
        }
    }
}
