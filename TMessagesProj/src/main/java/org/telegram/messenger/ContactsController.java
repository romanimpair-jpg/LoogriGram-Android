/*
 * This is the source code of Telegram for Android v. 1.3.x.
 * It is licensed under GNU GPL v. 2 or later.
 * You should have received a copy of the license in this archive (see LICENSE).
 *
 * Copyright Nikolai Kudashov, 2013-2018.
 */

package org.telegram.messenger;

// LoogriGram: the address book imports went with the phonebook code - the
// AccountManager account, the ContactsContract provider and the cursor,
// content-resolver and content-provider machinery used to read and write it.
import android.content.SharedPreferences;

import androidx.annotation.NonNull;

import org.telegram.PhoneFormat.PhoneFormat;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ContactsController extends BaseController {

    // LoogriGram: systemAccount (the AccountManager account), ignoreChanges and
    // observerLock (the address book observer's guard), contactsSyncInProgress,
    // contactsBookLoaded and migratingContacts all belonged to the phonebook
    // import and went with it.
    //
    // No contacts (2026-12-06, the user's choice): this class also kept the
    // account's contact list. It loaded it from the database and the server
    // (contacts.getContacts), sorted it into lettered sections, indexed it by
    // id and number, kept it current from updates and refreshed its statuses,
    // added and deleted contacts, and fetched the "invite to Telegram" text
    // once a day (help.getInviteText). All of that is gone with its fields,
    // and getLocaleCollator, which sorted the sections; nothing shows a
    // contact list. What is left of contacts is deleteAllContacts.

    private int loadingGlobalSettings;
    private int loadingDeleteInfo;
    private int deleteAccountTTL;
    private int[] loadingPrivacyInfo = new int[PRIVACY_RULES_TYPE_COUNT];
    private ArrayList<TLRPC.PrivacyRule> lastseenPrivacyRules;
    private ArrayList<TLRPC.PrivacyRule> groupPrivacyRules;
    private ArrayList<TLRPC.PrivacyRule> callPrivacyRules;
    private ArrayList<TLRPC.PrivacyRule> p2pPrivacyRules;
    private ArrayList<TLRPC.PrivacyRule> profilePhotoPrivacyRules;
    private ArrayList<TLRPC.PrivacyRule> bioPrivacyRules;
    private ArrayList<TLRPC.PrivacyRule> musicPrivacyRules;
    private ArrayList<TLRPC.PrivacyRule> forwardsPrivacyRules;
    private ArrayList<TLRPC.PrivacyRule> phonePrivacyRules;
    private ArrayList<TLRPC.PrivacyRule> addedByPhonePrivacyRules;
    private ArrayList<TLRPC.PrivacyRule> birthdayPrivacyRules;
    private TLRPC.GlobalPrivacySettings globalPrivacySettings;

    public final static int PRIVACY_RULES_TYPE_LASTSEEN = 0;
    public final static int PRIVACY_RULES_TYPE_INVITE = 1;
    public final static int PRIVACY_RULES_TYPE_CALLS = 2;
    public final static int PRIVACY_RULES_TYPE_P2P = 3;
    public final static int PRIVACY_RULES_TYPE_PHOTO = 4;
    public final static int PRIVACY_RULES_TYPE_FORWARDS = 5;
    public final static int PRIVACY_RULES_TYPE_PHONE = 6;
    public final static int PRIVACY_RULES_TYPE_ADDED_BY_PHONE = 7;
    // LoogriGram: 8 was voice messages, whose restriction is Premium's, and 10
    // messages - who may start a chat - where "Contacts and Premium users" is
    // Premium's to pick. Neither screen exists, and the voice rule is neither
    // loaded nor tracked; the server keeps whatever it already is.
    public final static int PRIVACY_RULES_TYPE_BIO = 9;
    public final static int PRIVACY_RULES_TYPE_BIRTHDAY = 11;
    // LoogriGram: 12 was gifts (who may send us one), deleted as desktop
    // deleted it: neither loaded nor tracked, the server keeps the rule.
    // LoogriGram: 13 was NoPaidMessages, the "Remove fee" exceptions to a
    // price we never set.
    public final static int PRIVACY_RULES_TYPE_MUSIC = 14;

    public final static int PRIVACY_RULES_TYPE_COUNT = 15;

    // LoogriGram: MyContentObserver watched ContactsContract.Contacts for any
    // change to the address book and re-uploaded it half a second later. With
    // no read of the phonebook left there is nothing to observe.

    // LoogriGram: the Contact class modelled one entry of the phone's address
    // book - its lookup key, every number on it, which of them had been
    // imported and which Telegram user they turned out to be. Nothing reads
    // the address book, so nothing can build one.

    // LoogriGram: the two ContactsContract projections named the address book
    // columns this app used to read - numbers, labels, display names and the
    // owning account - and the six maps below cached what it read. Nothing
    // fills them now, so they are gone rather than left empty.

    private static volatile ContactsController[] Instance = new ContactsController[UserConfig.MAX_ACCOUNT_COUNT];
    public static ContactsController getInstance(int num) {
        ContactsController localInstance = Instance[num];
        if (localInstance == null) {
            synchronized (ContactsController.class) {
                localInstance = Instance[num];
                if (localInstance == null) {
                    Instance[num] = localInstance = new ContactsController(num);
                }
            }
        }
        return localInstance;
    }

    public ContactsController(int instance) {
        super(instance);
        // LoogriGram: the first instance used to register a content observer on
        // the address book here. See MyContentObserver above.
    }

    public void cleanup() {
        loadingGlobalSettings = 0;
        loadingDeleteInfo = 0;
        deleteAccountTTL = 0;
        Arrays.fill(loadingPrivacyInfo, 0);
        lastseenPrivacyRules = null;
        groupPrivacyRules = null;
        callPrivacyRules = null;
        p2pPrivacyRules = null;
        profilePhotoPrivacyRules = null;
        bioPrivacyRules = null;
        musicPrivacyRules = null;
        birthdayPrivacyRules = null;
        forwardsPrivacyRules = null;
        phonePrivacyRules = null;
    }

    // LoogriGram: the phone's address book is not touched at all, so
    // everything that read it, wrote to it, or kept an Android account for it
    // is gone from this class. What went, in the order it used to appear:
    //
    //   checkAppAccount / deleteUnknownAppAccounts - registered an account of
    //     type com.loogrimedia.loogrigram with AccountManager, which is what
    //     let the OS run a contacts sync adapter against us.
    //   checkContacts / forceImportContacts / syncPhoneBookByAlert /
    //     checkContactsInternal / readContacts / readContactsFromPhoneBook /
    //     migratePhoneBookToV7 / getContactsCopy / performSyncPhoneBook -
    //     read every number in the phonebook and uploaded them to Telegram to
    //     find out which of them had accounts. That upload is the single
    //     biggest thing this app told the server about people who never
    //     installed it, and it is the reason the feature is gone rather than
    //     merely switched off.
    //   mergePhonebookAndTelegramContacts / updateUnregisteredContacts -
    //     built the "invite these people" lists out of the two.
    //   hasContactsPermission / hasContactsWritePermission - the manifest no
    //     longer asks for either permission, so both were always false.
    //   performWriteContactsToPhoneBook / addContactToPhoneBook /
    //     applyContactToPhoneBook / deleteContactFromPhoneBook /
    //     markAsContacted - wrote Telegram contacts back into the address book
    //     under our account, which is what put "Call via Telegram" rows in the
    //     phone's contacts app.
    //   createOrUpdateConnectionServiceContact / deleteConnectionServiceContact
    //     - the same thing for the system call log, so incoming calls showed a
    //     name. VoIPService now passes the name it already has.
    //
    // Telegram-side contacts - the list the account holds on the server - went
    // later (2026-12-06, see the fields); deleting them all is what is left.

    // LoogriGram: no contacts (2026-12-06). This cleared the contact list kept
    // here and reloaded it. With no list kept, it asks the server for the
    // contacts (contacts.getContacts) and deletes them all, having first made
    // it forget every number ever imported (contacts.resetSaved), which the
    // debug menu's "Reset Imported Contacts" also sent. The runnable runs on
    // the UI thread whatever the outcome, as before.
    public void deleteAllContacts(final Runnable runnable) {
        getConnectionsManager().sendRequest(new TLRPC.TL_contacts_resetSaved(), (response, error) -> {

        });
        getConnectionsManager().sendRequest(new TLRPC.TL_contacts_getContacts(), (response, error) -> {
            if (!(response instanceof TLRPC.TL_contacts_contacts) || ((TLRPC.TL_contacts_contacts) response).users.isEmpty()) {
                AndroidUtilities.runOnUIThread(runnable);
                return;
            }
            TLRPC.TL_contacts_deleteContacts req = new TLRPC.TL_contacts_deleteContacts();
            for (TLRPC.User user : ((TLRPC.TL_contacts_contacts) response).users) {
                TLRPC.InputUser inputUser = getMessagesController().getInputUser(user);
                if (inputUser != null) {
                    req.id.add(inputUser);
                }
            }
            getConnectionsManager().sendRequest(req, (response1, error1) -> {
                if (response1 instanceof TLRPC.Updates) {
                    getMessagesController().processUpdates((TLRPC.Updates) response1, false);
                }
                AndroidUtilities.runOnUIThread(runnable);
            });
        });
    }

    public void loadGlobalPrivacySetting() {
        if (loadingGlobalSettings == 0) {
            loadingGlobalSettings = 1;
            TL_account.getGlobalPrivacySettings req = new TL_account.getGlobalPrivacySettings();
            getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                if (error == null) {
                    globalPrivacySettings = (TLRPC.GlobalPrivacySettings) response;
                    loadingGlobalSettings = 2;
                    turnArchiveAndMuteOffOnce(globalPrivacySettings);
                } else {
                    loadingGlobalSettings = 0;
                }
                getNotificationCenter().postNotificationName(NotificationCenter.privacyRulesUpdated);
            }));
        }
    }

    public void loadPrivacySettings() {
        loadPrivacySettings(false);
    }
    public void loadPrivacySettings(boolean force) {
        if (loadingDeleteInfo == 0) {
            loadingDeleteInfo = 1;
            TL_account.getAccountTTL req = new TL_account.getAccountTTL();
            getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                if (error == null) {
                    TLRPC.TL_accountDaysTTL ttl = (TLRPC.TL_accountDaysTTL) response;
                    deleteAccountTTL = ttl.days;
                    loadingDeleteInfo = 2;
                } else {
                    loadingDeleteInfo = 0;
                }
                getNotificationCenter().postNotificationName(NotificationCenter.privacyRulesUpdated);
            }));
        }
        loadGlobalPrivacySetting();
        for (int a = 0; a < loadingPrivacyInfo.length; a++) {
            if (force ? loadingPrivacyInfo[a] == 1 : loadingPrivacyInfo[a] != 0) {
                continue;
            }
            loadingPrivacyInfo[a] = 1;
            final int num = a;

            TL_account.getPrivacy req = new TL_account.getPrivacy();

            switch (num) {
                case PRIVACY_RULES_TYPE_LASTSEEN:
                    req.key = new TLRPC.TL_inputPrivacyKeyStatusTimestamp();
                    break;
                case PRIVACY_RULES_TYPE_INVITE:
                    req.key = new TLRPC.TL_inputPrivacyKeyChatInvite();
                    break;
                case PRIVACY_RULES_TYPE_CALLS:
                    req.key = new TLRPC.TL_inputPrivacyKeyPhoneCall();
                    break;
                case PRIVACY_RULES_TYPE_P2P:
                    req.key = new TLRPC.TL_inputPrivacyKeyPhoneP2P();
                    break;
                case PRIVACY_RULES_TYPE_PHOTO:
                    req.key = new TLRPC.TL_inputPrivacyKeyProfilePhoto();
                    break;
                case PRIVACY_RULES_TYPE_BIO:
                    req.key = new TLRPC.TL_inputPrivacyKeyAbout();
                    break;
                case PRIVACY_RULES_TYPE_MUSIC:
                    req.key = new TLRPC.TL_inputPrivacyKeySavedMusic();
                    break;
                case PRIVACY_RULES_TYPE_FORWARDS:
                    req.key = new TLRPC.TL_inputPrivacyKeyForwards();
                    break;
                case PRIVACY_RULES_TYPE_PHONE:
                    req.key = new TLRPC.TL_inputPrivacyKeyPhoneNumber();
                    break;
                case PRIVACY_RULES_TYPE_BIRTHDAY:
                    req.key = new TLRPC.TL_inputPrivacyKeyBirthday();
                    break;
                case PRIVACY_RULES_TYPE_ADDED_BY_PHONE:
                    req.key = new TLRPC.TL_inputPrivacyKeyAddedByPhone();
                    break;
                default:
                    continue;
            }

            getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                if (error == null) {
                    TL_account.privacyRules rules = (TL_account.privacyRules) response;
                    getMessagesController().putUsers(rules.users, false);
                    getMessagesController().putChats(rules.chats, false);

                    switch (num) {
                        case PRIVACY_RULES_TYPE_LASTSEEN:
                            lastseenPrivacyRules = rules.rules;
                            break;
                        case PRIVACY_RULES_TYPE_INVITE:
                            groupPrivacyRules = rules.rules;
                            break;
                        case PRIVACY_RULES_TYPE_CALLS:
                            callPrivacyRules = rules.rules;
                            break;
                        case PRIVACY_RULES_TYPE_P2P:
                            p2pPrivacyRules = rules.rules;
                            break;
                        case PRIVACY_RULES_TYPE_PHOTO:
                            profilePhotoPrivacyRules = rules.rules;
                            break;
                        case PRIVACY_RULES_TYPE_BIO:
                            bioPrivacyRules = rules.rules;
                            break;
                        case PRIVACY_RULES_TYPE_MUSIC:
                            musicPrivacyRules = rules.rules;
                            break;
                        case PRIVACY_RULES_TYPE_BIRTHDAY:
                            birthdayPrivacyRules = rules.rules;
                            break;
                        case PRIVACY_RULES_TYPE_FORWARDS:
                            forwardsPrivacyRules = rules.rules;
                            break;
                        case PRIVACY_RULES_TYPE_PHONE:
                            phonePrivacyRules = rules.rules;
                            break;
                        case PRIVACY_RULES_TYPE_ADDED_BY_PHONE:
                        default:
                            addedByPhonePrivacyRules = rules.rules;
                            break;
                    }
                    loadingPrivacyInfo[num] = 2;
                } else {
                    loadingPrivacyInfo[num] = 0;
                }
                getNotificationCenter().postNotificationName(NotificationCenter.privacyRulesUpdated);
            }));
        }
        getNotificationCenter().postNotificationName(NotificationCenter.privacyRulesUpdated);
    }

    public void setDeleteAccountTTL(int ttl) {
        deleteAccountTTL = ttl;
    }

    public int getDeleteAccountTTL() {
        return deleteAccountTTL;
    }

    public boolean getLoadingDeleteInfo() {
        return loadingDeleteInfo != 2;
    }

    public boolean getLoadingGlobalSettings() {
        return loadingGlobalSettings != 2;
    }

    public boolean getLoadingPrivacyInfo(int type) {
        return loadingPrivacyInfo[type] != 2;
    }

    public TLRPC.GlobalPrivacySettings getGlobalPrivacySettings() {
        return globalPrivacySettings;
    }

    // LoogriGram: the server-side half of ghost mode. Suppressing presence in
    // the client is not enough on its own - the server also infers "last seen
    // recently" from MTProto session activity, so without this the user still
    // shows as recently online no matter what the client withholds. Read
    // receipts are not suppressed at all (see MessagesController), so hiding
    // the read *date* is the part of that which can be had without breaking
    // read-position sync between devices.
    //
    // Applied once per account, and again on every explicit enable, but never
    // reversed: turning ghost mode off leaves both settings alone rather than
    // re-exposing last seen, which is the safer direction to fail in.
    //
    // Both are reciprocal and enforced by Telegram, not by us: hiding last seen
    // means seeing only a vague "recently" for everyone else, and hiding the
    // read date likewise costs seeing other people's. hide_read_marks is free
    // and does not need Premium.
    public void applyGhostModePrivacy(boolean force) {
        if (!SharedConfig.ghostMode || !getUserConfig().isClientActivated()) {
            return;
        }
        final SharedPreferences preferences = MessagesController.getMainSettings(currentAccount);
        if (!force && preferences.getBoolean("ghostPrivacyApplied", false)) {
            return;
        }

        // The "Always share with" list is kept - the user's choice, 2026-10-04,
        // and desktop's too. setPrivacy replaces the whole rule set, so a bare
        // DisallowAll wiped both exception lists; the current rules are read
        // fresh instead and sent back as sendLastSeenNobody describes. A failed
        // read sends nothing rather than guess.
        final TL_account.getPrivacy readLastSeen = new TL_account.getPrivacy();
        readLastSeen.key = new TLRPC.TL_inputPrivacyKeyStatusTimestamp();
        getConnectionsManager().sendRequest(readLastSeen, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error != null || !(response instanceof TL_account.privacyRules)) {
                FileLog.e("LoogriGram: could not read last seen rules, not changing them");
                return;
            }
            final TL_account.privacyRules current = (TL_account.privacyRules) response;
            getMessagesController().putUsers(current.users, false);
            getMessagesController().putChats(current.chats, false);
            sendLastSeenNobody(current.rules);
        }));

        // setGlobalPrivacySettings replaces the whole object, which also holds
        // the archive settings - archive_and_mute_new_noncontact_peers,
        // keep_archived_unmuted and so on. Sending a fresh one to set a single
        // flag would silently reset those, and at app start the cached copy is
        // usually still null, so the current settings are read first and only
        // then amended.
        if (globalPrivacySettings != null) {
            sendHideReadMarks(globalPrivacySettings);
        } else {
            final TL_account.getGlobalPrivacySettings req = new TL_account.getGlobalPrivacySettings();
            getConnectionsManager().sendRequest(req, (response, error) -> {
                if (error != null || !(response instanceof TLRPC.GlobalPrivacySettings)) {
                    FileLog.e("LoogriGram: could not read global privacy settings, not hiding read marks");
                    return;
                }
                final TLRPC.GlobalPrivacySettings settings = (TLRPC.GlobalPrivacySettings) response;
                AndroidUtilities.runOnUIThread(() -> {
                    globalPrivacySettings = settings;
                    loadingGlobalSettings = 2;
                    sendHideReadMarks(settings);
                });
            });
        }

        // Recorded even if a request fails. Retrying on every start would mean
        // two extra requests per launch forever on an account where the server
        // keeps refusing; the explicit-enable path is the way to retry.
        preferences.edit().putBoolean("ghostPrivacyApplied", true).apply();
    }

    // LoogriGram: Last Seen -> Nobody the way PrivacyControlActivity saves it
    // when Nobody is picked: the "Always share with" users and groups, then
    // DisallowAll. "Never share with" means nothing under Nobody and is left
    // out, as that screen leaves it out.
    private void sendLastSeenNobody(ArrayList<TLRPC.PrivacyRule> current) {
        final TLRPC.TL_inputPrivacyValueAllowUsers users = new TLRPC.TL_inputPrivacyValueAllowUsers();
        final TLRPC.TL_inputPrivacyValueAllowChatParticipants chats = new TLRPC.TL_inputPrivacyValueAllowChatParticipants();
        for (TLRPC.PrivacyRule rule : current) {
            if (rule instanceof TLRPC.TL_privacyValueAllowUsers) {
                for (long id : ((TLRPC.TL_privacyValueAllowUsers) rule).users) {
                    final TLRPC.User user = getMessagesController().getUser(id);
                    final TLRPC.InputUser inputUser = user != null ? getMessagesController().getInputUser(user) : null;
                    if (inputUser != null) {
                        users.users.add(inputUser);
                    }
                }
            } else if (rule instanceof TLRPC.TL_privacyValueAllowChatParticipants) {
                chats.chats.addAll(((TLRPC.TL_privacyValueAllowChatParticipants) rule).chats);
            }
        }
        final TL_account.setPrivacy req = new TL_account.setPrivacy();
        req.key = new TLRPC.TL_inputPrivacyKeyStatusTimestamp();
        if (!users.users.isEmpty()) {
            req.rules.add(users);
        }
        if (!chats.chats.isEmpty()) {
            req.rules.add(chats);
        }
        req.rules.add(new TLRPC.TL_inputPrivacyValueDisallowAll());
        getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error != null || !(response instanceof TL_account.privacyRules)) {
                FileLog.e("LoogriGram: could not hide last seen" + (error != null ? ": " + error.text : ""));
                return;
            }
            final TL_account.privacyRules saved = (TL_account.privacyRules) response;
            getMessagesController().putUsers(saved.users, false);
            getMessagesController().putChats(saved.chats, false);
            setPrivacyRules(saved.rules, PRIVACY_RULES_TYPE_LASTSEEN);
        }));
    }

    // LoogriGram: archiving and muting new chats "from non-contacts" would take
    // every new chat here, everyone being one since contacts went, so it is
    // switched off once per account; the toggle stays, renamed, for whoever
    // wants it (the user, 2026-12-10; desktop 38596b0cf4). Recorded only once
    // the server has it off, so a failed request tries again next time.
    private void turnArchiveAndMuteOffOnce(TLRPC.GlobalPrivacySettings current) {
        final SharedPreferences preferences = MessagesController.getMainSettings(currentAccount);
        if (preferences.getBoolean("archiveMuteOffApplied", false)) {
            return;
        }
        if (!current.archive_and_mute_new_noncontact_peers) {
            preferences.edit().putBoolean("archiveMuteOffApplied", true).apply();
            return;
        }
        final TL_account.setGlobalPrivacySettings req = new TL_account.setGlobalPrivacySettings();
        req.settings = current;
        req.settings.archive_and_mute_new_noncontact_peers = false;
        getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error == null) {
                preferences.edit().putBoolean("archiveMuteOffApplied", true).apply();
                getNotificationCenter().postNotificationName(NotificationCenter.privacyRulesUpdated);
            } else {
                FileLog.e("LoogriGram: could not switch archive and mute off: " + error.text);
            }
        }));
    }

    private void sendHideReadMarks(TLRPC.GlobalPrivacySettings current) {
        if (current.hide_read_marks) {
            return;
        }
        final TL_account.setGlobalPrivacySettings req = new TL_account.setGlobalPrivacySettings();
        req.settings = current;
        req.settings.hide_read_marks = true;
        getConnectionsManager().sendRequest(req, (response, error) -> {
            if (error != null) {
                FileLog.e("LoogriGram: could not hide read marks: " + error.text);
            }
        });
    }

    public ArrayList<TLRPC.PrivacyRule> getPrivacyRules(int type) {
        switch (type) {
            case PRIVACY_RULES_TYPE_LASTSEEN:
                return lastseenPrivacyRules;
            case PRIVACY_RULES_TYPE_INVITE:
                return groupPrivacyRules;
            case PRIVACY_RULES_TYPE_CALLS:
                return callPrivacyRules;
            case PRIVACY_RULES_TYPE_P2P:
                return p2pPrivacyRules;
            case PRIVACY_RULES_TYPE_PHOTO:
                return profilePhotoPrivacyRules;
            case PRIVACY_RULES_TYPE_BIO:
                return bioPrivacyRules;
            case PRIVACY_RULES_TYPE_MUSIC:
                return musicPrivacyRules;
            case PRIVACY_RULES_TYPE_BIRTHDAY:
                return birthdayPrivacyRules;
            case PRIVACY_RULES_TYPE_FORWARDS:
                return forwardsPrivacyRules;
            case PRIVACY_RULES_TYPE_PHONE:
                return phonePrivacyRules;
            case PRIVACY_RULES_TYPE_ADDED_BY_PHONE:
                return addedByPhonePrivacyRules;
        }
        return null;
    }

    public void setPrivacyRules(ArrayList<TLRPC.PrivacyRule> rules, int type) {
        switch (type) {
            case PRIVACY_RULES_TYPE_LASTSEEN:
                lastseenPrivacyRules = rules;
                break;
            case PRIVACY_RULES_TYPE_INVITE:
                groupPrivacyRules = rules;
                break;
            case PRIVACY_RULES_TYPE_CALLS:
                callPrivacyRules = rules;
                break;
            case PRIVACY_RULES_TYPE_P2P:
                p2pPrivacyRules = rules;
                break;
            case PRIVACY_RULES_TYPE_PHOTO:
                profilePhotoPrivacyRules = rules;
                break;
            case PRIVACY_RULES_TYPE_BIO:
                bioPrivacyRules = rules;
                break;
            case PRIVACY_RULES_TYPE_MUSIC:
                musicPrivacyRules = rules;
                break;
            case PRIVACY_RULES_TYPE_BIRTHDAY:
                birthdayPrivacyRules = rules;
                break;
            case PRIVACY_RULES_TYPE_FORWARDS:
                forwardsPrivacyRules = rules;
                break;
            case PRIVACY_RULES_TYPE_PHONE:
                phonePrivacyRules = rules;
                break;
            case PRIVACY_RULES_TYPE_ADDED_BY_PHONE:
                addedByPhonePrivacyRules = rules;
                break;
        }
        getNotificationCenter().postNotificationName(NotificationCenter.privacyRulesUpdated);
        // LoogriGram: no contacts (2026-12-06). This then refetched our
        // contacts' statuses (contacts.getStatuses), which a changed last seen
        // rule can change; contacts are not set apart from anyone else now.
    }



    public static String formatName(TLObject object) {
        if (object instanceof TLRPC.User) {
            return formatName((TLRPC.User) object);
        } else if (object instanceof TLRPC.Chat) {
            TLRPC.Chat chat = (TLRPC.Chat) object;
            return chat.title;
        } else {
            return LocaleController.getString(R.string.HiddenName);
        }
    }

    @NonNull
    public static String formatName(TLRPC.User user) {
        if (user == null) {
            return "";
        }
        return formatName(user.first_name, user.last_name, 0);
    }

    @NonNull
    public static String formatName(String firstName, String lastName) {
        return formatName(firstName, lastName, 0);
    }

    @NonNull
    public static String formatName(String firstName, String lastName, int maxLength) {
        /*if ((firstName == null || firstName.length() == 0) && (lastName == null || lastName.length() == 0)) {
            return LocaleController.getString(R.string.HiddenName);
        }*/
        if (firstName != null) {
            firstName = firstName.trim();
        }
        if (firstName != null && lastName == null && maxLength > 0 && firstName.contains(" ") ) {
            int i = firstName.indexOf(" ");
            lastName = firstName.substring(i + 1);
            firstName = firstName.substring(0, i);
        }
        if (lastName != null) {
            lastName = lastName.trim();
        }
        StringBuilder result = new StringBuilder((firstName != null ? firstName.length() : 0) + (lastName != null ? lastName.length() : 0) + 1);
        if (LocaleController.nameDisplayOrder == 1) {
            if (firstName != null && firstName.length() > 0) {
                if (maxLength > 0 && firstName.length() > maxLength + 2) {
                    return firstName.substring(0, maxLength) + "…";
                }
                result.append(firstName);
                if (lastName != null && lastName.length() > 0) {
                    result.append(" ");
                    if (maxLength > 0 && result.length() + lastName.length() > maxLength) {
                        result.append(lastName.charAt(0));
                    } else {
                        result.append(lastName);
                    }
                }
            } else if (lastName != null && lastName.length() > 0) {
                if (maxLength > 0 && lastName.length() > maxLength + 2) {
                    return lastName.substring(0, maxLength) + "…";
                }
                result.append(lastName);
            }
        } else {
            if (lastName != null && lastName.length() > 0) {
                if (maxLength > 0 && lastName.length() > maxLength + 2) {
                    return lastName.substring(0, maxLength) + "…";
                }
                result.append(lastName);
                if (firstName != null && firstName.length() > 0) {
                    result.append(" ");
                    if (maxLength > 0 && result.length() + firstName.length() > maxLength) {
                        result.append(firstName.charAt(0));
                    } else {
                        result.append(firstName);
                    }
                }
            } else if (firstName != null && firstName.length() > 0) {
                if (maxLength > 0 && firstName.length() > maxLength + 2) {
                    return firstName.substring(0, maxLength) + "…";
                }
                result.append(firstName);
            }
        }
        return result.toString();
    }
}
