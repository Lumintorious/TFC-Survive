package com.lumintorious.tfcsurvive;

import net.dries007.tfc.common.player.IPlayerInfo;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.awt.*;

public class TFCSurviveEffects{
    public static DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, TFCSurvive.MODID);

    public static final DeferredHolder<MobEffect, TFCSurviveEffect> LACERATION =
        EFFECTS.register("laceration", () -> new TFCSurviveEffect.Builder()
            .setDuration(60 * 10)
            .setDamageInterval(5)
            .setMaxLevel(9)
            .setExtraDurationPerLevel(60)
            .setExtraDamageMultiplierPerLevel(0.1f)
            .setRefreshGraceDuration(4)
            .create()
        );

    public static final DeferredHolder<MobEffect, TFCSurviveEffect> BRUISING =
        EFFECTS.register("bruising", () -> new TFCSurviveEffect.Builder()
            .setDuration(60 * 24)
            .setDamageInterval(12)
            .setMaxLevel(9)
            .setExtraDurationPerLevel(60 * 2)
            .setExtraDamageMultiplierPerLevel(0.1f)
            .setRefreshGraceDuration(4)
            .create()
        );

    public static final DeferredHolder<MobEffect, TFCSurviveEffect> INFECTION_RISK =
        EFFECTS.register("infection_risk", () -> new TFCSurviveEffect.Builder()
            .setDuration(60 * 48)
            .setDamageInterval(180)
            .setMaxLevel(3)
            .setExtraDurationPerLevel(60)
            .setExtraDamageMultiplierPerLevel(0.1f)
            .setRefreshGraceDuration(4)
            .create()
        );

    public static final DeferredHolder<MobEffect, TFCSurviveEffect> INFECTION =
        EFFECTS.register("infection", () -> new TFCSurviveEffect.Builder()
            .setDuration(60 * 48)
            .setDamageInterval(15)
            .setMaxLevel(3)
            .setExtraDurationPerLevel(60)
            .setExtraDamageMultiplierPerLevel(0.1f)
            .setRefreshGraceDuration(4)
            .create()
        );

    public static final DeferredHolder<MobEffect, TFCSurviveEffect> BROKEN_ANKLE =
        EFFECTS.register("broken_ankle", () -> new TFCSurviveEffect.Builder()
            .setDuration(60 * 48)
            .setDamageInterval(20)
            .setMaxLevel(1)
            .setExtraDurationPerLevel(60 * 12)
            .setExtraDamageMultiplierPerLevel(1f)
            .setRefreshGraceDuration(10)
            .create()
        );

    public static final DeferredHolder<MobEffect, TFCSurviveEffect> CONCUSSION =
        EFFECTS.register("headache", () -> new TFCSurviveEffect.Builder()
            .setDuration(60 * 12)
            .setDamageInterval(20)
            .setMaxLevel(3)
            .setExtraDurationPerLevel(30)
            .setExtraDamageMultiplierPerLevel(0.1f)
            .setRefreshGraceDuration(1)
            .create()
        );

    public static final DeferredHolder<MobEffect, TFCSurviveEffect> STARVATION =
        EFFECTS.register("starvation", () -> new TFCSurviveEffect.Builder()
            .setDuration(60)
            .setDamageInterval(4)
            .setMaxLevel(4)
            .setExtraDurationPerLevel(0)
            .setExtraDamageMultiplierPerLevel(0f)
            .setRefreshGraceDuration(45)
            .create()
        );

    public static final DeferredHolder<MobEffect, TFCSurviveEffect> DEHYDRATION =
        EFFECTS.register("dehydration", () -> new TFCSurviveEffect.Builder()
            .setDuration(60)
            .setDamageInterval(2)
            .setMaxLevel(4)
            .setExtraDurationPerLevel(0)
            .setExtraDamageMultiplierPerLevel(0f)
            .setRefreshGraceDuration(45)
            .create()
        );

    public static final DeferredHolder<MobEffect, TFCSurviveEffect> FROSTBITE =
        EFFECTS.register("frostbite", () -> new TFCSurviveEffect.Builder()
            .setDuration(60 * 5)
            .setDamageInterval(12)
            .setMaxLevel(4)
            .setExtraDurationPerLevel(0)
            .setExtraDamageMultiplierPerLevel(0f)
            .setRefreshGraceDuration(45)
            .create()
        );

    public static final DeferredHolder<MobEffect, TFCSurviveEffect> HEATSTROKE =
        EFFECTS.register("heatstroke", () -> new TFCSurviveEffect.Builder()
            .setDuration(60 * 5)
            .setDamageInterval(12)
            .setMaxLevel(4)
            .setExtraDurationPerLevel(0)
            .setExtraDamageMultiplierPerLevel(0f)
            .setRefreshGraceDuration(45)
            .create()
        );
}
