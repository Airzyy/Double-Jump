package com.example.doublejump;

import net.minecraft.client.MinecraftClient;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.LivingJumpEvent;

@Mod(DoubleJumpMod.MOD_ID)
public class DoubleJumpMod {
    public static final String MOD_ID = "minecraft-doublejump";

    private Player lastJumpingPlayer;
    private long lastJumpTime;
    private static final int COOLDOWN_MS = 100; // milliseconds between jumps

    public DoubleJumpMod() {
        registerEventHandlers();
        
        LOGGER.info("Double Jump Mod initialized!");
        LOGGER.info("Version 1.0.0 - Adds double jumping to players");
    }

    private void registerEventHandlers() {
        net.neoforged.fml.loading.FMLCommonHooks.registerLivingJump(this::handleJump);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void handleJump(LivingJumpEvent.Context event) {
        LivingEntity entity = event.getEntity();
        
        if (entity instanceof Player player) {
            checkAndAllowDoubleJump(player, event);
        }
    }

    private boolean isDoubleJumpAllowed(Player player) {
        long currentTime = System.currentTimeMillis();
        // 100ms cooldown between jumps to allow double jumping feel
        return currentTime - lastJumpTime >= COOLDOWN_MS || lastJumpingPlayer == null;
    }

    private void checkAndAllowDoubleJump(Player player, LivingJumpEvent.Context event) {
        if (isDoubleJumpAllowed(player)) {
            // Allow the jump and record it
            lastJumpingPlayer = player;
            lastJumpTime = System.currentTimeMillis();
            
            LOGGER.debug("Player {} performed a double jump", player.getName());
            
            // The client-side mixin handles velocity adjustment
            event.setShouldContinue(true);
        } else {
            // Regular jump cooldown, but still allow - velocity handled separately
            // Clear the tracking since this is just a normal jump
            lastJumpingPlayer = null;
        }
    }

    public static boolean getCanDoubleJumpCondition(LivingEntity entity) {
        // Check water state and swimming ability for mobs
        return !entity.isInWater() || entity.canSwim();
    }
}