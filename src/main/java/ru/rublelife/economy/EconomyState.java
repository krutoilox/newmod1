package ru.rublelife.economy;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

import java.util.*;

public class EconomyState extends PersistentState {
    private static final String KEY = "rublelife_economy";
    public static final long STARTING_BALANCE = 500L;

    public static class PlayerData {
        public boolean initialized = false;
        public long balance = STARTING_BALANCE;
        public long loanDebt = 0L;
        public int houseLevel = 1;
        public int plotLevel = 1;
        public int penLevel = 1;
        public boolean hasStable = false;
        public boolean hasGreenhouse = false;
        public final Set<String> ownedApartments = new HashSet<>();
        public final Set<String> appliedUpgrades = new HashSet<>();
    }

    public boolean worldGenerated = false;
    public int originX = 0;
    public int originY = 64;
    public int originZ = 0;

    private final Map<UUID, PlayerData> players = new HashMap<>();

    public static final Type<EconomyState> TYPE = new Type<>(
            EconomyState::new,
            EconomyState::fromNbt,
            null
    );

    public static EconomyState get(MinecraftServer server) {
        var world = server.getWorld(World.OVERWORLD);
        if (world == null) return new EconomyState();
        return world.getPersistentStateManager().getOrCreate(TYPE, KEY);
    }

    public PlayerData getPlayer(UUID uuid) {
        return players.computeIfAbsent(uuid, k -> new PlayerData());
    }

    public static EconomyState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        EconomyState state = new EconomyState();
        state.worldGenerated = nbt.getBoolean("worldGenerated");
        state.originX = nbt.getInt("originX");
        state.originY = nbt.getInt("originY");
        state.originZ = nbt.getInt("originZ");

        NbtCompound playersTag = nbt.getCompound("players");
        for (String key : playersTag.getKeys()) {
            UUID uuid;
            try {
                uuid = UUID.fromString(key);
            } catch (IllegalArgumentException e) {
                continue;
            }
            NbtCompound p = playersTag.getCompound(key);
            PlayerData d = new PlayerData();
            d.initialized = p.getBoolean("initialized");
            d.balance = p.getLong("balance");
            d.loanDebt = p.getLong("loanDebt");
            d.houseLevel = Math.max(1, p.getInt("houseLevel"));
            d.plotLevel = Math.max(1, p.getInt("plotLevel"));
            d.penLevel = Math.max(1, p.getInt("penLevel"));
            d.hasStable = p.getBoolean("hasStable");
            d.hasGreenhouse = p.getBoolean("hasGreenhouse");

            NbtList aptList = p.getList("ownedApartments", 8);
            for (int i = 0; i < aptList.size(); i++) {
                d.ownedApartments.add(aptList.getString(i));
            }
            NbtList upgList = p.getList("appliedUpgrades", 8);
            for (int i = 0; i < upgList.size(); i++) {
                d.appliedUpgrades.add(upgList.getString(i));
            }
            state.players.put(uuid, d);
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        nbt.putBoolean("worldGenerated", worldGenerated);
        nbt.putInt("originX", originX);
        nbt.putInt("originY", originY);
        nbt.putInt("originZ", originZ);

        NbtCompound playersTag = new NbtCompound();
        for (Map.Entry<UUID, PlayerData> entry : players.entrySet()) {
            PlayerData d = entry.getValue();
            NbtCompound p = new NbtCompound();
            p.putBoolean("initialized", d.initialized);
            p.putLong("balance", d.balance);
            p.putLong("loanDebt", d.loanDebt);
            p.putInt("houseLevel", d.houseLevel);
            p.putInt("plotLevel", d.plotLevel);
            p.putInt("penLevel", d.penLevel);
            p.putBoolean("hasStable", d.hasStable);
            p.putBoolean("hasGreenhouse", d.hasGreenhouse);

            NbtList aptList = new NbtList();
            for (String apt : d.ownedApartments) {
                aptList.add(NbtString.of(apt));
            }
            p.put("ownedApartments", aptList);

            NbtList upgList = new NbtList();
            for (String u : d.appliedUpgrades) {
                upgList.add(NbtString.of(u));
            }
            p.put("appliedUpgrades", upgList);

            playersTag.put(entry.getKey().toString(), p);
        }
        nbt.put("players", playersTag);
        return nbt;
    }
}
