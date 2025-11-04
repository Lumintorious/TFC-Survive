package com.lumintorious.tfcsurvive;

import net.dries007.tfc.common.fluids.RiverWaterFluid;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class TFCSurviveFluids {
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, TFCSurvive.MODID);
    public static final DeferredHolder<Fluid, ? extends Fluid> SOOTHING_TEA = FLUIDS.register("soothing_tea", RiverWaterFluid::new);
}
