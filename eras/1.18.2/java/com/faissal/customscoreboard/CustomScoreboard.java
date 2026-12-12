package com.faissal.customscoreboard;

import com.faissal.customscoreboard.config.ScoreboardConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.file.Path;

public final class CustomScoreboard {
    public static final String MOD_ID = "customscoreboard";
    public static final Logger LOGGER = LogManager.getLogger("Custom Scoreboard");

    private CustomScoreboard() {}

    /** Called once by each loader entrypoint. */
    public static void init(Path configDir) {
        ScoreboardConfig.load(configDir);
        LOGGER.info("Custom Scoreboard loaded");
    }
}
