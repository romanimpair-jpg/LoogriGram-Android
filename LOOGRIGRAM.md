# LoogriGram Android — fork notes and handoff

Personal fork of Telegram for Android. Same goals as the desktop side: no ads,
no non-essential telemetry, no auto-updates, ghost mode on by default — plus
fully Google-free: the app ships no Google code. Started 2026-09-10 for a
GrapheneOS phone with no Play Services; the phone is now a Pixel 10a on stock
Android with Play Services (see Status), and the app stays Google-free.

Upstream's own conventions still apply to code style. This file covers what is
specific to the fork. The desktop fork's `LOOGRIGRAM.md` is worth reading too:
several traps are shared, and it records the read-receipt finding that this side
depends on.

**Rule: desktop and Android stay in parity, both ways** (the user, 2026-10-03).
Whatever is removed, added or modified in one client is done in the other too —
in the same stretch of work, or recorded in that client's notes as owed. Don't
ask per change; ask only when a change looks wrong (either client can be:
desktop's code once removed *free* suggested posts against its own money rule)
or has no counterpart (Play Services, launcher mechanics, Windows packaging).
Check against the other client's **commits**, not only its notes - a
commit-by-commit audit of desktop (2026-10-01) found 13 gaps its notes never
summarised. The reverse audit, Android's commits against desktop, followed on
2026-10-04 and found four gaps (see "Parity with desktop" below).

**Rule: both READMEs stay current** (the user, 2026-10-04). `README.md` is the
public description, and GitHub shows the copy on `dev`, the default branch.
Any change a user could notice - removed, added or changed behaviour, a
default, installing or updating - updates the README in the same stretch of
work, on `patches` and on `dev` alike (identical files), and a change mirrored
to desktop updates desktop's README too. Written for someone deciding whether
to install; maintainer detail stays here. `dev` gets the commit without a
checkout (the local `dev` is stale): build it on `origin/dev` with a temporary
index and `commit-tree`, then push it to `dev`.

**Rule: security work closes holes and changes nothing users see** (the user,
2026-12-09). Third-party libraries (FFmpeg, libvpx, WebRTC, SQLite, opusfile...)
may be bumped within a compatible line; Telegram's own code (tgcalls, tlottie,
the Java side) gets only upstream's security commits, because taking more
brings upstream's features. Hardening is taken where nothing visible changes;
anything a user would see is decided with the user one at a time. Desktop's
Qt 6 comes last, and only if its white flash stays gone. This narrows the
dependency freeze below; it does not end it.

---

## Status

| Part | State |
|---|---|
| Fork, CI, degoogling | Done. No Google bytecode in the APK, verified in the dex. The last Google-shaped code went on 2026-09-23/24: the Play install referrer and the four Chromecast stubs |
| Latest release | `gfb5edd32` (full build run 51928878029, green, 2026-12-26): the pull to the next unread channel deleted - see its row; desktop's side is `ga7bc2ce`, and nothing is owed either way. Before it, `g3b6f0a0f` (full build run 51852594144, green, 2026-12-26): call diagnostics never sent to Telegram (the native stats-log change compiled here) and the two never-created Mini App containers deleted - the next row lists them. With it, everything open from the 2026-12-24 handoff is done and nothing is owed to desktop. Before it, `g3a3aae2e` (full build run 51784487228, green, 2026-12-25): the two leftovers - the next row lists them. Before it, `g43b1278f` (full build run 51749045673, green, 2026-12-25): the fixing pass, the never-written fields, the small WebRTC batch and Temurin fetched from its GitHub release - the next row lists them. Before it, `gdd39924d` (full build run 51287827181, green, 2026-12-23): every remaining money entry point says paid features are not supported, links into removed features say LoogriGram can't open them, every Update runs our own check (with or without an account), to-do lists get no Edit, the bundled translations name LoogriGram - see the rows and the Updater section. Before it, `g83218547` (full build run 51022445938, green, 2026-12-22): the upstream security review's Android side - FFmpeg's 51 fixes (`aa0c3a4d0`, `9681d0138`), tgcalls' three (`caa46ca6e`, the first build of that native code), page dialogs refused while locked (`7b2b099ad`), start links waiting for Start (`ef4357ee9`), a vanished private reply dropping a location (`4f053ff4a`) and paid-feature links' toast (`379f42cf3`) - see Security fixes. Before it, `g493b0522` (full build run 49787913666, green, 2026-12-16): FFmpeg's prebuilts without IAMF and with upstream's four fixes no FFmpeg release has yet (`3e1e2f62c`, `c93012233` - see Security fixes). Before it, `g9b466677` (full build run 49241931325, green, 2026-12-14), all compiled beforehand (last compile 49224768180): web files from public addresses only, every redirect checked, Mini App downloads included (`db86a222e`), images with no size hint bounded before decoding (`57d50b0d8`), the always-zero `chatListViewPaddingVisibleOffset` (`cda814180`) and the stored inviter id (`78897240d`); location-group creation deleted (`b1d3b6c07`); location on request, step 1 - the week's location deletions reverted, the permission back in the foreground only, Mini Apps and inline bots asking every time, the sunset theme on a tap, and 📎 → Location with current and live location (`878b75d70`..`fc25b519e`); desktop part 11's Android side - Mini App write access (`9ec5ad6df`) and FFmpeg's H.264 fix in the prebuilts (`283b6e914`, `b116c7b46`; the full build links the new libavcodec); location step 2, LoogriGram's own map (`6e68c8151`..`36323d2cc`, compiles 49130943288 and 49224195648: the map screens restored, `OsmMapsProvider` with osmdroid 6.1.20, the ways in, the screens on tap-only location, poll answers' places, venue pins drawn locally, received locations reaching the maps app again and LoogriGram's map when none answers - see "Location, on request"); location step 3, the chooser's maps apps and places shared back (`f916f2ade`, compile 49224768180). Before it, `gf0bae647` (full build run 48873666533, green, 2026-12-12), all compiled beforehand (last run 48872832244): the `OAuthSheet` logout fix (`2242a862d`), TON's explorer URL deleted (`854a8eb21`), the Java review's fixes (`6fd8959ac`, `e8c4a5e90`, `17d9b76a2`, and `59a53fca0` - the style-run port had defined two members twice, compile 48560806804), every CDN block checked (`945fc0f73`), live location's service deleted (`944ea771f`), Archive and Mute renamed and off once (`e59db3a2f`), the mini-app bridge's origin lock (`56049571a`), new users without special handling (`4e14ef026`), content protection not enforced (`6614cdb22`) and view-once media saveable (`c6c7543bb`). Before it, `g84f1c4b3` (run 48427979123, 2026-12-10): the audit's counterparts (`1d1a9feb1`, `c4611acbe`) and TON links refused (`3b2476f69`, its string fixed in `84f1c4b31`). Before it, `g835cdbe5` (run 48389722355): upstream tgcalls' security fixes (see Security fixes). Before that, `g0449f2d6` (run 48328909572): the updater bounds and the counterparts of desktop's visible hardening. Before that, `gf601ae71` (run 48278692242): the tgnet hardening. Before that, `g31db7279` (run 48275004136, 2026-12-09): the WebRTC batch and the new prebuilt FFmpeg, libvpx and dav1d (desktop's WebRTC is `g42a8360`); its first try, 48269567945, failed on the port's `std::span` (trap 16), fixed in `31db72797` |
| In `g43b1278f` | The WebRTC small batch (2026-12-25; native code, which `compile` cannot see, compiled green in that full build): STUN integrity and corrupted VP8 frames (`0e6cac699`) and relay-only calls honouring the proxy and resolving no hostnames (`02075e1f5`) - see Security fixes. Before it, the fixing pass (2026-12-24, `7e224c543`..`942fa9b31`, compiles 51608071642, 51636214160 and 51639065022 green): a poll answer's attachment, edited again, opens at the tab it came from (`7e224c543` - upstream passed `openPollAttachMenu` that tab and never used it; `ChatAttachAlert.openTypeLayout`/`openPollStartLayout`); an album replying to a bot's private message goes privately, item by item (`2b0950764`); a trimmed video's fallback thumbnail from kept frames only (`13747dda8`) and a precise frame's fallback at the right time (`71ea2850f`) - see Security fixes; no dialog, sheet or bulletin window above the passcode lock (`263678898`, Security fixes); the sweep's never-written fields folded to a fixpoint (`9ce353a8a`..`942fa9b31`, see "Finish the removals properly"). Before it, the leftovers sweep (2026-12-24, `9b0d781e5`..`8acf7540f`, 17 commits; see "Finish the removals properly"), and `a33c1720b`: compile 51604940234 green. Full build 51560109352 failed on the one call the sweep missed - `MrzRecognizer`'s YUV overload, in the same file, still passed the dropped `tryDriverLicenseFirst`; `a33c1720b` fixes it. Desktop's last release is `g8a24b57` (full build 51560104303, green, 2026-12-24), the same changes' desktop side |
| In `g3a3aae2e` | The two leftovers the fixing pass left open (2026-12-25, `9fd1a0198`..`37e56ba24`, compiles 51778750467, 51779309324 and 51781003804 green; Java only): the video cover editor's gallery lost its dead multi-select, its never-shown web image search and the constants it was always given - a long press on a photo there now picks it like a tap instead of shaking (`9fd1a0198`, `e9ab666ed`, `36a37231a`, `15a1e943d`); `BottomSheet` is no longer a `BaseFragment.AttachedSheet` (`e0223ae9a`, `37e56ba24`), and with that the "too many communities" sheet now appears when a channel transfer hits that limit - it never did, upstream either. See "Finish the removals properly" |
| In `g3b6f0a0f` | Call diagnostics and the two never-created Mini App containers (2026-12-25, `8c35ad84f`..`29160d95a`, compiles 51798361345, 51798998716 and 51852018307 green): no call debug statistics or call logs sent to Telegram - `need_debug`'s `phone.saveCallDebug` and `phone.saveCallLog` (`8c35ad84f`; desktop `ffaf4b2cb0`), and the rating's "Include technical information", which sent the call's log to Telegram's call support account (`74134f8b9`) - see the Call diagnostics row; `BotWebViewAttachedSheet` deleted (`af97d6858`) and `BotWebViewMenuContainer` with the field's Mini App main button, neither ever created (`29160d95a`; a bot's menu button still opens `BotWebViewSheet`) - see "Finish the removals properly". `8c35ad84f` also changes the JNI: `Instance.Config` lost `statsLogPath` and `org_telegram_messenger_voip_Instance.cpp` no longer reads it. `compile` cannot see native code - the full build compiles it, and the two must ship together (a Java side without the field and an old native side reading it would fail at every call's start) |
| Security fixes | From a CVE audit of both clients (2026-12-09); the user asked for "all of the reasonably painless" ones. Done, released in `g9c3f3e53`: upstream's tgcalls fix for NebuSec's call bug - answering a one-to-one call could run code, 8.6.2-12.10.3, fixed upstream in 12.10.4, no CVE (`68ebf8ed6`); SQLite 3.39.3 -> 3.54.1, upstream's version, 22 CVEs, none reachable (`379af4bd7`); opusfile v0.12 -> `0a4cd796df` for CVE-2022-47021, which upstream still lacks (described in `379af4bd7`, but the pin itself landed in `68ebf8ed6`). WebRTC, released in `g31db7279`: desktop's move to tg_owt `a9d098a` (upstream's last before M159) brought 18 security and trust fixes, and the 16 that apply here were ported by hand - they applied exactly, both copies being early-2024 WebRTC - each marked with a `LoogriGram:` line (`7e99f624c`; desktop `3c6ba7ff72`). Not mirrored: the desktop capturer's fix (not compiled here), three build fixes, and leaving the root certificates out, because with BoringSSL that define moves the TLS verifier to a different code path. Prebuilt libraries, released in `g31db7279`: FFmpeg 8.1.2+30 -> n8.1.4 (755 fuzzing fixes, about 135 in parts we build), libvpx v1.16.0 -> v1.17.0 (CVE-2026-2447), dav1d 1.5.4 -> 1.5.5, built by the new `prebuilts` mode from the repinned submodules (`2d46b8523`, libraries `5e0201d11`); same API, no exported symbol lost. tgnet, released in `gf601ae71` (`6a6199b75`): desktop's MTProto reply checks (`953af9605b`) - an empty encrypted message body and an rpc_result without a response constructor are rejected; its third, a fallback configuration that fails to decrypt, needed nothing, since tgnet checks `BN_mod_exp` and pads the output itself - and the security fixes in upstream's tgnet rework from 12.10.1 to 13.4.6, whose engine mode we don't take: the handshake's bounds (13.0.0); nesting at most 16 deep, responses and inner messages kept within the received data, counts and `skip` that cannot wrap (13.2.1); a message handed on unparsed marked processed, an rpc_result accepted only from the datacenter its request went to, a 303 only from the home datacenter and never to a CDN (13.4.4); the FakeTLS GREASE pairs (`8f7613c78`). Desktop needs none of upstream's: its answers are per session, its 303s per request, its handshake replies read as exact types. Desktop's visible fixes the user chose (`b75d880bff`) have three counterparts here, released in `g0449f2d6` (`c39be4ab7`): no notification Reply while the lock is due and none taken from an older one (`c67d345ae2`); a language pack's value for a compiled web address used only if it is http or https with a host, in `LocaleController.cloudValue`, which every string read goes through (`83196be6ec`); the story rights and "Other administrator rights" in the confirmation before a chat goes to a bot (`eaab67ee31`; only users are picked several at a time here). The rest need none - see that commit. Desktop's audit of upstream's other scanner-found fixes (2026-12-10) has these counterparts here, released in `g84f1c4b3`: every bidi control stripped from file names, where only the right-to-left override was (`1d1a9feb1`); a link with a scheme other than http, https or tg asks first, hidden mailto ones too, and the bad-proxy notice asks instead of claiming to disable (`c4611acbe`); the rest mend desktop-only code. Nothing else is owed for parity: the rest of desktop's hardening (`953af9605b`, `1a5def6828`) is desktop-only code, and its service-message check (`d8646f3c81`, edits and sent-message replies no longer put ordinary content into a service message) has no counterpart here. tdesktop's bug was a service item keeping its service parts while taking an ordinary message's text and media; here an edit builds a new `MessageObject` from the message it carries, `setType` follows that message's class, and a sent-message reply only fills fields every `TLRPC.Message` has. Upstream 13.4.6 has no such check either. tgcalls' security commits since desktop's pin: desktop carries seven in its fork, and the six that apply here are in our copy (`e1974e3bd`, released in `g835cdbe5`). WebRTC's M159 move: reviewed 2026-12-24, planned in detail 2026-12-25 and parked by the user as not worth it at this time (desktop's notes have why - a feature import, and every WebRTC CVE it fixes that calls reach is already here or not reachable). Instead, the small batch (2026-12-25, the user's call, released in `g43b1278f`; desktop `51cb7e6cd0`, `ac658b1473`, `7c2d3b6a9e`): WebRTC `7582fe4ba984` - a response to an authenticated STUN request that carries no MESSAGE-INTEGRITY is discarded, not taken unauthenticated (upstream tg_owt has it on M159 only) - and WebRTC `ba511622a249` - a VP8 frame libvpx decoded with errors is refused and a key frame asked for (`0e6cac699`); upstream tgcalls `4f025c69` - with "use proxy for calls" on, the 10.0.0/11.0.0 engine is relay-only (it stored the proxy and never read it, so a call could go peer-to-peer, directly), and with P2P off or a proxy the other side's hostname candidates are not looked up through the system resolver (`02075e1f5`). Desktop's third, lib_webrtc's oversized-frame crash, has no counterpart here. **The Java review** (2026-12-10): upstream's Java from our base, 12.10.1 (`62b56a0`), to 13.4.6 - 24 releases, one unlabelled commit each, 2,454 files and +284k/-329k lines - read where security fixes live (`Browser`, `LaunchActivity`, `LinkManager`, the web bridge, `ArticleViewer`, `SendMessagesHelper`, `ImageLoader`, the file loaders, `OAuthSheet`, `LocaleController`, `SharedConfig`, the formatting code in `ChatActivity`, `MessagesController`, `MessageObject` and `MediaDataController`) and swept for hardening patterns everywhere else, manifest included. Taken, all invisible: links and intents (`6fd8959ac`), files, media and bot downloads (`e8c4a5e90`, which also brings desktop's 4096 px image bound - visible for image files over 4096 px, landing between 2049 and 4096), messages, secret chats, calls and language packs (`17d9b76a2`); each site names its upstream release. Ours, found on the way: every 128 KB block of a CDN part checked, not just the first (`945fc0f73`; upstream has the gap), and live location's exported service deleted (`944ea771f`). The user's calls on what was left (2026-12-10): content protection is not enforced at all instead (`6614cdb22`, row below); upstream's newer "hide links from unknown senders until you reply" is declined, and the new-user defences already here are removed (`4e14ef026`, row below); the mini-app bridge's origin lock is taken (`56049571a`: upstream 12.10.2's `WebMessageListener` bridge with `androidx.webkit` 1.14.0 - AndroidX is fine here, the rule being no Play Services or proprietary Google code). Done 2026-12-12, the review's two leftovers: `HttpImageTask` opens through `ImageLoader.openSafeHttpConnection` (at most five redirects followed by hand, each hop http(s) to a public address, never https to http), as do Mini App downloads - the size probe that runs before the user confirms, and the confirmed download (`BotDownloads.checkSafeUrl`; the system DownloadManager still follows redirects itself, out of reach) - mirroring desktop's `4cd77fc219`; `HttpFileTask` refuses the downgrade too (`db86a222e`). An image with no size hint (no filter, or a filter without a size) now gets the bounds pass and decodes within 4096 px instead of at full size first (`57d50b0d8`) **Desktop's hardening part 11** (2026-12-12/13, upstream tdesktop `8f36519379`..`2ace1e8945`; desktop notes have the list), its Android side: Mini App write access only when the user allows it (`9ec5ad6df`, desktop's `54e2912f1d` port) - six places added a bot to the attachment or side menu after `WebAppDisclaimerAlert`, which only asks to accept the terms, with `write_allowed = true`; FFmpeg's H.264 overlapping-slice fix (`921877e766`, desktop's patches `ffmpeg/0030`) applied by the prebuilts mode from `TMessagesProj/jni/ffmpeg/patches/` (`283b6e914`), its libavcodec committed (`b116c7b46`, run 49093401009: libavcodec alone differs). Nothing owed for the rest: tgnet asks for new addresses only without a proxy or on a fake-TLS hash mismatch (desktop's `f89fba6b91`), libvpx v1.17.0 already has desktop's four VP8 decoder fixes (each upstream commit an ancestor of the pin), the album layout is float-based with minimum sizes (`9b47cc5013`), and the streaming, export and conference fixes are desktop's code. The update check and bot pictures never use the app's proxy here (README) **FFmpeg, 2026-12-16** (the user's call, with desktop's move to n8.1.4): the n8.1.4 prebuilts carried IAMF's parser - 8.1's MOV demuxer pulls `iamfdec` in even under `--disable-everything` (5 `ff_iamf_*` in the shipped libavformat) - and it had a heap overflow fixed only in desktop-app/patches (0029). `--disable-iamf` now, and the four fixes upstream desktop carries on n8.1.4, applied by the prebuilts mode before the build (`3e1e2f62c`): 0002 MOV pssh side data in linear time (a CPU denial of service), 0014 Vorbis extradata parsed once (CVE-2026-125224), 0028 HEVC slices of a non-current picture rejected, 0029 itself (moot without IAMF, kept so both clients carry one set). Rebuilt by run 49786201851 and committed in `c93012233`: libavformat lost IAMF (3 members, 13 symbols), libavutil gained the pssh fix's `av_encryption_init_info_append()` (so did its header); dav1d, Opus and libvpx are identical. Desktop carries the same five from n8.1.4 on. **The upstream security review** (2026-12-21/22, every commit read; desktop's hardening part 12 has the list), its Android side: FFmpeg's 51 fixes, desktop's set - desktop-app/patches `cd9c2782`'s 0031-0073 and FFmpeg's own release/8.1 `920c1c4348`, `6aa0762472`, `e1ffaa8dc5` as `release-8.1-*` (`aa0c3a4d0`; libavcodec and libavformat from prebuilts run 50825658620, `9681d0138`, no member or symbol change). A page's alert, confirm or prompt answers cancel while the passcode lock is on, instead of opening its window above the lock (`7b2b099ad`; desktop lib_webview `f754bed`, upstream `e3a57ac0`). A start link opening an existing bot chat waits for the Start button instead of sending its token (`ef4357ee9`; desktop upstream `52fbd0f1c1`). A location chosen as a private reply to a bot's ephemeral message that vanished meanwhile is not sent at all, instead of going to the group (`4f053ff4a`; desktop upstream `2fd78564a8`). Nothing owed: Mini Apps get no `DownloadListener` (`bot` is true for all of them), so a page there cannot start a download - only the in-app browser for links downloads, which is browsing; WebView permissions already ask every time and save nothing; rlottie is not built here (tlottie). Done 2026-12-24, the two left open, from reading the code (no device test): an album replying to a bot's private message went by `messages.sendMultiMedia` to the group itself (`isGroup ? 0` gave it no receiver, and `ephemeral.sendMessage`, the private route, carries one media), replying to the packed ephemeral id - the photo picker takes one item during a private reply, but files and music take several. `SendMessagesHelper.sendMessage` now drops the group when the reply is ephemeral, before the message and its params are stored, so each item takes upstream's single-media private route (`2b0950764`; polls and welcome templates keep theirs; upstream 13.4.6 still sends it to the group). A trimmed video the editor gave no thumbnail took the key frame at or after the trim start (`OPTION_NEXT_SYNC`, which can lie past the trim end) and then the file's frame 0 (`MINI_KIND`, cut by a trimmed start): `createSendingVideoThumbnail` keeps that for untrimmed videos; a trimmed one kept to the file's end keeps the key frame, otherwise the frame closest to the middle of the kept part (`OPTION_CLOSEST`), else no thumbnail (`13747dda8`, desktop's `f0c4b7d868` case). Found beside it: a precise frame's fallback read milliseconds as microseconds and applied the decoder's rotation to an already rotated frame (`71ea2850f`, upstream's). **The passcode lock** (2026-12-24, desktop's general refusal of boxes and layers while locked): the lock is a dialog window (`PasscodeViewDialog`), so any window shown later - an error alert after a request, a Mini App popup, a sheet after a load, the updater's question - stacked above it, usable there. `AndroidUtilities.isSafeToShow`, which every dialog, sheet, Mini App sheet, bulletin window and long-press menu asks first, says no while `SharedConfig.isWaitingForPasscodeEnter`; `AlertDialog` and `BottomSheet` answer the refusal as a dismissal, posted, with the Dialog dismiss listener called from a copy (Dialog calls it only for a shown window), so `BaseFragment.showDialog` clears `visibleDialog` and a Mini App popup gets `popup_closed` (`263678898`). Not covered: `PhotoViewer`/`ArticleViewer`/`SecretMediaViewer`, windows added through `WindowManager` - `showPasscodeActivity` closes them on locking, and only a late callback could reopen one. |
| Premium pass | **Done** (2026-10-01). The Premium screens are deleted (`51d67433`), `UserConfig.isPremium()` is gone and every caller takes the non-Premium path, others' Premium changes nothing drawn (`b90da4f6`), limits are the free ones. The user's two exceptions stand: the Premium-users-only notice's wording, dimmed folders past the cap. What a tap can still reach of Premium says "LoogriGram doesn't support Telegram's paid features." since 2026-12-22 (desktop `41d394e3f5`, `c74a8e1c69`): ticking off a to-do task and Edit on our own to-do list, a premium emoji tapped in a pack's sheet, left in recents or found by the emoji search, a custom reaction left in recents (`e2612c122`), a Mini App's emoji status requests (`e187ba68f`), the emoji status links (`0fde1a900`), a send refused with `PREMIUM_ACCOUNT_REQUIRED`, a custom emoji quick reaction left from a subscription, a premium sticker where Send would be offered, a paste that drops premium custom emoji (`fa42ff46c`), and Add on a set of premium emoji only, which the panel leaves out (`45318dd6d`; the photo editor's text tool, which lists every set, gets no new ones). Left in their own words: the transcribe padlock's trials-over bulletin and the Premium-users-only notice |
| App name and icon | Done - launcher, in-app strings (56 more in `5bd6a07d`, 2 more in `a4a47c59` after a full re-sweep with desktop's `4a57609593`), the two wordmark screens, and the launcher icon: desktop's mark, one icon only (`037d897a`, built by `branding/make_android_icons.py`). The cloud pack, replayed over `strings.xml` at startup, would put "Telegram" back; `LocaleController.KEEP_COMPILED` lists the keys it may not touch (desktop: `KeepCompiledString`, which drops them where the pack is applied). Android checks at each read instead, through `useCloudString` since `77744ee1` (2026-12-08): the format methods had read the pack directly, so the version line under Settings still said "Telegram for Android". "Compiled" is the resource for the app's language (the launcher label's: the phone's), so since `47b040221` (2026-12-23, the user's call) the bundled translations say LoogriGram in those keys too: 34 of the 77 have translations, 217 strings in `values-ar`, `-de`, `-es`, `-it`, `-ko`, `-nl`, `-pt-rBR`, `-ru` and `-uk`, each language's grammar kept (Arabic's "لـ LoogriGram", Korean's particles; both had the name in their own script). Five translated strings of those keys never name the app and stay; a key added to `KEEP_COMPILED` needs its translations renamed with it. Desktop has no bundled translations |
| New users | **Just users** (2026-12-10, the user: everyone is new since contacts went; `4e14ef026`, desktop `38ad40ca5d`). No Report spam / Block bar, no "X invited you" pill, no new-user card (`UserInfoCell`, its "changed name / photo" lines), no forum report bar, no AUTOARCHIVE_POPULAR suggestion. Kept: a new group's Add members bar, the chat-with-admin note, Report and Block in menus. Archive and Mute is headed "New chats" and switched off once per account (`archiveMuteOffApplied`, `e59db3a2f`) |
| Content protection | **Not enforced** (2026-12-10, the user: "Let them screenshot anything"; `6614cdb22`, desktop `538021b81d`). No FLAG_SECURE but the passcode's own setting, no screenshot detection or notices, copy/save/share everywhere; forwarding protected content stays guarded since the server refuses it, with our own hint strings. View-once and self-destructing media save too (`c6c7543bb`, 2026-12-11): their files are stored encrypted (`<name>.enc`, key in `<internal cache>/<name>.enc.key`) and saving now decrypts through `EncryptedFileInputStream`; Share File decrypts a copy into `<cache>/sharing` |
| Contacts | **Gone**, phone and Telegram alike. The phonebook was never touched (permissions, account and sync adapter gone); Telegram contacts went on 2026-12-06/07, steps 1-12: no Add Contact, no contact list, no My Contacts option, one Delete All Contacts row. See "Telegram contacts: none either". Desktop mirrors it, its steps 1-8 (the last also drops its data export's contacts list, which Android has no counterpart of) |
| Updater | Ours, from this repo's releases. Checks on every cold start, then at most hourly on resume; manual row in Settings, after Language (2026-09-21). Since `ec7c9d55` (2026-09-24) a download waiting to be installed no longer blocks the check: a newer release replaces it and one no longer Latest is dropped. Since `cd0a48bce` (2026-12-09) the release information is read up to 1 MB and the download up to 256 MB, both read whole or uncapped before; desktop bounds its own the same way (`49a4b20373`). Since `4e12cb441` (2026-12-23) every "Update" in the app - the update alert, an unsupported message's buttons - runs the Settings row's check (`AlertsCreator.checkForUpdates`) where it opened this repository's page, and Telegram's blocking update screen is deleted. Since `dd90b46d5` (2026-12-23) a newer build found where there is no update tab - no account logged in, another app's Passport request, a chat bubble - is offered there in dialogs (the tab's question, the download's progress, Install), and where the screen has closed a toast says what the check found |
| TON links | **Refused outright** (2026-12-10, the user's decision; `3b2476f69`, desktop `72640a4423`), and since 2026-12-22 they say "LoogriGram doesn't support Telegram's paid features." (the user's request; `f261afed0`, `0fde1a900`; desktop `23c6f81a42`) where they said "LoogriGram can't open this link." (`LoogriGramLinkUnsupported`, deleted with its last reader, and back since `104395fe8` for links into removed non-money features). `Browser.isTonLink` knows `ton://`, `tonsite://`, TON Connect's `tc://` (since `0fde1a900`; it was opened as an unknown scheme, which a wallet app answers) and `.ton`/`.adnl` addresses, and `Browser.refuseTonLink` turns one away wherever a link opens: `openUrl`, the in-app and external browser openers, the "Open this link?" confirmation (before it shows), a page's or Mini App's navigation and a Mini App's `web_app_open_link`, Instant View's links, address bar and bookmarks. `tg:ton` and `tg:grams` say the same. The in-app browser's TON Sites (the `proxyTON` proxy, magic-host rotation, page state) and the `ton_proxy_address` config are deleted; neither scheme is linkified; the manifest no longer routes `tonsite://` here or queries `ton://` apps |
| Ads | **Gone**, all three surfaces, down to `MessageObject`'s fields (2026-09-21) |
| Call diagnostics | **Not sent** (2026-12-25, the user: "if logs are sent to Telegram and not us, that's useless"; desktop `ffaf4b2cb0`). A finished call marked `need_debug` got `phone.saveCallDebug` (the debug statistics as JSON) and, when the server answered false, the whole call log gzipped and uploaded by `phone.saveCallLog` (`VoIPDebugToSend`, deleted with `AndroidUtilities.gzip`; `8c35ad84f`); the stats log only those read is no longer written. The rating dialog's "Include technical information", ticked by default, sent the call's log as a document to Telegram's call support account (`VOIP_SUPPORT_ID` 4244000) after a rating under 4: deleted, the problems ticked go with the rating's comment (`74134f8b9`). Kept: the rating itself, only when the user gives it (`phone.setCallRating`: stars, comment, problems); the call's own log in the cache (upstream's rotation of 20), which the rating dialog's "Send log" shares, with logs on, to a chat the user picks; the group call log (nothing uploads it; without a path tgcalls would buffer it in memory); the call's debug string; the TL schema. Group calls upload nothing of the kind |
| Money messages | Held in history, never drawn — desktop's hidden-content rule. The chat list no longer rises for one. **Their drawing code is deleted too** (2026-09-24/25): ChatActionCell's gift cards, the invoice card, paid media and `GroupMedia`, the eight message types nothing can have, the extended-media checks |
| Stars wallet | **Gone** (2026-09-25): StarsIntroActivity, TONIntroActivity, PaymentFormActivity, BotStarsController and the wallet half of StarsController. Its gift-list half went with the Gifts tab (2026-10-03, `92281bd2`); `messenger.MessageId` is its own class |
| Paid messages | **Done** (2026-09-21/22): users who charge are locked, nothing ever pays, nothing charges. The price-setting half went with the privacy option, the group permission and a live's price per comment |
| Paid media, live comments | **Gone** (2026-09-22): no price on a photo or album, no paid or highlighted live comment, no Star donations to a live |
| Paid reactions | **Gone** (2026-09-22/23). The star is not offered, its sheet and flying-star overlay are deleted, the bookkeeping that tracked one of ours in flight is gone, and one that *arrives* is no longer drawn — no button is built for it, and the particle halo that was the whole of the reaction row's overlay pass went with it |
| Gifts | Sending, auctions, selling, buying, crafting, the buy-a-collectible tab, transfers and the TON export all **deleted** (2026-09-22/23), and wearing a collectible, which needs Premium (2026-09-24). Nothing is paid for a gift and nothing is paid *by* one: no converting one back into Stars, no paying to erase its provenance, and an upgrade only when the sender already paid for it. Receiving went too, for desktop parity (2026-10-03): no profile Gifts tab, no pinned-gift ring, no gift sheet or data layer (`22836784`, `92281bd2`); gift messages are held |
| Payments and earnings | **Gone** (2026-09-23). No payment form opens anywhere - bots, merchants, mini apps, invoice links, receipts - and nothing earns: affiliate programs, a referrer's commission, channel earnings and the charging half of Stars subscriptions are deleted. A number whose login code costs money gets an alert instead of a price. The debug menu's "Enable Invoice Payment", which flipped a flag nothing read even upstream, went on 2026-12-08 (`ef0732b2`). What is left of them says "LoogriGram doesn't support Telegram's paid features." since 2026-12-22: invoice links (`379f42cf3`); a Mini App's invoice, still answered "failed", a prepared message that is an invoice (`USER_DECLINED`), and an inline bot's invoice result, which is no longer sent (`e187ba68f`); the Stars settings links, earnings included (`f261afed0`). An invite link that charges a subscription keeps its own alert (`LoogriGramPaidJoinLocked`) |
| Boosts | **Gone** (2026-09-24), honoured for nobody, ours included: no level locks, no booster badge, no Boost items, tab, screens or links, no giveaways or gift codes, and a group's restrictions apply as written to members who boosted it. Free transcription in a boosted group stays, as on desktop. Boost links, and the other paid features' links (invoices, gift codes, Premium for several people, collectible gifts and auctions, Stars), say "LoogriGram doesn't support Telegram's paid features." in a toast since 2026-12-22 (`379f42cf3`, the user's request; desktop `b3fdd8b944`): they opened the channel, or asked the server what to show (`help.getDeepLinkInfo`) and mostly got nothing. So do the tg: forms `resolve?...&boost` and `privatepost?...&boost`, gift collections, the gift selector and the `tg://settings/` paths into Premium, Stars, TON, Business, gifts, paid messages and Premium's settings (`f261afed0`). A boost link's preview is the plain page the server describes, with no button (desktop's is the same since `41d394e3f5`) |
| Suggested posts | **Free only** (2026-09-23; a priced one received is held, `ec4885b2`; desktop restored the same free case on 2026-10-03). Suggesting a post to a channel stays — it is a publishing time and nothing else, upstream's own "Offer for free" case. The price, the Stars/TON tabs, the balance, the accept dialog's payment and commission paragraphs and the "Edit Price" menu row are gone |
| Staked dice | **Gone** (2026-09-23). A 🎲 could be rolled with TON staked on it; `StakedDiceSheet` and the won/lost banner are deleted. Plain dice and the slot machine are untouched |
| Paid search | **Gone** (2026-09-23). Global post search stays free-with-a-daily-quota; the "Search for N Stars" button past the limit is a countdown now |
| Location | **On request only** (the user, 2026-12-13): read only right after the user picks something that needs it, through Android's own dialog ("Only this time" works, live location included), never in the background and never remembered - see "Location, on request" under Remaining work. The day-one removal of every location permission (`3efe86b43`, 2026-09-10) was ours, never the user's call. Google Maps stays gone; **LoogriGram's own OpenStreetMap map is back** (step 2, 2026-12-13/14, `OsmMapsProvider` on osmdroid): the chooser's last entry, live locations, the live-sharing bar and its notification, a bot's "Choose manually", poll answers' places, and any received location when no maps app answers - a still one goes to the installed maps app first (the user's choice). The chooser lists the installed maps apps too (step 3, 2026-12-14): Organic Maps and CoMaps hand a picked point back, others share a place back as a link that becomes a pin |
| Trending stickers/emoji | **Gone** (2026-10-04, `3c8b32c7` + `ad39e7b0`; desktop `8359383304`): never fetched, cached, shown or marked read. No Trending tab or Settings row, no trending packs in the sticker, emoji, reaction/status or avatar pickers, no unread dot; the "+N" expand row and the pack header's Add/Remove buttons went with them, since only trending packs used them. `TYPE_FEATURED`/`TYPE_FEATURED_EMOJIPACKS` numbers stay unused; the `stickers_featured` table stays in the schema, unread. Installed packs, sticker search, packs from links and trending GIFs are untouched |
| Setup hints | **Gone** (2026-10-04, `a0e53171`; desktop `c9c0265100`): "Add your birthday" (`BIRTHDAY_SETUP`) and "Add your photo" (`USERPIC_SETUP`) over the chat list, with what only they used - DialogsActivity's own photo upload (`openSetAvatar`), DialogsHintCell's image slot, and PrivacyControlActivity's dismissal of the birthday suggestion. Birthday and photo are still set from the profile; "X suggests you add your birthday" messages were already held |
| Media folders | **LoogriGram** (2026-10-05, `2eade801`): `AndroidUtilities.MEDIA_FOLDER` names the app's own media store (LoogriGram/LoogriGram Images and so on, under Android/data and Android/media) and the gallery folders (Pictures, Movies, Download, Music/LoogriGram). `ownMediaFolder` renames the app-owned ones once from their Telegram names; shared storage is never moved - before Android 11 the root folder could be the official app's - and the scoped-storage migration looks for our folder, not Telegram's. Desktop already saves to Downloads\LoogriGram |
| Big animations | **Gone** (2026-10-04/05, the user's decision; desktop `3042504db8`, `101b007820`, `7df5d4c973`, `e50995c977`, `cbdf5aac89`, `6d1b3e4547`): the reaction burst (ReactionsEffectOverlay, AnimatedEmojiEffect, AnimatedStatusView, `988742b1`); message effects, neither offered, sent, played nor shown (`1056c5c4`, `a36fbf36`); EmojiAnimationsOverlay with the Premium sticker effect over the chat (a tap opens the set), and since 2026-10-05 in the long-press preview too (`c92ece7f`, desktop `cb712935e5`) and emoji interactions, whose incoming updates are skipped rather than shown as typing; the mirroring of incoming Premium stickers, which only aimed that effect (`4f7e40ea`); and the birthday balloons on the profile and in the chat. And a long-pressed reaction shows only its list (`de2eb9db`, 2026-10-05, after the user found the rest still there): no dim or blur, no lifted reaction, no 140dp activate animation beside it - desktop's `3042504db8`, whose counterpart these notes had wrongly said Android lacked |
| AI summaries | **Gone** (2026-11-11, the user's request - "the compact text button"; `62daba16`, desktop `7a7e00adcb`): the round button on a long message (stars, two arrows) that swapped its text for a summary under a "Summary" header, and a summary's translation. Gone from ChatMessageCell (the button, `drawSummaryReply` and its header, the accessibility action, `didPressSummarize`; the side button's hit box no longer starts lower to leave it room), ChatActivity (`updateMessageTranslation` lost its scroll flag, which only a summary set), TranslateController (`isSummarizable`, `pushToSummarize`), MessageObject (`summarized`), TranslateAlert2/3 (their summarize-and-translate paths) and `TLRPC.Message`'s four app-side fields; `SummaryIcon` and `SummarizeDrawable` (unused even upstream) deleted. `MessageCustomParamsHelper` reads past what an earlier build stored under flags 512 and 10-12, as it does flags 64 and 128. The schema stays: `summary_from_language` is parsed and ignored, `TL_messages_summarizeText` stays with the other unused TL classes. Not the same thing, and untouched: notification group summaries and HTML `<summary>` |
| Pull to next channel | **Gone** (2026-12-26, the user's request; `3f81e08b9`, compile 51926954397 green, released in `gfb5edd32`; desktop `87e0d06f05`). Dragging past the bottom of a read channel or a topic opened the next unread one in its place (from search's Channels tab, the next result), which marks what lands on screen read. `ChatPullingDownDrawable` deleted with ChatActivity's pull offset, indicator, bottom-panel fade and chat-to-chat transition, and `PULL_DOWN_BACK_FRAGMENT`'s block, dead at our base. The back button's long-press history stays - an inline bot's return and a forward that replaces the chat still record the chat they leave - minus its topic entries, which only a pull made, and the chat's folder and filter ids, which only the pull read (`dialog_folder_id`/`dialog_filter_id` are gone). `scrollVerticallyBy` keeps upstream's `OVER_SCROLL_ALWAYS` on every scroll. Desktop's side includes upstream's own option for it, "Swipe to the next unread channel" |
| Chat menu | **Add to folder and Archive added** (2026-10-15, the user's request; `bd692a00`, desktop `6c0b050615`), **groups with topics too** (`c783e4b198`, desktop `26e03b740a`). In a chat's ⋮ menu above Clear history, and in a forum's topic list (TopicsFragment) after Create topic; in a topic only when the chat shows topics as tabs (a forum set that way, a bot's topics), because that ChatActivity is the chat's own screen and switching tabs never rebuilds its menu. `ChatFiling` holds the chat list's rules and both actions and reports with bulletins; each screen re-checks the items whenever its menu opens. "Add to folder" opens the list's folder sheet; what a choice does moved from DialogsActivity into `FiltersListBottomSheet.applyChoice`, which reports through a `ChoiceFeedback` (DialogsActivity's is its undo bar, whose `getUndoView` dismisses a visible one, so it is fetched only when needed) |
| Sticker hold preview | **Added** (2026-11-10, the user's request; `2a2765c1`, desktop `d03468a7ca`). Upstream has it on neither client; the user took it for something the big-animation removal had taken. A long press on a sticker in a chat, on its image (`ChatMessageCell.isTouchOnSticker`), opens `ContentPreviewViewer` as a poll answer's sticker does: enlarged, with Add to Favorites and View Pack and no Send, until a tap closes it. Elsewhere on the line the press still selects the message and opens its menu, the user's split. A sticker with a pack is claimed by the cell, so `ChatMessageCellDelegate.didLongPress` gets the press; one without is left to the list's `onItemLongClickListener`. Both call `openStickerPreview`, which also stops the chat scrolling or starting a swipe-to-reply under the preview for the rest of the press. View Pack opens the same `StickersAlert` as a tap (`showStickerSetAlert`) |
| Pinned messages | **A pill in place of the pinned bar** (2026-11-11, the user's design; `ad9a129c`, desktop `356cced1ab`). `ChatActivityPinnedPill` (`Components/chat/buttons`) floats at the top right of the messages, a sibling of `floatingDateView` laid out by the date's own case in the content view's `onLayout` (a top-gravity child gets the action bar's height added, which the list's top padding already counts - `g6a3ad019`'s pill sat that much too low, fixed in `5027632f`), and kept level with its bubble (`updatePinnedPillTranslation`), drawn as a service bubble in `onDraw` with the chat's own shader matrix (`applyServiceShaderMatrixForView` with the theme delegate - `createServiceDrawable` aligns the global one): `msg_pin_mini` and the count (`getPinnedMessagesCount`, a topic's `pinnedMessageIds.size()`). `updatePinnedPill` decides it from what decided the bar, minus the current message: something pinned and not hidden (`"pin_" + dialog_id` holds the newest pinned id hidden), full info loaded, no report, selection or search; never in a comment thread. A tap is the bar's tap (`currentPinnedMessageId`, `forceNextPinnedMessageId`, wrapping); the tracking in `updateMessagesVisiblePart` no longer waits for the pinned message's object, which the bar needed for its text, and a jump that must load gets the usual spinner dialog (the bar spun `pinnedProgress` instead). A long press opens `ItemOptions`: "Hide pinned messages" (`hidePinnedMessages`, for anyone - the close button unpinned for those who can pin) and "All pinned messages" (`openPinnedMessagesList`, which lost its long-press preview mode). The ⋮ menu's `pinned_messages` item shows while `pinnedMessageIds` is not empty (`updatePinnedMessagesItem`, on every open). `pinnedMessageView` stays for a comment thread's root post only, one view of each kind now (the second set crossfaded pinned messages); the counter, list and close buttons, progress, `TrackingWidthSimpleTextView`, pinned translation updates and six strings went, with `msg_pinnedlist`. The bar's topic rule (hidden while the topic's start was on screen) went too, as on desktop |
| Attach button | **Left of the text, always** (2026-11-15, the user's request, "copy how desktop does it"; `2735595d`). Desktop has it natively, so nothing is owed there. Upstream hid the field's attach button on the first typed character and swapped the chat's ⋮ for `attachItem` (`chat_menu_attach`: the ⋮ drawn by `ComposeDrawable` with a paperclip, its menu headed by Attach); in comments and scheduled messages it stayed until the text reached it (`EditTextCaption.isNearRightCaption`, covering the line's end) and then became `ChatActivitySideControlsButtonsLayout.BUTTON_ATTACH`. All of that is deleted, with the delegate's `onAttachButtonHidden`/`onAttachButtonShow`, `attachButtonAnimator`, `updateAttachButtonTranslationX` and the "Attach..." string; the side buttons are numbered from 0 now. The button sits right of the emoji button: `onMeasure` gives it the emoji's left margin + 40dp and starts the text 40dp later, except while editing, which hides it as upstream did and gives its room to the text (`setEditingMessageObject` requests a layout). It moves with the emoji button through an override of the emoji button's `setTranslationX` (the send-as avatar; the bot web view slide went with `BotWebViewMenuContainer`, never created) and its own entry in `beginDelayedTransition`, whose `animate()` bypasses that override. `checkSendButton` never hides it now - the empty-field branches still re-show it - and nor does slow mode, as on desktop (`checkSlowModeAlert` still refuses the send). The right side gave up the button's slot: `attachLayout`'s right margin, the scheduled button's -44dp, `updateFieldRight`'s margins (98/50/2). Closing search with text no longer hides the search, call and new-topic icons, which made room for the attach item |
| Video message camera | **Back by default, chosen in Chat Settings** (2026-11-16, the user's request; `4625c3da`). Android only, the user's call: desktop records from the camera picked for calls (`Core::App().calls().getVideoCapture()`) and has no front or back to choose. `SharedConfig.roundCameraFront` (`mainconfig`, false) is read on every fresh `InstantCameraView.showCamera`; a resume after pause keeps the camera in use. Upstream started Camera1 on the front camera every time and let Camera2 keep the last flip until the chat closed. The row is ThemeActivity's `roundCameraRow`, after "Microphone for voice messages" (whose divider is on now): Back or Front in a dialog like the distance units', with settings-search id 390, clear of upstream's ids. Three Camera2 joins came with it. `surfaceIndex`, the surface the GL thread draws (with both cameras open, 1 is the back one), is set from the starting camera; upstream only changed it on a flip, so a back start would have shown the front one. When the chosen camera won't open, the other one is used, as Camera1's `initCamera` already did, or a front-only device would get no camera at all. And when only the back one of two opens, `previewSize[0]` takes its size from [1] |
| Join requests | **A badge and a notification** (2026-11-16, the user's request for both clients; `4de9981e`, `0ae4e573`, `6a5b4ae1`, desktop `698099a4e9`). Upstream applied `updatePendingJoinRequests` only to a loaded `ChatFull`, so a chat not opened this session never heard of a request, and only the chat's requests bar ever showed one. `MemberRequestsController` now keeps each chat's count (`pendingRequests`, chats and channels, not communities, which DialogsActivity's own panel shows). `DialogCell` draws `Theme.dialogs_joinRequestsDrawable` (`filled_chatlist_requests`, a person and a plus, the path desktop draws) left of the poll badge, `key_color_green`, grey when muted, with or without a last message, never on a topic, folder or community row; `readJoinRequests` sets `hasJoinRequests` on a rebind and flags a change on a partial update, which `UPDATE_MASK_CHAT` posts. A rising count from the live update posts a notification on its own channel, `loogrigram_join_requests` ("Join requests", `IMPORTANCE_HIGH`), tagged per account and keyed per chat: `LoogriGramUserRequestedToJoin` for one with a known name, upstream's `JoinUsersRequests` otherwise, opening the chat; none while it is on screen (`setOpenedDialogId`, hooked from `NotificationsController`), which also clears it, as does the count reaching zero. A muted chat notifies too: a request needs an admin either way. `refreshPendingRequests` re-reads the count with `messages.getChatInviteImporters` (requested, limit 1), one chat at a time, for every chat we can approve in (`ACTION_INVITE`, member, not a monoforum or community), after each `getDifference` and whenever a page of dialogs loads (`processLoadedDialogs`, which the first catch-up can run ahead of), each chat at most every ten minutes; a refresh never notifies, and a chat we can no longer approve in loses its count. A loaded `ChatFull` updates the count too (`loadFullChat`). **Presumed working, not tested** (2026-11-16): no join request has come in since it shipped, on either client; fix it if one shows a problem |
| Photo/video viewer | **Fixed** 2026-09-20; was our own null dereference, see the traps |
| Video sending | **Fixed** 2026-11-01 (`4081db1f`), upstream's bug: a conversion now holds a partial wake lock. On battery with the screen locked, a suspend attempt could lose an in-flight hardware codec job, and the conversion and every video queued behind it waited forever. Trap 0m. Desktop sends videos unconverted, so no counterpart |
| GIF-labelled videos | **Fixed** 2026-12-08 (`01fcc47e`), upstream's bug, still in 13.4.4. A video message's cell classifies `getDocument()`, which with qualities is `highestQuality.document`, not the original; that quality passed `isGifDocument` while the original passed `isVideoDocument` - most likely an animation over 1280 px, a video by that rule, re-encoded to 1280 px or less with its animated flag kept. The cell drew "GIF" over a `TYPE_VIDEO` message, and `didPressButton` matched neither its GIF case (by message type) nor its video case (by attach type): a press reloaded the thumbnail and never created a load. `createDocumentLayout` now gives every `TYPE_VIDEO` message the video attach type. Found on a forwarded channel post, which in `gea4cdc2a` downloads and plays; desktop never had it, so no counterpart |
| Build warnings | **None of ours are left.** Native, CMake, Gradle, Kotlin and CI fixed in `d6b0890c`/`f2f12360`; both AAPT sets fixed 2026-09-22 (`663ec903`, `77673c28`). What remains is javac's two notes, which are upstream's and third-party's — see "The javac notes are not ours" |
| Ghost mode | Done: on by default, see Architecture |
| Push transport | Ours: an MTProto foreground service. FCM is impossible here — see below |

**The phone is now a Pixel 10a running stock Android with Play Services**, not
GrapheneOS - so Google code could come back where it buys something. It has
not: the one thing worth having, FCM push, cannot work here. Telegram's
Firebase project registers `org.telegram.messenger`, `.beta` and `.web` only,
and their servers push with their own credentials, so a renamed package signed
with our key can never receive it. Checked in their `google-services.json`, not
assumed. The MTProto foreground service stays.

The push path is entirely ours - foreground service, `specialUse` type, MTProto
connection - and its failure mode would be *delayed* notifications after hours
of idle, which no amount of testing in the first few minutes reveals. If
messages start arriving late or only on unlock, look there first, and question
the `specialUse` choice before anything else.

The release APK: ~44.5 MB, `lib/arm64-v8a/libtmessages.49.so` only, signed
`O=LoogriMedia, CN=LoogriGram`, certificate SHA-256
`97b5106a0796100b36f7aea5e42ceae51b5861bd0dec6e672ee5a85bc1e49030`. That
fingerprint is how to confirm a later build carries the same key - and it must,
because Android will refuse an update signed with any other.

### Open questions and working method

Unanswered question for the user: which "warnings on our side" were meant
(none of ours were in desktop build 37158363951 - the only candidates are
three CMake unused-flag warnings in `prepare.py`). The media folders one
was answered: they are LoogriGram's now (Media folders, above).

Each pass since 2026-09-26 went to a subagent with a full brief (rules,
every checker, the other client's decisions quoted) and was reviewed here
after: every checker over the pass's whole range (`git reset --soft
<base>`, run, `reset --soft` back), then the riskiest joins, and for
dropped positional parameters `argcheck_all.py` (the dropped values must be
null or the removed variable).

**When a decision is needed, first check what the other client decided**
(its `LOOGRIGRAM.md`, its commits and its `LoogriGram:` comments) and copy
it - the user's rule, 2026-09-25, two-way since 2026-10-03.

---

## Repo layout

- **`dev`** — baseline plus CI. Root commit is upstream `DrKLO/Telegram` master
  @ `62b56a0` (v12.10.1, build 7038), imported as a single commit because a
  shallow clone cannot be pushed to a fresh remote. All ten submodule pointers
  are preserved.
- **`patches`** — all fork work. **Build from this branch.**
- `origin` is `github.com/romanimpair-jpg/LoogriGram-Android` (public),
  `upstream` is `github.com/DrKLO/Telegram`.
- Every deviation carries a `LoogriGram:` comment, so
  `grep -rn "LoogriGram:" TMessagesProj/src` lists the whole behavioural diff.
  Keep this up — it is the only practical audit of the fork.
- `loogrigram-tools/` holds this side's checkers, as the desktop fork does.
  `check_swallowed.py` lists declarations a commit range removed that nothing
  declares any more but something still calls — the mistake trap 0d describes.
  Run it before every compile; it takes seconds. Given a bare revision
  (`HEAD`) it checks the uncommitted working tree. It sees methods, not
  fields. `check_dangling_imports.py` lists `org.telegram` imports that name
  nothing: run it after deleting a class, because an import of it that was
  already unused still breaks the compile, and no diff-based check looks at
  an import the diff did not touch.

The workflow must exist on the default branch for `workflow_dispatch` to work,
which is why the CI commits are on `dev` as well as `patches`.

---

## Building

Manual dispatch only, three staged modes:

```
gh workflow run "Android." --repo romanimpair-jpg/LoogriGram-Android \
  --ref patches -f mode=build -f config=Release
```

| Mode | Measured | Proves |
|---|---|---|
| `validate` | 2m | secrets, submodules, NDK/CMake install, Gradle config |
| `compile` | 4m | every source file type-checks; **no native build** |
| `build` | 22m | full arm64 APK, ~48 MB |
| `prebuilts` | 4m | rebuilds `jni/ffmpeg/arm64-v8a/*.a` and `include/` from the submodules; uploads them, publishes nothing |

`prebuilts` (2026-12-09, `c9d852016`) runs upstream's own `build_opus.sh` and
merged FFmpeg/libvpx/dav1d script for arm64-v8a with pinned tools (Python
3.14.7, meson 1.12.0, pkgconf 3.0.7.post0, the SDK's CMake and ninja),
compares each archive with the committed one and uploads the result as the
`prebuilts-arm64-v8a` artifact; committing it is a separate step. Like
`compile`, it needs no asking. Its first run, 48264271627, reproduced the
committed libraries: opus byte for byte, the rest member for member with the
same exported symbols, differing only in strings - the build directory in
FFmpeg's and libvpx's configure line, and the version, which `git describe`
gives as a bare hash in CI's tagless shallow checkout (`45f19104` for
`n8.1.2-30-g45f1910444`, `54706fc` for dav1d's `1.5.4-0-g54706fc6`). The
mode now fetches the tags at each pinned commit first, so they read as
upstream's do. Its second run, 48267582941, built the security update
committed as `5e0201d11` (see Status).

**Only arm64-v8a is rebuilt.** `jni/ffmpeg/{armeabi-v7a,x86,x86_64}` keep
upstream's FFmpeg 8.1.2+30, libvpx 1.16.0 and dav1d 1.5.4, which no longer
match `jni/ffmpeg/include`. Nothing builds them (`TMessagesProj/build.gradle`
compiles arm64-v8a only); an ABI added there needs its libraries rebuilt
first, and the x86 ones need a pinned NASM in this mode.

`compile` exists because javac has no dependency on `externalNativeBuild`, so a
typo costs four minutes instead of twenty-two. **Use it** - freely, it needs no
asking - but know what it cannot see: it never compiles a line of C++. It
validates the tree, not individual commits, so batch two or three commits per
run rather than compiling each one.

**A `build` + `Release` run now publishes a release**, tagged `g<short sha>`,
with the APK attached, plus a private `symbols` artifact holding `mapping.txt`
and the unstripped `.so`. The installed app reads those releases - see the
updater below - so a build is outward facing and is asked about every time. A
`compile` is not.

**Every dependency is frozen** at what the last good build used, and changes
only on purpose - never by following upstream or "latest" (the user's rule,
as on desktop; `2c60b2fb`, 2026-10-04, read from `g55475fe4`'s run
37110897841): `runs-on: ubuntu-24.04`, Temurin `17.0.20+101` (since
2026-12-25 downloaded from its GitHub release and checked against a pinned
SHA-256, not resolved through api.adoptium.net - offline after Adoptium's
security incident of 2026-12-24; the checksum and its two pre-incident
sources are in the workflow's comment. Reviewed 2026-12-25: every run back
to 2026-12-22 that still has logs, the incident window included (compile
51608071642 at 14:50 UTC), downloaded from github.com/adoptium/temurin17-
binaries, whose asset has not changed since 2026-08-21 - so every JDK these
builds used was the genuine one; desktop's CI uses no JDK), every action
by commit SHA, NDK 27.2.12479018, CMake 3.22.1, build-tools 36.0.0, Gradle
8.11.1, no dynamic dependency versions, native sources at submodule commits.
Changed on purpose since, for security (2026-12-09, see Status): SQLite
3.54.1, opusfile `0a4cd796df`, and the prebuilt libraries' FFmpeg n8.1.4,
libvpx v1.17.0 and dav1d 1.5.5.
The image's own tools are pinned too (`24a508d9`, 2026-10-04, the user's
"pin everything"): `sdkmanager` is command-line tools 12.0 (build 11076708),
the GitHub CLI 2.101.0, both downloaded and checked against fixed SHA-256s
(compile run 37197841246 confirmed them), and the Gradle wrapper carries
`distributionSha256Sum`. The native build takes nothing from the system.
The SDK platform's revision is the one thing sdkmanager cannot pin - it
always installs the latest - so anything but `android-36` revision 2 now
stops the build; the step names the frozen archive (`platform-36_r02.zip`)
and its SHA-256. Left to the image because they cannot be pinned: the
image's build (only its label), Ubuntu, bash and coreutils, and the git
`actions/checkout` drives.

There is no JDK on the dev machine — **CI is the only compiler.** Plan edits
accordingly: read code back after scripted edits rather than trusting them,
because a four-minute round trip punishes guessing.

Secrets: `TG_API_ID`, `TG_API_HASH` (one api_id serves both platforms),
`ANDROID_KEYSTORE_B64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`,
`ANDROID_KEY_PASSWORD`. Actions secrets are **write-only** — they cannot be read
back, so they cannot be copied between repos and are not a backup of anything.

### Signing

The keystore is a **PKCS12**, not a JKS, generated with `openssl` because there
is no `keytool`. Android accepts either, but Gradle must be told which, so
`RELEASE_STORE_TYPE` is a Gradle property: `jks` for the committed dummy,
switched to `pkcs12` by CI when it installs ours. The build prints the signing
certificate of the finished APK so the signer is a fact in the log.

It lives at `C:\LoogriProjects\LoogriGram\loogrigram.keystore` with its password
beside it, outside the checkout. **Android refuses an update signed with a
different key** — losing it means uninstalling and losing local data on every
future build. One disk is not a backup.

---

## Traps that cost real time

Each of these was hit here. Do not relearn them.

0. **A removal that returns null must be checked against its callers, not
   its call sites' shape.** `VideoAds.make` was made to return null with a
   comment saying "PhotoViewer null-checks the result at every use". It does
   not: `setImageIndex` assigns the result and calls `setWaitingPaused` on it
   in the very next line, so **every photo opened in a chat dereferenced
   null**. The viewer's window was already up, so the chrome and caption drew
   while the image stayed black; `animationInProgress` was left at 1, which
   spins the invalidate loop at ~50% CPU forever; `isVisible` stayed true, so
   every later tap was refused and fell through to the chat list, which looked
   like messages "selecting themselves". One null dereference, four symptoms,
   none of them resembling its cause. Nothing crashed, and nothing reached
   logcat - something in the touch path swallows it.

   Two lessons, both already written down and both ignored: *verify by reading
   the result back*, and a guard is not free. It cost a session. The cure was
   deleting VideoAds outright, which is what should have happened first.

0b. **`mode=compile` does not build the native side.** It is javac only, so a
   C++ mistake sails through it and fails the 22-minute build instead. Two did:
   `std::vector` passed where `.data()` was wanted, and a local left unused
   when its only reader was deleted. Anything under `jni/` needs a full build
   to mean anything.

0c. **The phone is the fastest instrument.** `adb` settled in ten minutes what
   three sessions of reading could not: a screenshot showed the viewer open
   and black, `top` showed the process burning 50% CPU on a static screen, and
   a temporary `android.util.Log.e` tag showed exactly which two statements the
   failure sat between. Release builds log nothing by default, so print rather
   than reason when a bug is reproducible. Telegram's own log needs no build:
   Settings → tap the version text twice → Debug Menu → Enable Logs, and it
   lands in `/sdcard/Android/data/com.loogrimedia.loogrigram/files/logs/`,
   which `adb pull` reads without root (`*_net.txt` is tgnet's side). A file
   load already running before the switch goes on silently, because a reused
   operation logs nothing - force-stop the app to log a fresh one.

0d. **A brace-matched range deletion swallows its neighbours, and
   `gh run watch --exit-status` will not tell you.** Cutting a feature usually
   means deleting one contiguous range. Checking that the range's braces
   balance is not enough: an unrelated method sitting inside it balances too,
   so it goes with the cut. On 2026-09-23 the gift-transfer deletion (618
   lines) took `presentFragment` and both `getInputStarGift` forms with it,
   leaving thirteen call sites pointing at nothing.

   That would have been a four-minute fix, except that the next four compiles
   were read off `gh run watch --exit-status`, **which exits 0 for a failed
   run**. Four more commits were built on a tree that did not compile. Read the
   run's own verdict, always:

   ```
   gh run view <id> --repo romanimpair-jpg/LoogriGram-Android      --json conclusion --jq .conclusion
   gh run view <id> --repo ... --log-failed | grep "error:"
   ```

   `loogrigram-tools/check_swallowed.py` now catches the first half locally, in
   seconds: it lists every declaration a commit range removed that has no
   declaration left anywhere but still has callers. Pointed at the bad range it
   names `getInputStarGift` and its thirteen call sites. Run it before every
   compile.

0e. **Shrinking an array is invisible to the compiler.** `ed8f1b7e` took
   Transfer out of the gift sheet's button row and made the row two slots,
   but `TopView.setGift` kept its three indices and wrote Share into
   `buttons[2]`. Every collectible gift's sheet then threw as it opened -
   in `g1ec92ae0`, a green full build and now the Latest release. When a
   removal shrinks an array, find every index into it. `ad610a75` fixed this
   one and checked every other array a fork commit had resized.

0f. **A power cut can NUL-fill files without changing their size or mtime,
   and `git status` will not notice** - it trusts both. It happened twice:
   on 2026-09-22 nine source files were zeroed and four loose objects
   emptied; on 2026-09-24 the index was corrupt, three objects were
   truncated and four source files and a scratch helper were NUL-filled,
   two of them since an earlier cut. After any interruption, before
   trusting the tree, run `git update-index --really-refresh` (it re-hashes
   every file) and `git fsck`. To repair: fetch each bad blob with
   `gh api repos/romanimpair-jpg/LoogriGram-Android/git/blobs/<sha>`, check
   its hash, store it with `git hash-object -w --no-filters`, rebuild the
   index, and `git checkout --` the damaged files. Nothing of that covers
   files outside git, so scan scratch files for NUL bytes too.

0g. **A class's static helpers are used through `import static` lines,
   which `closure.py` skips.** Deleting StarsIntroActivity looked safe by
   closure until `check_dangling_imports.py` and `check_swallowed.py`
   found StarGiftSheet, TableView and GiftViews calling three of its
   helpers through static imports. After deleting any class run both, and
   move the helpers out first. Then look one level deeper: classes only
   the deleted files used (six after the wallet), resources only they
   used (41 files), and interfaces whose only implementer they were
   (LimitPreviewView's DarkGradientProvider).

0h. **Tooling slips seen 2026-09-24/25.** `ed.cut_method` looped forever
   when its replacement kept the method's signature - fixed, it now
   resumes after the replacement (`test_cutm_keep.py`). A compile run sat
   in "Clone" for 18 minutes; cancel and redispatch after five. The
   PowerShell tool refuses `git rm "$dir/$file"` in a loop as "removal on
   /" - run `git rm` from a Python script. And measure the numbers in a
   commit message (`--numstat -w`, file counts) before writing them.

0i. **What the checkers still miss, seen 2026-09-25/26.** Two compiles
   failed, each on one line. Deleting a field left its `@Keep` stacked on
   the next field's own - "Keep is not a repeatable annotation type"
   (`e16abbc3`); `android-edit-tools/check_annotations.py` catches that
   now. And a removed field was still read once, in a touch handler far
   from the rest (`77f0cb10`) - trap 12 again: check_swallowed sees
   methods only, so grep every removed field. Three smaller lessons: a
   substring anchor matches its deeper-indented twin too (`"\n" + indent`
   makes it unique); a fixed index into a list you just shortened breaks
   silently (`showDownloads`, `80072e50`); and `ed.unwrap`'s clash check
   is file-wide, so read the enclosing method before passing
   `allow_names`. `dropimports.py` (local, beside `ed.py`) removes what
   `new_unused_imports.py` reports.

   Large removals went well delegated to a subagent (Saved Messages tags,
   3,800 lines; custom emoji, 1,350) with a brief carrying these rules,
   the checkers and the desktop decision to copy - then reviewed here:
   re-run the checkers, read the risky joins, compile.

0j. **Run every checker, and what they still miss, seen 2026-09-26.**
   Three compiles failed. Two were stacked annotations again (`@Keep`,
   `@Nullable`, from `ee75d83b` and `873fe3ab`), which
   `check_annotations.py` catches - it was not run; run all of
   `dropimports.py`, `orphan_private.py`, `check_annotations.py` and
   `freed.py` before each commit. The rest the checkers cannot see:
   - a nested class moved out of a class being deleted still read the
     outer class's static constants (`PAGE_NAME`, `e53ce275`, fixed in
     `b2682a10`) - grep a moved body for every static member of the old
     outer class, not only for the helper names;
   - a cut took a local declaration (`int x` in ProfileSearchCell) that
     code after the cut still assigned;
   - a call-site rewrite keyed on an argument's text (`emoji_status`)
     missed the one call that passed a literal `null` - key on the
     method name and argument count;
   - removing a member another class overrode (`didPressUserStatus`) or
     read (`currentNameStatusDrawable` in PremiumPreviewBottomSheet)
     breaks that class - grep the whole tree for every removed public
     name, including from dead screens.
0k. **A cut branch head can leave its body under the branch above, and it
   compiles.** `116c8df4` (2026-09-20) removed the attach menu's Contact
   button by cutting `} else if (position == contactButton) {` and the line
   after it - the other two lines of the branch, `setTag(5)` and a contacts
   permission check, ran inside the Poll branch above. Poll was tagged 5,
   which no longer meant anything, so tapping it closed the menu: **polls
   could not be created for two weeks** (fixed in `ec0d7460`, 2026-10-04).
   `android-edit-tools/orphan_bodies.py <repo> <base> <head>` finds the
   shape - a removed `} else if`/`else`/`case` head followed by kept lines
   indented deeper; run it over a pass's range. Over the whole fork it also
   lists eleven harmless matches (diff alignment, a shrunk loop bound) that
   were read and cleared on 2026-10-04.
0l. **Create a release's tag at the start of the build, not at the end.**
   Desktop's run 37158363951 compiled green and then got HTTP 403 "Resource
   not accessible by integration" creating its release: commits had been
   pushed to `patches` during the build, so the built commit was no longer
   the head (and it changed its workflow). Both workflows now tag in "Tag the
   build." while the commit is the head, and publish with `--verify-tag`
   (`9347181f` here, `6120b243e6` on desktop).
0m. **A suspend bug does not reproduce over USB.** On 2026-11-01 a big
   video stopped converting at 94% and never sent, and two retries queued
   behind it sat at 0%: the convertor thread asleep, both hardware codecs
   still allocated. Plugged in, the same video converted cleanly twice,
   locked or not, because the phone never attempts to suspend while
   connected to a host. What settled it was history that outlives
   logcat's main buffer (minutes): `logcat -b events` (power button,
   `wm_pause_activity ... sleep`, `device_idle`) and
   `dumpsys batterystats --history`, where `-running` and
   `wake_reason=... Abort: Pending Wakeup Sources` are suspend attempts.
   The output's last write (`stat -c %y`, to the nanosecond) came 485 ms
   after one. Upstream converts with no wake lock; `4081db1f` holds one.
   When a background task dies only on battery, look there first.
0n. **No run had a Gradle cache, and Maven Central throttles shared
   runners.** `setup-gradle` saves its cache only from the default branch
   unless told otherwise, and every run is on `patches`, so each one fetched
   every dependency. On 2026-12-08 full build 48030733124, then a validate,
   died configuring `buildSrc` on HTTP 429 Too Many Requests from
   repo.maven.apache.org (Kotlin 2.0.20), while two compiles an hour earlier
   had got through: the throttling follows the runner's shared IP.
   `9ec10663` sets `cache-read-only: false`. Keys end in the commit, and a run
   that restores its own commit's key exactly saves nothing - so a run that
   fails partway leaves its commit stuck with a partial cache. After a 429,
   push a new commit, then warm the cache with a compile before a build.
   There is no `verification-metadata.xml`: a mirror for Maven Central would
   be trusted unchecked, which is the user's call, not a quick fix.

1. **A dependency you remove may be supplying something unrelated.** Dropping
   `androidx.mediarouter` with Chromecast took `androidx.media` with it, which
   supplies `MediaSessionCompat` — lock screen controls, PiP, Android Auto and
   vendored ExoPlayer's mediasession extension. The errors pointed 30 lines deep
   into a vendored file with no hint that Chromecast caused it. `appcompat` then
   broke the same way, *two commits later*, because it arrived via mediarouter
   **and** the ML Kit libraries, so removing one left the other propping it up.
   `play-services-auth` also supplied a **drawable resource**
   (`googleg_standard_color_18`). **Before removing a dependency, list what the
   tree imports that it might be the only source of.** The desktop side's dav1d
   note is the same lesson.

2. **`MediaController.java` contains a NUL byte**, so git classifies it as
   *binary* and does not apply `core.autocrlf=input` to it. Python's
   `write_text` emits CRLF on Windows, so a 9-line edit committed as a
   **13,946-line diff**. Write that file with explicit LF (`open(p,"wb")`), and
   check `git show --stat` before pushing. Every other file is normalised, so
   git's CRLF warnings elsewhere are harmless. Count CR bytes with Python
   (`open(p,"rb").read().count(b"\r")`), not grep: Git Bash's
   `grep -a -c $'\r'` reported 6,768 for this file when it had none.

3. **The APK verification check was lying.** It grepped the *zip listing* for
   `com/google/android/gms`, which reports a clean zero even on unmodified
   upstream — compiled classes are not zip entries, they live inside
   `classes*.dex`. It now greps the dex bytes, whose string tables carry the type
   descriptors. Note `zxing`, `gson` and `guava` legitimately appear under
   `com/google/`; they are offline libraries and were kept deliberately.

4. **Brace-matched deletions swallow adjacent statements.** Cutting the Play
   repricing out of `getPremiumGiftCodeOptions` also took the loop that filled
   the result list — syntactically valid, silently returning **no gift options**.
   The compiler cannot catch this class of mistake. Read the result back.

5. **Gut to an immediate answer, not to a failure.** Several Google paths retry:
   ML Kit's failure handler reschedules every two seconds while it believes a
   module is downloading, which without Play Services never resolves. Return the
   "unavailable" answer directly instead of letting it fail.

6. **Requests carry tokens the native layer waits on.** Play Integrity, the
   captcha and the billing flows all hand a request token to native code.
   Dropping one silently leaves that request hanging, so each must *answer* with
   a failure string upstream already sends. This is the same shape as the
   desktop side's MTProto warning.

7. **Preserve resource release when gutting.** `PhotoViewer`'s face check had a
   not-operational branch that releases the bitmap; skipping it would leak a
   full-size bitmap per image viewed.

8. **`MSYS_NO_PATHCONV=1`** is needed for `openssl -subj "/CN=..."` in Git Bash,
   or the leading slash is converted to a Windows path and the command fails.
   Do not suppress stderr while doing one-shot crypto — the first keystore
   silently was not created.

9. **Forcing a getter is a probe, not the finished job.** Upstream almost always
   already ships an "unavailable" branch — for regions where Premium cannot be
   sold, or devices without Play Services — and making that the live one is the
   cheapest way to see what a removal touches while keeping local state
   coherent. `premiumFeaturesBlocked()`, `premiumPurchaseBlocked()` and
   `starsPurchaseAvailable()` between them neutralised the premium economy across
   ~90 call sites *and* the gold star and badge gradients that the desktop side
   needed a separate edit for.

   But the intended end state is **deletion**, not a guard with dead code behind
   it. Everything currently sitting at the probe stage is listed under
   "Remaining work" below and should be finished that way.

9b. **A range cut needs a unique anchor and a size cap.** Cutting from a
    signature to the next one is the fastest way to remove a method, and it
    reached past its target three times on 2026-09-22. Once because the
    closing anchor matched later than intended, taking `isInScheduleMode`
    out of `RichEditor` with `openLocationPicker`. Once because two loose
    methods sat *between* the nested classes being moved out of `GiftSheet`,
    so they travelled with them. And once, worst, because the opening anchor
    was not unique: `if (visibleReaction != null && visibleReaction.isStar)`
    appears twice in `ChatActivity`, sixty lines apart, and the cut started
    at the wrong one and swallowed **681 lines** - `closeMenu`,
    `createEmptyView` and `selectReaction` among them. Nothing about the
    result looked wrong; the reported line count did.

    So: assert the opening anchor appears exactly once, assert how many
    lines the cut may span, and read the count the script prints. All three
    were caught that way in the end, the third only after it had been
    applied and had to be reverted.

10. **What survives a removal is the reference nowhere near it.** Every
    compile failure on 2026-09-22 was the same shape: the feature's own code
    came out cleanly, and what broke the build was a mention of it somewhere
    structurally unrelated - `DialogsActivity` nulling the auctions panel in
    its destroy path and registering its theme colours, `hideHints` hiding
    the birthday hint, the gift sheet detaching the craft picker in
    `dismiss()`, `PendingPaidReactions` holding the overlay it hid on
    cancel, a `runLinkRequest` call site passing `null, null` where the
    others passed the variables, and a second caller of a constructor whose
    signature had just lost two arguments. Grepping the feature's own names
    finds none of these. Grep for the *field* and the *type* as well, and
    expect the compile to find one or two anyway.

10c. **Large scripted removals fail in the same few ways.** Each of these cost a
    failed compile on 2026-09-21; check them *before* dispatching:
    - deleting a public member: grep its callers across the tree, not the file
      (`removeFromSponsored` had seven outside `ChatActivity`);
    - de-nesting `Outer.Inner` to a top-level class: the declaring file's own
      bare `Inner` uses are invisible to a repoint of `Outer.Inner` (bit twice);
    - unwrapping a dead `if` also removes the scope it gave its locals, and one
      collided with a same-named local further down the method (again on
      2026-09-24, `12d1c2c3`; the scratch `unwrap` helper now refuses a
      clash);
    - deleting a class breaks imports of it that were already unused, which
      no diff-based check sees (`a1bf6591`) - `check_dangling_imports.py`;
    - a symbol sweep finds a missing import, never a wrong one (androidx vs
      zxing `MathUtils`);
    - any brace-balance check must blank strings before comments, or
      `"tg://..."` loses everything after `//`; compare to `HEAD`, never trust
      the absolute count;
    - cut by exact text with asserted match counts, not by line numbers - a
      line-number cut shifted and overwrote the one field it meant to keep.

11. **"Constant false" is a proof, not a guess.** The ad removal was safe to do
    mechanically only because `isSponsored()` was *proven* constant: nothing
    left in the tree wrote `MessageObject.sponsoredId` (the one other write was
    `ReportBottomSheet`'s own field of that name). Before simplifying every
    `x.isFoo()` to false, find every writer of what it reads.

12. **Before deleting a variable, grep every reader of it - in the whole
    method, not the lines you are looking at.** Twice on 2026-09-22 a compile
    failed on a name removed with its obvious use: `ShareDialogCell`'s online
    dot also scaled itself by the price badge's `priceT`, and the attach
    menu's `paidUser` also hid the quick replies button sixty lines lower.
    Twice more on 2026-09-24, both fields: `SlowModeBtn.isPremiumMode` and
    `StarGiftSheet.onlyWearInfo`. `check_swallowed.py` sees methods only, so
    a field is still a grep.

13. **Removing a parameter from a widely called method is a script job, and
    the script must match by name *and* arity.** The price parameter sat on
    ~25 methods with ~350 call sites in 48 files. What worked (2026-09-21): a
    small Java-aware parser that collects every declaration carrying the
    parameter across the tree, refuses any name/arity also declared without
    it, then removes the argument at that index from every call, logging each
    removed expression for review. Generic names (`send`, `onSend`,
    `sendMedia`) collide with unrelated methods; the arity check is what stops
    a paid-live-comment `send(text, stars)` being edited by mistake. Remember
    lambdas implementing an interface (`(a, b, payStars) ->`) - a declaration
    scan does not see them. The scripts lived in the session scratchpad and
    are gone; the approach is what matters.

14. **Inlining a callback is only safe once its body cannot `return`.** A
    `return` inside `x -> { ... }` leaves the lambda; pasted inline it leaves
    the enclosing method. Check each body - a `return` inside a *nested*
    `Runnable` is fine - and watch for locals that now share a scope with the
    enclosing block.

15. **Windows PowerShell 5.1 mangles quoting for native commands.** A commit
    message piped with `git commit -F -` from a here-string lost its quotes
    and arrived as pathspecs, and `python -c` scripts containing `"` broke the
    same way. Write the message or script to a file in the scratchpad and pass
    the path - and don't rewrite that file with `Set-Content -Encoding utf8`,
    which adds a BOM that git keeps as the subject's first character
    (`48e6a10d`). Also: `Select-String` with a backtracking regex over the whole
    tree ran past two minutes; use the Grep tool (ripgrep).
16. **This WebRTC builds as C++17; desktop's tg_owt builds as C++20.** A
    patch ported from tg_owt can apply exactly and still not compile here:
    the eMudhra distrust backport used `std::span`, and full build
    48269567945 failed in `rtc_base` (fixed with `rtc::ArrayView`,
    `31db72797`). Before a build, scan a port's added lines for C++20 -
    `std::span`, `starts_with`, `.contains(`, `<=>`, `std::ranges`,
    `consteval` - and check every name it uses exists in this tree;
    `compile` cannot see any of it.
17. **Asking Android whether an app takes an intent answers "none" for apps
    the manifest does not name.** Since Android 11, an app targeting it sees
    only the packages its manifest's `<queries>` covers, and ours has no
    `<queries>` at all. `openLocationExternally` checked
    `intent.resolveActivity()` before opening a `geo:` link, so from
    `3efe86b43` (2026-09-10) to `363ed9f1b` (2026-12-13) every received
    location most likely ended in "no maps app installed" with one
    installed - nobody tried it. `startActivity` is not filtered: launch,
    and treat only `ActivityNotFoundException` as "none". Listing apps
    (`queryIntentActivities`, step 3's chooser) does need a `<queries>`
    entry for the intent.

---

## Architecture

**Push.** No FCM. A provider reporting `hasServices() == false` makes upstream
register a null token, and notifications then arrive over the MTProto push
connection. `NotificationsService` is a real foreground service to keep the
process alive — registered as **`specialUse`** on API 34+, because Android 15
caps a `dataSync` foreground service at six hours a day, which for a service
whose whole job is staying connected would stop notifications partway through
every day. Android 8+ requires a permanently visible notification; it is posted
silently on an `IMPORTANCE_MIN` channel. Both keep-alive settings default on.
`AppStartReceiver` was registered for `org.telegram.start` but only ever acted on
`ACTION_BOOT_COMPLETED`, so the restart broadcast did nothing — harmless
upstream, load-bearing here.

**Ghost mode.** One switch, default on, stored in `mainconfig` via
`getGlobalMainSettings` (not `SharedConfig.saveConfig`, which is the
`userconfing` security block). It replaces the **Contacts tab**: a toggle, not a
destination, so it has a tab index but no pager position (`POSITION_NONE`) and is
skipped in the selection and gesture loops. Suppresses typing/activity
(`sendTyping` → false), online presence (only the `updateStatus` condition, so
the offline branch still latches and the rest of `updateTimerProc` runs), and
story views (**after** `seenStories`/`saveCache`, or stories stay unread
locally). Server-side: Last Seen → Nobody and `hide_read_marks`, once per
account and on every explicit enable, never reversed. Last Seen keeps its
"Always share with" list (`d84b8ddb`, the user's choice, as on desktop): the
rules are read fresh with `getPrivacy` and sent back as
`PrivacyControlActivity` saves Nobody, "Never share with" left out as
meaningless there. Before that a bare `DisallowAll` wiped both lists -
**`setPrivacy` replaces the whole rule set**;
`setGlobalPrivacySettings` replaces the whole object so the current settings are
read back first or the archive settings get reset.

**Read receipts are deliberately NOT suppressed** — see the desktop notes. It is
architectural, not a bug. Do not re-attempt.

**Ads: none, and no code for them.** Three surfaces, not one, all deleted
rather than guarded: `getSponsoredMessages` (in-chat), `VideoAds` (video player,
2026-09-20) and `contacts.getSponsoredPeers` (above global search results). The
chat's ad placement is gone from `processNewMessages` (`findAdPlace`, the
not-yet-placed queue, pasting messages under ads, `skipSponsored` on both
scroll-to-last methods), as are the viewer's ad subsystem, the cell's ad
rendering and two-part side button, the ad menus, the report sheet's ad mode,
and finally `MessageObject`'s ten `sponsored*` fields and `isSponsored()`
itself - so the compiler guarantees nothing is left asking. `BotAdView`,
`SearchAdsInfoBottomSheet` and `SponsoredMessageInfoView` are deleted. What
still *mentions* ads is not about showing them to you: Premium's "no ads" row
and the ad-revenue explainer it opens (`RevenueSharingAdsInfoBottomSheet`),
both going with the Premium removal. The channel owner's "switch off ads for
subscribers" toggle went with channel earnings on 2026-09-23.

**Updater.** Ours, reading this repository's releases: `LoogriGramUpdate` asks
`api.github.com` which release is newest, compares its tag with
`BuildConfig.LOOGRIGRAM_TAG` (CI stamps the short sha; a hand build carries
`dev` and never updates), downloads the APK, checks its size and zip magic,
and hands it to the system installer. The request is anonymous and is the only
outbound traffic here that does not go to Telegram. **Android never installs
silently** - the system installer always asks, and wants this app allowed to
install unknown apps the first time. The UI is a sixth tab after the profile,
present only when there is something to say: "Update?", then the percentage,
then "Install"; refusing leaves the tab to tap later, and an update downloaded
but not installed is offered again once per run. `LaunchActivity.checkAppUpdate`
keeps its name and its callers (it runs on every `onResume`) and drives this
now.

When it asks: the first check of every run always goes out, later resumes at
most once an hour, and only a real answer from GitHub restarts that clock - a
failed request leaves the next resume free to retry. Until 2026-09-21 it was
once a day, counted from any attempt, and that is why `ge9a33bc2` never
appeared on the phone: the installed build had checked that morning, before
the release existed. There is also a manual check, the "Check for updates" row
after Language in Settings (subtitled with the build's tag): a
newer build found that way re-opens the download prompt even if it was refused
before; otherwise a bulletin says up to date or GitHub unreachable. The only
earlier manual way was item 9 of upstream's hidden debug menu.

**Every other "Update" runs that same check** since 2026-12-23 (`4e12cb441`,
the user's call for both clients): `AlertsCreator.checkForUpdates`, which the
row calls too. That is the update alert's "Update app"
(`AlertsCreator.showUpdateAppAlert`, the root for Passport's
`APP_VERSION_OUTDATED`, a two-step password this version can't handle -
login, Privacy and Security, the two-step settings, the 2sv link - and a link
`help.getDeepLinkInfo` says needs a newer app), and the Update buttons on a
message or a part of one this version can't show, in chats and the admin log.
They opened this repository's page (`BuildVars.PLAYSTORE_APP_URL`, upstream
Telegram's Play Store listing; deleted). Telegram's blocking update screen
went in `4e12cb441` too; what is left of Telegram's updater is in "Remaining
work".

**The answer goes to the screen the check ran on** (`dd90b46d5`, 2026-12-23,
the user's call; Android only - desktop downloads without asking, logged in
or not). In `LaunchActivity` with the main screen open, a newer build is the
update tab's, which re-opens its download prompt. Anywhere else - the login
screens, with no account and so no tab (until then a build found there was
offered only after login), another app's Passport request
(`ExternalActionActivity`) and the login inside it, a chat bubble - it is
offered there in dialogs, the tab's steps: the tab's question with the
version, Download running `LoogriGramUpdate.startDownload` with its progress
in a dialog (Back hides it; the download goes on), then the tab's Install
question, `LoogriGramUpdate.install`. A failed download says so and offers
itself again; one already running or done is picked up at that step. The two
questions are `AlertsCreator.askToDownloadUpdate` and `askToInstallUpdate`,
which the tab asks too; a build offered in a dialog is marked asked, so a tab
opening later keeps it on offer without asking again. "Up to date" and
"unreachable" are bulletins, on the screen that asked or `LaunchActivity`'s
current one. Anywhere else a toast says what the check found, needing no
screen: an alert outside `LaunchActivity`, and Passport's
`APP_VERSION_OUTDATED` from another app, whose screen closes with the alert
and which had nothing said at all (`ee6afee8f`) - a newer build there is "A
newer build is available (...). Open LoogriGram to update.", the main screen
then asking, since a manual check clears a refused prompt.

Testing it needs two builds: the one that publishes a release also installs as
that tag, so it sees itself as current.

**Money messages are held, not shown.** `LoogriGramHidden` lists the TL types -
invoices, paid media, giveaways, payments, gift codes, Stars gifts and
transfers, boosts, suggested-post payments - and `MessageObject.setType` gives
them `contentType = -1, type = -1`, which is **upstream's own state for a
message that exists and is never drawn** (it uses it for a cleared history), so
nothing downstream had to learn a new case. The message is still parsed and
counted, because the read position only moves past messages we hold; dropping
one leaves an unread badge that scrolling cannot clear. `setType` also clears
the text `updateMessageText` produced a line earlier, `generateCaption` (which
runs after) refuses to put a caption back, and notifications skip these in the
loop that already drops handled conference calls.

A held message never becomes the dialog's last message either (2026-09-21), so
a gift does not lift the chat to the top with a blank preview. Two halves, kept
in step: `MessagesStorage.putMessagesInternal` puts null into the per-dialog
map, which is upstream's own "move the counts, keep `last_mid` and the date"
(the key is registered, not skipped, or the unread count never reaches the
database; `last_mid_group` is read back and rebound so an album preview
survives; a topic gets an `onlyCounters` update), and
`MessagesController.updateInterfaceWithMessages` tracks the held message apart
from `lastMessage`. A chat with no row yet is still created from the held
message - an empty preview beats a row pointing at message 0. Not covered, as
on desktop: a dialog list fetched from the server has one message per chat, so
a held one there shows blank until the next message.

**Phone contacts: none.** Not reduced, gone. No `READ_CONTACTS`,
`WRITE_CONTACTS`, `GET_ACCOUNTS`, `MANAGE_ACCOUNTS`, `AUTHENTICATE_ACCOUNTS`
or sync-settings permissions, no account authenticator, no sync adapter, no
cached phonebook (its two database tables are not created), no address book
tab in the attach menu, no invite screens, no `ContactsController.Contact`
type. Uploading every number in the address book to find out which of them had
accounts was the largest thing this app said about people who never installed
it.

**Telegram contacts: none either** (2026-12-06/07, the user's request:
"remove add contact button from profiles (and all contacts stuff from
everywhere else)"; commits "No contacts, step 1" to "step 12"). The
decisions, all the user's:

- *Old contacts:* one **Delete All Contacts** row in Privacy and Security.
  `ContactsController.deleteAllContacts` sends `contacts.resetSaved`, then
  asks `contacts.getContacts` and deletes everyone it lists - nothing is
  kept locally to work from. Nothing else stays: no Add or Edit Contact,
  notes, Share Contact, contact list, sections, statuses, `contacts` table
  (an older database keeps it, unread) or `contactsDidLoad`.
- *My Contacts:* privacy rules offer Everybody/Nobody plus exceptions; a
  stored My Contacts reads as Nobody (`PrivacyControlActivity.showsNobody()`)
  and goes back to the server unchanged until edited. "Who can find me by
  number" is Everybody/Nobody, Nobody being the server's `allowContacts`.
  Folders have one "Private chats" type, `DIALOG_FILTER_FLAG_PRIVATE` =
  contacts | non-contacts. Auto-download's contacts slot mirrors private
  chats (`DownloadController.dropContacts`). Reaction notifications are one
  switch, a stored My Contacts reading as off. The bio and birthday hints
  follow the privacy screen.
- *Pickers* (new group, add members, call invites, block, privacy
  exceptions, new message): the people we have private chats with, newest
  first, plus search - `MessagesController.getPrivateChatUsers()`, leaving
  out deleted, service, Replies and Verify accounts and keeping bots.
- *Cards:* a received contact card shows its fields (tap to call, mail or
  open, hold to copy) and its Message button; it can't be saved to the
  phone or sent on, and a .vcf shared into the app goes as a file. A bot
  asking for our number still gets it (`ChatActivity.shareMyContact`).

Kept on purpose: the QR code's temporary profile link
(`contacts.exportContactToken`) and opening one (`importContactToken`),
which resolve a user and add nobody; the Shortcuts widget and "Suggest
Frequent Contacts", both top peers; received "joined Telegram" messages;
and the server's contact flag where it is data rather than a feature - a
name update for someone still a contact server-side is skipped, as the
server keeps their saved name, and history import needs a mutual contact,
a server rule.

**Location.** On request only since 2026-12-13 (Status row; the plan is under
"Location, on request" in Remaining work), and LoogriGram's own OpenStreetMap
map is back since 2026-12-13/14 (step 2 there): what follows about the map
screens being deleted is history. Until then it could not geolocate:
every location permission was gone from all six manifests (`3efe86b43`), and
what follows is that state's record.
`ACCESS_MEDIA_LOCATION` went too — that one exposes photo EXIF coordinates.
Received locations open in any maps app via a `geo:` intent - from a message,
a poll answer, shared media, the admin log, a group's address, a business
address and a story's location sticker, each handing the point over directly
with a "no maps app installed" bulletin when nothing answers. **The map
screens are deleted** (2026-09-22, 8,408 lines): `LocationActivity`,
`ChatAttachAlertLocationLayout`, their adapters and cells,
`SharingLocationsAlert`, `IMapsProvider` and the provider hook in
`ApplicationLoader`, plus `isMapsInstalled`, which had been answering false to
keep them shut. Picking a location is gone with them: the attach menu's
Location layout, a story's location sticker, an article's map block and the
`/map` command, a business address's "set it on a map", a group's location,
and the live-location bar and its deep links, none of which could work anyway
without a location permission. The weather sticker went too - it fetches your
coordinates to look up the forecast, so without the permission its button
spun and did nothing. What still renders: a weather or location sticker
someone else placed, a map block in an article you are reading, and the
server-rendered map image of a business address.

**Gifts: received, never traded** (2026-09-22). **Receiving must keep
working**, which is why `ui/Stars` and `ui/Gifts` come apart file by file
rather than as a block, and why the pattern for a mixed file is to extract
the display half first and then delete the rest. `GiftSheet` was the model
case: two thirds of it was display - the gift card, ribbon, cell and tabs
that `ChatActionCell` draws a received gift with, `ItemOptions` scrims, and
`PeerColorActivity` picks profile collectibles from - so those moved out
unchanged as **`GiftViews`** (2,080 lines, 73 references repointed) and the
sheet itself went.

Deleted with it: every way to send a gift (a channel's Gift button, "Send
gift to X" on a message, the profile's Gift action and menu item, the two
birthday prompts, the compose bar's gift button - all of which sat behind
`premiumPurchaseBlocked()` and had been unreachable since the premium economy
was neutralised); the gift auctions, five sheets and a hint panel and
`SendGiftSheet` with them; listing a gift for sale, changing its price and
buying a listed one; the bot and channel earnings screen; and crafting,
which reads like tidying what you own but chooses the other gifts from
`ResaleGiftsList(...).forCraft()` - gifts **for sale, sorted by price** - so
it is buying, and took `GiftAuctionController` and `StarGiftPreviewSheet`
with it.

The buy-a-collectible tab, `ResaleGiftsFragment`, `ResaleBuyTransferAlert`
and gift transfers followed on 2026-09-23, and wearing a collectible on
2026-09-24 - it sets the gift as your emoji status, which needs Premium.
`StarGiftSheet` itself stays - it is how a gift someone was given is shown.

**Helpers freed from money screens** (2026-09-20/21), so the screens can go
without taking ordinary rendering with them: `messenger.StarsFormat` (the
Stars/TON/diamond span and number formatters, 218 call sites), `CurrencyFormat`,
`ui.Components.Particles` (sparkle effect), `StarGiftPatterns`,
`SuperRipple`/`ISuperRipple`/`SuperRippleFallback`, `FeatureRow` (was
`ExplainStarsSheet.FeatureCell`), `FeatureIconCell` (was
`AffiliateProgramFragment.FeatureCell`), `ColorfulTextCell`, and
`AndroidUtilities.percents` / `replaceUnderstood`. Two were renamed on the way
out because four classes already declare a nested `FeatureCell`.

**Paid messages: locked, never paid, never priced** (2026-09-21/22, as
desktop). A user who charges Stars per message is treated like one who only
accepts Premium senders. `DialogObject.isPremiumBlocked` answers true for both
requirements, so every cell that draws the Premium padlock draws it for them
too, and the chat shows the `LoogriGramPaidMessagesLocked` line (*"%1 only
accepts paid messages, which LoogriGram doesn't send."*) in place of the
compose field (`ChatActivity.updateBottomOverlay`). The five "tapped a
padlocked row" toasts share `DialogObject.getLockedText`, which keeps the
Premium wording for the Premium case. A server refusal
(`ALLOW_PAYMENT_REQUIRED_*`) is handled once, in `AlertsCreator.processError`,
which every send path already calls: `MessagesController.lockPaymentRequired`
marks the user and refetches full info. That deliberately does *not* go into
`cachedIsUserContactBlocked`, which outranks full info and would keep them
locked for the session after they stopped charging.

**Groups that charge are not locked**, also as desktop: they open and read
normally, a send goes out unpaid, the server refuses, and the toast says why.
`ChatObject.getRequirementToContact` was deleted for this - it would have made
such a group padlocked in search, and tapping it would toast instead of open.

Nothing pays: the price is gone from every send method, delegate and lambda
(`payStars`, and `stars` where it meant the same), from `SendMessageParams`,
from the wire (`allow_paid_stars`, outgoing `paid_message_stars`), and with it
AlertsCreator's pay-to-send confirmations, StarsController's undo toast and
send queue, and the `BALANCE_TOO_LOW` buy-Stars sheet. Nothing shows a price
where you write: row badges, the share screens' totals, the compose hints,
the attach-menu and photo-viewer send buttons, story replies, and the old/new
price stored on a failed message (`MessageCustomParamsHelper` still *skips*
flags 64/128 when reading, for rows an older build wrote). Features upstream
switched off in a chat with a price - scheduling, the schedule hint - are on.

Nothing where you write reads a price any more: `SendButton`'s price pill
and `ChatActivityEnterView.getStarsPrice` went with paid live comments, and
`SendGiftSheet` and `GiftOfferSheet` with gift sending (2026-09-22). What is
left is display: `ChatMessageCell.getStarsPrice` still draws the Stars
someone else paid to send a message in a group (see "Remaining work").

**Payments: nothing opens a form, nothing earns** (2026-09-23, as desktop).
Every way into paying a bot or a merchant is gone: `StarsController`'s
`openPaymentForm`, `PaymentFormActivity` from a Pay button or a link, and
the receipts afterwards. A mini app asking for an invoice is answered
"failed", the status it already handles for a form that could not be
fetched, so it is never left waiting; invoice links get the unsupported-link
answer, as `tg:stars_topup` did. A number whose login SMS costs money gets
one alert and the phone page stays editable. A channel link with a Stars
subscription gets the same kind of alert; one already paid for rejoins
through the ordinary join. Earning went too: affiliate programs, the
referrer a `?ref=` link named (no longer extracted or sent), channel
earnings with their charts' TON and Stars modes, and a link's subscription
price. `PaymentFormActivity` itself still stands, reached only from
`StarsController`'s `buy`, `buyGift` and `buyGiveaway`, and goes with the
wallet.

**Boosts: honoured for nobody, ours included** (2026-09-24, as desktop).
Boosts come from Premium, so a boost level changes nothing here. Every
level-locked admin option is deleted rather than padlocked: a channel's
auto-translate switch, channel and group Appearance (colours, profile
emoji, emoji status, wallpaper, a group's emoji pack - `ThemeChooser` was
extracted first, for the story recorder), and channel custom reactions -
channels get the standard editor, which never sends `paid_enabled`. A
group's restrictions apply as written even to members who boosted it, so
every "boost to send" offer is the plain restriction text now, and the
admin switch exempting boosters is gone. The booster badge, the Boost menu
items, Statistics' Boosts tab (Statistics is one page, shown only where
`can_view_stats`), the boost screens, giveaways, gift codes and every boost
type of `LimitReachedBottomSheet` are deleted. A boost link opens the chat
it names, a gift-code link is unsupported, and a channel story refused with
`BOOSTS_REQUIRED` gets a plain alert (`LoogriGramStoriesNeedBoosts`). What
another client set on the server - a channel's colours, a group's booster
exemption, a channel's paid reactions - is left as it is and still renders.
**Kept, as desktop kept it:** free voice transcription in a boosted group
(`groupTranscribeLevelMin`), which is not an admin option.

---

### The javac notes are not ours

Every build ends with javac's two summary notes - "uses or overrides a
deprecated API" and "uses unchecked or unsafe operations" - and they are the
last warnings in the log. They are not this fork's, and chasing them is a
trap worth refusing once, in writing.

A one-off `-Xlint:deprecation,unchecked` run (`dc7a5695`, reverted in
`e2cfe9dc`) counted **7,945** warnings behind them. 7,609 are in
`org/telegram/**`: the client's own source, which *is* ours to edit - there is
no other project to fork - but which we did not write. Of those, 4,393 are
calls to Android and JDK APIs that Google deprecated, and 3,053 are calls to
helpers Telegram deprecated itself and never finished migrating. The rest are
in code vendored into the tree: ExoPlayer, AndroidX RecyclerView, WebRTC, and
the `jlatexmath` module the second note names by file. **The fork's own three
files produce none**, and the seven that sat on lines this fork touched were
fixed in `f812b149`.

So the answer to "can we fix the warnings" is: ours are all fixed. Rewriting
7,609 upstream call sites would change no behaviour, would bury the
`LoogriGram:` comments that are this fork's only audit, and the Android half
(theming in `getDrawable`, layout defaults in `StaticLayout.Builder`) carries
visual risk no compile can catch.

## Survived, against expectation

Upstream had non-Google implementations sitting behind the Google ones:

- **QR scanning still works.** `CameraScanActivity` kept a complete **zxing**
  fallback; removing the Google branch promotes it to the only one. Scanning a QR
  to log in is unaffected.
- **Passport/ID scanning still works.** Only the driver-licence *barcode* path
  was Google's; `recognizeMRZ` beside it is Telegram's own pure-Java reader.

Genuinely lost: automatic mask placement (face detection positioned masks by
themselves — they can still be placed by hand), Chromecast, Wear OS, the sticker
cut-out, and auto-translate language detection.

---

## Remaining work

### Finish the removals properly

Several systems here were neutralised with a guard or reduced to an inert stub
rather than deleted, because a guard is cheap and safe on a four-minute compile
loop. That is **not** the intended end state — the target is a leaner tree with
no dead code. All of this is our code and upstream's structure is not a
boundary, so rewriting the callers is fair game, including extracting a helper
out of a class that is being deleted or changing how a message renders.
**The desktop fork has the same backlog; see its `LOOGRIGRAM.md`.**

In rough order of how much is left behind:

- **Done 2026-09-24/25:** the held money messages' drawing and the Stars
  wallet, both below in the record. Left over from them, gone since: the
  `didUpdatePremiumGiftStickers` observer, the Premium/TON gift sticker
  packs, `starsUsdSellRate1000`, and the TON config's last field, the
  explorer URL (2026-12-10); `MessageObject`'s `updateMessageText` no
  longer builds text for the held actions, and `setType` blanks what it
  still sets for a held message.
- **The Stars wallet** (done; kept for the record of what it was). `StarsIntroActivity` (4,618), `PaymentFormActivity`
  (4,835), `TONIntroActivity` (842), `BotStarsController` (277),
  `BalanceCloud`, `ExplainStarsSheet`, and the wallet half of
  `StarsController` (2,512 lines in all): the Stars deep link
  (`showStarsTopup`); buying Stars, gifting them and funding a giveaway
  (`buy`, `buyGift`, `buyGiveaway` - the last ways into
  `PaymentFormActivity`); paying for Premium or a gift with them
  (`buyPremiumGift`, `buyStarGift`); and the balance, transactions and
  subscriptions. Four `StarsNeededSheet` call sites remain, three in
  `StarsController` and one in `StarsIntroActivity` (keeping a
  subscription).

  **`StarsController` cannot simply go.** Its gift-list half - `GiftsList`,
  `GiftsCollections`, `IGiftsList`, `sortedGifts`, `getStarGiftPreview` -
  serves *receiving* gifts, which is untouched, and 27 files reference the
  class. It wants the treatment `CurrencyFormat` got out of `BillingController`:
  extract the list half first, then delete the wallet half around it. `MessageId`
  is a second, smaller case of the same thing - it is a (dialog, message) pair
  that merely lives in the class, and `MessagesController` keys its delivery
  reports on it.
- **Premium - done** (2026-10-01). The Premium screens (`51d67433`) and
  the forced getters (`c50dae98`) are gone; `UserConfig.isPremium()` is
  deleted and every caller takes the non-Premium path, others' Premium
  changes nothing drawn, limits are the free ones (`2531579c..ada551b5`,
  and `39686991`/`0667c778` for the featured-stickers flag). The user's two
  exceptions stand. Left on purpose: a bot's request-a-user-with/without-
  Premium filter (desktop keeps it; the server checks it),
  `TL_availableReaction.premium`, read only to leave Premium reactions out,
  and `BotVerifySheet` (desktop keeps its counterpart too: `verify_peers_box`
  and the profile's `fillBotVerifyAccounts`, checked 2026-10-04).
- **Parity with desktop - both ways now** (the rule at the top of this
  file). Desktop to Android: every item of desktop's checklist is done
  (Business, Stories, the article editor, AI compose, large emoji,
  suggestion popups, greeting stickers, nags and help, telemetry, defaults),
  and a commit-by-commit audit of all 233 desktop commits (2026-10-01) found
  13 more gaps, all closed in `0d90a619..090da946`: the read-time and
  last-seen trade, held paid-message notices and priced suggested posts,
  collectible chat themes, wallpapers and name colours, decorated profile
  backgrounds, collectible previews and links, Fragment collectibles, the
  group emoji-pack chooser, 56 strings, the README, and the profile Gifts
  tab with the gift data. Desktop's code removing *free* suggested posts was
  judged a desktop mistake and restored there (`12f173a996`, `f7bbe51779`).
  **Android to desktop** (2026-10-04): all 337 Android commits classified
  against desktop - 210 done there or absent, 91 notes/tooling/internal, 25
  Android-only, 4 differing by decision (the ghost toggle's place, a paid
  login code's alert, the updater's waiting download, the avatar maker's
  locks), and 7 missing, which came to four gaps, all mirrored on desktop the
  same day: Telegram's help links and the pre-login FAQ row (`d062a5d77c`,
  `c3041e5e96`), a verifier bot's note (`6adee333cb`), the updater's hourly
  re-check (`00e97cf4bb`), and the location picker with geolocation and
  venue search (`680eee9198`), all released on desktop since.
- **Stories - four stages, as desktop (2026-09-19), each a subagent with
  a full brief, reviewed here.** Desktop's decisions: story-carrying
  messages held, not dropped; a story reply keeps its text and loses the
  quote; story links open the peer; story previews are plain articles;
  admin story rights, `stories_muted` and the story-reaction notify
  setting are round-tripped unchanged; `updateStory`/`updateReadStories`
  ignored; bot previews gone for everyone (desktop has no bot-preview
  code); a mini app's share_to_story gets a "not supported" alert - since
  2026-12-23 a toast, "LoogriGram doesn't support stories." (`b52135e1a`,
  the user's call for both clients).
  Shared widgets in `ui/Stories/recorder/` stay in that package (moving
  them would churn ~100 imports and every rebase).
  1. **Posting - done** (`cdca4e1c..cf493c29`, ~44,500 lines).
  **All four stages done** (2026-09-28: stage 2 `7f098cd6..3d24fec0`,
  stage 3 `eea37f6f..19badd2d` + `a2692980`, stage 4 `599ffe0b..4e66e2f6`;
  the plan below is kept for the record).
  2. **Messages, links, statistics, settings** (was frozen mid-way on
     2026-09-27; the notes that follow were its plan). Left of it: notification settings - the Stories row
     and exceptions, NotificationsCustomSettingsActivity's stories screen,
     the story-reactions row, the per-chat stories switch, LinkManager's
     `notifications/stories` links; NotificationsSettingsActivity's
     reactions toggle also writes `EnableReactionsStories` and must stop.
     `stories_muted`, `stories_hide_sender` and the reaction settings are
     already read and sent back as the server had them; `stories_sound` is
     **not** - upstream sends the local `StoriesSound*` prefs (default
     NoSound), so the server's value must be read into them where the
     global settings load and update (which field holds it was being
     checked when work froze).
  3. **The viewer and every way into it**: StoryViewer, PeerStoriesView,
     SelfStoryViewsPage, StealthModeAlert, StoriesListPlaceProvider, live
     stories, the chat-list strip (DialogStoriesCell, DialogsActivity's
     stealth item), avatar rings, profile story tabs and albums, bot
     previews for everyone (BotPreviewsList too), story reporting, story
     push notifications (keys, channels, `TYPE_STORIES`), sending story
     replies and `replyStory` storage, hashtag story search in chats.
     Left for it by stage 1: our own stories' delete/archive/pin, the
     albums UI, the live-story end item, `isEditBotsPreview`,
     StoryPrivacyButton's always-false `animated`, the strip's self cell,
     SharedPhotoVideoCell2's privacy icons. By stage 2: the ChatActionCell
     branch in StoriesListPlaceProvider.
  4. **The data layer**: StoriesController (incl. `canPostStories`,
     `canEditStories`, album management, `fillMessagesWithStories`),
     StoriesStorage (its fill methods), the dead story link resolvers,
     story updates ignored, story state on peers, the story_drafts table
     and input media-area TL types, then the three forced Premium getters.
  Kept on purpose: `TYPE_STORY` (the file cache tags story files with
  it), the video pipeline's handling of story stickers and collages
  (VideoEditedInfo, TextureRenderer, MediaCodecVideoConvertor - nothing
  sets them now), TimelineView's audio/round/collage tracks (trim not
  clean yet), the debug menu's dual-camera slot left null so later
  indices hold.
- **Smaller leftovers - done** (2026-10-01, `0af7f619..83c5583d`): held
  messages build no text, the Premium/TON gift packs, the Stars/TON rate
  config, a paid group message's price, paid suggested-post branches, the
  price of writing to someone, the channel wallpaper modes, `venueSearchBot`.
  Kept: the two `if (true)` guards (upstream's own, blamed to `9f8c35d1`),
  and the story-sticker and collage fields of the video pipeline
  (VideoEditedInfo, TextureRenderer, MediaCodecVideoConvertor) - some are
  still read back from stored strings, the rest would need a shader and
  audio-mixing rewrite tested on a device.
- **The javac notes are not ours.** A one-off `-Xlint` run measured 7,945
  warnings behind javac's two summary notes. 7,609 are in
  `org/telegram/**` - the client's own source, which is ours to edit but not
  ours to blame: 4,393 are calls to Android and JDK APIs Google deprecated
  (`Resources.getDrawable` 590, `View.setBackgroundDrawable` 323, the
  `StaticLayout` constructor 260, `Canvas.saveLayerAlpha` 223, `Camera`,
  `AsyncTask`), and 3,053 are calls to helpers **Telegram itself** deprecated
  and never finished migrating (`LocaleController.getString(String,int)` 840,
  `formatString` 730, `AndroidUtilities.statusBarHeight` 556, `UndoView` 295).
  About 336 more are in vendored ExoPlayer, AndroidX and WebRTC, and the
  `jlatexmath` note comes from a vendored library module. **The fork's own
  three files produce zero**, and the seven on lines this fork touched were
  fixed in `f812b149`. Leave the rest: rewriting 7,609 upstream call sites
  changes no behaviour, buries the `LoogriGram:` diff that is this fork's only
  audit, and the Android half carries real visual risk. The only safe subset,
  if the number ever matters, is the two `LocaleController` helpers - 1,570 of
  them, a pure rename with both sides in our tree.
- **Done on 2026-09-20, for the record:** `ObjectDetectionEmojis` deleted,
  `CaptchaController` folded into its one caller, `BillingController`'s currency
  half extracted as `CurrencyFormat` (61 call sites) with `BillingUtilities`
  deleted.
- **Done on 2026-09-21, for the record** (21 commits, `0031a094..e9a33bc2`):
  the chat-list fix for held money messages; every money-screen helper freed
  (above); the Settings and profile money rows, bot and channel revenue rows,
  the affiliate rows, and the money deep links in `LinkManager` and
  `LaunchActivity` deleted; `ProfilePremiumCell` deleted; all three ad surfaces
  deleted down to `MessageObject`'s fields. 5,135 lines deleted, about 3,250 net.
- **Done on 2026-09-21/22, for the record** (`3935357b..f2f12360`): paid
  messages locked (`3935357b`), never paid (`1618bebd`, ~1,700 lines),
  `onSend`'s `showToast` dropped (`f20af361`), prices gone from rows, share
  screens and the compose field (`80e73326`..`60ef620c`), the refused-price
  fields (`8f352db4`); the updater's start-up check and Settings row
  (`a1d5345d`); every build warning but AAPT's (`d6b0890c`, `f2f12360`).
- **Done on 2026-09-22, for the record** (22 commits, `77673c28..af5d70a5`,
  26,440 lines net): both AAPT warning sets; paid live comments, in both
  directions, and the send button's price pill; paid media; gift offers; the
  whole Location subsystem, 8,408 lines, and the weather sticker with it -
  it asks the phone where you are to look the forecast up, and could not
  work without the permission this build never requests; gift sending and
  `GiftSheet`, whose display half was extracted first as `GiftViews`; gift
  auctions, taking `SendGiftSheet`; selling, pricing and buying a listed
  gift; the bot and channel earnings screen; paid reactions; and crafting,
  which took `GiftAuctionController` and `StarGiftPreviewSheet` with it.

  Two repairs on the way, both from a crash the night before: nine source
  files had been truncated to zero bytes (`ChatActivity.java` among them),
  restored from `HEAD`, and four loose git objects were empty, refetched
  from GitHub's API and checked against their SHAs. `git fsck` is clean
  apart from one unreachable commit left by the original shallow fetch of
  upstream.

- **Done on 2026-09-23, for the record** (13 commits, `8197b9f4..1ec92ae0`,
  about 6,900 lines net): the buy-a-collectible tab and with it
  `ResaleGiftsFragment` and `GiftViews.Tabs`; `ResaleBuyTransferAlert`,
  `PaymentFormState` and `StarsController`'s resale form and purchase; the
  paid-reaction bookkeeping and then the drawing of one that arrives, which
  took the reaction row's whole overlay pass, the picker's star and seven
  lottie and drawable resources; priced suggested posts, down to
  `MessageSuggestionParams.amount` and `StarsController.isEnoughAmount`; gift
  transfers and the TON export, taking `UserSelectorBottomSheet`'s
  `TYPE_TRANSFER`; paying to erase a gift's provenance; paying to upgrade a
  gift, keeping the case the sender paid for; converting a gift back into
  Stars; staked dice, including `StakedDiceSheet` and the won/lost banner; the
  pay-to-search button; and the keep-your-paid-subscriptions hint.

  One repair on the way, and it is trap 0d: the transfer cut swallowed
  `presentFragment` and both `getInputStarGift` forms, and four compiles were
  misread as green before anyone noticed. `loogrigram-tools/check_swallowed.py`
  exists because of it.

- **Done on 2026-09-23/24, for the record** (31 commits, `48e6a10d..a63e5697`,
  about 28,400 lines net): affiliate programs, and the referrer a link named;
  channel earnings; the login fee; every payment form; Stars subscriptions,
  both halves; the staked dice's error path; the Play install referrer and
  the chat list's "Recently viewed" section it fed; Chromecast's four stubs,
  and the Cast items they had kept alive in both players - the music
  player's called action 7, "remove from profile"; and boosts, entirely (see
  "Boosts" above), with Wear. Two checkers: `check_dangling_imports.py`, and
  `check_swallowed.py` reading the working tree when given a bare revision.

  Two repairs on the way. `ad610a75` fixed the crash on opening any
  collectible gift that is in the published `g1ec92ae0` (trap 0e). And a
  second power cut left a corrupt index, three truncated objects and four
  NUL-filled source files that `git status` did not show (trap 0f).

- **Done on 2026-09-24/25, for the record** (14 commits, `ec7c9d55`..`b5cf00ef`,
  about 18,400 lines net): the updater lets a newer release replace a
  waiting download; reposting a collectible to a story; ChatActionCell's
  cards for the held gift messages (with StarGiftUniqueActionLayout and
  SuggestBirthdayActionLayout); ChatMessageCell's invoice card; paid media
  and GroupMedia; the eight message types nothing can have; the
  extended-media checks; boost, gift-code and auction link previews as
  plain pages; the gift sheet's market value; GiftCell's Premium tier; the
  Stars and TON wallet (13,410 lines); LimitPreviewView's dark gradient;
  nine dead Stars settings; and StarsController renamed GiftsController,
  with MessageId in messenger. Full build `f2478ebb` covers the first
  eight; every commit compiles (last: `b5cf00ef`, run 36068062946).

- **Done on 2026-09-25/26, for the record** (31 commits,
  `cf3005e1..b81ce49d`, about 7,860 lines net; full build `b81ce49d`
  pending): the Premium pass through every getter site outside Stories -
  the caption-limit promo (which still showed in a channel's photo
  viewer), story-caption formatting's padlock, the download-speed promo
  with its native report, transcription's upsell (the free trial stays,
  with desktop's wording), reaction padlocks, the limit sheets' way past
  the limit, the chat list's Premium hints, the Premium-only Settings
  rows, the profile's Premium bits. Then live offers no getter guarded:
  dragging All Chats, the archive switch, more accounts, the schedule
  Repeat row, the bot limit, the summary limit, Unlock Similar, the
  Posts tab. Then whole features: Saved Messages tags (deleted with
  their drawing and Saved Messages' reactions, as desktop), to-do lists,
  the wallpaper "for both" button, folder tags, send-as identities,
  message effects, the avatar constructor, two Premium links, and custom
  emoji and Premium stickers (packs left out, nothing padlocked, a pasted
  Premium emoji becomes a plain one - all as desktop). AI compose's first
  half. Two one-line compile fixes (trap 0i).

- **Done on 2026-09-26, second session, for the record** (17 commits,
  `46da8199..20294896`, about 7,300 lines net and 105 artwork files;
  full build `20294896` pending): the ad revenue explainer and Premium's
  "show ads" switch; Premium reactions left out of the double-tap list;
  the similar-channels "More" block, "Translate Entire Chat", the
  forward-article and rich-checkbox Premium offers; Privacy's Voice
  Messages, Messages and Gifts screens with the Premium-users and
  Mini-apps exceptions (rules parsed so both are skipped, never read as
  "My Contacts"); a dead "Sync Contacts" search entry; sharing toggle
  re-enable only; the greeting's "how?"; our own name and profile colour
  (PeerColorActivity deleted, its helpers moved out: PeerColorGrid,
  PeerColorDrawable, PeerColorSpan, UnpinGiftCell); the three Premium
  launcher icons; and emoji statuses in six commits - bots refused,
  drawing removed everywhere, the chat-list title's picker, "Set as
  Status", the accounts/gifts/stories leftovers, then the plumbing. Two
  compile fixes (trap 0j).

- **Done on 2026-09-26/27, for the record** (Business `ba0abf9e..892c08b2`,
  ~11,100 lines; Stories stage 1 `cdca4e1c..cf493c29`, ~44,500; stage 2 so
  far `7f098cd6..6e806af0`, ~1,600; all compile-checked, none built):
  Business, the parts ours to set, as desktop - chatbots and the bot bar,
  away/greeting messages and the recipients picker, quick replies (their
  updates dropped), our own chat links, our own hours/location/intro
  editors; kept the bot-connection confirm prompt (security, desktop has
  none), others' hours, location, intro and t.me/m/ links, the "via
  business bot" label, and the Business tables unused in the schema (the
  recovery list's nonexistent `quick_replies` table went). Stories
  posting (the camera, editor, drafts, upload queue, posting limits, bot
  preview editing, seven story-only paint views, every add/repost/share
  entry point). Stories stage 2: story messages held (`LoogriGramHidden`
  now covers `TL_messageMediaStory`; the four story push keys are
  silent), story replies without the quote, story links to the peer and
  plain previews, story statistics. Checker fixes: `check_swallowed.py`
  counts `default` interface methods (`914849f9`); new local helpers
  `freed_res.py`, `removed_decls.py`, `keep_members.py`,
  `ed.cut_else_if`. Lesson: a file due for deletion in a *later* commit
  still compiles in this one - grep it too (two failed compiles).

- **Done on 2026-09-28/29, for the record** (all compile-checked, none
  built): Stories finished - stage 2's settings rows (`a7a57485`,
  `3d24fec0`: admin story rights and the story notification settings,
  `stories_sound` included, round-tripped unchanged); stage 3, the viewer
  and every way into it (`eea37f6f..19badd2d`, ~38,600 lines: the viewer,
  strip, rings, profile tabs, bot previews, story notifications, replies,
  shares, reports, hashtag story search, the preload and keep-media rows;
  old story files cleared under Storage's Miscellaneous); stage 4, the
  data layer (`599ffe0b..4e66e2f6`, ~5,900: StoriesController,
  StoriesStorage, story updates ignored, no story request can reach the
  server, "Clear local database" also empties the story tables). Then the
  smaller desktop removals (`efedb453..4caec8fd`, ~4,800): story UI modes,
  large emoji and a single emoji drawn as its animated sticker (desktop
  took both, `fcde819440`), emoji/sticker suggestions and their two
  settings, the greeting sticker, Ask a Question/FAQ/Features and the
  phone-number nag (the password reminder stays). Then reading telemetry
  (`a72f6144`, `reportReadMetrics`) and view-count contributions
  (`63d84bb0`, `getMessagesViews` - counts now come only from the server,
  as desktop), and the defaults (`c3a60aa7` videos and files off,
  `27d50187` pinned-message notifications off; muted chats were already
  out of the badge). New local checkers: `argcheck.py`,
  `argcheck_all.py`, `decl_ctx.py`, `all_checks.py`, `orphan_public.py`;
  `removed_decls.py` now sees declarations with modifiers.

- **Done on 2026-09-29..10-03, for the record** (all in `g55475fe4`): the
  smaller parity items (`efedb453..4caec8fd`: story UI modes, large emoji,
  suggestion popups, the greeting sticker, help rows and the phone nag),
  reading telemetry and view-count contributions (`a72f6144`, `63d84bb0`),
  the defaults (`c3a60aa7`, `27d50187`), GIFs follow Photos (`7fa8201f`,
  the user's choice), the article editor and AI compose's second half
  (`8807747d..f05cc9ad`, ~31,700 lines), the Premium screens
  (`9463978e..c50dae98`), the Premium convergence (`2531579c..ada551b5`),
  the leftovers (`0af7f619..83c5583d`), the icon (`037d897a..9d316ac1`), no
  iTunes cover lookup (`8fed48d0`), no Help section (`46fc6ede`), and the
  desktop-parity pass (`0d90a619..090da946`). Slips worth remembering: two
  compiles failed on a call in a neighbouring branch and on a `Foo.class` in
  a class list - grep every usage form, file-wide; and a `grep -P` (the
  locale) or a `--` before `--include` prints a false zero.
- **Telegram's updater, the parts nothing reaches** (found 2026-12-23,
  left). It never ran here - `checkAppUpdate` was guarded, then ours
  (`1e1472891`) - and `4e12cb441` took its last update prompt (the blocking
  update screen, the store URLs, the install hooks only it called). The
  leftovers sweep (2026-12-24, below) took the uncalled part:
  `setNewAppVersionAvailable`, `ApplicationLoader`'s `showUpdateAppPopup`,
  `showCustomUpdateAppPopup`, `isCustomUpdate`, `downloadUpdate`,
  `checkUpdate`, `getUpdate` and the download hooks, `BetaUpdate` and
  `BuildVars.CHECK_UPDATES`. Still in the tree, inert but referenced:
  `SharedConfig.pendingAppUpdate` with its saving and loading,
  `isAppUpdateAvailable`, `FileRefController`'s `help.getAppUpdate` refresh,
  `MainTabsActivity`'s `IUpdateLayout` and `UpdateLayoutWrapper` with the
  `appUpdateAvailable` and `appUpdateLoading` notifications,
  `ApplicationLoader.takeUpdateLayout`, and item 12 of the hidden debug menu.
  The wrapper is part of the main tabs' inset sums, so this wants its own
  pass.
- **The leftovers sweep - done** (2026-12-24, the user: find all of it,
  delete all of it, once; 17 commits `9b0d781e5`..`8acf7540f`, about 13,900
  lines and 103 resource files; compiled by the coordinator afterwards).
  Criterion: a declaration nothing in our tree uses any more, though
  upstream's code at our base (`9f8c35d15`, every module, the deleted store
  modules included) did - upstream's own dead code stays; what the fork added
  and stopped using goes. Scanner: `android-edit-tools/sweep_scan.py`
  (`python -I`; `jparse.py` beside it parses declarations, scopes - a bare
  name goes to the local in scope first - and every call's argument count),
  report `sweep-report.txt` beside it; `sweep_del.py` cuts members by their
  exact span and leaves one `LoogriGram:` line per group, `dropargs.py`
  drops parameters by name and arity, `drop_res.py` strings (every
  translation) and resource files. Categories, all at zero or kept items in
  the last pass of 14: unused members (12 whole classes among them,
  `CurrencyFormat`, the fork's own, with `assets/currencies.json`), fields
  written but never read, parameters - with the stubs they led to
  (`LanguageDetector` and every path it guarded, `MrzRecognizer`'s barcode
  reader, both face detectors, ChatAttachAlert's empty permission handler,
  `setWaitingForSms`) - locals, overloads no call of that name and arity
  reaches (81), imports (83), resources (2,292 strings, 52 drawables and raw
  files, `Theme.CastDialog`). The scan's progress, pass by pass, is in the
  commit messages. Kept on purpose: TL schema classes, vendored libraries, the
  JNI callback `ConnectionsManager.onIntegrityCheckClassic`, resources a
  "prefix" + x lookup could build (`dice1-6`, `settings_*`, `raw/gift*`),
  declarations dead at the base too (PollEditTextCell's caption,
  `PhotoViewerCaptionEnterView`, `ClippingImageView.getClipTop/Bottom`,
  `UserCell2.setCurrentId`, six overloads whose base calls went to other
  classes, four locals), and `MediaCodecVideoConvertor.MixedSoundInfo` (the
  video pipeline's story audio, kept above). **The never-written fields -
  done** (2026-12-24, `9ce353a8a`..`942fa9b31`, compiles 51636214160 and
  51639065022): the 124 NEVERSET fields (read, never written any more, written
  at the base) folded to their initializer or default, the branches that died
  and what only they used deleted, by area - messenger, ActionBar and cells;
  components A-G; components I-Z; activities and the story recorder's
  leftovers - then rescanned to a fixpoint (104 files, 2,484 lines out, 614 in). Beyond the list
  on the way: `BulletinFactory.UndoObject` and `createUsersBulletin`'s undo
  argument, the slider rows (`SlideIntChooseView`, `Utilities.Callback2Return`),
  the mask stickers' face placement (`PhotoFace`, `LPhotoPaintView.faces`
  never filled since Mobile Vision went), `TwoStepVerificationActivity`'s
  withdrawal type (`setDelegate` lost its type) and LaunchActivity's
  `oauth_url` intent extra (only an OAuth login push put it, and nothing marks
  one now). The scanner's NEVERSET got three fixes: writes count per class (a
  same-named field of another class hid six), the base's `this.name =` writes
  count, and a word in jni/ hides only fields of classes jni/ names (sqlite3.c's
  `maxCount` hid three). A declaration-aware WRITEONLY was tried and reverted:
  `decl_uses` undercounts reads (224 false hits). Kept: `MixedSoundInfo.audioOffset`
  (above), `SimpleTextView.usaAlphaForEmoji` (never written at the base
  either). **The two it left open - done** (2026-12-25, `9fd1a0198`..`37e56ba24`,
  compiles 51778750467, 51779309324 and 51781003804): `GalleryListView`, whose
  one user is `GallerySheet` from the video cover editor, lost its dead
  multi-select (`maxCount` 0: check boxes, floating check, the collage
  buttons, `isMultiple`/`setMultipleOnClick`, the long-click listener - a long
  press now picks like a tap instead of shaking), its never-shown web image
  search (`allowSearch(false)`), and the constants GallerySheet always passed
  (photos only, no start album, the title as an argument, `ignoreScroll`, three
  unoverridden hooks, `selectAlbum`'s animated scroll); `lost_calls.py` then
  found `RecyclerListView.longClickItem` and `CheckBoxBase.setStrokeBackgroundColor`.
  `BottomSheet` is no longer a `BaseFragment.AttachedSheet` (eleven methods
  only the interface used, and BottomSheetWithRecyclerListView's override);
  the interface stays for the article viewer's sheet. On the way: the
  channel-transfer sheet's "too many communities" limit sheet now shows (its
  bare `showDialog()` resolved to BottomSheet's stub returning false - upstream
  too), ActionBarLayout's never-set `sheet_attached_to_fragment_tag` went, and
  BottomSheet's `fullHeight`, hidden by a same-named local. `BotWebViewAttachedSheet`,
  never constructed (not at the base either: `createBotViewer` is commented
  out), is deleted (2026-12-25, `af97d6858`, the user's call - dead code goes
  regardless): its type constants were `BotWebViewSheet`'s twins, whose
  `WebViewType` gained `TYPE_WEB_VIEW_GUARD`; `openPrivacy` moved to
  `BotWebViewSheet`; `MainButtonSettings` dissolved into
  `BotWebViewMenuContainer.setMainButton`'s parameters (`WebTabData.main`
  was never read); `BaseFragment.isBotView`, LaunchActivity's sheet-stack
  search and the commented `createBotViewer` branches went with it; the
  scanner then found two ids. `BotWebViewMenuContainer`, never constructed
  either (`ChatActivityEnterView.createBotWebViewMenuContainer`'s body was
  commented out, upstream too), is deleted (2026-12-25, `29160d95a`). A bot's
  menu button still opens its Mini App through `openWebViewMenu` ->
  `BotWebViewSheet`, untouched. The field's Mini App main button,
  `ChatActivityBotWebViewButton`, went with it: `getBotWebViewButton`, its
  only way in, had no caller but the container, so the button was never even
  created (at the base too) - its touch redirect and measuring with it, and
  the two hooks only the container called (`setBotWebViewButtonOffsetX`,
  `setComposeShadowAlpha` - the field's shadow is opaque), the empty
  `onAdjustPanTransitionUpdate` and the always-false `onBotWebViewBackPressed`.
  `ActionBarColorsAnimating` is its own class in `ui.bots`, with the three
  colours anything reads. The scanner found six members only those two used
  (`ActionBar.getBackButtonDrawable`, `ChatActivity.showHeaderItem` with
  `ChatAvatarContainer.ignoreTouches`, `getOrCreateWebBotTitleView` with
  `webBotTitle`, `ChatActivityEnterView.getSizeNotifierLayout`,
  `SimpleFloatPropertyCompat.getMultiplier`,
  `BotCommandsMenuView.setDrawBackgroundDrawable`), then nothing new.
  Lessons: a name-level count misses methods masked by
  same-named ones (`Bulletin.onLoaded`) - argument counts catch them; a
  parameter only passed on to an overload that ignores it is no base use; and
  `check_swallowed.py` reads neither block comments nor package-private
  declarations, so a "still called" from it can be false.

### Then

1. **Cosmetic pass - done** (2026-10-01, `037d897a`): the launcher icon is
   desktop's mark (black, the white plane, a blue L and G), built from
   `branding/LoogriGram/logo_256.png` by `branding/make_android_icons.py`
   (stdlib only); one icon, Vintage and Aqua gone; Telegram's unused
   wordmark drawable went too (`660b642a`). The pre-API-26 launcher PNGs
   stay - minSdk is 21.
2. Caching the native build (`.cxx`) - dropped (the user, 2026-12-25: a
   22-minute full build is no problem).
3. **`OAuthSheet` when its picked account logs out** - done 2026-12-10
   (`2242a862d`; desktop `8af963bdfb`): the sheet closes when its account
   logs out, and the phone-number prompt checks the user.
4. **Live location's sharing half** - deleted 2026-12-12 (`ff2434037`), **restored 2026-12-13** (`cc98d2799`, the user's call; see "Location, on request"). As deleted:
   `LocationController` is deleted outright - its viewing cache fed only
   `FragmentContextView`'s own-sharing bar, which could never show -
   with the location provider abstraction (`ILocationServiceProvider`,
   `NoLocationServiceProvider`), its four notifications, the bar in chats
   and the chat list, the stop-sharing alert, `ShareLocationDrawable`, 19
   strings and 32 drawables. `updateGeoLiveViewed` and the
   `GEO_LIVE_PENDING` push are answered and ignored. The
   `sharing_locations` table stays: storage format, with migrations.
5. **Two leftovers - done** (2026-12-12): `chatListViewPaddingVisibleOffset`,
   always 0 since `4e14ef026` removed the invite pill, with its 17 terms
   (`cda814180`); and the stored inviter id (`78897240d`):
   `ChatFull.inviterId`, `saveChatInviter`, its reads and the inviter's
   preload. `checkChatInviter` now only makes the local "added you /
   joined" service message (desktop's counterpart is
   `History::insertJoinedMessage`, kept), and skips monoforums, which
   never got one. The `chat_settings_v2.inviter` column stays, written 0;
   the member list's own `inviter_id` is untouched.
6. **Location left without a permission** - deleted 2026-12-12, **restored 2026-12-13** except group creation (reverts `878b75d70`..`31452c3d1`; see "Location, on request"). As deleted: every
   piece could only end in a refused permission request, since no location
   permission is declared:
   - Mini App location (`bd455fb84`, `11b2738f9`): `BotLocation` deleted;
     `web_app_check_location`/`web_app_request_location` answer
     `{available: false}` as desktop's `attach_bot_webview.cpp` does, and
     `web_app_open_location_settings` falls to the default branch there as
     well. The bot profile's Geolocation switch and its notices are gone.
   - Bots (`5534cf150`): a location keyboard button says location sharing
     is unavailable (`LoogriGramShareLocationUnavailable`, desktop's
     wording); a `bot_inline_geo` bot's queries go at once with no geo
     point and no prompt, as desktop sends every inline query. Gone:
     `SendMessagesHelper.LocationProvider`, `sendCurrentLocation`,
     `wasUnableToFindCurrentLocation`, `fixLocationCoord`.
   - Night theme (`9c31653d0`): Scheduled auto-night is the two manual
     times; the "local sunset & sunrise" switch only ever ran 22:00-08:00.
     Gone: `SunDate`, `Theme`'s location fields, the location-permission
     notifications and request codes 2 and 211. The old prefs keys stay
     stored, unread.
   - Web pages (`6e350cc7f`): WebView geolocation off in Mini Apps and the
     in-app browser, as `WebInstantView` had it - pages are refused with no
     dialog; two location dialogs nothing called are deleted.
   - Group creation (`b1d3b6c07`): `createChat`'s location and address and
     the new group's Location section, fed only by People Nearby.
   Left: `android.location.Location` nowhere; `TL_channelLocation` is
   still shown for an existing location group (server data, as desktop).
   Desktop: its Mini App pages still reach WebView2's own geolocation
   prompt (`lib_webview` denies permissions only for a restricted origin,
   the web proxy) - the user's call whether to fork `lib_webview` for it.

### Location, on request (the user, 2026-12-13)

The rule: location is read only right after the user picks something that
needs it, asked through Android's own dialog every time it lacks the
permission ("Only this time" works - Android keeps a one-time grant while
live location's foreground service runs), never in the background, never
remembered by the app. The day-one removal was ours; the user called it a
mistake once they knew.

Step 1, done (compiles 49121768779 and after): the week's deletions
reverted (`878b75d70`..`31452c3d1`; not group creation, `b1d3b6c07`, which
nothing could reach); ACCESS_COARSE/FINE_LOCATION and
FOREGROUND_SERVICE_LOCATION back, not background or media location, and
LocationSharingService no longer exported (`e5295889f`); Mini Apps ask
every time, nothing kept - no per-bot switch, Android's dialog always
reachable (upstream's Settings button blocked it on a first request), the
refusal notice links to the app's system settings (`7d02d4146`); inline
geo bots ask at every search, the "inlinegeo_" memory gone (`b4817ec56`);
the sunset theme reads location only on its switch or "Update location",
not on choosing Scheduled or on another feature's grant, and shows
coordinates instead of Google's geocoded town (`f5a9304b6`); 📎 → Location
opens LoogriGramLocationChooser - My current location (one fix through
upstream's LocationProvider, confirmed before sending) and Share live
location (upstream's period dialog), sent by ChatActivity.sendLocationMedia
(`3953af859`, `fc25b519e`). Web pages already asked every time (upstream's
own dialog, retain = false). A bot's location button asks on every press.

Step 2, done (2026-12-13/14, `6e68c8151`..`36323d2cc`, compiles 49130943288
and 49224195648): LoogriGram's own OpenStreetMap map.
- The map screens deleted in `5e27de724` came back byte for byte
  (`6e68c8151`), with BaseLocationAdapter (`9acbb73d4`) and map_pin_photo
  (`892c08b28`), then changed in their own commits.
- `OsmMapsProvider` (`86d64a57e`): osmdroid 6.1.20, Apache-2.0, its last
  release (the project was archived in 2024), no dependencies and no
  permissions; the aar's SHA-256 is in build.gradle. Written here after the
  osmdroid providers of Nullgram/Nnngram (GPL-2.0), whose bugs it does not
  share (their bounds builder returned null, their credit line was never
  added to the view, their satellite map was Wikimedia's, which is for
  Wikimedia's own sites). OpenStreetMap's tile policy is followed: exactly
  tile.openstreetmap.org (osmdroid's MAPNIK: two downloads at a time,
  nothing fetched ahead of the screen), User-Agent `LoogriGram/<version>`
  (osmdroid refuses to download with its own default; `load()` is never
  called, so its packageName/versionCode agent stays unset), a 100 MB
  cache in the app's cache directory, and "(c) OpenStreetMap contributors"
  always on the map inside the screens' padding. Tiles go direct, not
  through the app's proxy. Dark themes darken the tiles (a colour matrix:
  inverted, then hue-turned 180 degrees) instead of Google's JSON styles.
  **osmdroid's MyLocationNewOverlay restarts the location provider on every
  resume**; `OwnLocationOverlay` does only while the user wants it.
- IMapsProvider is ours now and lost what only Google had: map types,
  styles, UI settings, the Play Store maps app, the GL surface,
  onCreate/onLowMemory, marker titles, null camera callbacks.
- The ways in (`e733cd778`): the chooser's "Choose on the map…" (send mode),
  a received live location, the live-sharing bar and its notification
  (both did nothing after step 1), a bot's "Choose manually".
- The screens on the rule (`3c7bbef5b`, `182320478`, `3b04e3edd`): nothing
  reads or asks for the location on opening or resuming; the location
  button, live sharing and a proximity alert go through `withMyLocation()`
  (Android's dialog when needed, then the location layer, continuing on the
  first fix). The pin is the map's centre once the camera stops. Venue
  search only on "Places in this area" or the search field, always around
  the pin; no Geocoder (Google's servers on this phone) - points show
  `LocationActivity.formatCoordinates`; directions and "Open in" go to a
  maps app; no "all the time" prompt (its dialog deleted, `aac90da28`).
  The story, Business and group-picking modes are gone with their
  features. Venue results show the app's pin, not Foursquare's category
  icon from ss3.4sqi.net (`aac90da28`). ChatAttachAlertLocationLayout
  serves poll answers only (`LAYOUT_TYPE_LOCATION` is back for them).
- Received locations (`363ed9f1b`, `a0a20a847`): a still one goes to the
  installed maps app first (the user, asked 2026-12-13 once the app had a
  map) and to LoogriGram's map when none answers (`LocationActivity.
  openPoint`/`showPoint`/`openChatLocation`); a business address's "View
  location" opens the map at once, and one without coordinates goes to the
  maps app as a `geo:0,0?q=` search instead of maps.google.com. The handoff
  itself had never worked: see trap 17.

Step 3, done (2026-12-14, `f916f2ade`, compile 49224768180): the chooser
lists every installed maps app (whatever opens geo:; the manifest's new
`<queries>` covers geo:, om: and cm:) as "Pick in <app>…", between live
location and the map. Organic Maps and CoMaps take a pick request - VIEW
`om://crosshair` (CoMaps `cm://crosshair`; its parser dropped om:) with
`app.organicmaps.api.extra.PICK_POINT` = true, by startActivityForResult -
and return `...extra.POINT_LAT`/`POINT_LON`, plus `POINT_NAME` for a tapped
place (CoMaps kept the constants); ChatActivity hands request 36 to
`LoogriGramLocationChooser.onPointPicked`. Any other app is opened with a
note to share the place back: for 15 minutes, text shared in while that
chat is still the last fragment is read by LaunchActivity before the share
flow (`takeSharedPlace`, ahead of the branch that closes chats), and a map
link in it becomes a pin; a link only its server can read (Google's
maps.app.goo.gl) goes into the message field instead. Anything else, or a
chat no longer on screen, falls through to the chat picker. Every place is
confirmed before sending ("Send this place?"): a venue with an empty
provider when the app named it - the Bot API's sendVenue does the same -
a plain geo point otherwise. `LoogriGramMapLinks` reads geo:, OSM (marker,
`#map=`, osm.org/go), Organic Maps/CoMaps (omaps.app, comaps.at, ge0, om://
map?ll=), OsmAnd, Magic Earth, HERE, Apple Maps and Google's long links,
all from the link itself; the ge0 and OSM short-link decoders match
Organic Maps' test vectors and OpenStreetMap's documented example.

Step 4, desktop's half - done, released in desktop's `g6820adc` (2026-12-14, desktop `0d0914c99a`, `6a25546cfe`, `fad13d663b`; its notes): the picker on OpenStreetMap (Leaflet), location on a click, bots, Mini Apps and their pages asked every time (a `lib_webview` fork), received locations to openstreetmap.org instead of Google.

## Known limits

- Sending a message is inherently visible; none of this hides anything from
  Telegram's servers.
- Last-seen concealment is reciprocal, and hiding the read date costs seeing
  other people's.
- A permanent push-service notification is an OS requirement, not a choice.
- Story rings may reappear unread on other devices (view suppression is the same
  coupling as read receipts, accepted because stories expire in 24h).
- If Telegram ever hard-requires a captcha or integrity token to log in, login
  fails and this client cannot do anything about it.
- Premium limits still apply server-side; removing the upsell does not grant
  Premium.
