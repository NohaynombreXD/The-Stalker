package com.taphmilanesa.thestalker.event;

import com.taphmilanesa.thestalker.TheStalker;
import com.taphmilanesa.thestalker.util.StalkerUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Soft dependency: spawnea Peppa Maldita y Bluey Maldita si sus mods están cargados.
 * IDs candidatos (Lunwi / variantes comunes). Ajusta en CANDIDATES_* si tu jar usa otro id.
 */
public final class CrossoverCompat {
    /** Posibles entity ids de Peppa Maldita (Forge). */
    private static final ResourceLocation[] CANDIDATES_PEPPA = {
            new ResourceLocation("peppamaldita", "peppa_maldita"),
            new ResourceLocation("peppamaldita", "peppa"),
            new ResourceLocation("peppa_pig_maldita", "peppa_maldita"),
            new ResourceLocation("peppapigmaldita", "peppa"),
            new ResourceLocation("lunwi", "peppa_maldita")
    };

    /** Posibles entity ids de Bluey Maldita Cap.1 (Forge 1.20.1). */
    private static final ResourceLocation[] CANDIDATES_BLUEY = {
            new ResourceLocation("blueymaldita", "bluey_maldita"),
            new ResourceLocation("blueymaldita", "bluey"),
            new ResourceLocation("bluey_maldita", "bluey_maldita"),
            new ResourceLocation("bluey", "cursed_bluey"),
            new ResourceLocation("lunwi", "bluey_maldita")
    };

    private CrossoverCompat() {}

    public static EntityType<?> resolve(ResourceLocation[] candidates) {
        for (ResourceLocation id : candidates) {
            if (ForgeRegistries.ENTITY_TYPES.containsKey(id)) {
                return ForgeRegistries.ENTITY_TYPES.getValue(id);
            }
        }
        return null;
    }

    /**
     * Spawnea Peppa y Bluey fuera del refugio, rodeándolo.
     * @return UUIDs de las entidades spawneadas (vacío si no hay mods)
     */
    public static List<UUID> spawnAroundShelter(ServerPlayer player) {
        List<UUID> spawned = new ArrayList<>();
        ServerLevel level = player.serverLevel();

        EntityType<?> peppaType = resolve(CANDIDATES_PEPPA);
        EntityType<?> blueyType = resolve(CANDIDATES_BLUEY);

        if (peppaType == null && blueyType == null) {
            TheStalker.LOGGER.debug("Crossover: Peppa/Bluey no cargados — se omite");
            return spawned;
        }

        if (peppaType != null) {
            Vec3 pos = StalkerUtil.ringSpot(player, 10.0, 40);
            Entity e = peppaType.create(level);
            if (e != null) {
                e.moveTo(pos.x, pos.y, pos.z, 0f, 0f);
                level.addFreshEntity(e);
                spawned.add(e.getUUID());
                TheStalker.LOGGER.info("Crossover: spawneó Peppa en {}", pos);
            }
        }

        if (blueyType != null) {
            Vec3 pos = StalkerUtil.ringSpot(player, 10.0, 200);
            Entity e = blueyType.create(level);
            if (e != null) {
                e.moveTo(pos.x, pos.y, pos.z, 0f, 0f);
                level.addFreshEntity(e);
                spawned.add(e.getUUID());
                TheStalker.LOGGER.info("Crossover: spawneó Bluey en {}", pos);
            }
        }

        if (!spawned.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.thestalker.crossover_spawn"), true);
        }
        return spawned;
    }

    /** Retira juntas las entidades del crossover al llegar a 0s. */
    public static void dismiss(ServerPlayer player, List<UUID> ids) {
        if (ids == null || ids.isEmpty()) return;
        ServerLevel level = player.serverLevel();
        for (UUID id : ids) {
            Entity e = level.getEntity(id);
            if (e != null) e.discard();
        }
        player.displayClientMessage(Component.translatable("message.thestalker.crossover_leave"), true);
        ids.clear();
    }
}
