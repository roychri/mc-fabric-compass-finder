package name.giacomofurlan.compassfinder.client.commands;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import name.giacomofurlan.compassfinder.NeedleOption;
import name.giacomofurlan.compassfinder.client.services.CompassManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class LodestoneRegisterCommand {
    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(
            literal("compassfinder")
                .then(literal("lodestone")
                    .then(argument("x", IntegerArgumentType.integer())
                    .then(argument("z", IntegerArgumentType.integer())
                    .executes(LodestoneRegisterCommand::exec)
                )))
        );

        // alias
        dispatcher.register(
            literal("compassfinder")
                .then(literal("ls")
                    .then(argument("x", IntegerArgumentType.integer())
                    .then(argument("z", IntegerArgumentType.integer())
                    .executes(LodestoneRegisterCommand::exec)
                )))
        );
    }

    static public int exec(CommandContext<FabricClientCommandSource> context) throws CommandSyntaxException {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null) {
            return 0;
        }

        ItemStack currentStack = player.getMainHandItem();
        Item compass = currentStack.getItem();

        if (!compass.getDescriptionId().equals(CompassManager.COMPASS_TR_KEY)) {
            return 0;
        }

        Integer x = IntegerArgumentType.getInteger(context, "x");
        Integer z = IntegerArgumentType.getInteger(context, "z");

        CompassManager.setCompassOre(currentStack, NeedleOption.LODESTONE_MODE);
        CompassManager.updateCompassPos(player, NeedleOption.LODESTONE_MODE, BlockPos.containing(x, 0f, z), currentStack);

        context.getSource().sendFeedback(Component.literal("Compass pointing to [%s, %s]".formatted(x, z)));

        return 1;
    }
}
