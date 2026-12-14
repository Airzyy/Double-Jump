package com.example.doublejump.mixin;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Player.class)
public class PlayerDoubleJumpMixin {
    
    private static final String DOUBLE_JUMP_TAG = "minecraft_doublejump:double_jump_cooldown";
    private static final int COOLDOWN_TICKS = 10; // ticks between jumps
    
    @ModifyVariable(at = @At("HEAD"), argsOnly = true, name = "y")
    public float modifyJumpVelocity(float original) {
        Player player = (Player) (Object) this;
        
        if (!player.isOnGround()) {
            java.util.Optional<java.lang.Long> optTag = player.getEntityTag().getOptional(DOUBLE_JUMP_TAG);
            
            // Check if cooldown has expired
            if (!optTag.isPresent()) {
                // Not on cooldown - apply extra velocity for double jump
                return original + 0.15f;
            } else {
                // Still on cooldown - regular jump velocity
                return original;
            }
        }
        
        return original;
    }
}
