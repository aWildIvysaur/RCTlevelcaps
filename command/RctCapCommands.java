package local.rctlevelcapcommand.command;

import com.gitlab.srcmc.rctmod.api.utils.LevelUtils;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import local.rctlevelcapcommand.data.CapAttachments;

public final class RctCapCommands {
    private RctCapCommands() {
    }

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("rctcap")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("set")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("level", IntegerArgumentType.integer(1, 100))
                                                .executes(context -> {
                                                    ServerPlayer target = EntityArgument.getPlayer(context, "player");
                                                    int level = IntegerArgumentType.getInteger(context, "level");
                                                    target.setData(CapAttachments.LEVEL_CAP_OVERRIDE.get(), level);
                                                    target.setData(CapAttachments.LEVEL_CAP_OFFSET.get(), 0);
                                                    target.sendSystemMessage(Component.literal(
                                                            "Your RCT level cap is now " + level + "."));
                                                    return Command.SINGLE_SUCCESS;
                                                }))))
                        .then(Commands.literal("add")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("offset", IntegerArgumentType.integer())
                                                .executes(context -> {
                                                    ServerPlayer target = EntityArgument.getPlayer(context, "player");
                                                    int offset = IntegerArgumentType.getInteger(context, "offset");
                                                    int absoluteCap = target.getData(
                                                            CapAttachments.LEVEL_CAP_OVERRIDE.get());
                                                    int effectiveCap;

                                                    if (absoluteCap >= 1 && absoluteCap <= 100) {
                                                        effectiveCap = clampLevel((long) absoluteCap + offset);
                                                        target.setData(
                                                                CapAttachments.LEVEL_CAP_OVERRIDE.get(),
                                                                effectiveCap);
                                                        target.setData(CapAttachments.LEVEL_CAP_OFFSET.get(), 0);
                                                    } else {
                                                        int currentOffset = target.getData(
                                                                CapAttachments.LEVEL_CAP_OFFSET.get());
                                                        target.setData(
                                                                CapAttachments.LEVEL_CAP_OFFSET.get(),
                                                                saturateToInt((long) currentOffset + offset));
                                                        effectiveCap = LevelUtils.levelCap(target);
                                                    }

                                                    target.sendSystemMessage(Component.literal(
                                                            "Your RCT level cap is now " + effectiveCap + "."));
                                                    return Command.SINGLE_SUCCESS;
                                                }))))
                        .then(Commands.literal("reset")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(context -> {
                                            ServerPlayer target = EntityArgument.getPlayer(context, "player");
                                            target.setData(CapAttachments.LEVEL_CAP_OVERRIDE.get(), -1);
                                            target.setData(CapAttachments.LEVEL_CAP_OFFSET.get(), 0);
                                            int level = LevelUtils.levelCap(target);
                                            target.sendSystemMessage(Component.literal(
                                                    "Your RCT level cap has returned to " + level + "."));
                                            return Command.SINGLE_SUCCESS;
                                        }))));
    }

    private static int clampLevel(long level) {
        return (int) Math.max(1, Math.min(100, level));
    }

    private static int saturateToInt(long value) {
        return (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, value));
    }
}
