package name.giacomofurlan.compassfinder.client.services;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import name.giacomofurlan.compassfinder.CompassFinder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

public class BlockFinder {
    public static BlockPos getNearestBlockPos(List<Block> blockTypes) {
        if (blockTypes == null || blockTypes.isEmpty()) {
            return null;
        }

        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        ClientLevel level = client.level;

        if (player == null || level == null) {
            return null;
        }

        double pX = Math.floor(player.getX());
        double pY = Math.floor(player.getY());
        double pZ = Math.floor(player.getZ());

        BlockPos pos = null;

        double x, y, z;
        for (int radius = 1; radius < CompassFinder.SEARCH_RADIUS && pos == null; radius++) {
            for (x = pX - radius; x <= pX + radius && pos == null; x++) {
                for (z = pZ - radius; z <= pZ + radius && pos == null; z++) {
                    Iterator<Double> yVals = Arrays.asList(pY, pY - 1, pY + 1, pY - 2, pY + 2, pY + 3).iterator();
                    while (yVals.hasNext()) {
                        y = yVals.next();
                        BlockPos candidate = BlockPos.containing(x, y, z);
                        if (blockTypes.contains(level.getBlockState(candidate).getBlock())) {
                            pos = candidate;
                        }
                    }
                }
            }
        }

        return pos;
    }
}
