/*
 * This is the source code of Telegram for Android v. 1.3.x.
 * It is licensed under GNU GPL v. 2 or later.
 * You should have received a copy of the license in this archive (see LICENSE).
 *
 * Copyright Nikolai Kudashov, 2013-2018.
 */

package org.telegram.ui.Adapters;

import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.collection.LongSparseArray;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.LetterSectionCell;
import org.telegram.ui.Cells.ShadowSectionCell;
import org.telegram.ui.Cells.TextCell;
import org.telegram.ui.Cells.UserCell;
import org.telegram.ui.Components.RecyclerListView;

import java.util.ArrayList;

// LoogriGram: no contacts (2026-12-06, the user's request). This listed the
// contact list by letter or by last seen - only mutual contacts in one mode,
// with a chat's invite-by-link row in another, and an optional search row -
// for the new-message screen and the user picker. It lists the people we have
// private chats with now, most recent first
// (MessagesController.getPrivateChatUsers), under New Group and New Channel
// unless only users are wanted.
public class ContactsAdapter extends RecyclerListView.SectionsAdapter {

    private final int currentAccount = UserConfig.selectedAccount;
    private final Context mContext;
    private final boolean onlyUsers;
    private final LongSparseArray<TLRPC.User> ignoreUsers;
    private ArrayList<TLRPC.User> users;

    private static final int USER_CELL = 0;
    private static final int TEXT_CELL = 1;
    private static final int SHADOW_CELL = 2;

    public ContactsAdapter(Context context, boolean onlyUsers, LongSparseArray<TLRPC.User> usersToIgnore) {
        mContext = context;
        this.onlyUsers = onlyUsers;
        ignoreUsers = usersToIgnore;
        users = MessagesController.getInstance(currentAccount).getPrivateChatUsers();
    }

    @Override
    public void notifyDataSetChanged() {
        users = MessagesController.getInstance(currentAccount).getPrivateChatUsers();
        super.notifyDataSetChanged();
    }

    public boolean isEmpty() {
        return users.isEmpty();
    }

    private int usersSection() {
        return onlyUsers ? 0 : 1;
    }

    @Override
    public Object getItem(int section, int position) {
        if (section == usersSection() && position < users.size()) {
            return users.get(position);
        }
        return null;
    }

    @Override
    public boolean isEnabled(RecyclerView.ViewHolder holder, int section, int row) {
        if (section == usersSection()) {
            return row < users.size();
        }
        return row < 2;
    }

    @Override
    public int getSectionCount() {
        return onlyUsers ? 1 : 2;
    }

    @Override
    public int getCountForSection(int section) {
        if (section == usersSection()) {
            return users.size();
        }
        return 3;
    }

    @Override
    public View getSectionHeaderView(int section, View view) {
        if (view == null) {
            view = new LetterSectionCell(mContext);
        }
        ((LetterSectionCell) view).setLetter("");
        return view;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        switch (viewType) {
            case USER_CELL: {
                UserCell cell = new UserCell(mContext, 58, 1, false);
                cell.setCallCellStyle(58);
                view = cell;
                break;
            }
            case TEXT_CELL: {
                view = new TextCell(mContext);
                break;
            }
            case SHADOW_CELL:
            default:
                view = new ShadowSectionCell(mContext);
                break;
        }
        return new RecyclerListView.Holder(view);
    }

    @Override
    public void onBindViewHolder(int section, int position, RecyclerView.ViewHolder holder) {
        switch (holder.getItemViewType()) {
            case USER_CELL: {
                UserCell userCell = (UserCell) holder.itemView;
                userCell.setAvatarPadding(7, 1);
                TLRPC.User user = users.get(position);
                userCell.setData(user, null, null, 0);
                if (ignoreUsers != null) {
                    userCell.setAlpha(ignoreUsers.indexOfKey(user.id) >= 0 ? 0.5f : 1.0f);
                }
                break;
            }
            case TEXT_CELL: {
                TextCell textCell = (TextCell) holder.itemView;
                textCell.setColors(Theme.key_windowBackgroundWhiteBlackText, Theme.key_windowBackgroundWhiteBlackText);
                if (position == 0) {
                    textCell.setTextAndValueAndColorfulIcon(getString(R.string.NewGroup), "", false, R.drawable.settings_group, 0xFF1CA5ED, 0xFF1488E1, false);
                } else {
                    textCell.setTextAndValueAndColorfulIcon(getString(R.string.NewChannel), "", false, R.drawable.settings_channel, 0xFF55CA47, 0xFF27B434, false);
                }
                break;
            }
        }
    }

    @Override
    public int getItemViewType(int section, int position) {
        if (section == usersSection()) {
            return USER_CELL;
        }
        return position < 2 ? TEXT_CELL : SHADOW_CELL;
    }

    @Override
    public String getLetter(int position) {
        return null;
    }

    @Override
    public void getPositionForScrollProgress(RecyclerListView listView, float progress, int[] position) {
        position[0] = (int) (getItemCount() * progress);
        position[1] = 0;
    }
}
