package com.taphmilanesa.thestalker.client;

import com.taphmilanesa.thestalker.TheStalker;
import com.taphmilanesa.thestalker.entity.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TheStalker.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.STALKER.get(), StalkerRenderer::new);
        event.registerEntityRenderer(ModEntities.STALKER_HORNED.get(), StalkerHornedRenderer::new);
        event.registerEntityRenderer(ModEntities.TREE_STALKER.get(), TreeStalkerRenderer::new);
        event.registerEntityRenderer(ModEntities.STALKER_2D.get(), Stalker2DRenderer::new);
    }
}
