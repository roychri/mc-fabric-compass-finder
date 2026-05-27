package name.giacomofurlan.compassfinder.client;

import java.util.Optional;

import com.mojang.brigadier.CommandDispatcher;

import name.giacomofurlan.compassfinder.client.commands.LodestoneRegisterCommand;
import name.giacomofurlan.compassfinder.client.services.InventoryHelper;
import name.giacomofurlan.compassfinder.components.CompassFinderComponentTypes;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.block.state.BlockState;

public class CompassFinderClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientPlayerBlockBreakEvents.AFTER.register((ClientLevel level, LocalPlayer player, BlockPos pos, BlockState state) -> {
            this.onClientPlayerBlockBreakEventsCallback(level, player, pos, state);
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("name.giacomofurlan", "compass_finder"), (context, tickCounter) -> {
            InventoryHelper.updateHotbarDistances();
        });

        ClientCommandRegistrationCallback.EVENT.register(
            (CommandDispatcher<FabricClientCommandSource> dispatcher, CommandBuildContext registryAccess) -> {
                LodestoneRegisterCommand.register(dispatcher);
            }
        );
    }

    public void onClientPlayerBlockBreakEventsCallback(ClientLevel level, LocalPlayer player, BlockPos pos, BlockState state) {
        var inventory = player.getInventory();

        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            Boolean moddedCompass = stack.has(CompassFinderComponentTypes.ORE_TYPE);
            LodestoneTracker lodestoneComp = stack.has(DataComponents.LODESTONE_TRACKER)
                ? stack.get(DataComponents.LODESTONE_TRACKER)
                : null;

            Optional<GlobalPos> lodestoneTarget = lodestoneComp != null ? lodestoneComp.target() : Optional.empty();

            if (moddedCompass && lodestoneTarget.isPresent() && lodestoneTarget.get().pos().equals(pos)) {
                InventoryHelper.updateCompasses();

                break;
            }
        }
    }
}
