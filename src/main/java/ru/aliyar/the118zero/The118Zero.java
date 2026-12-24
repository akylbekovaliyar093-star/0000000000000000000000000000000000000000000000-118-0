package ru.aliyar.the118zero;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Main entry point for the 000...118...0 horror mod.
 * Gameplay systems will be registered here as development progresses.
 */
@Mod(The118Zero.MOD_ID)
public final class The118Zero {
    public static final String MOD_ID = "the118zero";

    public The118Zero(FMLJavaModLoadingContext context) {
        // Register gameplay event listeners.
        WorldWhispers.register();
    }
}
