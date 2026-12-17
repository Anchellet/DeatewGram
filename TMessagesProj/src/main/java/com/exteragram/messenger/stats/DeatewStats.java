package com.exteragram.messenger.stats;

import android.content.Context;
import android.content.SharedPreferences;

import com.exteragram.messenger.ExteraConfig;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserConfig;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

/**
 * Local chat statistics. Only counters are kept (never message text).
 * Layout of a record: [0..23] messages per hour, [24] incoming, [25] outgoing,
 * [26] sum of reply seconds, [27] number of replies, [28] time of the unanswered incoming message.
 */
public class DeatewStats implements NotificationCenter.NotificationCenterDelegate {

    public static final int SIZE = 29;
    private static final DeatewStats INSTANCE = new DeatewStats();
    private static boolean started;

    public static class Entry {
        public long dialogId;
        public long[] data;
        public long total() {
            return data[24] + data[25];
        }
    }

    public static void init() {
        if (started) {
            return;
        }
        started = true;
        for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
            NotificationCenter.getInstance(a).addObserver(INSTANCE, NotificationCenter.didReceiveNewMessages);
        }
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("deatew_stats", Context.MODE_PRIVATE);
    }

    private static long[] parse(String value) {
        long[] result = new long[SIZE];
        if (value != null) {
            String[] parts = value.split(",");
            for (int i = 0; i < parts.length && i < SIZE; i++) {
                try {
                    result[i] = Long.parseLong(parts[i]);
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return result;
    }

    public static long[] get(int account, long dialogId) {
        return parse(prefs().getString(account + "_" + dialogId, null));
    }

    public static List<Entry> list(int account) {
        ArrayList<Entry> result = new ArrayList<>();
        final String prefix = account + "_";
        for (Map.Entry<String, ?> e : prefs().getAll().entrySet()) {
            if (e.getKey().startsWith(prefix) && e.getValue() instanceof String) {
                try {
                    Entry entry = new Entry();
                    entry.dialogId = Long.parseLong(e.getKey().substring(prefix.length()));
                    entry.data = parse((String) e.getValue());
                    result.add(entry);
                } catch (NumberFormatException ignored) {
                }
            }
        }
        result.sort((a, b) -> Long.compare(b.total(), a.total()));
        return result;
    }

    public static void reset() {
        prefs().edit().clear().apply();
    }

    @Override
    @SuppressWarnings("unchecked")
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id != NotificationCenter.didReceiveNewMessages || !ExteraConfig.getDeatewStatsEnabled() || args.length < 2) {
            return;
        }
        final long dialogId = (Long) args[0];
        if (dialogId == UserConfig.getInstance(account).getClientUserId()) {
            return;
        }
        if (ExteraConfig.getDeatewStatsPrivateOnly() && dialogId <= 0) {
            return;
        }
        if (args.length > 2 && args[2] instanceof Boolean && (Boolean) args[2]) {
            return;
        }
        final ArrayList<MessageObject> messages = (ArrayList<MessageObject>) args[1];
        if (messages == null || messages.isEmpty()) {
            return;
        }
        final String key = account + "_" + dialogId;
        final long[] s = parse(prefs().getString(key, null));
        final Calendar calendar = Calendar.getInstance();
        for (MessageObject message : messages) {
            if (message == null || message.messageOwner == null || message.messageOwner.action != null) {
                continue;
            }
            final long date = message.messageOwner.date;
            calendar.setTimeInMillis(date * 1000);
            s[calendar.get(Calendar.HOUR_OF_DAY)]++;
            if (message.isOut()) {
                s[25]++;
                if (s[28] > 0) {
                    final long delta = date - s[28];
                    if (delta > 0 && delta < 86400) {
                        s[26] += delta;
                        s[27]++;
                    }
                    s[28] = 0;
                }
            } else {
                s[24]++;
                if (s[28] == 0) {
                    s[28] = date;
                }
            }
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < SIZE; i++) {
            if (i > 0) {
                builder.append(',');
            }
            builder.append(s[i]);
        }
        prefs().edit().putString(key, builder.toString()).apply();
    }
}
