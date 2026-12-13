/*
 * This is the source code of Telegram for Android v. 5.x.x
 * It is licensed under GNU GPL v. 2 or later.
 * You should have received a copy of the license in this archive (see LICENSE).
 *
 * Copyright Nikolai Kudashov, 2013-2018.
 */

package org.telegram.ui.Adapters;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import org.telegram.messenger.LocaleController;
import org.telegram.messenger.LocationController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.HeaderCell;
import org.telegram.ui.Cells.LocationCell;
import org.telegram.ui.Cells.LocationDirectionCell;
import org.telegram.ui.Cells.LocationLoadingCell;
import org.telegram.ui.Cells.LocationPoweredCell;
import org.telegram.ui.Cells.SendLocationCell;
import org.telegram.ui.Cells.ShadowSectionCell;
import org.telegram.ui.Cells.SharingLiveLocationCell;
import org.telegram.ui.Components.CombinedDrawable;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.LocationActivity;

import java.util.ArrayList;

import androidx.recyclerview.widget.RecyclerView;

public class LocationActivityAdapter extends BaseLocationAdapter {

    private int currentAccount = UserConfig.selectedAccount;
    private Context mContext;
    private int overScrollHeight;
    private SendLocationCell sendLocationCell;
    private Location gpsLocation;
    private Location customLocation;
    private int locationType;
    private long dialogId;
    private int shareLiveLocationPotistion = -1;
    private MessageObject currentMessageObject;
    private TLRPC.TL_channelLocation chatLocation;
    private ArrayList<LocationActivity.LiveLocation> currentLiveLocations = new ArrayList<>();
    private boolean needEmptyView;

    private Runnable updateRunnable;
    private final Theme.ResourcesProvider resourcesProvider;

    public boolean animated = true;
    public boolean isPollAttach;

    // LoogriGram: no story, Business or group-picking modes (the features are
    // gone), no address lookup and no "location denied" state - the list is
    // the same whether or not the app may read the location, which it does
    // only when the user taps for it.
    public LocationActivityAdapter(Context context, int type, long did, boolean emptyView, Theme.ResourcesProvider resourcesProvider) {
        super();
        mContext = context;
        locationType = type;
        dialogId = did;
        needEmptyView = emptyView;
        this.resourcesProvider = resourcesProvider;
    }

    public void setOverScrollHeight(int value) {
        overScrollHeight = value;
        if (emptyCell != null) {
            RecyclerView.LayoutParams lp = (RecyclerView.LayoutParams) emptyCell.getLayoutParams();
            if (lp == null) {
                lp = new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, overScrollHeight);
            } else {
                lp.height = overScrollHeight;
            }
            emptyCell.setLayoutParams(lp);
            emptyCell.forceLayout();
        }
    }

    public void setUpdateRunnable(Runnable runnable) {
        updateRunnable = runnable;
    }

    public void setGpsLocation(Location location) {
        boolean notSet = gpsLocation == null;
        gpsLocation = location;
        if (notSet && shareLiveLocationPotistion > 0) {
            notifyItemChanged(shareLiveLocationPotistion);
        }
        if (currentMessageObject != null) {
            notifyItemChanged(1, new Object());
            updateLiveLocations();
        } else if (locationType != 2) {
            updateCell();
        } else {
            updateLiveLocations();
        }
    }

    public void updateLiveLocationCell() {
        if (shareLiveLocationPotistion > 0) {
            notifyItemChanged(shareLiveLocationPotistion);
        }
    }

    public void updateLiveLocations() {
        if (!currentLiveLocations.isEmpty()) {
            notifyItemRangeChanged(2, currentLiveLocations.size(), new Object());
        }
    }

    public void setCustomLocation(Location location) {
        customLocation = location;
        updateCell();
    }

    public void setLiveLocations(ArrayList<LocationActivity.LiveLocation> liveLocations) {
        currentLiveLocations = new ArrayList<>(liveLocations);
        long uid = UserConfig.getInstance(currentAccount).getClientUserId();
        for (int a = 0; a < currentLiveLocations.size(); a++) {
            if (currentLiveLocations.get(a).id == uid || currentLiveLocations.get(a).object.out) {
                currentLiveLocations.remove(a);
                break;
            }
        }
        notifyDataSetChanged();
    }

    public void setMessageObject(MessageObject messageObject) {
        currentMessageObject = messageObject;
        notifyDataSetChanged();
    }

    public void setChatLocation(TLRPC.TL_channelLocation location) {
        chatLocation = location;
    }

    private void updateCell() {
        if (sendLocationCell != null) {
            if (customLocation != null) {
                // LoogriGram: the pin is named by its coordinates. Upstream looked its
                // address up with Android's Geocoder, which on a phone with Google's
                // services sends the point to Google.
                String address = LocationActivity.formatCoordinates(customLocation.getLatitude(), customLocation.getLongitude());
                if (isPollAttach) {
                    sendLocationCell.setText(LocaleController.getString(R.string.AttachSelectedLocation), address);
                } else {
                    sendLocationCell.setText(LocaleController.getString(R.string.SendSelectedLocation), address);
                }
                sendLocationCell.setHasLocation(true);
            } else if (gpsLocation != null) {
                sendLocationCell.setText(LocaleController.getString(R.string.SendLocation), LocaleController.formatString(R.string.AccurateTo, LocaleController.formatPluralString("Meters", (int) gpsLocation.getAccuracy())));
                sendLocationCell.setHasLocation(true);
            } else {
                sendLocationCell.setText(LocaleController.getString(R.string.SendLocation), "");
                sendLocationCell.setHasLocation(false);
            }
        }
    }

    protected void onDirectionClick() {

    }

    @Override
    public int getItemCount() {
        int count;
        if (locationType == LocationActivity.LOCATION_TYPE_LIVE_VIEW) {
            count = 2;
        } else if (locationType == LocationActivity.LOCATION_TYPE_GROUP_VIEW) {
            count = 2;
        } else if (currentMessageObject != null) {
            count = 2 + (currentLiveLocations.isEmpty() ? 1 : currentLiveLocations.size() + 3);
        } else if (locationType == LocationActivity.LOCATION_TYPE_LIVE) {
            LocationController.SharingLocationInfo currentInfo = LocationController.getInstance(currentAccount).getSharingLocationInfo(dialogId);
            count = 2 + currentLiveLocations.size() + (currentInfo != null && currentInfo.period != 0x7FFFFFFF ? 1 : 0);
        } else {
            // LoogriGram: nearby places only once the user asked for them - "Places
            // in this area" or the search field; until then the list ends after the
            // send rows instead of showing placeholders for a search that never runs.
            if (!searched) {
                count = locationType == LocationActivity.LOCATION_TYPE_SEND_WITH_LIVE ? 3 : 2;
                count += needEmptyView ? 1 : 0;
            } else if (searching || places.isEmpty()) {
                count = locationType == LocationActivity.LOCATION_TYPE_SEND ? 5 : 6;
                count += (searching ? 2 : 0) + (needEmptyView ? 1 : 0);
            } else {
                count = locationType == LocationActivity.LOCATION_TYPE_SEND_WITH_LIVE ? 6 : 5;
                count += places.size() + (needEmptyView ? 1 : 0);
            }
        }
        return count;
    }

    private FrameLayout emptyCell;

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view;
        switch (viewType) {
            case VIEW_TYPE_PADDING:
//                view = emptyCell = new EmptyCell(mContext) {
//                    @Override
//                    public ViewPropertyAnimator animate() {
//                        ViewPropertyAnimator animator = super.animate();
//                        if (Build.VERSION.SDK_INT >= 19) {
//                            animator.setUpdateListener(animation -> {
//                                if (updateRunnable != null) {
//                                    updateRunnable.run();
//                                }
//                            });
//                        }
//                        return animator;
//                    }
//                };
                view = emptyCell = new FrameLayout(mContext);
                emptyCell.setTag(RecyclerListView.TAG_NOT_SECTION);
                emptyCell.setLayoutParams(new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, overScrollHeight));
                break;
            case VIEW_TYPE_SEND_LOCATION:
                view = new SendLocationCell(mContext, false, false, resourcesProvider);
                break;
            case VIEW_TYPE_HEADER:
                view = new HeaderCell(mContext, resourcesProvider);
                break;
            case VIEW_TYPE_LOCATION:
                LocationCell locationCell = new LocationCell(mContext, false, resourcesProvider);
                view = locationCell;
                break;
            case VIEW_TYPE_LOADING:
                view = new LocationLoadingCell(mContext, resourcesProvider);
                break;
            case VIEW_TYPE_FOOTER:
                view = new LocationPoweredCell(mContext, resourcesProvider);
                break;
            case VIEW_TYPE_LIVE_LOCATION: {
                SendLocationCell cell = new SendLocationCell(mContext, true, false, resourcesProvider);
                cell.setDialogId(dialogId);
                view = cell;
                break;
            }
            case VIEW_TYPE_DELETE_LIVE_LOCATION: {
                SendLocationCell cell = new SendLocationCell(mContext, true, true, resourcesProvider);
                cell.setDialogId(dialogId);
                view = cell;
                break;
            }
            case VIEW_TYPE_SHARING:
                view = new SharingLiveLocationCell(mContext, true, locationType == LocationActivity.LOCATION_TYPE_GROUP_VIEW || locationType == 3 ? 16 : 54, resourcesProvider);
                break;
            case VIEW_TYPE_DIRECTION: {
                LocationDirectionCell cell = new LocationDirectionCell(mContext, resourcesProvider);
                cell.setOnButtonClick(v -> onDirectionClick());
                view = cell;
                break;
            }
            case VIEW_TYPE_SHADOW: {
                view = new ShadowSectionCell(mContext);
                Drawable drawable = Theme.getThemedDrawableByKey(mContext, R.drawable.greydivider_bottom, Theme.key_windowBackgroundGrayShadow);
                CombinedDrawable combinedDrawable = new CombinedDrawable(new ColorDrawable(getThemedColor(Theme.key_windowBackgroundGray)), drawable);
                combinedDrawable.setFullsize(true);
                // view.setBackgroundDrawable(combinedDrawable);
                break;
            }
            case VIEW_TYPE_EMPTY:
            default: {
                view = new View(mContext);
                break;
            }
        }
        return new RecyclerListView.Holder(view);
    }

    public static final int VIEW_TYPE_PADDING = 0;
    public static final int VIEW_TYPE_SEND_LOCATION = 1;
    public static final int VIEW_TYPE_HEADER = 2;
    public static final int VIEW_TYPE_LOCATION = 3;
    public static final int VIEW_TYPE_LOADING = 4;
    public static final int VIEW_TYPE_FOOTER = 5;
    public static final int VIEW_TYPE_LIVE_LOCATION = 6;
    public static final int VIEW_TYPE_DELETE_LIVE_LOCATION = 7;
    public static final int VIEW_TYPE_SHARING = 8;
    public static final int VIEW_TYPE_DIRECTION = 9;
    public static final int VIEW_TYPE_SHADOW = 10;
    public static final int VIEW_TYPE_EMPTY = 11;

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        switch (holder.getItemViewType()) {
            case VIEW_TYPE_PADDING:
                RecyclerView.LayoutParams lp = (RecyclerView.LayoutParams) holder.itemView.getLayoutParams();
                if (lp == null) {
                    lp = new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, overScrollHeight);
                } else {
                    lp.height = overScrollHeight;
                }
                holder.itemView.setLayoutParams(lp);
                break;
            case VIEW_TYPE_SEND_LOCATION:
                sendLocationCell = (SendLocationCell) holder.itemView;
                updateCell();
                break;
            case VIEW_TYPE_HEADER: {
                HeaderCell cell = (HeaderCell) holder.itemView;
                if (currentMessageObject != null) {
                    cell.setText(LocaleController.getString(R.string.LiveLocations));
                } else {
                    cell.setText(LocaleController.getString(R.string.NearbyVenue));
                }
                break;
            }
            case VIEW_TYPE_LOCATION: {
                LocationCell cell = (LocationCell) holder.itemView;

                position -= locationType == 0 ? 4 : 5;
                TLRPC.TL_messageMediaVenue place = null;
                if (searched && position >= 0 && position < places.size()) {
                    place = places.get(position);
                }
                cell.setLocation(place, position, true);
                break;
            }
            case VIEW_TYPE_LOADING:
                ((LocationLoadingCell) holder.itemView).setLoading(searching);
                break;
            case VIEW_TYPE_LIVE_LOCATION:
                SendLocationCell cell2 = (SendLocationCell) holder.itemView;
                cell2.setHasLocation(gpsLocation != null);
                cell2.useDivider = position + 1 < getItemCount() && getItemViewType(position + 1) == VIEW_TYPE_DELETE_LIVE_LOCATION;
                cell2.invalidate();
                break;
            case VIEW_TYPE_DELETE_LIVE_LOCATION:
                ((SendLocationCell) holder.itemView).setHasLocation(gpsLocation != null);
                break;
            case VIEW_TYPE_SHARING:
                SharingLiveLocationCell locationCell = (SharingLiveLocationCell) holder.itemView;
                if (locationType == LocationActivity.LOCATION_TYPE_LIVE_VIEW) {
                    locationCell.setDialog(currentMessageObject, gpsLocation);
                } else if (chatLocation != null) {
                    locationCell.setDialog(dialogId, chatLocation);
                } else if (currentMessageObject != null && position == 1) {
                    locationCell.setDialog(currentMessageObject, gpsLocation);
                } else {
                    int index = position - (currentMessageObject != null ? 5 : 2);
                    LocationController.SharingLocationInfo currentInfo = LocationController.getInstance(currentAccount).getSharingLocationInfo(dialogId);
                    if (currentInfo != null && currentInfo.period != 0x7FFFFFFF) {
                        index--;
                    }
                    if (index < 0 || index >= currentLiveLocations.size())
                        return;
                    locationCell.setDialog(currentLiveLocations.get(index), gpsLocation);
                }
                break;
            case VIEW_TYPE_EMPTY:
                View emptyView = holder.itemView;
                emptyView.setBackgroundColor(Theme.getColor(Theme.key_dialogBackground, resourcesProvider));
                break;
        }
    }

    public Object getItem(int i) {
        if (currentMessageObject != null) {
            if (i == 1) {
                return currentMessageObject;
            } else if (i > 4 && i < places.size() + 4) {
                return currentLiveLocations.get(i - 5);
            }
        } else if (locationType == LocationActivity.LOCATION_TYPE_LIVE) {
            int start = 2;
            LocationController.SharingLocationInfo currentInfo = LocationController.getInstance(currentAccount).getSharingLocationInfo(dialogId);
            if (currentInfo != null && currentInfo.period != 0x7FFFFFFF) {
                start++;
            }
            if (i >= start) {
                return currentLiveLocations.get(i - start);
            }
            return null;
        } else if (locationType == LocationActivity.LOCATION_TYPE_SEND_WITH_LIVE) {
            if (i > 4 && i < places.size() + 5) {
                return places.get(i - 5);
            }
        } else {
            if (i > 3 && i < places.size() + 4) {
                return places.get(i - 4);
            }
        }
        return null;
    }

    @Override
    public int getItemViewType(int position) {
        if (position == 0) {
            return VIEW_TYPE_PADDING;
        }
        if (locationType == LocationActivity.LOCATION_TYPE_LIVE_VIEW) {
            return VIEW_TYPE_SHARING;
        }
        if (needEmptyView && position == getItemCount() - 1) {
            return VIEW_TYPE_EMPTY;
        }
        if (locationType == LocationActivity.LOCATION_TYPE_GROUP_VIEW) {
            return VIEW_TYPE_SHARING;
        }
        LocationController.SharingLocationInfo currentInfo = null;
        if (locationType == LocationActivity.LOCATION_TYPE_LIVE || locationType == LocationActivity.LOCATION_TYPE_SEND_WITH_LIVE) {
            currentInfo = LocationController.getInstance(currentAccount).getSharingLocationInfo(dialogId);
        }
        if (currentMessageObject != null) {
            if (currentLiveLocations.isEmpty()) {
                if (position == 2) {
                    return VIEW_TYPE_DIRECTION;
                }
            } else {
                if (position == 2) {
                    return VIEW_TYPE_SHADOW;
                } else if (position == 3) {
                    return VIEW_TYPE_HEADER;
                } else if (position == 4) {
                    shareLiveLocationPotistion = position;
                    return VIEW_TYPE_LIVE_LOCATION;
                }
            }
            return VIEW_TYPE_SHARING;
        }
        if (locationType == LocationActivity.LOCATION_TYPE_LIVE) {
            if (position == 2 && currentInfo != null && currentInfo.period != 0x7FFFFFFF) {
                return VIEW_TYPE_DELETE_LIVE_LOCATION;
            }
            if (position == 1) {
                if (currentInfo != null && currentInfo.period == 0x7FFFFFFF) {
                    return VIEW_TYPE_DELETE_LIVE_LOCATION;
                }
                shareLiveLocationPotistion = position;
                return VIEW_TYPE_LIVE_LOCATION;
            } else {
                return VIEW_TYPE_SHARING;
            }
        }
        if (locationType == LocationActivity.LOCATION_TYPE_SEND_WITH_LIVE) {
            if (position == 1) {
                return VIEW_TYPE_SEND_LOCATION;
            } else if (position == LocationActivity.LOCATION_TYPE_LIVE) {
                if (currentInfo != null) {
                    shareLiveLocationPotistion = -1;
                    return VIEW_TYPE_DELETE_LIVE_LOCATION;
                } else {
                    shareLiveLocationPotistion = position;
                    return VIEW_TYPE_LIVE_LOCATION;
                }
            } else if (position == 3) {
                return VIEW_TYPE_SHADOW;
            } else if (position == 4) {
                return VIEW_TYPE_HEADER;
            } else if (searching || places.isEmpty() || !searched) {
                if (position <= 4 + 3 && (searching || !searched))
                    return VIEW_TYPE_LOCATION;
                return VIEW_TYPE_LOADING;
            } else if (position == places.size() + 5) {
                return VIEW_TYPE_FOOTER;
            }
        } else {
            int i = 4;
            int placesCount = places.size();
            if (position == 1) {
                return VIEW_TYPE_SEND_LOCATION;
            } else if (position == 2) {
                return VIEW_TYPE_SHADOW;
            } else if (position == 3) {
                return VIEW_TYPE_HEADER;
            } else if (searching || places.isEmpty()) {
                if (position <= 3 + 3 && (searching || !searched))
                    return VIEW_TYPE_LOCATION;
                return VIEW_TYPE_LOADING;
            } else if (position == placesCount + i) {
                return VIEW_TYPE_FOOTER;
            }
        }
        return VIEW_TYPE_LOCATION;
    }

    @Override
    public boolean isEnabled(RecyclerView.ViewHolder holder) {
        int viewType = holder.getItemViewType();
        if (viewType == VIEW_TYPE_LIVE_LOCATION) {
            return !(LocationController.getInstance(currentAccount).getSharingLocationInfo(dialogId) == null && gpsLocation == null);
        }
        return viewType == VIEW_TYPE_SEND_LOCATION || viewType == VIEW_TYPE_LOCATION || viewType == VIEW_TYPE_SHARING || viewType == VIEW_TYPE_DELETE_LIVE_LOCATION;
    }

    private int getThemedColor(int key) {
        return Theme.getColor(key, resourcesProvider);
    }
}