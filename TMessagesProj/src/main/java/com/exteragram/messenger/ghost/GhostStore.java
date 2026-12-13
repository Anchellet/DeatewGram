package com.exteragram.messenger.ghost;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;

import androidx.collection.LongSparseArray;

import com.exteragram.messenger.utils.GhostMode;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.MediaController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLRPC;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Local store for the "keep" features:
 * <ul>
 *   <li>deleted messages: the server deletion is ignored, the message stays and is marked;</li>
 *   <li>edit history: the previous text of an edited message is saved;</li>
 *   <li>one-time media: a copy is put into the gallery when the file is downloaded.</li>
 * </ul>
 * Everything lives in its own SQLite file (ghost.db), the Telegram database is not touched.
 */
public class GhostStore {

    public static class EditVersion {
        public int date;
        public String text;
    }

    private static final ExecutorService io = Executors.newSingleThreadExecutor();
    private static final Object lock = new Object();
    private static SQLiteDatabase db;

    private static volatile boolean loaded;
    private static boolean loading;

    // in-memory indexes, so the UI thread never has to touch the database
    @SuppressWarnings("unchecked")
    private static final HashMap<Long, HashSet<Integer>>[] deleted = new HashMap[UserConfig.MAX_ACCOUNT_COUNT];
    @SuppressWarnings("unchecked")
    private static final HashMap<Long, HashSet<Integer>>[] edited = new HashMap[UserConfig.MAX_ACCOUNT_COUNT];
    private static final HashSet<String> savedOneTime = new HashSet<>();

    static {
        for (int i = 0; i < UserConfig.MAX_ACCOUNT_COUNT; i++) {
            deleted[i] = new HashMap<>();
            edited[i] = new HashMap<>();
        }
    }

    private static SQLiteDatabase db() {
        synchronized (lock) {
            if (db == null || !db.isOpen()) {
                db = ApplicationLoader.applicationContext.openOrCreateDatabase("ghost.db", Context.MODE_PRIVATE, null);
                db.execSQL("CREATE TABLE IF NOT EXISTS deleted(acc INTEGER, dlg INTEGER, mid INTEGER, ts INTEGER, PRIMARY KEY(acc, dlg, mid))");
                db.execSQL("CREATE TABLE IF NOT EXISTS edits(acc INTEGER, dlg INTEGER, mid INTEGER, ts INTEGER, txt TEXT)");
                db.execSQL("CREATE INDEX IF NOT EXISTS edits_idx ON edits(acc, dlg, mid)");
            }
            return db;
        }
    }

    /** Loads the in-memory indexes in the background (once). */
    public static void init() {
        synchronized (lock) {
            if (loaded || loading) {
                return;
            }
            loading = true;
        }
        io.execute(() -> {
            try {
                SQLiteDatabase d = db();
                Cursor c = d.rawQuery("SELECT acc, dlg, mid FROM deleted", null);
                while (c.moveToNext()) {
                    put(deleted, c.getInt(0), c.getLong(1), c.getInt(2));
                }
                c.close();
                c = d.rawQuery("SELECT DISTINCT acc, dlg, mid FROM edits", null);
                while (c.moveToNext()) {
                    put(edited, c.getInt(0), c.getLong(1), c.getInt(2));
                }
                c.close();
            } catch (Throwable e) {
                FileLog.e(e);
            }
            loaded = true;
            for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
                if (UserConfig.getInstance(a).isClientActivated()) {
                    notifyChanged(a);
                }
            }
        });
    }

    private static void put(HashMap<Long, HashSet<Integer>>[] index, int account, long dialog, int mid) {
        if (account < 0 || account >= index.length) {
            return;
        }
        synchronized (index) {
            HashSet<Integer> set = index[account].get(dialog);
            if (set == null) {
                set = new HashSet<>();
                index[account].put(dialog, set);
            }
            set.add(mid);
        }
    }

    private static boolean has(HashMap<Long, HashSet<Integer>>[] index, int account, long dialog, int mid) {
        if (!loaded) {
            init();
            return false;
        }
        if (account < 0 || account >= index.length) {
            return false;
        }
        synchronized (index) {
            HashSet<Integer> set = index[account].get(dialog);
            return set != null && set.contains(mid);
        }
    }

    private static void notifyChanged(int account) {
        AndroidUtilities.runOnUIThread(() -> NotificationCenter.getInstance(account).postNotificationName(NotificationCenter.ghostMessagesChanged));
    }

    /** Non-channel messages share one id space per account (dialog key 0), channel ones are keyed by -channelId. */
    private static long deletedKey(MessageObject m) {
        long channelId = m.messageOwner != null && m.messageOwner.peer_id != null ? m.messageOwner.peer_id.channel_id : 0;
        return channelId != 0 ? -channelId : 0;
    }

    // ------------------------------------------------------------------ deleted messages

    /**
     * Called with the batch of server-side deletions. When "keep deleted" is on, the ids are remembered
     * and removed from the batch, so the normal code path does not delete them. Returns the (possibly null) batch.
     */
    public static LongSparseArray<ArrayList<Integer>> keepDeleted(int account, LongSparseArray<ArrayList<Integer>> batch) {
        if (batch == null || !GhostMode.keepDeleted()) {
            return batch;
        }
        final ArrayList<long[]> rows = new ArrayList<>();
        for (int a = 0, size = batch.size(); a < size; a++) {
            long key = batch.keyAt(a);
            ArrayList<Integer> ids = batch.valueAt(a);
            if (ids == null) {
                continue;
            }
            for (int i = 0; i < ids.size(); i++) {
                put(deleted, account, key, ids.get(i));
                rows.add(new long[]{key, ids.get(i)});
            }
        }
        final int now = (int) (System.currentTimeMillis() / 1000);
        io.execute(() -> {
            try {
                SQLiteDatabase d = db();
                d.beginTransaction();
                try {
                    for (long[] r : rows) {
                        ContentValues v = new ContentValues();
                        v.put("acc", account);
                        v.put("dlg", r[0]);
                        v.put("mid", r[1]);
                        v.put("ts", now);
                        d.insertWithOnConflict("deleted", null, v, SQLiteDatabase.CONFLICT_IGNORE);
                    }
                    d.setTransactionSuccessful();
                } finally {
                    d.endTransaction();
                }
            } catch (Throwable e) {
                FileLog.e(e);
            }
        });
        notifyChanged(account);
        return null; // nothing is deleted
    }

    public static boolean isDeleted(MessageObject m) {
        if (m == null || m.messageOwner == null || m.getId() <= 0) {
            return false;
        }
        return has(deleted, m.currentAccount, deletedKey(m), m.getId());
    }

    // ------------------------------------------------------------------ edit history

    /** Must run on the MessagesStorage queue, before the edited messages are written. */
    public static void recordEdits(int account, MessagesStorage storage, long dialogId, List<TLRPC.Message> newMessages) {
        try {
            SQLiteDatabase d = db();
            boolean changed = false;
            for (TLRPC.Message msg : newMessages) {
                TLRPC.Message old = storage.ghostGetMessage(dialogId, msg.id);
                if (old == null) {
                    continue;
                }
                String oldText = old.message == null ? "" : old.message;
                String newText = msg.message == null ? "" : msg.message;
                if (oldText.equals(newText)) {
                    continue;
                }
                ContentValues v = new ContentValues();
                v.put("acc", account);
                v.put("dlg", dialogId);
                v.put("mid", msg.id);
                v.put("ts", old.edit_date != 0 ? old.edit_date : old.date);
                v.put("txt", oldText);
                d.insert("edits", null, v);
                put(edited, account, dialogId, msg.id);
                changed = true;
            }
            if (changed) {
                notifyChanged(account);
            }
        } catch (Throwable e) {
            FileLog.e(e);
        }
    }

    public static boolean hasEdits(MessageObject m) {
        if (m == null) {
            return false;
        }
        return has(edited, m.currentAccount, m.getDialogId(), m.getId());
    }

    public static ArrayList<EditVersion> getEdits(MessageObject m) {
        ArrayList<EditVersion> result = new ArrayList<>();
        try {
            Cursor c = db().rawQuery("SELECT ts, txt FROM edits WHERE acc=? AND dlg=? AND mid=? ORDER BY ts ASC, rowid ASC",
                    new String[]{String.valueOf(m.currentAccount), String.valueOf(m.getDialogId()), String.valueOf(m.getId())});
            while (c.moveToNext()) {
                EditVersion v = new EditVersion();
                v.date = c.getInt(0);
                v.text = c.getString(1) == null ? "" : c.getString(1);
                result.add(v);
            }
            c.close();
        } catch (Throwable e) {
            FileLog.e(e);
        }
        return result;
    }

    // ------------------------------------------------------------------ one-time media

    /** Called when a file finished downloading. Copies it to the gallery if it belongs to one-time media. */
    public static void saveOneTime(MessageObject m, File file) {
        if (m == null || file == null || m.messageOwner == null || !file.exists()) {
            return;
        }
        // regular chats only; secret chats keep their own promise
        if (!(m.messageOwner instanceof TLRPC.TL_message) || !m.isSecretMedia()) {
            return;
        }
        if (file.length() < 8 * 1024) {
            return; // thumbnails and previews
        }
        final String path = file.getAbsolutePath();
        synchronized (savedOneTime) {
            if (!savedOneTime.add(path)) {
                return;
            }
        }
        final int type = m.isVideo() || m.isRoundVideo() ? 1 : (MessageObject.getMedia(m.messageOwner) instanceof TLRPC.TL_messageMediaPhoto ? 0 : 2);
        io.execute(() -> {
            try {
                if (Build.VERSION.SDK_INT >= 29) {
                    MediaController.saveFileInternal(type, file, null);
                } else {
                    File dir = new File(ApplicationLoader.applicationContext.getExternalFilesDir(null), "One-time");
                    if (!dir.exists() && !dir.mkdirs()) {
                        return;
                    }
                    File out = new File(dir, file.getName());
                    try (FileInputStream in = new FileInputStream(file); FileOutputStream os = new FileOutputStream(out)) {
                        byte[] buf = new byte[64 * 1024];
                        int n;
                        while ((n = in.read(buf)) > 0) {
                            os.write(buf, 0, n);
                        }
                    }
                }
            } catch (Throwable e) {
                FileLog.e(e);
            }
        });
    }
}
