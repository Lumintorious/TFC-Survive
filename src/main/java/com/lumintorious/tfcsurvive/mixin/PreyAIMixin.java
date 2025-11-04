package com.lumintorious.tfcsurvive.mixin;

import com.google.common.collect.ImmutableList;
import net.dries007.tfc.common.entities.ai.SetLookTarget;
import net.dries007.tfc.common.entities.ai.predator.PredatorBehaviors;
import net.dries007.tfc.common.entities.ai.prey.PreyAi;
import net.dries007.tfc.common.entities.prey.Prey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.EraseMemoryIf;
import net.minecraft.world.entity.ai.behavior.MeleeAttack;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetAwayFrom;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromAttackTargetIfTargetOutOfReach;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.schedule.Activity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PreyAi.class)
public class PreyAIMixin {
    @Inject(method = "initRetreatActivity", at = @At("HEAD"), cancellable = true)
    private static void initRetreatActivity(Brain<? extends Prey> brain, CallbackInfo ci)
    {
        brain.addActivityAndRemoveMemoryWhenStopped(Activity.FIGHT, 10, ImmutableList.of(
//            PredatorBehaviors.becomePassiveIf(p -> p.getHealth() < 5f, 200),
            SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(1.15F),
            MeleeAttack.create(40),
            PredatorBehaviors.stopAttackingIfTooFarFromHome()
        ), MemoryModuleType.ATTACK_TARGET);
    }
}
