package com.faissal.customscoreboard;

import com.faissal.customscoreboard.config.ScoreboardConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public final class CustomScoreboard {
    public static final String MOD_ID = "customscoreboard";
    public static final Logger LOGGER = LoggerFactory.getLogger("Custom Scoreboard");

    private CustomScoreboard() {}

    /** Called once by each loader entrypoint. */
    public static void init(Path configDir) {
        ScoreboardConfig.load(configDir);
        LOGGER.info("Custom Scoreboard loaded");
    }
}
