/*

 Ghost Mode for DeatewGram / exteraGram.

 Central place that answers "should this outgoing signal be suppressed?".
 Every option only has effect while the master switch (ghostMode) is on.

*/

package com.exteragram.messenger.utils

import com.exteragram.messenger.ghostAlwaysOffline
import com.exteragram.messenger.ghostHideOnline
import com.exteragram.messenger.ghostMode
import com.exteragram.messenger.ghostNoContentRead
import com.exteragram.messenger.ghostNoReadReceipts
import com.exteragram.messenger.ghostShowIndicator
import com.exteragram.messenger.storyViewMode
import com.exteragram.messenger.ghostNoStoryViews
import com.exteragram.messenger.ghostNoTyping
import com.exteragram.messenger.ghostPeek
import com.exteragram.messenger.ghostSaveDeleted
import com.exteragram.messenger.ghostSaveEdits
import com.exteragram.messenger.ghostSaveOneTime
import com.exteragram.messenger.ghostSaveTyping
import com.exteragram.messenger.ghostSendQuiet

object GhostMode {

    /** The "keep" features work on their own, they do not depend on the master switch. */
    @JvmStatic
    fun keepDeleted(): Boolean = ghostSaveDeleted

    @JvmStatic
    fun keepEdits(): Boolean = ghostSaveEdits

    @JvmStatic
    fun keepOneTime(): Boolean = ghostSaveOneTime

    /** Log who was typing to you (only if no message followed). Also independent of the master switch. */
    @JvmStatic
    fun keepTyping(): Boolean = ghostSaveTyping

    /** Master switch. */
    @JvmStatic
    fun isEnabled(): Boolean = ghostMode

    /** Do not send "online" status updates (the account.updateStatus(offline=false) ping). */
    @JvmStatic
    fun hideOnline(): Boolean = ghostMode && (ghostHideOnline || ghostAlwaysOffline)

    /** Keep the account offline: "offline" is re-sent periodically, "online" never. */
    @JvmStatic
    fun alwaysOffline(): Boolean = ghostMode && ghostAlwaysOffline

    /** Send messages as short-delay scheduled ones, so sending does not mark the chat as read. */
    @JvmStatic
    fun sendQuietly(): Boolean = ghostMode && ghostSendQuiet

    /** Peek: opening a chat does not mark it read, neither on the server nor locally. */
    @JvmStatic
    fun peek(): Boolean = ghostMode && ghostPeek

    @Volatile
    private var forceReadFlag = false

    /** Set while an explicit user action ("Read" button, "Mark as read") runs: it must not be suppressed. */
    @JvmStatic
    fun setForceRead(value: Boolean) {
        forceReadFlag = value
    }

    @JvmStatic
    fun isForceRead(): Boolean = forceReadFlag

    /** Do not tell the server which messages were read (messages.readHistory and friends). */
    @JvmStatic
    fun noReadReceipts(): Boolean = ghostMode && ghostNoReadReceipts

    /** Do not send "typing...", "recording voice..." and other chat actions. */
    @JvmStatic
    fun noTyping(): Boolean = ghostMode && ghostNoTyping

    /**
     * Do not tell the server that a voice message / round video / media was opened
     * (the "listened" mark). Self-destructing media is excluded, it needs the signal.
     */
    @JvmStatic
    fun noContentRead(): Boolean = ghostMode && ghostNoContentRead

    /** Show the ghost icon in the chat list while the mode is on. */
    @JvmStatic
    fun showIndicator(): Boolean = ghostMode && ghostShowIndicator

    /**
     * Do not mark stories as viewed on the server.
     * The switch in the story viewer menu wins over Ghost Mode:
     * 1 = always anonymous, 2 = always with a view, 0 = follow the Ghost Mode options.
     */
    @JvmStatic
    fun noStoryViews(): Boolean = when (storyViewMode) {
        1 -> true
        2 -> false
        else -> ghostMode && ghostNoStoryViews
    }
}
