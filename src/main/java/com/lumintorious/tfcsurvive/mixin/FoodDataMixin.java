package com.lumintorious.tfcsurvive.mixin;

import net.minecraft.util.Mth;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodData.class)
public abstract class FoodDataMixin {
    @Shadow public abstract void setFoodLevel(int foodLevel);

    @Shadow public abstract int getFoodLevel();

    @Shadow public abstract void setSaturation(float saturationLevel);

    @Shadow public abstract float getSaturationLevel();

    @Shadow public abstract void setExhaustion(float exhaustionLevel);

    @Shadow public abstract float getExhaustionLevel();

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void add(int foodLevel, float saturationLevel, CallbackInfo ci) {
        this.setFoodLevel(Mth.clamp(foodLevel + this.getFoodLevel(), 0, 20));
        this.setSaturation(Mth.clamp(saturationLevel/ 4 + this.getSaturationLevel(), 0.0F, (float)this.getFoodLevel()));
        ci.cancel();
    }

    @Inject(method = "addExhaustion", at = @At("HEAD"), cancellable = true)
    public void addExhaustion(float exhaustion, CallbackInfo ci) {
        this.setExhaustion(Math.min(this.getExhaustionLevel() + exhaustion / 4, 40.0F));
        ci.cancel();
    }
}
