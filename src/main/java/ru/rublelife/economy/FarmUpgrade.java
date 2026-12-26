package ru.rublelife.economy;

public enum FarmUpgrade {
    HOUSE_ROOM("house_room", "Добавить комнату к дому", 5_000L),
    EXPAND_PLOT("expand_plot", "Расширить участок и огород", 3_500L),
    EXPAND_PEN("expand_pen", "Расширить загоны для животных", 4_000L),
    BUILD_STABLE("build_stable", "Построить конюшню", 7_500L),
    BUILD_GREENHOUSE("build_greenhouse", "Улучшить теплицу", 6_000L);

    public final String id;
    public final String displayName;
    public final long price;

    FarmUpgrade(String id, String displayName, long price) {
        this.id = id;
        this.displayName = displayName;
        this.price = price;
    }

    public static FarmUpgrade byId(String id) {
        for (FarmUpgrade u : values()) {
            if (u.id.equals(id)) return u;
        }
        return null;
    }
}
