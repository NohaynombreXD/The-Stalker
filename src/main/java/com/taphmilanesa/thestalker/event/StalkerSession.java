package com.taphmilanesa.thestalker.event;

import com.taphmilanesa.thestalker.entity.ModEntities;
import com.taphmilanesa.thestalker.entity.StalkerEntity;
import com.taphmilanesa.thestalker.entity.StalkerHornedEntity;
import com.taphmilanesa.thestalker.util.StalkerUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Estado por jugador (NO SALGAS / distancia / caza). Port Bedrock intros + events. */
public final class StalkerSession {
    public enum Phase { IDLE, KNOCK, COUNTDOWN, SCARE, DISTANCE, HUNT }

    public static final class State {
        public Phase phase = Phase.IDLE;
        public int ticks;
        public int countdown = 10;
        public boolean wasIndoors;
        public int outTicks;
        public UUID hornedId;
        public UUID stalkerId;
        public int fakeDistance = 500;
    }

    private static final Map<UUID, State> SESSIONS = new ConcurrentHashMap<>();

    private StalkerSession() {}

    public static boolean isBusy(UUID id) {
        State s = SESSIONS.get(id);
        return s != null && s.phase != Phase.IDLE;
    }

    public static State get(UUID id) {
        return SESSIONS.computeIfAbsent(id, u -> new State());
    }

    public static void clear(UUID id) {
        SESSIONS.remove(id);
    }

    public static void startKnockIntro(ServerPlayer player) {
        State s = get(player.getUUID());
        if (s.phase != Phase.IDLE) return;
        s.phase = Phase.COUNTDOWN;
        s.ticks = 0;
        s.countdown = 10;
        s.wasIndoors = true;
        s.outTicks = 0;
        s.hornedId = null;

        player.sendSystemMessage(Component.translatable("message.thestalker.knock"));
        player.level().playSound(null, player.blockPosition(), SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundSource.HOSTILE, 0.8f, 0.7f);

        Vec3 spot = StalkerUtil.findWindowSpot(player, 14);
        if (spot == null) spot = StalkerUtil.findBehindSpot(player, 4.0);

        ServerLevel level = player.level();
        StalkerHornedEntity horned = ModEntities.STALKER_HORNED.get().create(level, EntitySpawnReason.TRIGGERED);
        if (horned != null) {
            horned.snapTo(spot.x, spot.y, spot.z, player.getYRot() + 180f, 0f);
            level.addFreshEntity(horned);
            s.hornedId = horned.getUUID();
        }
    }

    public static void startDistanceEvent(ServerPlayer player) {
        State s = get(player.getUUID());
        if (s.phase != Phase.IDLE) return;
        s.phase = Phase.DISTANCE;
        s.ticks = 0;
        s.fakeDistance = 500;

        Vec3 spot = StalkerUtil.findBehindSpot(player, 28.0);
        ServerLevel level = player.level();
        StalkerEntity stalker = ModEntities.STALKER.get().create(level, EntitySpawnReason.TRIGGERED);
        if (stalker != null) {
            stalker.snapTo(spot.x, spot.y, spot.z, 0f, 0f);
            stalker.setPrey(player);
            level.addFreshEntity(stalker);
            s.stalkerId = stalker.getUUID();
        }
        player.sendOverlayMessage(Component.translatable("message.thestalker.distance", s.fakeDistance));
    }

    public static void tick(ServerPlayer player) {
        State s = SESSIONS.get(player.getUUID());
        if (s == null || s.phase == Phase.IDLE) return;
        s.ticks++;

        switch (s.phase) {
            case COUNTDOWN -> tickCountdown(player, s);
            case SCARE -> tickScare(player, s);
            case DISTANCE -> tickDistance(player, s);
            case HUNT -> {
                if (s.ticks > 20 * 120) clear(player.getUUID());
            }
            default -> {}
        }
    }

    private static void tickCountdown(ServerPlayer player, State s) {
        if (s.ticks % 20 == 0 && s.countdown >= 0) {
            player.sendOverlayMessage(Component.literal("§c" + Component.translatable("message.thestalker.no_exit").getString()
                            + "\n§f" + s.countdown + "s"));
            if (s.countdown > 0) {
                player.level().playSound(null, player.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 0.7f, 1.0f);
            }
            s.countdown--;
        }

        boolean indoors = StalkerUtil.isIndoors(player);
        if (indoors) {
            s.wasIndoors = true;
            s.outTicks = 0;
        } else if (s.wasIndoors) {
            s.outTicks++;
            if (s.outTicks >= 2) startScare(player, s);
        }

        if (s.countdown < 0 && s.ticks > 20 * 12) {
            removeHorned(player, s);
            clear(player.getUUID());
        }
    }

    private static void startScare(ServerPlayer player, State s) {
        s.phase = Phase.SCARE;
        s.ticks = 0;
        removeHorned(player, s);

        Vec3 behind = StalkerUtil.findBehindSpot(player, 3.5);
        ServerLevel level = player.level();
        StalkerHornedEntity horned = ModEntities.STALKER_HORNED.get().create(level, EntitySpawnReason.TRIGGERED);
        if (horned != null) {
            horned.snapTo(behind.x, behind.y, behind.z, player.getYRot() + 180f, 0f);
            level.addFreshEntity(horned);
            s.hornedId = horned.getUUID();
        }
        player.sendSystemMessage(Component.translatable("message.thestalker.hello"));
        player.level().playSound(null, player.blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 0.6f, 0.7f);
    }

    private static void tickScare(ServerPlayer player, State s) {
        if (s.ticks == 40 || s.ticks == 55 || s.ticks == 70) {
            player.sendOverlayMessage(Component.translatable("message.thestalker.run"));
        }
        if (s.ticks >= 90) {
            removeHorned(player, s);
            s.phase = Phase.HUNT;
            s.ticks = 0;
            Vec3 spot = StalkerUtil.findBehindSpot(player, 8.0);
            ServerLevel level = player.level();
            StalkerEntity stalker = ModEntities.STALKER.get().create(level, EntitySpawnReason.TRIGGERED);
            if (stalker != null) {
                stalker.snapTo(spot.x, spot.y, spot.z, 0f, 0f);
                stalker.setPrey(player);
                level.addFreshEntity(stalker);
                s.stalkerId = stalker.getUUID();
            }
        }
    }

    private static void tickDistance(ServerPlayer player, State s) {
        if (s.ticks % 2 == 0 && s.fakeDistance > 0) {
            s.fakeDistance = Math.max(0, s.fakeDistance - 1);
            if (s.ticks % 20 == 0) {
                player.sendOverlayMessage(Component.translatable("message.thestalker.distance", s.fakeDistance));
            }
        }
        if (s.fakeDistance <= 20) {
            s.phase = Phase.HUNT;
            player.sendOverlayMessage(Component.translatable("message.thestalker.run"));
        }
        if (s.ticks > 20 * 180) clear(player.getUUID());
    }

    private static void removeHorned(ServerPlayer player, State s) {
        if (s.hornedId == null) return;
        var e = player.level().getEntity(s.hornedId);
        if (e != null) e.discard();
        s.hornedId = null;
    }
}
