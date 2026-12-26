# LoogriGram for Android

A personal, privacy-minded build of [Telegram for Android](https://github.com/DrKLO/Telegram). It has no ads, no Premium, no Stars or other paid features, no stories, no non-essential telemetry and no Google libraries, and ghost mode is on by default.

**Not affiliated with Telegram.** LoogriGram is an unofficial third-party client built on the official Telegram for Android source and the public Telegram API, with its own API ID. It talks to Telegram's servers exactly as the official app does, so nothing here hides your activity from Telegram itself.

It's built for one person's daily use and published because the license requires the source. There are no support or feature promises. It is the Android side of [LoogriGram Desktop](https://github.com/romanimpair-jpg/LoogriGram-Desktop), and the two make the same choices.

## What's different

### Ghost mode (on by default)

One switch in the tab bar, where the Contacts tab used to be.

- No "typing…" or other activity indicators are sent.
- You always appear offline.
- It sets **Last Seen** to *Nobody* and turns on **hide read time** on the server, once when an account first logs in and again each time you switch ghost mode on. People on your Last Seen "Always share with" list keep seeing it. Turning ghost mode off doesn't change either setting back.

**Read receipts are still sent.** Telegram uses the same request both to tell the sender you've read a message and to sync your read position to your other devices, so blocking it would make everything you read on the phone show up unread everywhere else. Hiding the read *time* is the part that can be had without breaking sync.

### Removed

- **Ads.** No sponsored messages in channels, in the video player, or above search results.
- **Telemetry that isn't needed to use Telegram.** Per-message reading time, view-count reporting from channels, and calls' diagnostics: a finished call's debug statistics and logs are never sent to Telegram, and rating a call no longer offers to send it technical information. The rating itself (stars, a comment, what went wrong) is still yours to give.
- **Everything to do with money, in either direction.** Premium subscriptions and upsells, Stars, TON, gifts, giveaways, paid media, paid posts, paid reactions, paid messages, boosts, Telegram Business, payments and channel earnings. Messages that carry a gift, a giveaway, a payment or a price stay in your history but aren't shown. Chats with people who charge per message are locked, with a note explaining why. TON links aren't opened either: neither `ton://` payment links nor TON Sites (`tonsite://` and `.ton` addresses), whether you tap one in a chat, in the built-in browser or anywhere else. Anything left that would lead to one of these - a link to a boost, an invoice, a gift code, Stars or a TON address (TON Connect included), a bot's or Mini App's request to pay or to set an emoji status, a Premium-only emoji, sticker or tap - says "LoogriGram doesn't support Telegram's paid features." instead of doing nothing. A number whose login code Telegram only sends for a fee says so.
- **Premium is shown for nobody.** Everyone looks the same: no Premium badges, emoji statuses, collectible colours or decorated profiles on anyone, and no Premium-only tools in the interface. Limits that Telegram's servers enforce on free accounts still apply.
- **Stories**, entirely: the strip, avatar rings, profile tabs, the camera and editor, the viewer and statistics. Messages that carry a story are hidden. Replies to a story keep their text.
- **AI compose**, **AI summaries** of long messages (the button on them that swapped the text for a summary), the **article editor**, **large animated emoji**, the **greeting sticker** in empty chats, and **emoji and sticker suggestions** above the message field.
- **Trending stickers and emoji.** Telegram's suggested packs don't appear anywhere: no Trending tab, no trending packs in the sticker or emoji panel, and no dot for packs you haven't looked at. Your own packs, sticker search and packs opened from a link work as before.
- **Big animations over the chat.** No burst when a reaction is added or arrives, and no message effects: none are offered when sending, and those on messages you receive are neither played nor shown. No Premium sticker effects, whether the sticker is sent, tapped or held to preview it, and Premium stickers appear as drawn rather than flipped toward the chat. No emoji interactions (tapping a big emoji, or the "watching" note when someone taps yours), and no birthday balloons on profiles. Long-pressing a reaction shows only who reacted, without dimming the chat. Reactions, stickers and emoji themselves work as before.
- **Pull to the next unread channel.** Dragging past the end of a channel or topic no longer jumps to the next unread one, so a slip can't open another channel and mark what it shows as read. The same goes for stepping through channel search results.
- **Bots can't set your emoji status**, and an account verified by a bot rather than by Telegram looks unverified.
- **Nags and Telegram's help:** Ask a Question, the FAQ, Telegram Features and the Privacy Policy row, the "is this still your number?" prompt, and the "Add your birthday" and "Add your photo" hints above the chat list. The two-step verification password reminder is kept, because forgetting that password locks you out.
- **Google Maps.** The app draws its own OpenStreetMap map instead (see Added). A location someone sends you still opens in your maps app, or in that map when you have no maps app.
- **Contacts, on your phone and on Telegram.** The app has no contacts permission and never reads or uploads your phone's contacts, and it keeps no Telegram contacts either: no Add Contact, no contact list, and no "My Contacts" option in privacy settings, chat folders or reaction notifications. Wherever you pick people, such as for a new group, a call or a privacy exception, it offers the people you have private chats with, most recent first, with search. Contact cards you receive still show their details and a Message button, but can't be saved or sent on. If your account already holds contacts, Privacy and Security has a Delete All Contacts button. A privacy setting saved earlier as My Contacts shows as Nobody, and stays as it was until you change it.
- **Google, entirely.** No Play Services, Firebase (push or crash reporting), Google Pay, Play Billing, Play Integrity, SafetyNet, reCAPTCHA, Google sign-in, ML Kit, Chromecast, Wear OS, Android Auto or the Play install referrer.
- **Special treatment of people writing to you for the first time.** With contacts gone everyone is new, so there is no bar offering to block or report them, no "invited you to this group" pill, no card about them (their phone number's country, sign-up date, groups in common, recent name or photo changes), and no prompt to archive new chats.
- **Content protection.** Copying, saving, sharing and screenshots work on everything, including chats whose owners restrict saving, and the app no longer tells anyone you took a screenshot. View-once and self-destructing media can be saved too, while they last: a view-once item is gone once opened. Forwarding protected messages still isn't possible: Telegram's servers refuse it.
- **Telegram's own updates.** Updates come from this repository instead (see below).
- **Links to what's gone.** A link that would open something removed above with nothing left to show, such as an AI compose style, the contact list or Telegram's FAQ, says "LoogriGram can't open this link." A link to a removed setting opens the settings page it was on, and a story link opens the chat of whoever posted it. Links to paid features say so instead (see above).

### Changed defaults

- **Your location is used only when you ask for it.** The app reads it only right after you choose something that needs it: 📎 → Location → **My current location** (sent once, after you confirm it) or **Share live location** (for the time you choose), a bot's location button, a bot, Mini App or web page that asks, the map's location button, or the night theme's **Update location**. Android asks you first, and **Only this time** works for all of it, live location included. Nothing is remembered: bots, Mini Apps and web pages ask every time, and the app never asks for your location in the background.
- Media auto-download: photos and GIFs only.
- Notifications for pinned messages are off.
- Archive and Mute for new chats is switched off once on each account, as with no contacts it would take every new chat. Turn it back on in Privacy and Security, under New chats, if you want it.
- Saved media goes to folders named LoogriGram: Pictures, Movies, Download and Music/LoogriGram, and the app's own LoogriGram storage. Files saved earlier stay in the old Telegram folders; the app's own downloaded media moves over by itself.
- Video messages (the round ones) start on the back camera instead of the front one. A setting changes it (see below).

### Added

- A chat's own menu (⋮ at its top right) can add the chat to a folder and archive or unarchive it, as selecting it in the chat list can. This works for private chats, groups and channels alike, and in a group with topics the menu of its topic list (or of a topic, when the group shows topics as tabs) files the whole group.
- Long-pressing a sticker in a chat shows it enlarged, as holding one in the sticker panel does, with Add to Favorites and View Pack beneath it; a tap closes it. Long-pressing beside the sticker still selects the message and opens its menu.
- Pinned messages show as a small pill at the top right of a chat (a pin and how many messages are pinned) instead of a bar with the message text under the chat's header. Tapping it jumps to each pinned message in turn, newest first. Long-pressing it can hide it until something new is pinned, or open the list of all pinned messages. The chat's ⋮ menu has "Pinned messages" too, so the list stays reachable after the pill is hidden.
- The attach button (the paperclip) sits in the message field beside the emoji button, left of the text, as on desktop, and stays there while you type. In Telegram it leaves the field once you start typing: the ⋮ at the top right of the chat gains a paperclip and an Attach item (in comments and scheduled messages it moves to a round button above the field once the text reaches it, covering the end of the line until then). Here it never moves and never covers your text. It's hidden only while you record a voice or video message or edit a message, as in Telegram.
- Chat Settings has a "Camera for video messages" row, under the microphone for voice messages: the camera every round video message starts on, Back (the default) or Front. Telegram starts on the front camera. The flip button still switches cameras while you record.
- Requests to join show outside the chat. A group or channel where you can approve them gets a green badge in the chat list, a person with a plus, while anyone is waiting (grey if the chat is muted), and each new request brings a notification ("Alice requested to join", or how many are waiting), even from a muted chat. Tapping it opens the chat, whose bar at the top lists the requests. Telegram shows them only in that bar, so you see them only when you happen to open the chat. The notifications have their own channel, "Join requests", in Android's settings for the app.
- **LoogriGram's own map**, drawn from OpenStreetMap. 📎 → Location → **Choose on the map…**, always the last choice, sends any place: move the map under the pin, or search for places around it. A search runs only when you start one, through Telegram's venue bot, which then sees the area you searched; the app never looks up places around you by itself, and it shows a point's coordinates rather than asking Google for its address. The map opens without your location and shows where you are only when you tap its location button. Above it, the same menu lists your installed maps apps (**Pick in …**): Organic Maps and CoMaps hand the place you pick straight back; any other maps app opens with a note to share the place back to LoogriGram, and the link it shares becomes a pin in the chat you started from, once you confirm it. A link that only its own service can read, such as Google Maps' short links, stays a link: it's put in the message field instead. Live locations open in LoogriGram's map, so you can watch them move, as does the bar shown while you share your own; other locations open in it when no maps app is installed; a poll answer can carry a place picked on it; and a bot that couldn't find you offers **Choose manually**. Map tiles come straight from openstreetmap.org, not through your proxy, asked for as LoogriGram, as OpenStreetMap asks of apps, and are kept in the app's cache.

### Fixed

- Videos no longer get stuck while converting. On battery with the screen locked, the phone could fall asleep partway through converting a video, which then never sent, and every video sent after it waited behind it until the app was closed. Big videos, which take longest to convert, were hit most. The app now keeps the phone from sleeping until a conversion finishes; the screen still turns off.
- Some large GIFs no longer get stuck. A GIF bigger than 1280 pixels that Telegram also keeps in lower qualities was labelled "GIF", and its download button spun forever without fetching anything; the official app does the same. It now shows as a video and downloads.
- Changing a poll answer's attachment opens the attach menu at the kind it is, such as a file or a location, instead of always at Photos.
- Transferring a channel or group to someone when you're over the communities limit shows that limit; nothing happened before.
- In the video cover picker, a long press picks the photo like a tap, instead of buzzing an error.

### Kept on purpose

- Read receipts (see above).
- Delivery confirmations for login codes sent through Telegram Gateway. Without them, services tend to resend the code by SMS.
- Verified, scam and fake badges. They're warnings, not purchases.
- The proxy sponsor channel, because it discloses who runs the proxy.

### Security

Security fixes from newer Telegram releases, and from the desktop app's, are carried over without the rest of those releases. Most change nothing you'd notice. These do:

- A notification's Reply button disappears once the app is locked with your passcode, and a reply sent from an older notification is refused until you unlock.
- Before a chat is sent to a bot that wants to be its admin, the confirmation names every right the bot would get, including the story rights and any others.
- A link with an unusual scheme (`mailto:` and the like, anything but a web or Telegram link) asks before it opens another app.
- When your proxy turns out to be misconfigured, the app asks whether to disable it. It used to say it would disable it, and didn't.
- An image larger than 4096 pixels on a side opens scaled down, so zooming in shows less detail than the file has.
- Pictures and files that a bot or a Mini App points to (inline results and their previews, Mini App downloads) load only from the internet: an address on your own phone or local network is refused, even when a redirect leads there.
- A bot added to the attachment or side menu gets permission to message you only when you allow it. It used to get it with the terms of use, which never asked.
- The video and audio decoding library (FFmpeg 8.1.4) carries 51 security fixes that no FFmpeg release has yet, the same set as the desktop app, and leaves out IAMF, a newer immersive-audio format in MP4 files whose reader had a memory-safety flaw. Such audio isn't played.
- A bot start link (`t.me/somebot?start=…`) that opens a chat you already have with that bot no longer sends its start command by itself: the Start button waits for you. The link's author chooses what that command carries. A link tapped inside the bot's own chat still starts at once.
- While the app is locked with your passcode, a web page or Mini App can't show its own alert, confirmation or text prompt; it is answered "cancel". Such a dialog used to open above the lock screen.
- Nothing else opens above the passcode lock either: a dialog, sheet, menu or notice that arrives while the app is locked, such as the result of something you started before locking, is closed at once. It used to open above the lock screen, usable.
- An album sent as a private reply to a bot's message in a group goes to the bot privately, one item at a time. It used to be posted to the whole group.
- A trimmed video's thumbnail, the picture others see before playing, always comes from the part you kept, or there is none.
- With "Use proxy for calls" on, a call no longer connects straight to the other person, who could then see your IP address; it goes through your proxy to Telegram's relays.
- With peer-to-peer calls off, the other side of a call can no longer make your phone look up an address of its choosing.
- A location you pick as a private reply to a bot's message in a group isn't sent at all if the bot deletes that message before you've chosen. It used to go to the whole group.

## Installing and updating

1. Download `LoogriGram.apk` from the [latest release](https://github.com/romanimpair-jpg/LoogriGram-Android/releases/latest).
2. Open it on the phone. The first time, Android asks you to allow installs from the app you opened it with.

It runs on 64-bit ARM phones only. The package name is `com.loogrimedia.loogrigram`, so it installs beside an official Telegram app rather than over it. Every "Update" button in the app, such as one on a message this version can't show, checks LoogriGram's own releases instead of sending you to Telegram's download page.

Releases are signed with this fork's own key. Its certificate's SHA-256 fingerprint is:

```
97b5106a0796100b36f7aea5e42ceae51b5861bd0dec6e672ee5a85bc1e49030
```

Android refuses an update signed with any other key, so every later release must carry the same one.

The app checks this repository's releases each time it starts, and at most once an hour when you come back to it. A new build shows up as an extra tab at the end of the tab bar. Before you log in there's no tab bar, so a new build found by an Update button there is offered on the spot: it downloads, showing its progress, and then asks to install. You can also check by hand with **Check for updates** in Settings, below Language; its subtitle shows the build you're on. Android always asks before installing. The check is an anonymous request to GitHub and carries nothing about your account. Like pictures that bots point to, it doesn't go through a proxy you set in the app: that proxy carries only Telegram's own connection.

**Notifications** come over the app's own connection to Telegram, because a renamed app can't receive Telegram's push messages through Google. Android requires a permanent notification for an app that stays connected like this. It's silent and sits at the bottom of the shade.

## Building

Builds run on GitHub Actions and are started by hand. See [`.github/workflows/android.yml`](.github/workflows/android.yml). The fork's work lives on the `patches` branch, and `dev` holds the upstream baseline it was forked from. [`LOOGRIGRAM.md`](LOOGRIGRAM.md) on `patches` holds the maintainer notes: build details, pitfalls, and the reasons behind each change.

Every change from upstream in the source carries a `LoogriGram:` comment, so

```
grep -rn "LoogriGram:" TMessagesProj/src
```

lists the complete behavioural difference from Telegram for Android.

## License

GNU GPL version 2, the same as Telegram for Android. See [LICENSE](LICENSE).
