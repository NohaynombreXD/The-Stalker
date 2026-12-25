package com.taphmilanesa.thestalker;

import com.taphmilanesa.thestalker.entity.ModEntities;
import com.taphmilanesa.thestalker.item.ModItems;
import com.taphmilanesa.thestalker.sound.ModSounds;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

@Mod(TheStalker.MOD_ID)
public class TheStalker {
    public static final String MOD_ID = "thestalker";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TheStalker() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.REGISTER.register(bus);
        ModItems.CREATIVE_TABS.register(bus);
        ModEntities.REGISTER.register(bus);
        ModSounds.REGISTER.register(bus);
        LOGGER.info("The Stalker v0.2.0 — Forge 1.20.1 (47.4.10)");
    }
}
