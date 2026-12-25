package dev.pastelsky;

import dev.pastelsky.core.DungeonScore;
import dev.pastelsky.core.Fmt;
import dev.pastelsky.core.Parsers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;

/** What we know from the sidebar and tab list, refreshed a few times a second. */
public final class GameState {
    private GameState() {}

    public static boolean skyblock;
    public static long purse = -1, purseChange;
    public static long purseChangedAt;
    public static DungeonScore dungeon = new DungeonScore();
    public static boolean mimic;
    private static boolean announced270, announced300;

    public static void reset() {
        skyblock = false;
        purse = -1;
        purseChange = 0;
        newRun();
        dungeon = new DungeonScore();
    }

    private static void newRun() {
        mimic = false;
        announced270 = false;
        announced300 = false;
    }

    public static void update(Minecraft mc) {
        if (mc.level == null) return;
        Scoreboard board = mc.level.getScoreboard();
        Objective objective = board.getDisplayObjective(DisplaySlot.SIDEBAR);
        skyblock = objective != null
                && Parsers.strip(objective.getDisplayName().getString()).contains("SKYBLOCK");
        if (!skyblock) {
            dungeon = new DungeonScore();
            return;
        }

        List<String> sidebar = new ArrayList<>();
        for (PlayerScoreEntry entry : board.listPlayerScores(objective)) {
            PlayerTeam team = board.getPlayersTeam(entry.owner());
            if (team == null) continue;
            String line = team.getPlayerPrefix().getString() + team.getPlayerSuffix().getString();
            sidebar.add(Parsers.strip(line));
        }

        for (String line : sidebar) {
            OptionalLong found = Fmt.purse(line);
            if (found.isEmpty()) continue;
            long now = found.getAsLong();
            if (purse >= 0 && now != purse) {
                purseChange = now - purse;
                purseChangedAt = System.currentTimeMillis();
            }
            purse = now;
        }

        List<String> tab = new ArrayList<>();
        if (mc.getConnection() != null) {
            for (PlayerInfo info : mc.getConnection().getListedOnlinePlayers()) {
                if (info.getTabListDisplayName() != null) tab.add(info.getTabListDisplayName().getString());
            }
        }

        boolean wasIn = dungeon.inDungeon();
        dungeon = DungeonScore.read(sidebar, tab);
        if (!dungeon.inDungeon()) {
            if (wasIn) newRun();
            return;
        }
        if (!Config.get().score || dungeon.seconds == 0) return;
        int total = dungeon.total(mimic, Config.get().paul);
        if (total >= 300 && !announced300) {
            announced270 = announced300 = true;
            Sounds.score();
        } else if (total >= 270 && !announced270) {
            announced270 = true;
            Sounds.score();
        }
    }
}
