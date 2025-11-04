package com.lumintorious.tfcsurvive.mixin;

import net.dries007.tfc.common.TFCDamageTypes;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
//    @Invoker("getHurtSound")
//    abstract SoundEvent getHurtSound(DamageSource source);
//
//    @Invoker("getSoundVolume")
//    abstract float getSoundVolume();
//
//    @Accessor("lastDamageSource")
//    abstract void setLastDamageSource(DamageSource source);
//
//    @Accessor("lastDamageStamp")
//    abstract void setLastDamageStamp(long stamp);

    @Inject(method = "handleDamageEvent", at = @At("HEAD"), cancellable = true)
    public void handleDamageEvent(DamageSource damageSource, CallbackInfo ci) {
        var self = (LivingEntity) (Object) this;
        self.walkAnimation.setSpeed(1.5F);
        if (damageSource.is(TFCDamageTypes.DEHYDRATION) || damageSource.is(DamageTypes.STARVE)) {
            ci.cancel();
            return;
        }
//        self.invulnerableTime = 20;
//        self.hurtDuration = 10;
//        self.hurtTime = self.hurtDuration;
//        SoundEvent soundevent = this.getHurtSound(damageSource);
//        if (soundevent != null) {
//            self.playSound(soundevent, this.getSoundVolume(), (self.getRandom().nextFloat() - self.getRandom().nextFloat()) * 0.2F + 1.0F);
//        }
//
//        self.hurt(self.damageSources().generic(), 0.0F);
//        this.setLastDamageSource(damageSource);
//        this.setLastDamageStamp(self.level().getGameTime());
    }
}
