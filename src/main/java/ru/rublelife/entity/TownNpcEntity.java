package ru.rublelife.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import ru.rublelife.network.RubleLifePayloads;

public class TownNpcEntity extends PathAwareEntity {
    private static final TrackedData<String> ROLE_ID = DataTracker.registerData(
            TownNpcEntity.class, TrackedDataHandlerRegistry.STRING
    );

    public TownNpcEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
        this.setPersistent();
        this.setInvulnerable(true);
    }

    public static DefaultAttributeContainer.Builder createNpcAttributes() {
        return PathAwareEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(ROLE_ID, NpcRole.CITIZEN.id);
    }

    public void setRole(NpcRole role) {
        this.dataTracker.set(ROLE_ID, role.id);
        this.setCustomName(Text.literal("§e" + role.title));
        this.setCustomNameVisible(true);
    }

    public NpcRole getRole() {
        return NpcRole.byId(this.dataTracker.get(ROLE_ID));
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (!this.getWorld().isClient && player instanceof ServerPlayerEntity sp && hand == Hand.MAIN_HAND) {
            NpcRole role = getRole();
            if (role == NpcRole.CITIZEN) {
                sp.sendMessage(Text.literal("§f[Житель]: §7Добрый день! Прекрасный денёк в нашем городе."), false);
            } else {
                RubleLifePayloads.sendOpenShop(sp, role.id);
            }
        }
        return ActionResult.success(this.getWorld().isClient);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putString("RoleId", this.dataTracker.get(ROLE_ID));
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("RoleId")) {
            setRole(NpcRole.byId(nbt.getString("RoleId")));
        }
    }
}
