package com.taphmilanesa.thestalker.sound;

import com.taphmilanesa.thestalker.TheStalker;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> REGISTER =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, TheStalker.MOD_ID);

    public static final RegistryObject<SoundEvent> VOICE_HOLA = reg("voice_hola");
    public static final RegistryObject<SoundEvent> VOICE_CORRE = reg("voice_corre");
    public static final RegistryObject<SoundEvent> AMBIENT = reg("stalker_ambient");
    public static final RegistryObject<SoundEvent> FOOTSTEP_1 = reg("footstep_1");
    public static final RegistryObject<SoundEvent> FOOTSTEP_2 = reg("footstep_2");
    public static final RegistryObject<SoundEvent> FOOTSTEP_3 = reg("footstep_3");

    private static RegistryObject<SoundEvent> reg(String name) {
        return REGISTER.register(name, () -> SoundEvent.createVariableRangeEvent(
                new ResourceLocation(TheStalker.MOD_ID, name)));
    }

    private ModSounds() {}
}
