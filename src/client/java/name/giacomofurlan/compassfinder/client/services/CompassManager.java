package name.giacomofurlan.compassfinder.client.services;

import java.util.ArrayList;
import java.util.Optional;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import name.giacomofurlan.compassfinder.NeedleOption;
import name.giacomofurlan.compassfinder.components.CompassFinderComponentTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.LodestoneTracker;

public class CompassManager {
    public static final String COMPASS_TR_KEY = "item.minecraft.compass";
    public static final String LODESTONE_COMPASS_TR_KEY = "item.minecraft.lodestone_compass";
    private static final ArrayList<NeedleOption> needleOptions = new ArrayList<>(){{
        add(NeedleOption.SPAWN_POINT);
        add(NeedleOption.ORE_COAL);
        add(NeedleOption.ORE_COPPER);
        add(NeedleOption.ORE_IRON);
        add(NeedleOption.ORE_GOLD);
        add(NeedleOption.ORE_LAPIS_LAZULI);
        add(NeedleOption.ORE_REDSTONE);
        add(NeedleOption.ORE_DIAMOND);
        add(NeedleOption.ORE_EMERALD);
        add(NeedleOption.ORE_NETHER_QUARTZ);
        add(NeedleOption.ORE_ANCIENT_DEBRIS);
    }};

    public static void updateCompassPos(LocalPlayer player, NeedleOption ore, BlockPos pos) {
        updateCompassPos(player, ore, pos, null);
    }

    public static void updateCompassPos(LocalPlayer player, NeedleOption ore, BlockPos pos, ItemStack stack) {
        if (player == null) {
            return;
        }

        if (stack != null) {
            if (pos == null) {
                stack.remove(DataComponents.LODESTONE_TRACKER);
            } else {
                stack.set(
                    DataComponents.LODESTONE_TRACKER,
                    new LodestoneTracker(Optional.of(GlobalPos.of(player.level().dimension(), pos)), true)
                );
            }

            return;
        }

        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            stack = inventory.getItem(slot);

            if (stack.has(CompassFinderComponentTypes.ORE_TYPE) || !stack.get(CompassFinderComponentTypes.ORE_TYPE).equals(ore.translationKey)) {
                continue;
            }

            if (pos != null) {
                stack.set(
                    DataComponents.LODESTONE_TRACKER,
                    new LodestoneTracker(Optional.of(GlobalPos.of(player.level().dimension(), pos)), true)
                );
            } else {
                stack.remove(DataComponents.LODESTONE_TRACKER);
            }
        }
    }

    public static void setCompassOre(ItemStack stack, NeedleOption ore) {
        if (stack == null) {
            return;
        }

        if (ore.equals(NeedleOption.SPAWN_POINT)) {
            if (stack.has(CompassFinderComponentTypes.ORE_TYPE)) { stack.remove(CompassFinderComponentTypes.ORE_TYPE); }
            if (stack.has(DataComponents.LODESTONE_TRACKER)) { stack.remove(DataComponents.LODESTONE_TRACKER); }

            if (stack.has(DataComponents.CUSTOM_NAME)) {
                stack.remove(DataComponents.CUSTOM_NAME);
            }

            return;
        }

        Optional<GlobalPos> gPos = stack.has(DataComponents.LODESTONE_TRACKER) ? stack.get(DataComponents.LODESTONE_TRACKER).target() : Optional.empty();
        stack.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(gPos, true));
        stack.set(CompassFinderComponentTypes.ORE_TYPE, ore.translationKey);

        if (ore == NeedleOption.LODESTONE_MODE && stack.has(DataComponents.CUSTOM_NAME)) {
            stack.remove(DataComponents.CUSTOM_NAME);
        } else {
            stack.set(DataComponents.CUSTOM_NAME, Component.literal(I18n.get(stack.getItem().getDescriptionId()) + " (" + I18n.get(ore.translationKey) + ")"));
        }
    }

    /**
     * Change the main hand's compass pointing ore.
     * @param player
     * @param listDirectionForward true for forward, backwards otherwise
     * @return true if it changed, false otherwise
     */
    public static Boolean changeCompassPointing(LocalPlayer player, Boolean listDirectionForward) {
        Integer direction = listDirectionForward ? 1 : -1;
        Integer numOptions = needleOptions.size();

        ItemStack currentStack = player.getMainHandItem();
        Item compass = currentStack.getItem();

        var window = Minecraft.getInstance().getWindow();
        boolean controlDown = InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_CONTROL) ||
                              InputConstants.isKeyDown(window, GLFW.GLFW_KEY_RIGHT_CONTROL);
        if (!compass.getDescriptionId().equals(COMPASS_TR_KEY) || !controlDown) {
            return false;
        }

        NeedleOption currentOption = currentStack.has(CompassFinderComponentTypes.ORE_TYPE)
            ? NeedleOption.fromTranslationKey(currentStack.get(CompassFinderComponentTypes.ORE_TYPE))
            : NeedleOption.SPAWN_POINT;

        int raw_index = needleOptions.indexOf(currentOption) + direction;
        int index = raw_index < 0 ? numOptions + raw_index : raw_index % numOptions;

        NeedleOption nextOption = needleOptions.get(index);
        player.sendOverlayMessage(Component.literal(String.format(
            "Compass - pointing to: %s",
            nextOption.translationKey != null ? I18n.get(nextOption.translationKey) : nextOption.label
        )));

        setCompassOre(currentStack, nextOption);
        updateCompassPos(player, nextOption, BlockFinder.getNearestBlockPos(nextOption.blocks), currentStack);

        return true;
    }
}
