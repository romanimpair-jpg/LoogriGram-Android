package org.telegram.ui.Components;

import static org.telegram.messenger.LocaleController.getString;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.LocationController;
import org.telegram.messenger.R;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.LocationActivity;

import java.util.ArrayList;

// LoogriGram: what 📎 → Location offers (the user, 2026-12-13). The location is read only
// after the user picks something that needs it, through Android's own permission dialog -
// "Only this time" included - and nothing here is remembered:
// - My current location: found once and sent after the user confirms it;
// - Share live location: for a period the user chooses; LocationController and its
//   notification service keep it updated until it ends or is stopped;
// - Choose on the map: LoogriGram's own OpenStreetMap map, always the last choice.
//   It opens without the user's location, which it reads only when its location
//   button is tapped, so it works with no permission at all.
// Installed maps apps join this list, before the map, in their own commit.
public final class LoogriGramLocationChooser {

    private static final int ITEM_CURRENT = 0;
    private static final int ITEM_LIVE = 1;
    private static final int ITEM_MAP = 2;

    private LoogriGramLocationChooser() {
    }

    public static void show(ChatActivity chat) {
        final Activity activity = chat.getParentActivity();
        if (activity == null) {
            return;
        }
        final ArrayList<Integer> ids = new ArrayList<>();
        final ArrayList<CharSequence> items = new ArrayList<>();
        ids.add(ITEM_CURRENT);
        items.add(getString(R.string.LoogriGramLocationCurrent));
        // A live location cannot be scheduled.
        if (!chat.isInScheduleMode()) {
            ids.add(ITEM_LIVE);
            items.add(getString(R.string.LoogriGramLocationLive));
        }
        ids.add(ITEM_MAP);
        items.add(getString(R.string.LoogriGramLocationMap));
        final AlertDialog.Builder builder = new AlertDialog.Builder(activity, chat.getResourceProvider());
        builder.setTitle(getString(R.string.ChatLocation));
        builder.setItems(items.toArray(new CharSequence[0]), (dialog, which) -> {
            final int id = ids.get(which);
            if (id == ITEM_CURRENT) {
                withLocation(chat, location -> confirmCurrent(chat, location));
            } else if (id == ITEM_LIVE) {
                chooseLivePeriod(chat);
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
