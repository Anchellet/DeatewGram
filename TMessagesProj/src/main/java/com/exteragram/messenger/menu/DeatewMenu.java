package com.exteragram.messenger.menu;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/** Extra message menu buttons: visibility settings and locally hidden messages. */
public class DeatewMenu {

    public static final String FORWARD_NOQUOTE = "forwardNoQuote";
    public static final String HIDE = "hide";
    public static final String FROM_AUTHOR = "fromAuthor";
    public static final String REMIND = "remind";
    public static final String REPLY_PRIVATE = "replyPrivate";

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("deatew_menu", Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(String key) {
        return prefs().getBoolean(key, true);
    }

    public static void setEnabled(String key, boolean value) {
        prefs().edit().putBoolean(key, value).apply();
    }

    public static String optionKey(int option) {
        return "opt_" + option;
    }

    /** Removes disabled buttons; never leaves the menu empty. */
    public static void filter(ArrayList<Integer> icons, ArrayList<CharSequence> items, ArrayList<Integer> options) {
        ArrayList<Integer> disabled = new ArrayList<>();
        for (int i = 0; i < options.size(); i++) {
            if (!isEnabled(optionKey(options.get(i)))) {
                disabled.add(i);
            }
        }
        if (disabled.size() == options.size() || icons.size() != options.size() || items.size() != options.size()) {
            return;
        }
        for (int i = disabled.size() - 1; i >= 0; i--) {
            int index = disabled.get(i);
            icons.remove(index);
            items.remove(index);
            options.remove(index);
        }
    }

    public static void resetButtons() {
        SharedPreferences.Editor editor = prefs().edit();
        for (String key : prefs().getAll().keySet()) {
            if (!key.startsWith("hidden_")) {
                editor.remove(key);
            }
        }
        editor.apply();
    }

    private static String hiddenKey(int account, long dialogId) {
        return "hidden_" + account + "_" + dialogId;
    }

    public static Set<String> getHidden(int account, long dialogId) {
        return prefs().getStringSet(hiddenKey(account, dialogId), new HashSet<>());
    }

    public static boolean isHidden(int account, long dialogId, int messageId) {
        return getHidden(account, dialogId).contains(String.valueOf(messageId));
    }

    public static boolean isHidden(org.telegram.messenger.MessageObject message) {
        return message != null && isHidden(message.currentAccount, message.getDialogId(), message.getId());
    }

    public static void hide(int account, long dialogId, Iterable<Integer> ids) {
        HashSet<String> set = new HashSet<>(getHidden(account, dialogId));
        for (int id : ids) {
            set.add(String.valueOf(id));
        }
        prefs().edit().putStringSet(hiddenKey(account, dialogId), set).apply();
    }

    public static void restoreAll() {
        SharedPreferences.Editor editor = prefs().edit();
        for (String key : prefs().getAll().keySet()) {
            if (key.startsWith("hidden_")) {
                editor.remove(key);
            }
        }
        editor.apply();
    }
}
