package ru.rublelife.entity;

public enum NpcRole {
    MEAT_BUYER("meat_buyer", "Скупщик мяса и фермы"),
    ANIMAL_SELLER("animal_seller", "Торговец животными"),
    FISH_BUYER("fish_buyer", "Скупщик рыбы"),
    BUILDER("builder", "Строитель"),
    GROCERY("grocery", "Продуктовый магазин"),
    HOSPITAL("hospital", "Врач (Больница)"),
    CASINO("casino", "Крупье (Казино)"),
    ADMIN("admin", "Администрация и жильё"),
    BANK("bank", "Банкир"),
    CITIZEN("citizen", "Житель города");

    public final String id;
    public final String title;

    NpcRole(String id, String title) {
        this.id = id;
        this.title = title;
    }

    public static NpcRole byId(String id) {
        for (NpcRole r : values()) {
            if (r.id.equals(id)) return r;
        }
        return CITIZEN;
    }
}
