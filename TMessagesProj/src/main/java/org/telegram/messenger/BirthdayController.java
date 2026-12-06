package org.telegram.messenger;

import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;

import java.util.Calendar;

// LoogriGram: no contacts (2026-12-06). This loaded and kept our contacts'
// birthdays (account.getBirthdays) whenever the chat list opened, for the
// hint over the chats and the contact list's birthday rows, both gone. What
// is left is whether a birthday is today, for a profile's birthday row.
public class BirthdayController {

    public static boolean isToday(TLRPC.UserFull userFull) {
        if (userFull == null) return false;
        return isToday(userFull.birthday) && !UserObject.areGiftsDisabled(userFull);
    }

    public static boolean isToday(TL_account.TL_birthday birthday) {
        if (birthday == null) return false;
        Calendar calendar = Calendar.getInstance();
        int todayDay = calendar.get(Calendar.DAY_OF_MONTH);
        int todayMonth = 1 + calendar.get(Calendar.MONTH);
        return birthday.day == todayDay && birthday.month == todayMonth;
    }
}
