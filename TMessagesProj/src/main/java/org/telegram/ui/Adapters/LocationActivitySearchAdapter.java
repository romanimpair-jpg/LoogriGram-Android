/*
 * This is the source code of Telegram for Android v. 5.x.x
 * It is licensed under GNU GPL v. 2 or later.
 * You should have received a copy of the license in this archive (see LICENSE).
 *
 * Copyright Nikolai Kudashov, 2013-2018.
 */

package org.telegram.ui.Adapters;

import android.content.Context;
import android.view.ViewGroup;

import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.LocationCell;
import org.telegram.ui.Components.FlickerLoadingView;
import org.telegram.ui.Components.RecyclerListView;

import androidx.recyclerview.widget.RecyclerView;

// LoogriGram: the venue bot's results only. The geocoded streets, cities and
// countries listed above them, under "Location on map", went with the story
// and Business pickers (see BaseLocationAdapter); so did hiding the results
// when the location permission was refused - the search is around the point
// the map shows, which needs no permission.
public class LocationActivitySearchAdapter extends BaseLocationAdapter {

    private Context mContext;
    private Theme.ResourcesProvider resourcesProvider;

    private FlickerLoadingView globalGradientView;
    public LocationActivitySearchAdapter(Context context, Theme.ResourcesProvider resourcesProvider) {
        super();

        mContext = context;
        this.resourcesProvider = resourcesProvider;

        globalGradientView = new FlickerLoadingView(context);
        globalGradientView.setIsSingleCell(true);
    }

    @Override
    public int getItemCount() {
        return isSearching() ? 3 : places.size();
    }

    public boolean isEmpty() { return places.size() == 0; }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new RecyclerListView.Holder(new LocationCell(mContext, false, resourcesProvider));
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        LocationCell locationCell = (LocationCell) holder.itemView;
        locationCell.setLocation(getItem(position), position, position != getItemCount() - 1);
    }

    public TLRPC.TL_messageMediaVenue getItem(int position) {
        if (!isSearching() && position >= 0 && position < places.size()) {
            return places.get(position);
        }
        return null;
    }

    @Override
    public boolean isEnabled(RecyclerView.ViewHolder holder) {
        return true;
    }

    @Override
    protected void notifyStartSearch(boolean wasSearching, int oldItemCount, boolean animated) {
        if (wasSearching)
            return;
        notifyDataSetChanged();
    }
}
