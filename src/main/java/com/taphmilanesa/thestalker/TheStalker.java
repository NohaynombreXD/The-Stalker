package com.taphmilanesa.thestalker;

import com.taphmilanesa.thestalker.entity.ModEntities;
import com.taphmilanesa.thestalker.event.StalkerEvents;
import com.taphmilanesa.thestalker.item.ModItems;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The Stalker — port Java (Forge) del addon Bedrock v0.9.57.
 * Minecraft 26.1.2 + Forge 64.1.8
 * Fase 0.1.0: entidad, Ojo del Observador, evento de distancia y NO SALGAS básico.
 */
@Mod(TheStalker.MOD_ID)
public class TheStalker {
    public static final String MOD_ID = "thestalker";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public TheStalker(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        ModItems.REGISTER.register(modBus);
        ModEntities.REGISTER.register(modBus);
        ModItems.CREATIVE_TABS.register(modBus);

        MinecraftForge.EVENT_BUS.register(new StalkerEvents());
        LOGGER.info("The Stalker v0.1.0 (Forge / MC 26.1.2) cargado");
    }
}
