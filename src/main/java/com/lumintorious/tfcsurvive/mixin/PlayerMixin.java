package com.lumintorious.tfcsurvive.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerMixin {
    @Inject(method = "isStayingOnGroundSurface", at = @At("HEAD"), cancellable = true)
    private void isStayingOnGroundSurface(CallbackInfoReturnable<Boolean> cir) {
        var self = (Player) (Object) this;
        if (!self.isSprinting()) {
            cir.setReturnValue(true);
            cir.cancel();
        }
        return;
    }
}
