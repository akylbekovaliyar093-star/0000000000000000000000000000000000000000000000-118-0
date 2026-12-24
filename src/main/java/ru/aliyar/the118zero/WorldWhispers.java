package ru.aliyar.the118zero;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;

/** Creates quiet world anomalies around players every two minutes. */
public final class WorldWhispers {
    private static final int ANOMALY_INTERVAL_TICKS = 2400;

    private WorldWhispers() {
    }

    public static void register() {
        TickEvent.PlayerTickEvent.Post.BUS.addListener(WorldWhispers::onPlayerTick);
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        Player player = event.player();
        if (player.level().isClientSide()
                || player.tickCount % ANOMALY_INTERVAL_TICKS != 0
                || player.isSpectator()) {
            return;
        }
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }

        BlockPos center = findAnomalyPosition(player);
        if (!isAreaLoaded(level, center, 1)) {
            return;
        }

        // One of the three anomalies is selected every two minutes.
        switch (player.getRandom().nextInt(3)) {
            case 0 -> createPit(level, center);
            case 1 -> createTunnel(level, center, player);
            default -> {
                if (isSuitableSite(level, center)) {
                    buildQuietRuin(level, center);
                }
            }
        }
    }

    private static BlockPos findAnomalyPosition(Player player) {
        Vec3 look = player.getLookAngle().normalize();
        double angle = (player.getRandom().nextBoolean() ? 1.0 : -1.0)
                * Math.toRadians(65 + player.getRandom().nextInt(55));
        double distance = 14 + player.getRandom().nextInt(9);
        double dx = look.x * Math.cos(angle) - look.z * Math.sin(angle);
        double dz = look.x * Math.sin(angle) + look.z * Math.cos(angle);
        return BlockPos.containing(
                player.getX() + dx * distance,
                player.getY() - 1,
                player.getZ() + dz * distance
        );
    }

    private static boolean isAreaLoaded(ServerLevel level, BlockPos center, int radius) {
        int checkY = Math.max(level.getMinBuildHeight(),
                Math.min(level.getMaxBuildHeight() - 1, center.getY()));
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (!level.hasChunkAt(new BlockPos(center.getX() + x, checkY, center.getZ() + z))) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void createPit(ServerLevel level, BlockPos center) {
        // A 3x3 shaft clears every block from Y=-63 through Y=300.
        int minY = Math.max(-63, level.getMinBuildHeight());
        int maxY = Math.min(300, level.getMaxBuildHeight() - 1);
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                for (int y = minY; y <= maxY; y++) {
                    BlockPos target = new BlockPos(center.getX() + x, y, center.getZ() + z);
                    level.setBlock(target, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }

    private static void createTunnel(ServerLevel level, BlockPos center, Player player) {
        Direction[] directions = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
        Direction direction = directions[player.getRandom().nextInt(directions.length)];
        int baseY = Math.max(level.getMinBuildHeight() + 2,
                Math.min(level.getMaxBuildHeight() - 4, player.blockPosition().getY() - 8));

        // A 12-block-long tunnel with a 3x3 interior.
        for (int step = 0; step < 12; step++) {
            for (int side = -1; side <= 1; side++) {
                for (int up = -1; up <= 1; up++) {
                    int x = center.getX() + direction.getStepX() * step
                            + (direction.getAxis() == Direction.Axis.Z ? side : 0);
                    int z = center.getZ() + direction.getStepZ() * step
                            + (direction.getAxis() == Direction.Axis.X ? side : 0);
                    BlockPos target = new BlockPos(x, baseY + up, z);
                    if (level.hasChunkAt(target)) {
                        level.setBlock(target, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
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
                if (x == 0 && z == -1) {
                    continue;
                }
                if (Math.abs(x) != 1 && Math.abs(z) != 1) {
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
