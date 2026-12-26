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

public class FarmGuideItem extends Item {
    public FarmGuideItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && user instanceof ServerPlayerEntity sp) {
            var d = EconomyService.data(sp);
            sp.sendMessage(Text.literal("§6=== Справочник «Жизнь в рублях» ==="), false);
            sp.sendMessage(Text.literal("§eБаланс: §f" + d.balance + " ₽ §7| §cДолг: §f" + d.loanDebt + " ₽"), false);
            sp.sendMessage(Text.literal("§7Ферма: 0, ~, 0 | Рынок: +55 блоков на восток | Город: +170 блоков на восток"), false);
            sp.sendMessage(Text.literal("§7Команды: /ruble, /rublelife tp <farm|market|city|apartments|casino|hospital|admin>"), false);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
