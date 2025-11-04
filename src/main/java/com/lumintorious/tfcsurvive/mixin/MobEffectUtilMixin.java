package com.lumintorious.tfcsurvive.mixin;

import com.lumintorious.tfcsurvive.TFCSurviveEffect;
import net.dries007.tfc.util.calendar.Calendars;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEffectUtil.class)
public class MobEffectUtilMixin {
    @Inject(method = "formatDuration", at = @At("RETURN"), cancellable = true)
    private static void formatDuration(MobEffectInstance effect, float durationFactor, float ticksPerSecond, CallbackInfoReturnable<Component> cir) {
        var multiFactor = 1f / (Calendars.CLIENT.getTicksInHour() / 1000f);
        var ticks = effect.getDuration() * durationFactor / multiFactor;
        int days = (int) (ticks / ticksPerSecond) / (60 * 24);
        int hours = (int) (ticks / ticksPerSecond) % (60 * 24) / 60;
        int minutes = (int) (ticks / ticksPerSecond) % 60;
        cir.setReturnValue(Component.literal((days > 0 ? days + ":" : "") + (hours > 0 ? (days > 0 ? String.format("%02d", hours) : hours) + ":" : "") + (hours > 0 ? String.format("%02d", minutes) : minutes)));
        if (effect.getEffect().value() instanceof TFCSurviveEffect) {
            if (effect.getAmplifier() == TFCSurviveEffect.TREATED_AMPLIFIER) {
                cir.setReturnValue(Component.literal("(Treated) ").append(cir.getReturnValue()));
            }
        }
    }
}
