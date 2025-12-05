package org.CaffeimMC.barrier_cords_checker.client;

import net.minecraft.registry.Registry;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class ModSoundEvents {

    public static final Identifier BARRIER_SOUND_ID = Identifier.of("barrier_cords_checker", "barrier_change");


    public static final SoundEvent BARRIER_SOUND_EVENT = SoundEvent.of(BARRIER_SOUND_ID);

    public static void registerAll() {
        Registry.register(Registries.SOUND_EVENT, BARRIER_SOUND_ID, BARRIER_SOUND_EVENT);
    }
}