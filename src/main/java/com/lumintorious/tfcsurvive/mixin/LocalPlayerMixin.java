package com.lumintorious.tfcsurvive.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
    @Inject(method = "hurtTo", at = @At("HEAD"), cancellable = true)
    public void hurtTo(float health, CallbackInfo ci) {
        ci.cancel();
        var self = (LocalPlayer) (Object) this;
//        if (self.flashOnSetHealth) {
            float f = self.getHealth() - health;
            if (f <= 0.0F) {
                self.setHealth(health);
                if (f < 0.0F) {
                    self.invulnerableTime = 10;
                }
            } else {
//                self.lastHurt = f;
                self.invulnerableTime = 20;
                self.setHealth(health);
//                self.hurtDuration = 10;
//                self.hurtTime = self.hurtDuration;
            }
//        } else {
//            self.setHealth(health);
//            self.flashOnSetHealth = true;
//        }
    }
}
