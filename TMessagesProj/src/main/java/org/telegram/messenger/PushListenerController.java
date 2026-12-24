package org.telegram.messenger;


import android.text.TextUtils;

import androidx.annotation.IntDef;
import androidx.annotation.Keep;

import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;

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
            boolean sendStat = false;
            if (SharedConfig.pushStringGetTimeStart != 0 && SharedConfig.pushStringGetTimeEnd != 0 && (!SharedConfig.pushStatSent || !TextUtils.equals(SharedConfig.pushString, token))) {
                sendStat = true;
                SharedConfig.pushStatSent = false;
            }
            SharedConfig.pushString = token;
            SharedConfig.pushType = pushType;
            for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
                UserConfig userConfig = UserConfig.getInstance(a);
                userConfig.registeredForPush = false;
                userConfig.saveConfig(false);
                if (userConfig.getClientUserId() != 0) {
                    final int currentAccount = a;
                    if (sendStat) {
                        String tag = pushType == PUSH_TYPE_FIREBASE ? "fcm" : "hcm";
                        TLRPC.TL_help_saveAppLog req = new TLRPC.TL_help_saveAppLog();
                        TLRPC.TL_inputAppEvent event = new TLRPC.TL_inputAppEvent();
                        event.time = SharedConfig.pushStringGetTimeStart;
                        event.type = tag + "_token_request";
                        event.peer = 0;
                        event.data = new TLRPC.TL_jsonNull();
                        req.events.add(event);

                        event = new TLRPC.TL_inputAppEvent();
                        event.time = SharedConfig.pushStringGetTimeEnd;
                        event.type = tag + "_token_response";
                        event.peer = SharedConfig.pushStringGetTimeEnd - SharedConfig.pushStringGetTimeStart;
                        event.data = new TLRPC.TL_jsonNull();
                        req.events.add(event);

                        sendStat = false;
                        SharedConfig.pushStatSent = true;
                        SharedConfig.saveConfig();
                        ConnectionsManager.getInstance(currentAccount).sendRequest(req, null);
                    }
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
