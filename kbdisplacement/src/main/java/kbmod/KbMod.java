package kbmod;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class KbMod implements ModInitializer {
    private static int set(CommandSourceStack source, String mode, double angle, String name) {
        Config.reload(); // load the file first so it can't overwrite this choice later
        Config.mode = mode;
        Config.angle = angle;
        source.getServer().getPlayerList()
            .broadcastSystemMessage(Component.literal("KB direction: " + name), false);
        return 1;
    }

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> dispatcher.register(
            Commands.literal("kbd")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .executes(ctx -> {
                    Config.enabled = !Config.enabled;
                    String state = "KB displacement: " + (Config.enabled ? "ON" : "OFF");
                    // announced to everyone, so players know which rules are active
                    ctx.getSource().getServer().getPlayerList()
                        .broadcastSystemMessage(Component.literal(state), false);
                    return 1;
                })
                .then(Commands.literal("left").executes(c -> set(c.getSource(), "angle", -90, "left")))
                .then(Commands.literal("right").executes(c -> set(c.getSource(), "angle", 90, "right")))
                .then(Commands.literal("pull").executes(c -> set(c.getSource(), "pull", 180, "pull")))
                .then(Commands.literal("normal").executes(c -> set(c.getSource(), "off", 0, "normal")))
                .then(Commands.literal("random").executes(c -> set(c.getSource(), "random", 0, "random")))
                .then(Commands.literal("angle").then(Commands.argument("degrees", IntegerArgumentType.integer(-180, 180))
                    .executes(c -> {
                        int d = IntegerArgumentType.getInteger(c, "degrees");
                        return set(c.getSource(), "angle", d, d + " degrees");
                    })))));
    }
}
