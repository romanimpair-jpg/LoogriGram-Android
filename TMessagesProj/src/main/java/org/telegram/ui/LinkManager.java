package org.telegram.ui;

import static org.telegram.messenger.LocaleController.formatString;
import static org.telegram.messenger.LocaleController.getString;
import static org.telegram.messenger.MessagesController.findUpdatesAndRemove;

import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.ContactsController;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.LiteMode;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MediaDataController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationsController;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.browser.Browser;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;
import org.telegram.tgnet.tl.TL_phone;
import org.telegram.tgnet.tl.TL_update;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.INavigationLayout;
import org.telegram.ui.Components.AlertsCreator;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.CreateBotAlert;
import org.telegram.ui.Components.voip.VoIPHelper;
import org.telegram.ui.web.WebBrowserSettings;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.regex.Matcher;

public class LinkManager {

    private final LaunchActivity activity;
    private final int currentAccount;
    private final Browser.Progress progress;
    private final boolean isExternalIntent;

    private AlertDialog progressDialog;

    private boolean inited, done;
    private int currentRequestId = -1;

    public LinkManager(LaunchActivity activity, int account, Browser.Progress progress, boolean isExternalIntent) {
        this.activity = activity;
        this.currentAccount = account;
        this.progress = progress;
        this.isExternalIntent = isExternalIntent;
    }

    public boolean handle(Uri uri) {
        if (uri == null) return false;

        final String scheme = uri.getScheme();

        if ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))
            return handleHttp(uri);

        if ("tg".equalsIgnoreCase(scheme))
            return handleTg(uri);

        return false;
    }

    private boolean handleHttp(Uri uri) {
        final String host = uri.getHost();
        if (host == null) return false;
        final Matcher prefixMatcher = LaunchActivity.PREFIX_T_ME_PATTERN.matcher(host.toLowerCase());
        final boolean isPrefix = prefixMatcher.find();
        if (!"telegram.me".equalsIgnoreCase(host) && !"t.me".equalsIgnoreCase(host) && !"telegram.dog".equalsIgnoreCase(host) && !isPrefix)
            return false;

        if (isPrefix) {
            uri = Uri.parse("https://t.me/" + prefixMatcher.group(1) + (TextUtils.isEmpty(uri.getPath()) ? "" : uri.getPath()) + (TextUtils.isEmpty(uri.getQuery()) ? "" : "?" + uri.getQuery()));
        }

        String path = uri.getPath();
        if (path == null || path.length() <= 1) return false;
        path = path.substring(1);

        final List<String> segments = uri.getPathSegments();
        if (segments == null || segments.isEmpty()) return false;

        final String first = segments.get(0);
        final String second = segments.size() > 1 ? segments.get(1) : null;

        // LoogriGram: invoice links ($slug, invoice/slug) opened a payment
        // form here. They fall through to LaunchActivity, which says paid
        // features are not supported (its paidFeature).

        // LoogriGram: addstyle/<slug> previewed an AI compose style and offered
        // to add it (handleAiStyle, deleted with AI compose in 962d6d076). Since
        // then LaunchActivity took it for the username "addstyle" with a bot app
        // named <slug> and asked the server to resolve them. It says LoogriGram
        // can't open it now, as desktop's does (desktop's 70d01869e6; the user,
        // 2026-12-23). t.me/addstyle alone stays a username link, as upstream's
        // handler left it.
        if ("addstyle".equalsIgnoreCase(first) && !TextUtils.isEmpty(second)) {
            AlertsCreator.showLinkUnsupported();
            return true;
        }

        if ("oauth".equalsIgnoreCase(first))
            return handleOAuth(uri, uri.getQueryParameter("startapp"));
        if ("newbot".equalsIgnoreCase(first)) {
            if (segments.size() < 2) return true;
            return handleNewBot(second, segments.size() >= 3 ? segments.get(2) : null, uri.getQueryParameter("name"));
        }

        return false;
    }

    private Uri normalizeTgUri(Uri uri) {
        if (uri == null || !uri.isOpaque()) return uri;

        final String scheme = uri.getScheme();
        if (scheme == null) return uri;

        if (uri.getAuthority() != null) return uri;

        final String ssp = uri.getSchemeSpecificPart();
        if (ssp == null) return uri;

        return Uri.parse(scheme + "://" + ssp);
    }

    private boolean handleTg(Uri uri) {
        uri = normalizeTgUri(uri);

        final List<String> _segments = uri.getPathSegments();
        if (_segments == null) return false;
        final ArrayList<String> segments = new ArrayList<>(_segments);
        final String authority = uri.getAuthority();
        if (!TextUtils.isEmpty(authority))
            segments.add(0, authority);
        if (segments.isEmpty()) return false;

        final String first = segments.get(0);
        final String second = segments.size() > 1 ? segments.get(1) : null;

        if ("newbot".equalsIgnoreCase(first))
            return handleNewBot(uri.getQueryParameter("manager"), uri.getQueryParameter("username"), uri.getQueryParameter("name"));

        if ("resolve".equalsIgnoreCase(first))
            return handleTgResolve(uri);

        if ("oauth".equalsIgnoreCase(first))
            return handleOAuth(uri, uri.getQueryParameter("token"));

        if ("settings".equalsIgnoreCase(first))
            return handleSettings(segments.subList(1, segments.size()));

        if ("chats".equalsIgnoreCase(first)) {
            if ("search".equalsIgnoreCase(second)) {
                // TODO
            }
            if ("edit".equalsIgnoreCase(second)) {
                // TODO
            }
            // LoogriGram: emoji-status was upstream's TODO here, so the link fell
            // through to LaunchActivity, which asked the server about an unknown
            // link (help.getDeepLinkInfo). Emoji statuses are Premium's; it says
            // paid features are not supported, as on desktop, whose link opened
            // the main menu at its status button (desktop's 5a7f87e9cb; the user,
            // 2026-12-22). settings/emoji-status, its alias, is in handleSettings.
            if ("emoji-status".equalsIgnoreCase(second)) {
                AlertsCreator.showPaidFeaturesUnsupported();
                return true;
            }
        }

        if ("new".equalsIgnoreCase(first)) {
            if ("group".equalsIgnoreCase(second)) {
                presentFragment(new GroupCreateActivity(new Bundle()), false);
                return true;
            }
            // LoogriGram: new/contact opened New Contact, deleted with contacts
            // (158a5fb0f); since then it fell through to New Message below. It
            // says LoogriGram can't open it, as desktop's does (desktop's
            // 0fe6a8d038; the user, 2026-12-23).
            if ("contact".equalsIgnoreCase(second)) {
                AlertsCreator.showLinkUnsupported();
                return true;
            }
            if ("channel".equalsIgnoreCase(second)) {
                SharedPreferences preferences = MessagesController.getGlobalMainSettings();
                if (!BuildVars.DEBUG_VERSION && preferences.getBoolean("channel_intro", false)) {
                    Bundle args = new Bundle();
                    args.putInt("step", 0);
                    presentFragment(new ChannelCreateActivity(args));
                } else {
                    presentFragment(new ActionIntroActivity(ActionIntroActivity.ACTION_TYPE_CHANNEL_CREATE));
                    preferences.edit().putBoolean("channel_intro", true).commit();
                }
                return true;
            }

            presentFragment(new ContactsActivity(new Bundle()));
            return true;
        }

        // LoogriGram: post, post/video and post/live opened the story camera.
        // Stories are not posted here (cdca4e1c), and the links fell through to
        // LaunchActivity, which asked the server about them as unknown links
        // (help.getDeepLinkInfo) and showed whatever it answered. They say
        // LoogriGram can't open them now (the user, 2026-12-23).
        if ("post".equalsIgnoreCase(first)) {
            AlertsCreator.showLinkUnsupported();
            return true;
        }

        // LoogriGram: addstyle?slug= previewed an AI compose style and offered to
        // add it (handleAiStyle, deleted with AI compose in 962d6d076); since
        // then LaunchActivity asked the server about it as an unknown link. It
        // says LoogriGram can't open it now, with or without a slug, as
        // desktop's does (desktop's 70d01869e6; the user, 2026-12-23).
        if ("addstyle".equalsIgnoreCase(first)) {
            AlertsCreator.showLinkUnsupported();
            return true;
        }

        // LoogriGram: contacts (the list, /new, /search, /sort, /invite) opened
        // the contact list or New Contact, and addcontact (LaunchActivity's)
        // New Contact with a name and number. There are no contacts
        // (2026-12-06): LaunchActivity read tg://contacts as a contact token
        // link without a token and did nothing, and asked the server about
        // tg:addcontact as an unknown link (help.getDeepLinkInfo). Both say
        // LoogriGram can't open them now, as desktop's tg://contacts does
        // (desktop's 70d01869e6; the user, 2026-12-23). tg://contact?token=,
        // someone's temporary profile link, still opens their chat there.
        if ("contacts".equalsIgnoreCase(first) || "addcontact".equalsIgnoreCase(first)) {
            AlertsCreator.showLinkUnsupported();
            return true;
        }

        return false;
    }

    // tg://resolve
    private boolean handleTgResolve(Uri uri) {
        final List<String> _segments = uri.getPathSegments();
        if (_segments == null) return false;
        final ArrayList<String> segments = new ArrayList<>(_segments);
        final String authority = uri.getAuthority();
        if (!TextUtils.isEmpty(authority))
            segments.add(0, authority);
        if (segments.isEmpty()) return false;
        segments.remove(0); // remove "resolve"

        final String domain = uri.getQueryParameter("domain");
        final String startapp = uri.getQueryParameter("startapp");

        if ("oauth".equalsIgnoreCase(domain) && !isEmpty(startapp))
            return handleOAuth(uri, startapp);

        return false;
    }

    // tg://settings/*
    private boolean handleSettings(final List<String> segments) {
        if (segments == null) return false;
        if (segments.isEmpty()) {
            presentFragment(new SettingsActivity());
            return true;
        }

        final String first  = segments.get(0);
        final String second = segments.size() > 1 ? segments.get(1) : null;
        final String third  = segments.size() > 2 ? segments.get(2) : null;
        final String fourth = segments.size() > 3 ? segments.get(3) : null;
        final String fifth  = segments.size() > 4 ? segments.get(4) : null;

        // legacy paths:
        if ("theme".equalsIgnoreCase(first) || "themes".equalsIgnoreCase(first)) { // open_settings = 2;
            presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
            return true;
        }
        if ("devices".equalsIgnoreCase(first)) { // open_settings = 3;
            final SessionsActivity f = new SessionsActivity(0);
            if ("link-desktop".equalsIgnoreCase(second))
                f.setHighlightLinkDesktopDevice();
            presentFragment(f);
            if ("terminate-sessions".equalsIgnoreCase(second))
                scrollTo("terminateAllSessionsRow");
            if ("auto-terminate".equalsIgnoreCase(second))
                scrollTo("ttlRow");
            return true;
        }
        if ("folders".equalsIgnoreCase(first)) { // open_settings = 4;
            // LoogriGram: "show-tags" scrolled to the folder tags switch, which is
            // Premium's and not drawn, so it opened Folders without it. It says
            // paid features are not supported (the user, 2026-12-22).
            if ("show-tags".equalsIgnoreCase(second)) {
                AlertsCreator.showPaidFeaturesUnsupported();
                return true;
            }

            final FiltersSetupActivity f = new FiltersSetupActivity();
            presentFragment(new FiltersSetupActivity());

            if ("create".equalsIgnoreCase(second)) {
                AndroidUtilities.runOnUIThread(() -> f.createFolder(getParentLayout()), 300);
            }

            return true;
        }
        if ("change_number".equalsIgnoreCase(first)) { // open_settings = 5;
            presentFragment(new ActionIntroActivity(ActionIntroActivity.ACTION_TYPE_CHANGE_PHONE_NUMBER), true);
            return true;
        }
        if ("language".equalsIgnoreCase(first)) { // open_settings = 10;
            if ("do-not-translate".equalsIgnoreCase(second)) {
                presentFragment(new RestrictedLanguagesSelectActivity());
                return true;
            }
            // LoogriGram: translate-chats scrolled to "Translate Entire Chats", a
            // Premium switch that is not drawn (LanguageSelectActivity), so it
            // opened the screen without it. It says paid features are not
            // supported (the user, 2026-12-22).
            if ("translate-chats".equalsIgnoreCase(second)) {
                AlertsCreator.showPaidFeaturesUnsupported();
                return true;
            }
            presentFragment(new LanguageSelectActivity());
            if ("show-button".equalsIgnoreCase(second)) {
                scrollTo("manualTranslationPosition");
            }
            return true;
        }
        if ("auto_delete".equalsIgnoreCase(first)) { // open_settings = 11;
            presentFragment(new AutoDeleteMessagesActivity());
            return true;
        }
        if ("phone_privacy".equalsIgnoreCase(first)) { // open_settings = 14;
            presentFragment(new PrivacyControlActivity(ContactsController.PRIVACY_RULES_TYPE_PHONE));
            return true;
        }
        // LoogriGram: premium_sms (open_settings = 13) asked the app module for
        // Telegram's send-SMS-for-Premium programme, which only the standalone
        // build has; this one answered nothing, and the link fell through to the
        // plain settings screen. It says paid features are not supported now,
        // like the stars and premium links below (the user, 2026-12-22).
        if ("premium_sms".equalsIgnoreCase(first)) {
            AlertsCreator.showPaidFeaturesUnsupported();
            return true;
        }
        if ("login_email".equalsIgnoreCase(first)) { // open_settings = 15;
            init();
            setRequestId(getConnectionsManager().sendRequest(new TL_account.getPassword(), (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                done();
                if (response != null) {
                    final TL_account.Password password = (TL_account.Password) response;
                    activity.openEmailSettings(password);
                }
            }), ConnectionsManager.RequestFlagFailOnServerErrors | ConnectionsManager.RequestFlagWithoutLogin));
            return true;
        }

        // LoogriGram: chats/search is the only chats link. Any other chats path
        // closed the screens above the main tabs as well and then opened
        // Settings; now it closes nothing and says LoogriGram can't open it
        // (the end of this method; the user, 2026-12-23).
        if ("chats".equalsIgnoreCase(first) && "search".equalsIgnoreCase(second)) {
            final INavigationLayout layout = getParentLayout();
            MainTabsActivity mainFragment = null;
            // LoogriGram: this loop counted up (++i) from the top of the stack, so
            // from any screen above the main tabs - the chat a link was tapped in -
            // it closed that screen and then read past the end of the stack, and
            // the app crashed (upstream's, still in 13.4.6). It counts down.
            for (int i = layout.getFragmentStack().size() - 1; i >= 0; --i) {
                if (layout.getFragmentStack().get(i) instanceof MainTabsActivity) {
                    mainFragment = (MainTabsActivity) layout.getFragmentStack().get(i);
                    break;
                }
                if (i > 0) {
                    layout.removeFragmentFromStack(i);
                }
            }

            if (mainFragment != null) {
                // LoogriGram: upstream's page 2 here is the Settings (or Calls)
                // page. With the Contacts tab gone, page 2 is the profile, so
                // the page is named.
                mainFragment.viewPager.scrollToPosition(MainTabsActivity.POSITION_CALLS_OR_SETTINGS);
                return true;
            }
        }

        if ("saved-messages".equalsIgnoreCase(first)) {
            presentFragment(ChatActivity.of(getUserConfig().getClientUserId()));
            return true;
        }

        if ("calls".equalsIgnoreCase(first)) {
            if ("start-call".equalsIgnoreCase(second)) {
                Bundle args = new Bundle();
                args.putBoolean("isCall", true);
                final GroupCreateActivity fragment = new GroupCreateActivity(args) {
                    @Override
                    protected void onCallUsersSelected(HashSet<Long> users, boolean video) {
                        if (users.size() == 1) {
                            final TLRPC.User user = getMessagesController().getUser(users.iterator().next());
                            TLRPC.UserFull userFull = getMessagesController().getUserFull(user.id);
                            if (userFull == null) {
                                final TLRPC.TL_users_getFullUser req = new TLRPC.TL_users_getFullUser();
                                req.id = getMessagesController().getInputUser(user.id);
                                getConnectionsManager().sendRequest(req, (res, err) -> AndroidUtilities.runOnUIThread(() -> {
                                    TLRPC.UserFull newUserFull = null;
                                    if (res instanceof TLRPC.TL_users_userFull) {
                                        final TLRPC.TL_users_userFull r = (TLRPC.TL_users_userFull) res;
                                        getMessagesController().putUsers(r.users, false);
                                        getMessagesController().putChats(r.chats, false);
                                        newUserFull = r.full_user;
                                    }
                                    VoIPHelper.startCall(user, video, newUserFull != null && newUserFull.video_calls_available, getParentActivity(), newUserFull, getAccountInstance());
                                }));
                                return;
                            }
                            VoIPHelper.startCall(user, video, userFull != null && userFull.video_calls_available, getParentActivity(), userFull, getAccountInstance());
                        } else {
                            final TL_phone.createConferenceCall req = new TL_phone.createConferenceCall();
                            req.random_id = Utilities.random.nextInt();
                            ConnectionsManager.getInstance(currentAccount).sendRequest(req, (res, err) -> AndroidUtilities.runOnUIThread(() -> {
                                if (res instanceof TLRPC.Updates) {
                                    final TLRPC.Updates updates = (TLRPC.Updates) res;
                                    MessagesController.getInstance(currentAccount).putUsers(updates.users, false);
                                    MessagesController.getInstance(currentAccount).putChats(updates.chats, false);

                                    TLRPC.GroupCall groupCall = null;
                                    for (TL_update.TL_updateGroupCall u : findUpdatesAndRemove(updates, TL_update.TL_updateGroupCall.class)) {
                                        groupCall = u.call;
                                    }

                                    if (LaunchActivity.instance == null) {
                                        return;
                                    }
                                    if (groupCall != null) {
                                        final TLRPC.TL_inputGroupCall inputGroupCall = new TLRPC.TL_inputGroupCall();
                                        inputGroupCall.id = groupCall.id;
                                        inputGroupCall.access_hash = groupCall.access_hash;
                                        VoIPHelper.joinConference(LaunchActivity.instance, currentAccount, inputGroupCall, video, groupCall, users);
                                    }
                                } else if (res instanceof TL_phone.groupCall) {
                                    final TL_phone.groupCall r = (TL_phone.groupCall) res;
                                    MessagesController.getInstance(currentAccount).putUsers(r.users, false);
                                    MessagesController.getInstance(currentAccount).putChats(r.chats, false);
                                    if (LaunchActivity.instance == null) {
                                        return;
                                    }
                                    final TLRPC.TL_inputGroupCall inputGroupCall = new TLRPC.TL_inputGroupCall();
                                    inputGroupCall.id = r.call.id;
                                    inputGroupCall.access_hash = r.call.access_hash;
                                    VoIPHelper.joinConference(LaunchActivity.instance, currentAccount, inputGroupCall, video, r.call, users);
                                } else if (err != null) {
                                    getBulletinFactory().showForError(err);
                                }
                            }));
                        }
                        finishFragment();
                    }
                };
                presentFragment(fragment);
                return true;
            }
            presentFragment(new CallLogActivity());
            return true;
        }

        if ("qr-code".equalsIgnoreCase(first)) {
            if ("scan".equalsIgnoreCase(second)) {
                BaseFragment lastFragment = getLastFragment();
                if (lastFragment != null) {
                    QrActivity.openCameraScanActivity(lastFragment);
                    return true;
                }
            }

            if ("share".equalsIgnoreCase(second)) {
                final Bundle args = new Bundle();
                args.putLong("user_id", getUserConfig().getClientUserId());
                presentFragment(new QrActivity(args) {
                    @Override
                    public void onBecomeFullyVisible() {
                        super.onBecomeFullyVisible();
                        AndroidUtilities.runOnUIThread(this::performShare);
                    }
                });
                return true;
            }

            final Bundle args = new Bundle();
            args.putLong("user_id", getUserConfig().getClientUserId());
            presentFragment(new QrActivity(args));
            return true;
        }

        if ("chat".equalsIgnoreCase(first) && "browser".equalsIgnoreCase(second)) {
            if (TextUtils.isEmpty(third)) {
                presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
                scrollTo("browserRow");
                return true;
            }

            presentFragment(new WebBrowserSettings(null));

            if ("enable-browser".equalsIgnoreCase(third))
                scrollTo("enableRow");
            if ("clear-cookies".equalsIgnoreCase(third))
                scrollTo("clearCookiesRow");
            if ("clear-cache".equalsIgnoreCase(third))
                scrollTo("clearCacheRow");
            if ("history".equalsIgnoreCase(third))
                scrollTo("historyRow");
            if ("clear-history".equalsIgnoreCase(third))
                scrollTo("clearHistoryRow");
            if ("never-open".equalsIgnoreCase(third))
                scrollTo("neverOpenRow");
            if ("clear-list".equalsIgnoreCase(third))
                scrollTo("clearListRow");
            if ("search".equalsIgnoreCase(third))
                scrollTo("searchRow");
            return true;
        }

        if ("edit".equalsIgnoreCase(first)) {
            presentFragment(new UserInfoActivity());
            if ("first-name".equalsIgnoreCase(second))
                scrollTo("firstNameRow");
            if ("last-name".equalsIgnoreCase(second))
                scrollTo("lastNameRow");
            if ("bio".equalsIgnoreCase(second))
                scrollTo("bioRow");
            if ("birthday".equalsIgnoreCase(second))
                scrollTo("birthdayRow");
            if ("change-number".equalsIgnoreCase(second))
                scrollTo("numberRow");
            if ("username".equalsIgnoreCase(second))
                scrollTo("usernameRow");
            if ("channel".equalsIgnoreCase(second))
                scrollTo("channelRow");
            if ("add-account".equalsIgnoreCase(second))
                scrollTo("addAccountRow");
            if ("log-out".equalsIgnoreCase(second))
                scrollTo("logoutRow");
            return true;
        }

        if ("my-profile".equalsIgnoreCase(first)) {
            if ("edit".equalsIgnoreCase(second)) {
                presentFragment(new UserInfoActivity());
                return true;
            }

            // LoogriGram: my-profile/gifts scrolled to our profile's Gifts tab,
            // which is gone with gifts, so it opened the profile. It says paid
            // features are not supported (the user, 2026-12-22).
            if ("gifts".equalsIgnoreCase(second)) {
                AlertsCreator.showPaidFeaturesUnsupported();
                return true;
            }

            final Bundle args = new Bundle();
            args.putLong("user_id", getUserConfig().getClientUserId());
            args.putBoolean("my_profile", true);
            // LoogriGram: my-profile/posts, which upstream also pointed at the
            // Gifts tab, opens the profile (desktop's 1dcf631a drops the link).
            final ProfileActivity f = new ProfileActivity(args);
            presentFragment(f);

            return true;
        }

        if ("notifications".equalsIgnoreCase(first)) {
            // LoogriGram: notifications/stories and its rows (new, important, show
            // sender, ...) opened the Stories notification settings, and
            // notifications/reactions/stories the story-reactions switch. Stories
            // are removed; those links open the notification settings themselves.
            if (!TextUtils.isEmpty(third) && (
                "private-chats".equalsIgnoreCase(second) ||
                "groups".equalsIgnoreCase(second) ||
                "channels".equalsIgnoreCase(second) ||
                "reactions".equalsIgnoreCase(second)
            )) {
                int _type = 0;
                if      ("private-chats".equalsIgnoreCase(second)) _type = NotificationsController.TYPE_PRIVATE;
                else if ("groups".equalsIgnoreCase(second))        _type = NotificationsController.TYPE_GROUP;
                else if ("channels".equalsIgnoreCase(second))      _type = NotificationsController.TYPE_CHANNEL;
                else if ("reactions".equalsIgnoreCase(second))     _type = NotificationsController.TYPE_REACTIONS_MESSAGES;
                final int type = _type;

                final NotificationsSettingsActivity b = new NotificationsSettingsActivity();
                init();
                b.loadExceptions(() -> {
                    done();

                    final NotificationsCustomSettingsActivity f = b.makeNotificationsCustomSettingsActivity(type);
                    f.expanded = true;
                    f.updateRows(false);
                    presentFragment(f);

                    if ("show".equalsIgnoreCase(third))
                        scrollTo("showRow");
                    if ("messages".equalsIgnoreCase(third))
                        scrollTo("messagesRow");
                    if ("preview".equalsIgnoreCase(third))
                        scrollTo("previewRow");
                    if ("show-sender".equalsIgnoreCase(third))
                        scrollTo("showSenderRow");
                    if ("sound".equalsIgnoreCase(third))
                        scrollTo("soundRow");
                    if ("add-exception".equalsIgnoreCase(third))
                        scrollTo("addExceptionRow");
                    if ("delete-exceptions".equalsIgnoreCase(third))
                        scrollTo("deleteExceptionsRow");
                    if ("light-color".equalsIgnoreCase(third))
                        scrollTo("lightColorRow");
                    if ("vibrate".equalsIgnoreCase(third))
                        scrollTo("vibrateRow");
                    if ("popup".equalsIgnoreCase(third))
                        scrollTo("popupRow");
                    if ("priority".equalsIgnoreCase(third))
                        scrollTo("priorityRow");
                });
                return true;
            }

            presentFragment(new NotificationsSettingsActivity());

            if ("accounts".equalsIgnoreCase(second))
                scrollTo("accountsAllRow");
            if ("private-chats".equalsIgnoreCase(second))
                scrollTo("privateRow");
            if ("groups".equalsIgnoreCase(second))
                scrollTo("groupRow");
            if ("channels".equalsIgnoreCase(second))
                scrollTo("channelsRow");
            if ("reactions".equalsIgnoreCase(second))
                scrollTo("reactionsRow");

            if ("in-app-sounds".equalsIgnoreCase(second))
                scrollTo("inappSoundRow");
            if ("in-app-vibrate".equalsIgnoreCase(second))
                scrollTo("inappVibrateRow");
            if ("in-app-preview".equalsIgnoreCase(second))
                scrollTo("inappPreviewRow");
            if ("in-chat-sounds".equalsIgnoreCase(second))
                scrollTo("inchatSoundRow");
            if ("in-app-popup".equalsIgnoreCase(second))
                scrollTo("inappPriorityRow");
            if ("show-badge-icon".equalsIgnoreCase(second))
                scrollTo("badgeNumberShowRow");
            if ("include-muted-chats".equalsIgnoreCase(second))
                scrollTo("badgeNumberMutedRow");
            if ("count-unread-messages".equalsIgnoreCase(second))
                scrollTo("badgeNumberMessagesRow");
            // LoogriGram: new-contacts scrolled to the "Contact joined Telegram"
            // switch, which went with contacts (a55130b2e); the link opens the
            // notification settings, as on desktop.
            if ("pinned-messages".equalsIgnoreCase(second))
                scrollTo("pinnedMessageRow");
            if ("reset".equalsIgnoreCase(second))
                scrollTo("resetNotificationsRow");

            return true;
        }

        if ("privacy".equalsIgnoreCase(first)) { // open_settings = 12;
            // LoogriGram: voice, messages (with set-price and remove-fee) and gifts
            // (with show-icon and accepted-types) opened Premium's voice-message
            // and new-chat rules, the price for messages and the gift settings.
            // Those screens are deleted, as on desktop, and the links opened
            // Privacy and Security without them; they say paid features are not
            // supported (the user, 2026-12-22).
            if ("voice".equalsIgnoreCase(second) || "messages".equalsIgnoreCase(second) || "gifts".equalsIgnoreCase(second)) {
                AlertsCreator.showPaidFeaturesUnsupported();
                return true;
            }
            if ("data-settings".equalsIgnoreCase(second) && "delete-cloud-drafts".equalsIgnoreCase(third)) {
                presentFragment(new DataSettingsActivity());
                scrollTo("clearDraftsRow");
                return true;
            }

            if (!TextUtils.isEmpty(third) && "blocked".equalsIgnoreCase(second)) {
                presentFragment(new PrivacyUsersActivity());
                return true;
            }
            if (!TextUtils.isEmpty(third) && "active-websites".equalsIgnoreCase(second)) {
                presentFragment(new SessionsActivity(SessionsActivity.TYPE_WEB_SESSIONS));

                if ("disconnect-all".equalsIgnoreCase(third))
                    scrollTo("terminateAllSessionsRow");
                return true;
            }
            if (!TextUtils.isEmpty(third) && "passcode".equalsIgnoreCase(second)) {
                final Runnable opened = () -> {
                    if ("disable".equalsIgnoreCase(third))
                        scrollTo("disablePasscodeRow");
                    if ("change".equalsIgnoreCase(third))
                        scrollTo("changePasscodeRow");
                    if ("auto-lock".equalsIgnoreCase(third))
                        scrollTo("autoLockRow");
                    if ("fingerprint".equalsIgnoreCase(third))
                        scrollTo("fingerprintRow");
                };

                final BaseFragment f = PasscodeActivity.determineOpenFragment();
                presentFragment(f);

                if (f instanceof ActionIntroActivity) {
                    ((ActionIntroActivity) f).setOnOpenedSettings(opened);
                } else if (f instanceof PasscodeActivity) {
                    ((PasscodeActivity) f).setOnOpenedSettings(opened);
                }

                return true;
            }

            if (!TextUtils.isEmpty(third) && "2sv".equalsIgnoreCase(second)) {
                init();
                setRequestId(getConnectionsManager().sendRequest(new TL_account.getPassword(), (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                    done();
                    if (response == null) return;
                    final TL_account.Password password = (TL_account.Password) response;

                    if (!TwoStepVerificationActivity.canHandleCurrentPassword(password, false)) {
                        AlertsCreator.showUpdateAppAlert(activity, getString(R.string.UpdateAppAlert), true);
                    }
                    final Runnable opened = () -> {
                        if ("disable".equalsIgnoreCase(third))
                            scrollTo("turnPasswordOffRow");
                        if ("change".equalsIgnoreCase(third))
                            scrollTo("changePasswordRow");
                        if ("change-email".equalsIgnoreCase(third))
                            scrollTo("emailRow");
                    };
                    if (password.has_password) {
                        final TwoStepVerificationActivity fragment = new TwoStepVerificationActivity();
                        fragment.setPassword(password);
                        presentFragment(fragment);
                        opened.run();
                    } else {
                        int type;
                        if (TextUtils.isEmpty(password.email_unconfirmed_pattern)) {
                            type = TwoStepVerificationSetupActivity.TYPE_INTRO;
                        } else {
                            type = TwoStepVerificationSetupActivity.TYPE_EMAIL_CONFIRM;
                        }
                        final TwoStepVerificationSetupActivity f = new TwoStepVerificationSetupActivity(type, password);
                        f.setOnOpenedSettings(opened);
                        presentFragment(f);
                    }
                }), ConnectionsManager.RequestFlagFailOnServerErrors | ConnectionsManager.RequestFlagWithoutLogin));
                return true;
            }
            if (!TextUtils.isEmpty(third) && "passkey".equalsIgnoreCase(second) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                init();
                setRequestId(getConnectionsManager().sendRequestTyped(new TL_account.getPasskeys(), AndroidUtilities::runOnUIThread, (passkeys, error) -> {
                    done();
                    if (passkeys == null) return;

                    presentFragment(new PasskeysActivity(passkeys.passkeys));

                    if ("create".equalsIgnoreCase(third))
                        scrollTo("addPasskeyRow");
                }));
                return true;
            }
            if (!TextUtils.isEmpty(third) && "auto-delete".equalsIgnoreCase(second) && getUserConfig().getGlobalTTl() >= 0) {
                presentFragment(new AutoDeleteMessagesActivity());
//                // TODO
//                if ("set-custom".equalsIgnoreCase(third))
//                    scrollTo("");
                return true;
            }
            if (!TextUtils.isEmpty(third) && (
                "phone-number".equalsIgnoreCase(second) ||
                "last-seen".equalsIgnoreCase(second) ||
                "profile-photos".equalsIgnoreCase(second) ||
                "bio".equalsIgnoreCase(second) ||
                "birthday".equalsIgnoreCase(second) ||
                "saved-music".equalsIgnoreCase(second) ||
                "forwards".equalsIgnoreCase(second) ||
                "calls".equalsIgnoreCase(second) ||
                "invites".equalsIgnoreCase(second)
            )) {
                int type = 0;
                if      ("phone-number".equalsIgnoreCase(second))   type = ContactsController.PRIVACY_RULES_TYPE_PHONE;
                else if ("last-seen".equalsIgnoreCase(second))      type = ContactsController.PRIVACY_RULES_TYPE_LASTSEEN;
                else if ("profile-photos".equalsIgnoreCase(second)) type = ContactsController.PRIVACY_RULES_TYPE_PHOTO;
                else if ("bio".equalsIgnoreCase(second))            type = ContactsController.PRIVACY_RULES_TYPE_BIO;
                else if ("birthday".equalsIgnoreCase(second))       type = ContactsController.PRIVACY_RULES_TYPE_BIRTHDAY;
                else if ("saved-music".equalsIgnoreCase(second))    type = ContactsController.PRIVACY_RULES_TYPE_MUSIC;
                else if ("forwards".equalsIgnoreCase(second))       type = ContactsController.PRIVACY_RULES_TYPE_FORWARDS;
                else if ("calls".equalsIgnoreCase(second))
                    if ("p2p".equalsIgnoreCase(third))             type = ContactsController.PRIVACY_RULES_TYPE_P2P;
                    else                                            type = ContactsController.PRIVACY_RULES_TYPE_CALLS;
                else if ("invites".equalsIgnoreCase(second))        type = ContactsController.PRIVACY_RULES_TYPE_INVITE;

                presentFragment(new PrivacyControlActivity(type));

                if ("birthday".equalsIgnoreCase(second) && "add".equalsIgnoreCase(third))
                    scrollTo("setBirthdayRow");
                if ("always-share".equalsIgnoreCase(third) || "always-share".equalsIgnoreCase(fourth) ||
                    "always".equalsIgnoreCase(third) || "always".equalsIgnoreCase(fourth))
                    scrollTo("everybodyRow");
                if ("never-share".equalsIgnoreCase(third) || "never-share".equalsIgnoreCase(fourth) ||
                    "never".equalsIgnoreCase(third) || "never".equalsIgnoreCase(fourth))
                    scrollTo("nobodyRow");
                // LoogriGram: voice, messages and gifts had screens here; see the
                // top of this section.
                if ("last-seen".equalsIgnoreCase(second) && "hide-read-time".equalsIgnoreCase(third))
                    scrollTo("readRow");
                if ("profile-photos".equalsIgnoreCase(second)) {
                    if ("set-public".equalsIgnoreCase(third))
                        scrollTo("photoForRestRow");
                    if ("update-public".equalsIgnoreCase(third))
                        scrollTo("photoForRestRow");
                    if ("remove-public".equalsIgnoreCase(third))
                        scrollTo("currentPhotoForRestRow");
                }

                return true;
            }

            // LoogriGram: archive-and-mute did nothing at all when the server does
            // not offer the setting (upstream's "TODO ???"; a Premium account
            // always had it, and none does here). It opens Privacy and Security
            // now, as on desktop, and points at "New chats" only when that
            // section is there (newChatsRow is -1 otherwise).

            presentFragment(new PrivacySettingsActivity());

            if ("blocked".equalsIgnoreCase(second))
                scrollTo("blockedRow");
            if ("active-websites".equalsIgnoreCase(second))
                scrollTo("webSessionsRow");
            if ("passcode".equalsIgnoreCase(second))
                scrollTo("passcodeRow");
            if ("2sv".equalsIgnoreCase(second))
                scrollTo("passwordRow");
            if ("passkey".equalsIgnoreCase(second))
                scrollTo("passkeysRow");
            if ("auto-delete".equalsIgnoreCase(second))
                scrollTo("autoDeleteMesages");
            if ("login-email".equalsIgnoreCase(second))
                scrollTo("emailLoginRow");
            if ("phone-number".equalsIgnoreCase(second))
                scrollTo("phoneNumberRow");
            if ("last-seen".equalsIgnoreCase(second))
                scrollTo("lastSeenRow");
            if ("profile-photos".equalsIgnoreCase(second))
                scrollTo("profilePhotoRow");
            if ("bio".equalsIgnoreCase(second))
                scrollTo("bioRow");
            if ("birthday".equalsIgnoreCase(second))
                scrollTo("birthdayRow");
            if ("saved-music".equalsIgnoreCase(second))
                scrollTo("musicRow");
            if ("forwards".equalsIgnoreCase(second))
                scrollTo("forwardsRow");
            if ("calls".equalsIgnoreCase(second))
                scrollTo("callsRow");
            // LoogriGram: voice and messages scrolled to their rows here; see the
            // top of this section.
            if ("invites".equalsIgnoreCase(second))
                scrollTo("groupsRow");
            if ("self-destruct".equalsIgnoreCase(second))
                scrollTo("deleteAccountRow");
            if ("archive-and-mute".equalsIgnoreCase(second))
                scrollTo("newChatsRow");
            if ("data-settings".equalsIgnoreCase(second)) {
                // LoogriGram: sync-contacts scrolled to the "Sync Contacts" switch,
                // which went with the phonebook (72753118b); the link opens
                // Privacy and Security.
                if ("delete-synced".equalsIgnoreCase(third))
                    scrollTo("contactsDeleteRow");
                if ("suggest-contacts".equalsIgnoreCase(third))
                    scrollTo("contactsSuggestRow");
                if ("clear-payment-info".equalsIgnoreCase(third))
                    scrollTo("paymentsClearRow");
                if ("link-previews".equalsIgnoreCase(third))
                    scrollTo("secretWebpageRow");
                if ("map-provider".equalsIgnoreCase(third))
                    scrollTo("secretMapRow");
            }

            return true;
        }

        if ("data".equalsIgnoreCase(first)) {
            if ("storage".equalsIgnoreCase(second)) {
                if ("clear-cache".equalsIgnoreCase(third)) {

                }

                presentFragment(new CacheControlActivity());
                return true;
            }

            if ("usage".equalsIgnoreCase(second)) {
                final DataUsage2Activity f = new DataUsage2Activity();
                presentFragment(f);
                if ("mobile".equalsIgnoreCase(third))
                    f.selectTab(DataUsage2Activity.TYPE_MOBILE);
                if ("wifi".equalsIgnoreCase(third))
                    f.selectTab(DataUsage2Activity.TYPE_WIFI);
                if ("roaming".equalsIgnoreCase(third))
                    f.selectTab(DataUsage2Activity.TYPE_ROAMING);
                if ("reset".equalsIgnoreCase(third))
                    f.scrollToReset();
                return true;
            }

            if ("auto-download".equalsIgnoreCase(second)) {
                if (
                    "mobile".equalsIgnoreCase(third) ||
                    "wifi".equalsIgnoreCase(third) ||
                    "roaming".equalsIgnoreCase(third)
                ) {
                    int type = 0;
                    if      ("mobile".equalsIgnoreCase(third))  type = 0;
                    else if ("wifi".equalsIgnoreCase(third))    type = 1;
                    else if ("roaming".equalsIgnoreCase(third)) type = 2;
                    presentFragment(new DataAutoDownloadActivity(type));

                    if ("enable".equalsIgnoreCase(fourth))
                        scrollTo("autoDownloadRow");
                    if ("usage".equalsIgnoreCase(fourth))
                        scrollTo("usageProgressRow");
                    if ("photos".equalsIgnoreCase(fourth))
                        scrollTo("photosRow");
                    // LoogriGram: .../stories scrolled to the Stories row, which is
                    // gone; the link opens the screen.
                    if ("videos".equalsIgnoreCase(fourth))
                        scrollTo("videosRow");
                    if ("files".equalsIgnoreCase(fourth))
                        scrollTo("filesRow");
                    return true;
                }

                if ("reset".equalsIgnoreCase(third)) {
                    presentFragment(new DataSettingsActivity());
                    scrollTo("resetDownloadRow");
                    return true;
                }
            }

            if (!TextUtils.isEmpty(fourth) && "save-to-photos".equalsIgnoreCase(second)) {
                int flag;
                if      ("groups".equalsIgnoreCase(third))   flag = SharedConfig.SAVE_TO_GALLERY_FLAG_GROUP;
                else if ("channels".equalsIgnoreCase(third)) flag = SharedConfig.SAVE_TO_GALLERY_FLAG_CHANNELS;
                else                                         flag = SharedConfig.SAVE_TO_GALLERY_FLAG_PEER;

                final Bundle bundle = new Bundle();
                bundle.putInt("type", flag);
                presentFragment(new SaveToGallerySettingsActivity(bundle));

                if ("max-video-size".equalsIgnoreCase(fourth))
                    scrollTo("maxVideoSizeRow");
                if ("add-exception".equalsIgnoreCase(fourth))
                    scrollTo("addExceptionRow");
                if ("delete-all".equalsIgnoreCase(fourth))
                    scrollTo("deleteAllExceptionsRow");

                return true;
            }

            if (!TextUtils.isEmpty(third) && "proxy".equalsIgnoreCase(second)) {
                presentFragment(new ProxyListActivity());

                if ("use-proxy".equalsIgnoreCase(third))
                    scrollTo("useProxyRow");
                if ("add-proxy".equalsIgnoreCase(third))
                    scrollTo("proxyAddRow");
                if ("use-for-calls".equalsIgnoreCase(third))
                    scrollTo("callsRow");

                return true;
            }

            if ("pause-music".equalsIgnoreCase(second)) {
                presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
                scrollTo("pauseOnMediaRow");
                return true;
            }
            if ("pause-music-on-record".equalsIgnoreCase(second)) {
                presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
                scrollTo("pauseOnRecordRow");
                return true;
            }
            if ("raise-to-listen".equalsIgnoreCase(second)) {
                presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
                scrollTo("raiseToListenRow");
                return true;
            }
            if ("raise-to-speak".equalsIgnoreCase(second)) {
                presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
                scrollTo("raiseToSpeakRow");
                return true;
            }
            if ("show-18-contnet".equalsIgnoreCase(second)) {
                presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
                scrollTo("sensitiveContentRow");
                return true;
            }

            presentFragment(new DataSettingsActivity());

            if ("save-to-photos".equalsIgnoreCase(second)) {
                if ("chats".equalsIgnoreCase(third))
                    scrollTo("saveToGalleryPeerRow");
                if ("groups".equalsIgnoreCase(third))
                    scrollTo("saveToGalleryGroupsRow");
                if ("channels".equalsIgnoreCase(third))
                    scrollTo("saveToGalleryChannelsRow");
            }

            if ("use-less-data".equalsIgnoreCase(second))
                scrollTo("useLessDataForCallsRow");

            if ("proxy".equalsIgnoreCase(second))
                scrollTo("proxyRow");

            return true;
        }

        if ("appearance".equalsIgnoreCase(first)) {
            if ("themes".equalsIgnoreCase(second) || "theme".equalsIgnoreCase(second)) {
                presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_THEMES_BROWSER));
                if ("create".equalsIgnoreCase(third))
                    scrollTo("createNewThemeRow");
                return true;
            }
            if (!TextUtils.isEmpty(third) && ("wallpaper".equalsIgnoreCase(second) || "wallpapers".equalsIgnoreCase(second))) {
                presentFragment(new WallpapersListActivity(WallpapersListActivity.TYPE_ALL));
                if ("set".equalsIgnoreCase(third) || "choose-photo".equalsIgnoreCase(third))
                    scrollTo("uploadImageRow");
                return true;
            }
            // LoogriGram: your-color and color opened PeerColorActivity, or scrolled
            // Appearance to its row - our own name and profile colour, Premium's,
            // deleted in the Premium pass - and then opened Appearance without it.
            // They say paid features are not supported (the user, 2026-12-22).
            if ("your-color".equalsIgnoreCase(second) || "color".equalsIgnoreCase(second)) {
                AlertsCreator.showPaidFeaturesUnsupported();
                return true;
            }
            if (!TextUtils.isEmpty(third) && "stickers-and-emoji".equalsIgnoreCase(second)) {
                if (!TextUtils.isEmpty(fourth) && "archived".equalsIgnoreCase(third)) {
                    presentFragment(new ArchivedStickersActivity(MediaDataController.TYPE_IMAGE));
                    return true;
                }
                if (
                    "emoji".equalsIgnoreCase(third) &&
                    !TextUtils.isEmpty(fourth) &&
                    !"large".equalsIgnoreCase(fourth) &&
                    !"dynamic-order".equalsIgnoreCase(fourth)
                ) {
                    if (!TextUtils.isEmpty(fifth) && "archived".equalsIgnoreCase(fourth)) {
                        presentFragment(new ArchivedStickersActivity(MediaDataController.TYPE_EMOJIPACKS));
                        return true;
                    }

                    // LoogriGram: .../emoji/suggest scrolled to Suggest Animated Emoji,
                    // which is gone; the link opens the screen.
                    presentFragment(new StickersActivity(MediaDataController.TYPE_EMOJIPACKS, null));

                    return true;
                }

                presentFragment(new StickersActivity(MediaDataController.TYPE_IMAGE, null));

                // LoogriGram: .../trending scrolled to the Trending row, which went
                // with Telegram's trending packs (3c8b32c75), so it pointed at a row
                // that no longer exists; the link opens Stickers and Emoji, the
                // page that row was on (the user, 2026-12-23).
                if ("archived".equalsIgnoreCase(third))
                    scrollTo("archivedRow");
                // LoogriGram: emoji/large scrolled to the Large Emoji row, which is
                // gone with large emoji; it lands on the emoji packs as emoji does.
                if ("emoji".equalsIgnoreCase(third) && "dynamic-order".equalsIgnoreCase(fourth))
                    scrollTo("dynamicPackOrder");
                else if ("emoji".equalsIgnoreCase(third))
                    scrollTo("emojiPacksRow");

                return true;
            }

            presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
            if ("wallpaper".equalsIgnoreCase(second) || "wallpapers".equalsIgnoreCase(second)) {
                scrollTo("backgroundRow");
            }
//            if ("night-mode".equalsIgnoreCase(second) || "dark-mode".equalsIgnoreCase(second) || "dark".equalsIgnoreCase(second) || "night".equalsIgnoreCase(second))
//                scrollTo("nightmode?") // TODO
            if ("auto-night-mode".equalsIgnoreCase(second))
                scrollTo("nightThemeRow");
            if ("text-size".equalsIgnoreCase(second))
                scrollTo("textSizeRow");
            if ("message-corners".equalsIgnoreCase(second))
                scrollTo("bubbleRadiusRow");
            if ("animations".equalsIgnoreCase(second))
                scrollTo("liteModeRow");
            if ("stickers-and-emoji".equalsIgnoreCase(second))
                scrollTo("stickersRow");
            // LoogriGram: "app-icon" scrolled to the launcher icon picker, which is
            // gone; such a link now just opens Appearance.
            if ("tap-for-next-media".equalsIgnoreCase(second))
                scrollTo("nextMediaTapRow");

            return true;
        }

        if ("power-saving".equalsIgnoreCase(first)) {
            final LiteModeSettingsActivity f = new LiteModeSettingsActivity();
            presentFragment(f);
            if ("videos".equalsIgnoreCase(second))
                f.scrollToFlags(LiteMode.FLAG_AUTOPLAY_VIDEOS);
            if ("gifs".equalsIgnoreCase(second))
                f.scrollToFlags(LiteMode.FLAG_AUTOPLAY_GIFS);
            if ("stickers".equalsIgnoreCase(second))
                f.scrollToFlags(LiteMode.FLAGS_ANIMATED_STICKERS);
            if ("emoji".equalsIgnoreCase(second))
                f.scrollToFlags(LiteMode.FLAGS_ANIMATED_EMOJI);
            if ("effects".equalsIgnoreCase(second))
                f.scrollToFlags(LiteMode.FLAGS_CHAT);
            if ("call-animations".equalsIgnoreCase(second))
                f.scrollToFlags(LiteMode.FLAG_CALLS_ANIMATIONS);
            if ("particles".equalsIgnoreCase(second))
                f.scrollToFlags(LiteMode.FLAG_PARTICLES);
            if ("transitions".equalsIgnoreCase(second))
                f.scrollToType(LiteModeSettingsActivity.SWITCH_TYPE_SMOOTH_TRANSITIONS);
            return true;
        }

        // LoogriGram: the stars (top-up, stats, gift, earn), premium, business,
        // ton and send-gift (self) settings links were handled here - buying
        // Stars, bot revenue stats, gifting Stars, the affiliate programme, the
        // Premium and Business upsells, the TON wallet and the gift selector.
        // None of those screens exist in this build. The links fell through to
        // the plain settings screen below; they say paid features are not
        // supported now (the user, 2026-12-22), as a boost link does. So does
        // emoji-status, upstream desktop's alias of tg://chats/emoji-status (see
        // handleTg): upstream Android never handled it, and it fell through to
        // the plain settings screen too.
        if ("stars".equalsIgnoreCase(first) || "premium".equalsIgnoreCase(first) || "business".equalsIgnoreCase(first) || "ton".equalsIgnoreCase(first) || "send-gift".equalsIgnoreCase(first) || "emoji-status".equalsIgnoreCase(first)) {
            AlertsCreator.showPaidFeaturesUnsupported();
            return true;
        }

        // LoogriGram: ask-question (or ask-a-question), faq, features and
        // privacy-policy opened Telegram's support chat, its FAQ, its features
        // page and its privacy policy. Telegram's help is gone from this client
        // (4caec8fd, 46fc6ede), and the links opened the plain settings screen
        // instead; they say LoogriGram can't open them now, as desktop's do
        // (desktop's 0fe6a8d038; the user, 2026-12-23).
        if ("ask-question".equalsIgnoreCase(first) || "ask-a-question".equalsIgnoreCase(first) || "faq".equalsIgnoreCase(first) || "features".equalsIgnoreCase(first) || "privacy-policy".equalsIgnoreCase(first)) {
            AlertsCreator.showLinkUnsupported();
            return true;
        }

        // LoogriGram: any other tg://settings/... path opened the Settings
        // screen, as if the link had pointed there. It says LoogriGram can't
        // open it, as desktop's router does for a path it doesn't know (the
        // user, 2026-12-23); tg://settings alone still opens Settings, and a
        // known section with a path below it that isn't known still opens that
        // section, on both. This method decides every settings link: LinkManager
        // takes them before LaunchActivity's own parser sees them.
        AlertsCreator.showLinkUnsupported();
        return true;
    }

    private boolean handleOAuth(Uri uri, String token) {
        if (!isExternalIntent) return true;
        if (isEmpty(token)) return false;

        init();

        final TLRPC.TL_messages_requestUrlAuth req = new TLRPC.TL_messages_requestUrlAuth();
        req.flags |= TLObject.FLAG_2;
        req.url = uri.toString();

        getConnectionsManager().sendRequestTyped(req, AndroidUtilities::runOnUIThread, (res, err) -> {
            done();
            if (err != null) {
                if ("URL_EXPIRED".equalsIgnoreCase(err.text)) {
                    getBulletinFactory()
                        .createSimpleBulletin(R.raw.error, getString(R.string.BotAuthLoggedInFailTitle), getString(R.string.BotAuthLoggedInFailNoDomain))
                        .show();
                } else {
                    getBulletinFactory().showForError(err);
                }
                return;
            }
            OAuthSheet.handle(isExternalIntent, currentAccount, req, res);
        });

        return true;
    }

    private boolean handleNewBot(String managerUsername, String username, String title) {
        final TLRPC.TL_requestPeerTypeCreateBot peer_type = new TLRPC.TL_requestPeerTypeCreateBot();
        peer_type.bot_managed = true;
        if (!TextUtils.isEmpty(title)) {
            peer_type.flags |= TLObject.FLAG_1;
            peer_type.suggested_name = title;
        }
        if (!TextUtils.isEmpty(username)) {
            peer_type.flags |= TLObject.FLAG_2;
            peer_type.suggested_username = username;
        }
        final BaseFragment fragment = LaunchActivity.getSafeLastFragment();
        if (fragment == null || fragment.getContext() == null) return true;

        init();
        final TLRPC.User[] manager = new TLRPC.User[] { null /* MessagesController.getInstance(currentAccount).getUser(managerUsername) */ };
        final Runnable open = () -> {
            CreateBotAlert.show(fragment.getContext(), currentAccount, manager[0], peer_type, true, newBot -> {
                done();
                if (newBot == null) {
                    return;
                }
                final long managerId = manager[0].id;
                final Bundle args = new Bundle();
                args.putLong("user_id", newBot.id);
                final ChatActivity chatActivity = new ChatActivity(args) {
                    private boolean shownToast;
                    @Override
                    public void onBecomeFullyVisible() {
                        super.onBecomeFullyVisible();
                        if (!shownToast) {
                            shownToast = true;
                            BulletinFactory.of(this).createSimpleBulletin(
                                R.raw.contact_check,
                                formatString(R.string.CreateManagedBotCreatedTitle, UserObject.getUserName(newBot)),
                                AndroidUtilities.replaceSingleTag(
                                    formatString(R.string.CreateManagedBotCreatedText, UserObject.getUserName(manager[0])),
                                    () -> presentFragment(ChatActivity.of(managerId))
                                )
                            ).show();
                        }
                    }
                };
                presentFragment(chatActivity);
            }, fragment.getResourceProvider(), getBulletinFactory(), false);
        };
//        if (manager[0] == null) {
            MessagesController.getInstance(currentAccount).getUserNameResolver().resolve(managerUsername, id -> {
                manager[0] = id == null ? null : MessagesController.getInstance(currentAccount).getUser(id);
                if (manager[0] == null) {
                    done();
                    getBulletinFactory().createErrorBulletin(LocaleController.getString(R.string.NoUsernameFound)).show();
                    return;
                }
                open.run();
            });
//        } else {
//            open.run();
//        }
        return true;
    }

    private void setRequestId(int requestId) {
        currentRequestId = requestId;
    }

    private void presentFragment(BaseFragment fragment) {
        presentFragment(fragment, false);
    }
    private void presentFragment(BaseFragment fragment, boolean removeLast) {
        activity.presentFragment(fragment, removeLast, false);

        if (AndroidUtilities.isTablet()) {
            activity.actionBarLayout.rebuildFragments(INavigationLayout.REBUILD_FLAG_REBUILD_LAST);
            activity.rightActionBarLayout.rebuildFragments(INavigationLayout.REBUILD_FLAG_REBUILD_LAST);
        }
    }
    private INavigationLayout getParentLayout() {
        return activity.getActionBarLayout();
    }

    private void scrollTo(String rowName) {
        AndroidUtilities.scrollToFragmentRow(getParentLayout(), rowName);
    }

    private BaseFragment getLastFragment() {
        return LaunchActivity.getSafeLastFragment();
    }

    private BulletinFactory getBulletinFactory() {
        final BaseFragment fragment = LaunchActivity.getSafeLastFragment();
        if (fragment == null) return BulletinFactory.global();
        return BulletinFactory.of(fragment);
    }

    public UserConfig getUserConfig() {
        return UserConfig.getInstance(currentAccount);
    }

    public MessagesController getMessagesController() {
        return MessagesController.getInstance(currentAccount);
    }

    public ConnectionsManager getConnectionsManager() {
        return ConnectionsManager.getInstance(currentAccount);
    }

    private void init() {
        if (inited || done) return;

        if (progress == null) {
            if (progressDialog == null) {
                progressDialog = new AlertDialog(activity, AlertDialog.ALERT_TYPE_SPINNER);
            }
            progressDialog.setOnCancelListener(di -> cancel());
            progressDialog.showDelayed(300);
        } else {
            progress.onCancel(this::cancel);
            progress.init();
        }

        inited = true;
    }

    private void cancel() {
        if (currentRequestId >= 0) {
            getConnectionsManager().cancelRequest(currentRequestId, true);
            currentRequestId = -1;
        }
    }

    private void done() {
        if (done) return;

        if (progressDialog != null) {
            progressDialog.dismiss();
        }
        if (progress != null) {
            progress.end();
        }

        done = true;
    }

    private static boolean isEmpty(String s) { return TextUtils.isEmpty(s); }

    public static boolean isWebAppLink(String url) {
        if (url == null) return false;
        try {
            Uri uri = Uri.parse(url);
            final String scheme = uri.getScheme();
            if (scheme == null) return false;
            final String path = uri.getPath();
            if (path == null) return false;
            switch (scheme) {
                case "http":
                case "https": {
                    if (path.isEmpty()) return false;
                    String host = uri.getHost().toLowerCase();
                    Matcher prefixMatcher = LaunchActivity.PREFIX_T_ME_PATTERN.matcher(host);
                    boolean isPrefix = prefixMatcher.find();
                    if (host.equals("telegram.me") || host.equals("t.me") || host.equals("telegram.dog") || isPrefix) {
                        ArrayList<String> segments = new ArrayList<>(uri.getPathSegments());
                        if (segments.size() > 0 && segments.get(0).equals("s")) {
                            segments.remove(0);
                        }
                        if (segments.size() > 0) {
                            if (segments.size() >= 3 && "s".equals(segments.get(1))) {
                                return false;
                            } else if (segments.size() > 1) {
                                final String segment0 = segments.get(0);
                                if (TextUtils.isEmpty(segment0)) return false;
                                switch (segment0) {
                                    case "joinchat":
                                    case "login":
                                    case "addstickers":
                                    case "addemoji":
                                    case "msg":
                                    case "share":
                                    case "confirmphone":
                                    case "setlanguage":
                                    case "addtheme":
                                    case "boost":
                                    case "c":
                                    case "contact":
                                    case "folder":
                                    case "addlist":
                                        return false;
                                }
                                final String segment1 = segments.get(1);
                                if (TextUtils.isEmpty(segment1)) return false;
                                if (segment1.matches("^\\d+$")) return false;
                                return true;
                            } else if (segments.size() == 1) {
                                return !TextUtils.isEmpty(uri.getQueryParameter("startapp"));
                            }
                        }
                    }
                    break;
                }
                case "tg": {
                    if (url.startsWith("tg:resolve") || url.startsWith("tg://resolve")) {
                        return !TextUtils.isEmpty(uri.getQueryParameter("appname"));
                    }
                    break;
                }
            }
        } catch (Exception e) {
            FileLog.e(e);
        }
        return false;
    }

}
