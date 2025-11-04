package com.lumintorious.tfcsurvive;

import net.dries007.tfc.common.player.IPlayerInfo;
import net.dries007.tfc.config.TFCConfig;
import net.minecraft.client.player.LocalPlayer;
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

public class TFCSurviveEffect extends MobEffect {
    public static final int TREATED_AMPLIFIER = 169;
    private final int maxLevel;
    private final int damageIntervalInSeconds;
    private final int defaultDurationInSeconds;
    private final float extraDamageMultiplierPerLevel;
    private final int extraDurationPerLevel;
    private final int refreshGraceDurationInSeconds;

    protected TFCSurviveEffect(MobEffectCategory category, int color, int maxLevel, int damageIntervalInSeconds, int defaultDurationInSeconds, float extraDamageMultiplierPerLevel, int extraDurationPerLevel, int refreshGraceDurationInSeconds) {
        super(category, color);
        this.maxLevel = maxLevel;
        this.damageIntervalInSeconds = damageIntervalInSeconds;
        this.defaultDurationInSeconds = defaultDurationInSeconds;
        this.extraDamageMultiplierPerLevel = extraDamageMultiplierPerLevel;
        this.extraDurationPerLevel = extraDurationPerLevel;
        this.refreshGraceDurationInSeconds = refreshGraceDurationInSeconds;
    }

    protected TFCSurviveEffect(MobEffectCategory category, int color, ParticleOptions particle, int maxLevel, int damageIntervalInSeconds, int defaultDurationInSeconds, float extraDamageMultiplierPerLevel, int extraDurationPerLevel, int refreshGraceDurationInSeconds) {
        super(category, color, particle);
        this.maxLevel = maxLevel;
        this.damageIntervalInSeconds = damageIntervalInSeconds;
        this.defaultDurationInSeconds = defaultDurationInSeconds;
        this.extraDamageMultiplierPerLevel = extraDamageMultiplierPerLevel;
        this.extraDurationPerLevel = extraDurationPerLevel;
        this.refreshGraceDurationInSeconds = refreshGraceDurationInSeconds;
    }

    public int getDamageIntervalInSeconds() {
        return damageIntervalInSeconds;
    }

    public int getDefaultDurationInSeconds() {
        return defaultDurationInSeconds;
    }

    @Override
    public boolean applyEffectTick(LivingEntity livingEntity, int amplifier) {
        drain(livingEntity, amplifier);
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % (this.damageIntervalInSeconds * 20) == 0;
    }

    @Override
    public void onMobRemoved(LivingEntity livingEntity, int amplifier, Entity.RemovalReason reason) {
        super.onMobRemoved(livingEntity, amplifier, reason);
        if (livingEntity instanceof LocalPlayer) {
            return;
        }
        livingEntity.sendSystemMessage(Component.translatable("tooltip." + this.getDescriptionId() + ".end"));
    }

    public int getDuration(int amplifier) {
        return this.getDefaultDurationInSeconds() + this.extraDurationPerLevel * amplifier;
    }

    public void drain(LivingEntity entity, int amplifier) {
        if (entity instanceof ServerPlayer player) {
            var info = IPlayerInfo.get(player);
            var damage = 0.02f * ((float) amplifier * extraDamageMultiplierPerLevel + 1) / info.getHealthModifier();
            if (amplifier == TREATED_AMPLIFIER) {
                damage = (float) (0.02 * (0.5 / info.getHealthModifier()));
            }
            entity.setHealth(entity.getHealth() - damage);
            entity.hurtTime = 0;
            entity.hurtDuration = 0;
        } else {
            entity.setHealth(entity.getHealth() - 0.02f);
        }
    }

    public static void apply(LivingEntity entity, DeferredHolder<MobEffect, TFCSurviveEffect> effect, int level, int maxLevel) {
        if (entity instanceof LocalPlayer) {
            return;
        }
        if (!entity.hasEffect(effect)) {
            entity.sendSystemMessage(Component.translatable("tooltip.effect.tfcsurvive." + effect.getId().getPath() + ".start"));
            var newAmplifier = Math.min(Math.min(level, effect.get().maxLevel), maxLevel);
            entity.addEffect(new MobEffectInstance(effect, effect.get().getDuration(newAmplifier), newAmplifier, false, false, true));
        } else if (entity.getEffect(effect).getDuration() < effect.get().getDuration(entity.getEffect(effect).getAmplifier()) * 20 - effect.value().refreshGraceDurationInSeconds * 20) {
            var eff = entity.getEffect(effect);
            if (eff.getAmplifier() < effect.value().maxLevel && eff.getAmplifier() < maxLevel) {
                entity.sendSystemMessage(Component.translatable("tooltip.effect.tfcsurvive." + effect.getId().getPath() + ".worsen"));
            }
            var newAmplifier = Math.min(Math.min(eff.getAmplifier() + level + 1, effect.get().maxLevel), maxLevel);
            entity.addEffect(new MobEffectInstance(effect, effect.get().getDuration(newAmplifier) * 20, newAmplifier, false, false, true));
        }
    }

    public static void treat(LivingEntity entity, DeferredHolder<MobEffect, TFCSurviveEffect> effect) {
        if (entity.hasEffect(effect) && entity.getEffect(effect).getAmplifier() != TREATED_AMPLIFIER) {
            entity.removeEffect(effect);
            apply(entity, effect, TREATED_AMPLIFIER, TREATED_AMPLIFIER);
        }
    }

    public static class Builder {
        private int maxLevel;
        private int damageInterval;
        private float extraDamageMultiplierPerLevel;
        private int duration;
        private int extraDurationPerLevel;
        private int refreshGraceDuration;

        public Builder() {
        }

        public int getMaxLevel() {
            return maxLevel;
        }

        public Builder setMaxLevel(int maxLevel) {
            this.maxLevel = maxLevel;
            return this;
        }

        public int getDamageInterval() {
            return damageInterval;
        }

        public Builder setDamageInterval(int damageInterval) {
            this.damageInterval = damageInterval;
            return this;
        }

        public float getExtraDamageMultiplierPerLevel() {
            return extraDamageMultiplierPerLevel;
        }

        public Builder setExtraDamageMultiplierPerLevel(float extraDamageMultiplierPerLevel) {
            this.extraDamageMultiplierPerLevel = extraDamageMultiplierPerLevel;
            return this;
        }

        public int getDuration() {
            return duration;
        }

        public Builder setDuration(int duration) {
            this.duration = duration;
            return this;
        }

        public int getExtraDurationPerLevel() {
            return extraDurationPerLevel;
        }

        public Builder setExtraDurationPerLevel(int extraDurationPerLevel) {
            this.extraDurationPerLevel = extraDurationPerLevel;
            return this;
        }

        public int getRefreshGraceDuration() {
            return refreshGraceDuration;
        }

        public Builder setRefreshGraceDuration(int refreshGraceDuration) {
            this.refreshGraceDuration = refreshGraceDuration;
            return this;
        }

        public TFCSurviveEffect create() {
            return new TFCSurviveEffect(MobEffectCategory.HARMFUL, Color.RED.getRGB(), maxLevel, damageInterval, duration, extraDamageMultiplierPerLevel, extraDurationPerLevel, refreshGraceDuration);
        }
    }
}
