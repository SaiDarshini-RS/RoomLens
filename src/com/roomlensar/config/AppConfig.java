package com.roomlensar.config;

import java.awt.Color;
import java.awt.Font;

public final class AppConfig {

    private AppConfig() {}

    public static final String APP_NAME = "RoomLens";

    public static final String APP_VERSION = "1.0";

    public static final Color PRIMARY =
            new Color(42, 91, 72);

    public static final Color BACKGROUND =
            new Color(246, 248, 246);

    public static final Color CARD = Color.WHITE;

    public static final Color TEXT =
            new Color(40, 48, 44);

    public static final Color MUTED =
            new Color(115, 125, 119);

    public static final Font TITLE_FONT =
            new Font("SansSerif", Font.BOLD, 30);

    public static final Font HEADING_FONT =
            new Font("SansSerif", Font.BOLD, 20);

    public static final Font NORMAL_FONT =
            new Font("SansSerif", Font.PLAIN, 14);
}
