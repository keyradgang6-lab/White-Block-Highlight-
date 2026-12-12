package com.novautils.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.novautils.NovaUtilsClient;
import com.novautils.ai.AiScreen;
import com.novautils.config.ConfigManager;
import com.novautils.config.ModConfig;
import com.novautils.gui.ClickGuiScreen;
import com.novautils.module.impl.render.WaypointsModule;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * /novautils ... - a text-command fallback for anything that's easier to
 * type than to click through, mainly waypoint management (naming a
 * waypoint via the ClickGUI would need a full text-input widget we chose
 * not to build for every setting - see ClickGuiScreen's javadoc).
 */
public final class NovaUtilsCommand {

    private NovaUtilsCommand() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("novautils")
                    .then(ClientCommandManager.literal("gui")
                            .executes(ctx -> {
                                MinecraftClient.getInstance().setScreen(new ClickGuiScreen());
                                return 1;
                            }))
                    .then(ClientCommandManager.literal("ai")
                            .executes(ctx -> {
                                MinecraftClient.getInstance().setScreen(new AiScreen());
                                return 1;
                            }))
                    .then(ClientCommandManager.literal("lang")
                            .executes(NovaUtilsCommand::toggleLang))
                    .then(ClientCommandManager.literal("waypoint")
                            .then(ClientCommandManager.literal("add")
                                    .then(ClientCommandManager.argument("name", StringArgumentType.string())
                                            .executes(NovaUtilsCommand::addWaypoint)))
                            .then(ClientCommandManager.literal("remove")
                                    .then(ClientCommandManager.argument("name", StringArgumentType.string())
                                            .executes(NovaUtilsCommand::removeWaypoint)))
                            .then(ClientCommandManager.literal("list")
                                    .executes(NovaUtilsCommand::listWaypoints)))
            );
        });
    }

    private static int toggleLang(CommandContext<FabricClientCommandSource> ctx) {
        ConfigManager.get().language = ConfigManager.get().language.next();
        ConfigManager.save();
        ctx.getSource().sendFeedback(Text.literal("[NovaUtils] Language -> " + ConfigManager.get().language)
                .formatted(Formatting.AQUA));
        return 1;
    }

    private static int addWaypoint(CommandContext<FabricClientCommandSource> ctx) {
        String name = StringArgumentType.getString(ctx, "name");
        var player = MinecraftClient.getInstance().player;
        var world = MinecraftClient.getInstance().world;
        if (player == null || world == null) return 0;

        WaypointsModule.add(name, player.getPos(), world.getRegistryKey().getValue().toString());
        ctx.getSource().sendFeedback(Text.literal("[NovaUtils] Waypoint added: " + name).formatted(Formatting.GREEN));
        return 1;
    }

    private static int removeWaypoint(CommandContext<FabricClientCommandSource> ctx) {
        String name = StringArgumentType.getString(ctx, "name");
        boolean removed = WaypointsModule.remove(name);
        ctx.getSource().sendFeedback(removed
                ? Text.literal("[NovaUtils] Waypoint removed: " + name).formatted(Formatting.YELLOW)
                : Text.literal("[NovaUtils] No waypoint named: " + name).formatted(Formatting.RED));
        return removed ? 1 : 0;
    }

    private static int listWaypoints(CommandContext<FabricClientCommandSource> ctx) {
        var waypoints = ConfigManager.get().waypoints;
        if (waypoints.isEmpty()) {
            ctx.getSource().sendFeedback(Text.literal("[NovaUtils] No waypoints saved.").formatted(Formatting.GRAY));
            return 1;
        }
        for (ModConfig.WaypointEntry w : waypoints) {
            ctx.getSource().sendFeedback(Text.literal(String.format(
                    "- %s: %.0f, %.0f, %.0f (%s)", w.name, w.x, w.y, w.z, w.dimension)).formatted(Formatting.GRAY));
        }
        return 1;
    }
}
