package name.giacomofurlan.compassfinder.client.services;

import java.util.HashMap;
import java.util.Optional;

import name.giacomofurlan.compassfinder.CompassFinder;
import name.giacomofurlan.compassfinder.NeedleOption;
import name.giacomofurlan.compassfinder.components.CompassFinderComponentTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class InventoryHelper {
    public static void updateHotbarDistances() {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null) {
            return;
        }

        Optional<Tag> instanceNbt = Level.RESOURCE_KEY_CODEC.encodeStart(NbtOps.INSTANCE, player.level().dimension())
            .resultOrPartial(CompassFinder.LOGGER::error);

        if (instanceNbt.isEmpty()) {
            return;
        }

        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);

            if (!stack.getItem().getDescriptionId().equals(CompassManager.COMPASS_TR_KEY)) {
                continue;
            }

            Integer stackCount = 1;
            LodestoneTracker ltc = stack.get(DataComponents.LODESTONE_TRACKER);
            GlobalPos lodestoneGlobalPos = ltc != null && ltc.target().isPresent() ? ltc.target().get() : null;
            String oreType = stack.has(CompassFinderComponentTypes.ORE_TYPE) ? stack.get(CompassFinderComponentTypes.ORE_TYPE) : null;

            if (
                oreType != null
                && ltc != null
                && lodestoneGlobalPos != null
                && lodestoneGlobalPos.dimension().equals(player.level().dimension())
            ) {
                BlockPos targetPos = lodestoneGlobalPos.pos();
                Vec3 playerPos = player.position();

                // Lodestone mode doesn't care about height
                if (oreType == NeedleOption.LODESTONE_MODE.translationKey) {
                    playerPos = new Vec3(playerPos.x(), targetPos.getY(), playerPos.z());
                }
                stackCount = (int) targetPos.distManhattan(new Vec3i((int) playerPos.x(), (int) playerPos.y(), (int) playerPos.z()));
            }

            stack.setCount(stackCount > 0 ? stackCount : 1);
        }
    }

    public static void updateCompasses() {
        updateCompasses(null);
    }

    public static void updateCompasses(BlockPos brokenPos) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null) {
            return;
        }

        Inventory inventory = player.getInventory();
        HashMap<String, BlockPos> nearestPos = new HashMap<>();

        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            String oreType = stack.has(CompassFinderComponentTypes.ORE_TYPE) ? stack.get(CompassFinderComponentTypes.ORE_TYPE) : null;

            if (oreType != null && !oreType.equals("")) {
                NeedleOption option = NeedleOption.fromTranslationKey(oreType);
                if (option == NeedleOption.LODESTONE_MODE) {
                    continue;
                }

                BlockPos pos = nearestPos.getOrDefault(oreType, null);
                if (pos == null && option != null) {
                    pos = BlockFinder.getNearestBlockPos(option.blocks);
                    nearestPos.put(oreType, pos);
                }
                CompassManager.updateCompassPos(player, option, pos, stack);
            }
        }
    }
}
