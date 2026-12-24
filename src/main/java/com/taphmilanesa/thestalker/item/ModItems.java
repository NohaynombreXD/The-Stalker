package com.taphmilanesa.thestalker.item;

import com.taphmilanesa.thestalker.TheStalker;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> REGISTER =
            DeferredRegister.create(ForgeRegistries.ITEMS, TheStalker.MOD_ID);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TheStalker.MOD_ID);

    public static final RegistryObject<Item> OBSERVER_EYE = REGISTER.register(
            "observer_eye",
            () -> new ObserverEyeItem(new Item.Properties().setId(REGISTER.key("observer_eye")).stacksTo(1))
    );

    public static final RegistryObject<Item> STALKER_GEM = REGISTER.register(
            "stalker_gem",
            () -> new Item(new Item.Properties().setId(REGISTER.key("stalker_gem")).stacksTo(1))
    );

    public static final RegistryObject<CreativeModeTab> TAB = CREATIVE_TABS.register(
            "thestalker",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.thestalker"))
                    .icon(() -> new ItemStack(OBSERVER_EYE.get()))
                    .displayItems((params, output) -> {
                        output.accept(OBSERVER_EYE.get());
                        output.accept(STALKER_GEM.get());
                    })
                    .build()
    );

    private ModItems() {}
}
