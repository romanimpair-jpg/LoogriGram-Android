package org.telegram.ui.Components;

import static org.telegram.messenger.LocaleController.getString;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.SystemClock;
import android.text.TextUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.LocationController;
import org.telegram.messenger.LoogriGramMapLinks;
import org.telegram.messenger.R;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.LocationActivity;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

// LoogriGram: what 📎 → Location offers (the user, 2026-12-13). The location is read only
// after the user picks something that needs it, through Android's own permission dialog -
// "Only this time" included - and nothing here is remembered:
// - My current location: found once and sent after the user confirms it;
// - Share live location: for a period the user chooses; LocationController and its
//   notification service keep it updated until it ends or is stopped;
// - every installed maps app (whatever opens geo: links), to pick a place in. Organic
//   Maps and CoMaps take a "pick a point" request and hand the point straight back;
//   any other app is opened with a note to share the place back to LoogriGram, and
//   the shared link becomes a pin in the chat the pick started from (see
//   takeSharedPlace and LoogriGramMapLinks), after the user confirms it;
// - Choose on the map: LoogriGram's own OpenStreetMap map, always the last choice.
//   It opens without the user's location, which it reads only when its location
//   button is tapped, so it works with no permission at all.
public final class LoogriGramLocationChooser {

    // ChatActivity.onActivityResultFragment hands this request's result back.
    public static final int REQUEST_PICK_POINT = 36;

    private static final int ITEM_CURRENT = 0;
    private static final int ITEM_LIVE = 1;
    private static final int ITEM_MAP = 2;
    private static final int ITEM_APP = 3;

    // The Organic Maps API, which CoMaps kept as it is (app.organicmaps.api.Const).
    private static final String EXTRA_PICK_POINT = "app.organicmaps.api.extra.PICK_POINT";
    private static final String EXTRA_POINT_NAME = "app.organicmaps.api.extra.POINT_NAME";
    private static final String EXTRA_POINT_LAT = "app.organicmaps.api.extra.POINT_LAT";
    private static final String EXTRA_POINT_LON = "app.organicmaps.api.extra.POINT_LON";

    // A share expected back from a maps app without a pick mode. In memory only,
    // and good for a quarter of an hour.
    private static final long SHARE_BACK_WINDOW = 15 * 60 * 1000;
    private static WeakReference<ChatActivity> shareBackChat;
    private static long shareBackSince;

    private static final class MapsApp {
        final String packageName;
        final CharSequence label;
        // "om" (Organic Maps) or "cm" (CoMaps) when the app takes a pick request.
        final String pickScheme;

        MapsApp(String packageName, CharSequence label, String pickScheme) {
            this.packageName = packageName;
            this.label = label;
            this.pickScheme = pickScheme;
        }
    }

    private LoogriGramLocationChooser() {
    }

    public static void show(ChatActivity chat) {
        final Activity activity = chat.getParentActivity();
        if (activity == null) {
            return;
        }
        // LoogriGram: what the location will reply to, checked again when it
        // is sent (ChatActivity.sendLocationMedia).
        chat.rememberLocationReply();
        final ArrayList<Integer> ids = new ArrayList<>();
        final ArrayList<CharSequence> items = new ArrayList<>();
        ids.add(ITEM_CURRENT);
        items.add(getString(R.string.LoogriGramLocationCurrent));
        // A live location cannot be scheduled.
        if (!chat.isInScheduleMode()) {
            ids.add(ITEM_LIVE);
            items.add(getString(R.string.LoogriGramLocationLive));
        }
        final ArrayList<MapsApp> apps = mapsApps(activity);
        for (MapsApp app : apps) {
            ids.add(ITEM_APP);
            items.add(LocaleController.formatString(R.string.LoogriGramLocationInApp, app.label));
        }
        ids.add(ITEM_MAP);
        items.add(getString(R.string.LoogriGramLocationMap));
        final int firstApp = ids.indexOf(ITEM_APP);
        final AlertDialog.Builder builder = new AlertDialog.Builder(activity, chat.getResourceProvider());
        builder.setTitle(getString(R.string.ChatLocation));
        builder.setItems(items.toArray(new CharSequence[0]), (dialog, which) -> {
            final int id = ids.get(which);
            if (id == ITEM_CURRENT) {
                withLocation(chat, location -> confirmCurrent(chat, location));
            } else if (id == ITEM_LIVE) {
                chooseLivePeriod(chat);
            } else if (id == ITEM_APP) {
                pickInApp(chat, apps.get(which - firstApp));
            } else if (id == ITEM_MAP) {
                openMap(chat);
            }
        });
        chat.showDialog(builder.create());
    }

    private static void openMap(ChatActivity chat) {
        final LocationActivity fragment = new LocationActivity(LocationActivity.LOCATION_TYPE_SEND);
        fragment.setDialogId(chat.getDialogId());
        fragment.setChatActivity(chat);
        fragment.setDelegate((location, live, notify, scheduleDate) -> chat.sendLocationMedia(location, notify, scheduleDate));
        chat.presentFragment(fragment);
    }

    // Every app that opens geo: links, by name. Seeing them needs the manifest's
    // <queries> for geo:, om: and cm: (Android 11+).
    private static ArrayList<MapsApp> mapsApps(Context context) {
        final ArrayList<MapsApp> apps = new ArrayList<>();
        try {
            final PackageManager pm = context.getPackageManager();
            final List<ResolveInfo> infos = pm.queryIntentActivities(new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0")), PackageManager.MATCH_DEFAULT_ONLY);
            final HashSet<String> seen = new HashSet<>();
            for (ResolveInfo info : infos) {
                if (info.activityInfo == null) {
                    continue;
                }
                final String packageName = info.activityInfo.packageName;
                if (packageName.equals(context.getPackageName()) || !seen.add(packageName)) {
                    continue;
                }
                final String pickScheme = takes(pm, packageName, "om") ? "om" : takes(pm, packageName, "cm") ? "cm" : null;
                apps.add(new MapsApp(packageName, info.loadLabel(pm), pickScheme));
            }
            Collections.sort(apps, (a, b) -> a.label.toString().compareToIgnoreCase(b.label.toString()));
        } catch (Exception e) {
            FileLog.e(e);
        }
        return apps;
    }

    private static boolean takes(PackageManager pm, String packageName, String scheme) {
        final Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(scheme + "://crosshair"));
        intent.setPackage(packageName);
        return !pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY).isEmpty();
    }

    private static void pickInApp(ChatActivity chat, MapsApp app) {
        final Activity activity = chat.getParentActivity();
        if (activity == null) {
            return;
        }
        if (app.pickScheme != null) {
            // A crosshair to place, or a place to tap; the point comes back as the
            // activity's result, in onPointPicked.
            final Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(app.pickScheme + "://crosshair?appname=" + Uri.encode(getString(R.string.AppName))));
            intent.setPackage(app.packageName);
            intent.putExtra(EXTRA_PICK_POINT, true);
            try {
                activity.startActivityForResult(intent, REQUEST_PICK_POINT);
            } catch (Exception e) {
                FileLog.e(e);
                BulletinFactory.of(chat).createErrorBulletin(getString(R.string.GhostNoMapsApp)).show();
            }
            return;
        }
        final Intent launch = activity.getPackageManager().getLaunchIntentForPackage(app.packageName);
        if (launch == null) {
            BulletinFactory.of(chat).createErrorBulletin(getString(R.string.GhostNoMapsApp)).show();
            return;
        }
        final AlertDialog.Builder builder = new AlertDialog.Builder(activity, chat.getResourceProvider());
        builder.setTitle(app.label);
        builder.setMessage(LocaleController.formatString(R.string.LoogriGramLocationShareBack, app.label));
        builder.setPositiveButton(LocaleController.formatString(R.string.LoogriGramLocationOpenApp, app.label), (dialog, which) -> {
            shareBackChat = new WeakReference<>(chat);
            shareBackSince = SystemClock.elapsedRealtime();
            try {
                activity.startActivity(launch);
            } catch (Exception e) {
                FileLog.e(e);
                shareBackChat = null;
            }
        });
        builder.setNegativeButton(getString(R.string.Cancel), null);
        chat.showDialog(builder.create());
    }

    // The result of an Organic Maps / CoMaps pick request.
    public static void onPointPicked(ChatActivity chat, Intent data) {
        if (data == null || !data.hasExtra(EXTRA_POINT_LAT) || !data.hasExtra(EXTRA_POINT_LON)) {
            return;
        }
        final double lat = data.getDoubleExtra(EXTRA_POINT_LAT, Double.NaN);
        final double lon = data.getDoubleExtra(EXTRA_POINT_LON, Double.NaN);
        if (Double.isNaN(lat) || Double.isNaN(lon) || lat < -90 || lat > 90 || lon < -180 || lon > 180) {
            return;
        }
        confirmPlace(chat, lat, lon, data.getStringExtra(EXTRA_POINT_NAME));
    }

    // Text shared into LoogriGram (LaunchActivity) while a maps app was opened from
    // here: a map link in it becomes a pin for the chat the pick started from. True
    // when it was taken; false leaves the share to the usual chat picker - also when
    // nothing was expected, the window passed, or that chat is no longer on screen.
    public static boolean takeSharedPlace(BaseFragment lastFragment, CharSequence text) {
        final ChatActivity chat = shareBackChat != null ? shareBackChat.get() : null;
        final boolean expected = chat != null && SystemClock.elapsedRealtime() - shareBackSince < SHARE_BACK_WINDOW;
        shareBackChat = null;
        if (!expected || chat != lastFragment || chat.getParentActivity() == null || TextUtils.isEmpty(text)) {
            return false;
        }
        final LoogriGramMapLinks.Place place = LoogriGramMapLinks.find(text);
        if (place != null) {
            confirmPlace(chat, place.lat, place.lon, place.name);
        } else {
            // A link only its own server can read (Google's short links): it stays a
            // link, left in the message field to send or not.
            if (chat.getChatActivityEnterView() != null) {
                chat.getChatActivityEnterView().setFieldText(text);
            }
            BulletinFactory.of(chat).createSimpleBulletin(R.raw.info, getString(R.string.LoogriGramLocationLinkNoPlace)).show();
        }
        return true;
    }

    private static void confirmPlace(ChatActivity chat, double lat, double lon, String name) {
        final Activity activity = chat.getParentActivity();
        if (activity == null) {
            return;
        }
        final String coordinates = LocationActivity.formatCoordinates(lat, lon);
        final AlertDialog.Builder builder = new AlertDialog.Builder(activity, chat.getResourceProvider());
        builder.setTitle(getString(R.string.LoogriGramLocationSendPlace));
        builder.setMessage(TextUtils.isEmpty(name) ? coordinates : name + "\n" + coordinates);
        builder.setPositiveButton(getString(R.string.Send), (dialog, which) -> {
            final TLRPC.TL_geoPoint point = new TLRPC.TL_geoPoint();
            point.lat = AndroidUtilities.fixLocationCoord(lat);
            point._long = AndroidUtilities.fixLocationCoord(lon);
            final TLRPC.MessageMedia media;
            if (TextUtils.isEmpty(name)) {
                media = new TLRPC.TL_messageMediaGeo();
            } else {
                final TLRPC.TL_messageMediaVenue venue = new TLRPC.TL_messageMediaVenue();
                venue.title = name;
                venue.address = coordinates;
                venue.provider = "";
                venue.venue_id = "";
                venue.venue_type = "";
                media = venue;
            }
            media.geo = point;
            if (chat.isInScheduleMode()) {
                AlertsCreator.createScheduleDatePickerDialog(activity, chat.getDialogId(), (notify, scheduleDate, scheduleRepeatPeriod) ->
                    chat.sendLocationMedia(media, notify, scheduleDate));
            } else {
                chat.sendLocationMedia(media, true, 0);
            }
        });
        builder.setNegativeButton(getString(R.string.Cancel), null);
        chat.showDialog(builder.create());
    }

    private static void confirmCurrent(ChatActivity chat, Location location) {
        final Activity activity = chat.getParentActivity();
        if (activity == null) {
            return;
        }
        final AlertDialog.Builder builder = new AlertDialog.Builder(activity, chat.getResourceProvider());
        builder.setTitle(getString(R.string.LoogriGramLocationCurrent));
        builder.setMessage(LocaleController.formatString(R.string.LoogriGramLocationSendConfirm, Math.max(1, Math.round(location.getAccuracy()))));
        builder.setPositiveButton(getString(R.string.Send), (dialog, which) -> {
            if (chat.isInScheduleMode()) {
                AlertsCreator.createScheduleDatePickerDialog(activity, chat.getDialogId(), (notify, scheduleDate, scheduleRepeatPeriod) ->
                    chat.sendLocationMedia(geoMedia(location), notify, scheduleDate));
            } else {
                chat.sendLocationMedia(geoMedia(location), true, 0);
            }
        });
        builder.setNegativeButton(getString(R.string.Cancel), null);
        chat.showDialog(builder.create());
    }

    private static void chooseLivePeriod(ChatActivity chat) {
        final Activity activity = chat.getParentActivity();
        if (activity == null) {
            return;
        }
        chat.showDialog(AlertsCreator.createLocationUpdateDialog(activity, false, chat.getCurrentUser(), period ->
            withLocation(chat, location -> {
                final TLRPC.TL_messageMediaGeoLive media = new TLRPC.TL_messageMediaGeoLive();
                media.geo = geoPoint(location);
                media.heading = LocationController.getHeading(location);
                media.flags |= 1;
                media.period = period;
                media.proximity_notification_radius = 0;
                media.flags |= 8;
                chat.sendLocationMedia(media, true, 0);
            }), chat.getResourceProvider()));
    }

    // Asks Android for the permission when the app does not hold it - Android's dialog
    // offers "Only this time" - then finds the location once.
    private static void withLocation(ChatActivity chat, Utilities.Callback<Location> whenFound) {
        final Activity activity = chat.getParentActivity();
        if (activity == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 23
                && activity.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && activity.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            PermissionRequest.requestPermissions(new String[] { Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION }, results -> {
                boolean granted = false;
                for (int result : results) {
                    if (result == PackageManager.PERMISSION_GRANTED) {
                        granted = true;
                    }
                }
                if (granted) {
                    findLocation(chat, whenFound);
                } else {
                    BulletinFactory.of(chat).createSimpleBulletin(R.raw.error, getString(R.string.LoogriGramLocationDenied)).show();
                }
            });
            return;
        }
        findLocation(chat, whenFound);
    }

    private static void findLocation(ChatActivity chat, Utilities.Callback<Location> whenFound) {
        final Activity activity = chat.getParentActivity();
        if (activity == null) {
            return;
        }
        final LocationManager locationManager = (LocationManager) ApplicationLoader.applicationContext.getSystemService(Context.LOCATION_SERVICE);
        boolean enabled = false;
        try {
            enabled = locationManager != null && (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) || locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER));
        } catch (Exception e) {
            FileLog.e(e);
        }
        if (!enabled) {
            final AlertDialog.Builder builder = new AlertDialog.Builder(activity, chat.getResourceProvider());
            builder.setMessage(getString(R.string.GpsDisabledAlertText));
            builder.setPositiveButton(getString(R.string.Enable), (dialog, which) -> {
                try {
                    activity.startActivity(new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                } catch (Exception e) {
                    FileLog.e(e);
                }
            });
            builder.setNegativeButton(getString(R.string.Cancel), null);
            chat.showDialog(builder.create());
            return;
        }
        final AlertDialog progress = new AlertDialog(activity, AlertDialog.ALERT_TYPE_SPINNER);
        progress.showDelayed(300);
        final SendMessagesHelper.LocationProvider provider = new SendMessagesHelper.LocationProvider();
        provider.setDelegate(new SendMessagesHelper.LocationProvider.LocationProviderDelegate() {
            @Override
            public void onLocationAcquired(Location location) {
                progress.dismiss();
                whenFound.run(location);
            }

            @Override
            public void onUnableLocationAcquire() {
                progress.dismiss();
                BulletinFactory.of(chat).createSimpleBulletin(R.raw.error, getString(R.string.LoogriGramLocationNotFound)).show();
            }
        });
        provider.start();
    }

    private static TLRPC.TL_messageMediaGeo geoMedia(Location location) {
        final TLRPC.TL_messageMediaGeo media = new TLRPC.TL_messageMediaGeo();
        media.geo = geoPoint(location);
        return media;
    }

    private static TLRPC.TL_geoPoint geoPoint(Location location) {
        final TLRPC.TL_geoPoint point = new TLRPC.TL_geoPoint();
        point.lat = AndroidUtilities.fixLocationCoord(location.getLatitude());
        point._long = AndroidUtilities.fixLocationCoord(location.getLongitude());
        if (location.hasAccuracy()) {
            point.accuracy_radius = Math.round(location.getAccuracy());
            point.flags |= 1;
        }
        return point;
    }
}
