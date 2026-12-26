package ru.rublelife.command;

import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import ru.rublelife.economy.EconomyService;
import ru.rublelife.economy.EconomyState;
import ru.rublelife.network.RubleLifePayloads;
import ru.rublelife.world.WorldLayoutGenerator;

public class RubleLifeCommands {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, env) -> {
            dispatcher.register(CommandManager.literal("ruble")
                    .executes(ctx -> {
                        ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        var d = EconomyService.data(p);
                        p.sendMessage(Text.literal("§eБаланс: §a" + d.balance + " ₽ §7| §cКредит: " + d.loanDebt + " ₽ §7| Квартир: " + d.ownedApartments.size()), false);
                        return 1;
                    }));

            dispatcher.register(CommandManager.literal("rublelife")
                    .then(CommandManager.literal("generate")
                            .requires(src -> src.hasPermissionLevel(2))
                            .executes(ctx -> {
                                ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                                var state = EconomyState.get(ctx.getSource().getServer());
                                WorldLayoutGenerator.generateAll(p.getServerWorld(), state.originX, state.originY, state.originZ);
                                state.worldGenerated = true;
                                state.markDirty();
                                p.sendMessage(Text.literal("§aМир RubleLife сгенерирован!"), false);
                                return 1;
                            }))
                    .then(CommandManager.literal("give")
                            .requires(src -> src.hasPermissionLevel(2))
                            .then(CommandManager.argument("amount", LongArgumentType.longArg(1))
                                    .executes(ctx -> {
                                        ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                                        long amt = LongArgumentType.getLong(ctx, "amount");
                                        EconomyService.addRubles(p, amt);
                                        p.sendMessage(Text.literal("§aНачислено: §e" + amt + " ₽"), false);
                                        return 1;
                                    })))
                    .then(CommandManager.literal("shop")
                            .then(CommandManager.argument("role", StringArgumentType.word())
                                    .executes(ctx -> {
                                        ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                                        RubleLifePayloads.sendOpenShop(p, StringArgumentType.getString(ctx, "role"));
                                        return 1;
                                    })))
                    .then(CommandManager.literal("tp")
                            .then(CommandManager.argument("place", StringArgumentType.word())
                                    .executes(ctx -> {
                                        ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                                        var st = EconomyState.get(ctx.getSource().getServer());
                                        String place = StringArgumentType.getString(ctx, "place");
                                        double x = st.originX, y = st.originY + 1, z = st.originZ;
                                        switch (place) {
                                            case "farm" -> { x += 6; z += 14; }
                                            case "market" -> { x += 65; z += 0; }
                                            case "city" -> { x += 170; z += 0; }
                                            case "apartments" -> { x += 190; z += -2; }
                                            case "casino" -> { x += 162; z += 28; }
                                            case "hospital" -> { x += 162; z += -28; }
                                            case "admin" -> { x += 142; z += -18; }
                                            default -> {
                                                p.sendMessage(Text.literal("§cМеста: farm, market, city, apartments, casino, hospital, admin"), false);
                                                return 0;
                                            }
                                        }
                                        p.requestTeleport(x, y, z);
                                        return 1;
                                    }))));
        });
    }
}
