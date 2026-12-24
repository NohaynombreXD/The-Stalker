package com.taphmilanesa.thestalker.entity;

import com.taphmilanesa.thestalker.TheStalker;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> REGISTER =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, TheStalker.MOD_ID);

    public static final RegistryObject<EntityType<StalkerEntity>> STALKER = REGISTER.register(
            "stalker",
            () -> EntityType.Builder.of(StalkerEntity::new, MobCategory.MONSTER)
                    .sized(0.7f, 2.4f)
                    .clientTrackingRange(64)
                    .updateInterval(1)
                    .build(REGISTER.key("stalker"))
    );

    public static final RegistryObject<EntityType<StalkerHornedEntity>> STALKER_HORNED = REGISTER.register(
            "stalker_horned",
            () -> EntityType.Builder.of(StalkerHornedEntity::new, MobCategory.MONSTER)
                    .sized(0.7f, 2.0f)
                    .clientTrackingRange(48)
                    .updateInterval(2)
                    .build(REGISTER.key("stalker_horned"))
    );

    private ModEntities() {}
}
