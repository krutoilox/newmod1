package ru.rublelife.economy;

public enum ApartmentTier {
    APT_5F_1R("apt_5f_1r", "1-комн. квартира (5-этажка)", 1, 5, 45_000L),
    APT_10F_1R("apt_10f_1r", "1-комн. квартира (10-этажка)", 1, 10, 70_000L),
    APT_10F_2R("apt_10f_2r", "2-комн. квартира (10-этажка)", 2, 10, 120_000L),
    APT_20F_3R("apt_20f_3r", "3-комн. квартира (Небоскрёб)", 3, 20, 240_000L),
    APT_20F_4R("apt_20f_4r", "4-комн. квартира (Небоскрёб)", 4, 20, 380_000L);

    public final String id;
    public final String displayName;
    public final int rooms;
    public final int buildingFloors;
    public final long price;

    ApartmentTier(String id, String displayName, int rooms, int buildingFloors, long price) {
        this.id = id;
        this.displayName = displayName;
        this.rooms = rooms;
        this.buildingFloors = buildingFloors;
        this.price = price;
    }

    public static ApartmentTier byId(String id) {
        for (ApartmentTier t : values()) {
            if (t.id.equals(id)) return t;
        }
        return null;
    }
}
