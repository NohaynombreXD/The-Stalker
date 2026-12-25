package com.taphmilanesa.thestalker.event;

import com.taphmilanesa.thestalker.TheStalker;
import com.taphmilanesa.thestalker.entity.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TheStalker.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class StalkerEvents {

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.STALKER.get(), StalkerEntity.createAttributes().build());
        event.put(ModEntities.STALKER_HORNED.get(), StalkerHornedEntity.createAttributes().build());
        event.put(ModEntities.TREE_STALKER.get(), TreeStalkerEntity.createAttributes().build());
        event.put(ModEntities.STALKER_2D.get(), Stalker2DEntity.createAttributes().build());
    }

    @Mod.EventBusSubscriber(modid = TheStalker.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ForgeEvents {
        @SubscribeEvent
        public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
            if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
            if (event.player instanceof ServerPlayer sp) StalkerSession.tick(sp);
        }

        @SubscribeEvent
        public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
            if (event.getEntity() instanceof ServerPlayer sp) {
                StateCleanup(sp);
            }
        }

        private static void StateCleanup(ServerPlayer sp) {
            StalkerSession.State s = StalkerSession.get(sp.getUUID());
            CrossoverCompat.dismiss(sp, s.crossoverIds);
            StalkerSession.clear(sp.getUUID());
        }
    }
}
