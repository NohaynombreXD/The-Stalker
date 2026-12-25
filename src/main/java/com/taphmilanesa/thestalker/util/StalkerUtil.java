package com.taphmilanesa.thestalker.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class StalkerUtil {
    private StalkerUtil() {}

    public static boolean isIndoors(ServerPlayer player) {
        BlockPos base = player.blockPosition();
        ServerLevel level = player.serverLevel();
        for (int dy = 2; dy <= 12; dy++) {
            BlockState state = level.getBlockState(base.above(dy));
            if (state.isAir()) continue;
            if (state.is(BlockTags.LEAVES) || state.is(BlockTags.FLOWERS)) continue;
            String id = state.getBlock().builtInRegistryHolder().key().location().getPath();
            if (id.contains("glass") || id.contains("torch") || id.contains("lantern")
                    || id.contains("carpet") || id.contains("sign") || id.contains("banner")
                    || id.contains("ladder") || id.contains("vine") || id.contains("rail")) continue;
            if (!state.getFluidState().isEmpty()) continue;
            return true;
        }
        return false;
    }

    public static boolean isGlass(BlockState state) {
        return state.getBlock().builtInRegistryHolder().key().location().getPath().contains("glass");
    }

    public static Vec3 findWindowSpot(ServerPlayer player, int maxR) {
        ServerLevel level = player.serverLevel();
        BlockPos origin = player.blockPosition();
        Vec3 playerPos = player.position();
        Vec3 best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (int dx = -maxR; dx <= maxR; dx++) {
            for (int dy = -1; dy <= 4; dy++) {
                for (int dz = -maxR; dz <= maxR; dz++) {
                    BlockPos glassPos = origin.offset(dx, dy, dz);
                    if (!isGlass(level.getBlockState(glassPos))) continue;
                    for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                        BlockPos out = glassPos.offset(d[0], 0, d[1]);
                        if (!level.getBlockState(out).isAir() && level.getBlockState(out).canOcclude()) continue;
                        double px = glassPos.getX() + 0.5 + d[0] * 1.55;
                        double pz = glassPos.getZ() + 0.5 + d[1] * 1.55;
                        double py = glassPos.getY() - 0.2;
                        double outsideBias = Math.hypot(px - playerPos.x, pz - playerPos.z)
                                - Math.hypot(glassPos.getX() + 0.5 - playerPos.x, glassPos.getZ() + 0.5 - playerPos.z);
                        if (outsideBias < -0.4) continue;
                        double score = outsideBias * 3 - Math.hypot(dx, dz) * 0.03;
                        if (score > bestScore) {
                            bestScore = score;
                            best = new Vec3(px, py, pz);
                        }
                    }
                }
            }
        }
        return best;
    }

    public static Vec3 findBehindSpot(ServerPlayer player, double dist) {
        Vec3 look = player.getLookAngle();
        Vec3 behind = player.position().subtract(look.x * dist, 0, look.z * dist);
        ServerLevel level = player.serverLevel();
        BlockPos ground = BlockPos.containing(behind.x, player.getY(), behind.z);
        for (int i = 0; i < 8; i++) {
            BlockPos p = ground.below(i);
            if (!level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir()) {
                return new Vec3(p.getX() + 0.5, p.getY() + 1.0, p.getZ() + 0.5);
            }
        }
        return behind;
    }

    /** Posiciones en círculo alrededor del refugio (para Peppa/Bluey). */
    public static Vec3 ringSpot(ServerPlayer player, double radius, double angleDeg) {
        double rad = Math.toRadians(angleDeg);
        double x = player.getX() + Math.cos(rad) * radius;
        double z = player.getZ() + Math.sin(rad) * radius;
        ServerLevel level = player.serverLevel();
        BlockPos ground = BlockPos.containing(x, player.getY(), z);
        for (int i = 0; i < 10; i++) {
            BlockPos p = ground.below(i);
            if (!level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir()) {
                return new Vec3(p.getX() + 0.5, p.getY() + 1.0, p.getZ() + 0.5);
            }
        }
        return new Vec3(x, player.getY(), z);
    }
}
