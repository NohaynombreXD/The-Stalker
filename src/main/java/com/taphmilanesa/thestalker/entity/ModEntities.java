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

    public static final RegistryObject<EntityType<StalkerEntity>> STALKER = REGISTER.register("stalker",
            () -> EntityType.Builder.of(StalkerEntity::new, MobCategory.MONSTER)
                    .sized(0.7f, 2.4f).clientTrackingRange(64).updateInterval(1).build("stalker"));

    public static final RegistryObject<EntityType<StalkerHornedEntity>> STALKER_HORNED = REGISTER.register("stalker_horned",
            () -> EntityType.Builder.of(StalkerHornedEntity::new, MobCategory.MONSTER)
                    .sized(0.7f, 2.0f).clientTrackingRange(48).updateInterval(2).build("stalker_horned"));

    public static final RegistryObject<EntityType<TreeStalkerEntity>> TREE_STALKER = REGISTER.register("tree_stalker",
            () -> EntityType.Builder.of(TreeStalkerEntity::new, MobCategory.MONSTER)
                    .sized(0.8f, 2.6f).clientTrackingRange(48).updateInterval(3).build("tree_stalker"));

    public static final RegistryObject<EntityType<Stalker2DEntity>> STALKER_2D = REGISTER.register("stalker_2d",
            () -> EntityType.Builder.of(Stalker2DEntity::new, MobCategory.MONSTER)
                    .sized(0.6f, 2.0f).clientTrackingRange(32).updateInterval(3).build("stalker_2d"));

    private ModEntities() {}
}
