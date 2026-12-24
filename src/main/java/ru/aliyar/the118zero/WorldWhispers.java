package ru.aliyar.the118zero;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Occasionally leaves a small, unexplained ruin somewhere the player is not looking.
 * It only places blocks in empty space and never replaces existing terrain.
 */
@Mod.EventBusSubscriber(modid = The118Zero.MOD_ID)
public final class WorldWhispers {
    private WorldWhispers() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Player player = event.player;
        if (player.level().isClientSide() || player.tickCount % 2400 != 0) {
            return;
        }

        if (!(player.level() instanceof ServerLevel level) || player.isSpectator()) {
            return;
        }

        Vec3 look = player.getLookAngle().normalize();
        double angle = (player.getRandom().nextBoolean() ? 1.0 : -1.0)
                * Math.toRadians(65 + player.getRandom().nextInt(55));
        double distance = 14 + player.getRandom().nextInt(9);

        double dx = look.x * Math.cos(angle) - look.z * Math.sin(angle);
        double dz = look.x * Math.sin(angle) + look.z * Math.cos(angle);

        BlockPos center = BlockPos.containing(
                player.getX() + dx * distance,
                player.getY() - 1,
                player.getZ() + dz * distance
        );

        if (!level.hasChunkAt(center) || !isSuitableSite(level, center)) {
            return;
        }

        buildQuietRuin(level, center);
    }

    private static boolean isSuitableSite(ServerLevel level, BlockPos center) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                BlockPos ground = center.offset(x, 0, z);
                if (!level.getBlockState(ground).isSolid()) {
                    return false;
                }
                if (!level.getBlockState(ground.above()).isAir()
                        || !level.getBlockState(ground.above(2)).isAir()) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void buildQuietRuin(ServerLevel level, BlockPos center) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                boolean doorway = x == 0 && z == -1;
                if (doorway) {
                    continue;
                }

                boolean wall = Math.abs(x) == 1 || Math.abs(z) == 1;
                if (!wall) {
                    continue;
                }

                for (int y = 1; y <= 2; y++) {
                    BlockPos target = center.offset(x, y, z);
                    if (level.getBlockState(target).isAir()) {
                        level.setBlock(target, Blocks.COBBLESTONE.defaultBlockState(), 3);
                    }
                }
            }
        }
    }
}
