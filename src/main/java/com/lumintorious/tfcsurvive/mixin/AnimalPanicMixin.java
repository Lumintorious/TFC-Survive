package com.lumintorious.tfcsurvive.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;
import java.util.function.Function;

@Mixin(AnimalPanic.class)
public abstract class AnimalPanicMixin<E extends PathfinderMob> {
    @Mutable
    @Shadow @Final private float speedMultiplier;

    @Shadow protected abstract Optional<BlockPos> lookForWater(BlockGetter level, Entity entity);

    @Inject(method = "<init>(FLjava/util/function/Function;)V", at = @At("RETURN"))
    private void init(float speedMultiplier, Function panicCausingDamageTypes, CallbackInfo ci) {
        this.speedMultiplier = speedMultiplier * 1.3f;
        ((BehaviourMixin<E>) (Object) this).setMinDuration(400);
        ((BehaviourMixin<E>) (Object) this).setMaxDuration(500);
    }

    @Inject(method = "getPanicPos", at = @At("RETURN"), cancellable = true)
    private void getPanicPos(E pathfinder, ServerLevel level, CallbackInfoReturnable<Vec3> cir) {
        if (pathfinder.isOnFire()) {
            Optional<Vec3> optional = this.lookForWater(level, pathfinder).map(Vec3::atBottomCenterOf);
            if (optional.isPresent()) {
                cir.setReturnValue((Vec3)optional.get());
                cir.cancel();
                return;
            }
        }

        cir.setReturnValue(LandRandomPos.getPos(pathfinder, 64, 20));
        cir.cancel();
    }
}
