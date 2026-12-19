package com.phiarcmai.event;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.phiarcmai.PhiArcMai;
import com.phiarcmai.effect.ModEffects;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Collection;
import java.util.List;

/**
 * Chat commands, built with Brigadier (the same library vanilla commands use):
 *   /phiarcmai heal [targets]             fully heal and feed players
 *   /phiarcmai magnet <seconds> [targets] give the Magnetism effect
 * Both need permission level 2 (cheats on, or an operator), like /give.
 */
@Mod.EventBusSubscriber(modid = PhiArcMai.MODID)
public final class ModCommands
{
    private ModCommands()
    {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event)
    {
        event.getDispatcher().register(Commands.literal("phiarcmai")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("heal")
                        .executes(context -> heal(context.getSource(), List.of(context.getSource().getPlayerOrException())))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(context -> heal(context.getSource(), EntityArgument.getPlayers(context, "targets")))))
                .then(Commands.literal("magnet")
                        .then(Commands.argument("seconds", IntegerArgumentType.integer(1, 3600))
                                .executes(context -> magnet(context.getSource(),
                                        List.of(context.getSource().getPlayerOrException()),
                                        IntegerArgumentType.getInteger(context, "seconds")))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(context -> magnet(context.getSource(),
                                                EntityArgument.getPlayers(context, "targets"),
                                                IntegerArgumentType.getInteger(context, "seconds")))))));
    }

    private static int heal(CommandSourceStack source, Collection<ServerPlayer> players)
    {
        for (ServerPlayer player : players)
        {
            player.setHealth(player.getMaxHealth());
            player.getFoodData().setFoodLevel(20);
            player.getFoodData().setSaturation(20.0F);
            player.clearFire();
        }
        source.sendSuccess(() -> Component.translatable("commands.phiarcmai.heal.success", players.size()), true);
        return players.size(); // a command's return value is its "result", readable by command blocks
    }

    private static int magnet(CommandSourceStack source, Collection<ServerPlayer> players, int seconds)
    {
        for (ServerPlayer player : players)
        {
            player.addEffect(new MobEffectInstance(ModEffects.MAGNETISM.get(), seconds * 20, 0));
        }
        source.sendSuccess(() -> Component.translatable("commands.phiarcmai.magnet.success", players.size(), seconds), true);
        return players.size();
    }
}
