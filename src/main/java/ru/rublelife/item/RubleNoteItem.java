package ru.rublelife.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import ru.rublelife.economy.EconomyService;

public class RubleNoteItem extends Item {
    private final long value;

    public RubleNoteItem(long value, Settings settings) {
        super(settings);
        this.value = value;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && user instanceof ServerPlayerEntity sp) {
            EconomyService.addRubles(sp, value);
            if (!user.isCreative()) {
                stack.decrement(1);
            }
            sp.sendMessage(Text.literal("§aЗачислено на счёт: §e" + value + " ₽"), true);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
