package com.taphmilanesa.thestalker.event;

import com.taphmilanesa.thestalker.entity.ModEntities;
import com.taphmilanesa.thestalker.entity.StalkerEntity;
import com.taphmilanesa.thestalker.entity.StalkerHornedEntity;
import com.taphmilanesa.thestalker.sound.ModSounds;
import com.taphmilanesa.thestalker.util.StalkerUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * NO SALGAS 10s + crossover Peppa/Bluey rodeando el refugio.
 * Al llegar a 0s (sin salir) se retiran juntas con el horned.
 * Si el jugador sale durante la cuenta → susto + caza.
 */
public final class StalkerSession {
    public enum Phase { IDLE, COUNTDOWN, SCARE, DISTANCE, HUNT }

    public static final class State {
        public Phase phase = Phase.IDLE;
        public int ticks;
        public int countdown = 10;
        public boolean wasIndoors;
        public int outTicks;
        public UUID hornedId;
        public UUID stalkerId;
        public int fakeDistance = 500;
        /** UUIDs de Peppa/Bluey spawneadas durante NO SALGAS. */
        public final List<UUID> crossoverIds = new ArrayList<>();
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
        State s = SESSIONS.remove(id);
        // no auto-dismiss aquí; se limpia en endCountdownClean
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
        s.crossoverIds.clear();

        player.displayClientMessage(Component.translatable("message.thestalker.knock"), false);
        player.playNotifySound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundSource.HOSTILE, 0.8f, 0.7f);

        // Horned en ventana
        Vec3 spot = StalkerUtil.findWindowSpot(player, 14);
        if (spot == null) spot = StalkerUtil.findBehindSpot(player, 4.0);
        ServerLevel level = player.serverLevel();
        StalkerHornedEntity horned = ModEntities.STALKER_HORNED.get().create(level);
        if (horned != null) {
            horned.moveTo(spot.x, spot.y, spot.z, player.getYRot() + 180f, 0f);
            level.addFreshEntity(horned);
            s.hornedId = horned.getUUID();
        }

        // Crossover limpio: Peppa + Bluey rodean el refugio durante los 10s
        s.crossoverIds.addAll(CrossoverCompat.spawnAroundShelter(player));
    }

    public static void startDistanceEvent(ServerPlayer player) {
        State s = get(player.getUUID());
        if (s.phase != Phase.IDLE) return;
        s.phase = Phase.DISTANCE;
        s.ticks = 0;
        s.fakeDistance = 500;
        Vec3 spot = StalkerUtil.findBehindSpot(player, 28.0);
        ServerLevel level = player.serverLevel();
        StalkerEntity stalker = ModEntities.STALKER.get().create(level);
        if (stalker != null) {
            stalker.moveTo(spot.x, spot.y, spot.z, 0f, 0f);
            stalker.setPrey(player);
            level.addFreshEntity(stalker);
            s.stalkerId = stalker.getUUID();
        }
        player.displayClientMessage(Component.translatable("message.thestalker.distance", s.fakeDistance), true);
    }

    public static void tick(ServerPlayer player) {
        State s = SESSIONS.get(player.getUUID());
        if (s == null || s.phase == Phase.IDLE) return;
        s.ticks++;
        switch (s.phase) {
            case COUNTDOWN -> tickCountdown(player, s);
            case SCARE -> tickScare(player, s);
            case DISTANCE -> tickDistance(player, s);
            case HUNT -> { if (s.ticks > 2400) clear(player.getUUID()); }
            default -> {}
        }
    }

    private static void tickCountdown(ServerPlayer player, State s) {
        if (s.ticks % 20 == 0 && s.countdown >= 0) {
            player.displayClientMessage(Component.literal(
                    "§c" + Component.translatable("message.thestalker.no_exit").getString()
                            + "\n§f" + s.countdown + "s"), true);
            if (s.countdown > 0) {
                player.playNotifySound(SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 0.7f, 1.0f);
            }
            s.countdown--;
        }

        // Salida → susto (crossover también se va; empieza caza del Stalker)
        if (StalkerUtil.isIndoors(player)) {
            s.wasIndoors = true;
            s.outTicks = 0;
        } else if (s.wasIndoors) {
            s.outTicks++;
            if (s.outTicks >= 2) {
                CrossoverCompat.dismiss(player, s.crossoverIds);
                startScare(player, s);
            }
        }

        // Llegó a 0 y no salió → se retiran juntas (horned + Peppa + Bluey)
        if (s.countdown < 0 && s.ticks > 20 * 11) {
            endCountdownClean(player, s);
        }
    }

    /** Fin limpio en 0s: horned y crossover se van juntas. */
    private static void endCountdownClean(ServerPlayer player, State s) {
        CrossoverCompat.dismiss(player, s.crossoverIds);
        removeHorned(player, s);
        s.phase = Phase.IDLE;
        clear(player.getUUID());
    }

    private static void startScare(ServerPlayer player, State s) {
        s.phase = Phase.SCARE;
        s.ticks = 0;
        removeHorned(player, s);

        Vec3 behind = StalkerUtil.findBehindSpot(player, 3.5);
        ServerLevel level = player.serverLevel();
        StalkerHornedEntity horned = ModEntities.STALKER_HORNED.get().create(level);
        if (horned != null) {
            horned.moveTo(behind.x, behind.y, behind.z, player.getYRot() + 180f, 0f);
            level.addFreshEntity(horned);
            s.hornedId = horned.getUUID();
        }
        player.displayClientMessage(Component.translatable("message.thestalker.hello"), false);
        player.playNotifySound(ModSounds.VOICE_HOLA.get(), SoundSource.HOSTILE, 1.0f, 1.0f);
    }

    private static void tickScare(ServerPlayer player, State s) {
        if (s.ticks == 40 || s.ticks == 55 || s.ticks == 70) {
            player.displayClientMessage(Component.translatable("message.thestalker.run"), true);
            player.playNotifySound(ModSounds.VOICE_CORRE.get(), SoundSource.HOSTILE, 1.0f, 1.0f);
        }
        if (s.ticks >= 90) {
            removeHorned(player, s);
            s.phase = Phase.HUNT;
            s.ticks = 0;
            Vec3 spot = StalkerUtil.findBehindSpot(player, 8.0);
            ServerLevel level = player.serverLevel();
            StalkerEntity stalker = ModEntities.STALKER.get().create(level);
            if (stalker != null) {
                stalker.moveTo(spot.x, spot.y, spot.z, 0f, 0f);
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
                player.displayClientMessage(
                        Component.translatable("message.thestalker.distance", s.fakeDistance), true);
            }
        }
        if (s.fakeDistance <= 20) {
            s.phase = Phase.HUNT;
            player.displayClientMessage(Component.translatable("message.thestalker.run"), true);
            player.playNotifySound(ModSounds.VOICE_CORRE.get(), SoundSource.HOSTILE, 1.0f, 1.0f);
        }
        if (s.ticks > 3600) clear(player.getUUID());
    }

    private static void removeHorned(ServerPlayer player, State s) {
        if (s.hornedId == null) return;
        var e = player.serverLevel().getEntity(s.hornedId);
        if (e != null) e.discard();
        s.hornedId = null;
    }
}
