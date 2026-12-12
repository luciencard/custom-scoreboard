package com.faissal.customscoreboard.server;

import com.faissal.customscoreboard.config.ScoreboardConfig;

/** What the client knows about the server mode of the server it is connected to. Pure Java. */
public final class ClientServerState {
    private ClientServerState() {}

    /** True while connected to a server that imposes its scoreboard. */
    public static boolean managed = false;
    /** True if this player may edit the server scoreboard. */
    public static boolean canEdit = false;
    /** True if the server lets players hide the board for themselves. */
    public static boolean playersCanHide = true;
    /** Set by the loader: sends the edited server board (JSON) to the server. */
    public static java.util.function.Consumer<String> editSender = json -> {};

    /** Called when the settings screen closes while the server board is shown. */
    public static void sendEdit() {
        if (managed && canEdit) editSender.accept(ScoreboardConfig.get().toJson());
    }

    /** The player's own settings, kept aside while the server board is shown. */
    private static ScoreboardConfig local = null;

    /** Called when the server sends its board. */
    public static void apply(ServerBoard.SyncData d) {
        if (d.enforced) {
            if (local == null) local = ScoreboardConfig.get();
            managed = true;
            canEdit = d.canEdit;
            playersCanHide = d.playersCanHide;
            ScoreboardConfig.setActive(d.board);
        } else {
            canEdit = d.canEdit;
            restore();
        }
    }

    /** Called when leaving the server (or when the server turns server mode off). */
    public static void restore() {
        if (local != null) ScoreboardConfig.setActive(local);
        local = null;
        managed = false;
    }

    /** The settings that belong to the player (saved to disk), even while the server board is shown. */
    public static ScoreboardConfig localConfig() {
        return local != null ? local : ScoreboardConfig.get();
    }
}
