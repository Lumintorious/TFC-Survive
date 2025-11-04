package com.lumintorious.tfcsurvive;

import com.google.common.collect.ImmutableList;
import com.lumintorious.tfcsurvive.items.Bandage;
import net.dries007.tfc.common.TFCDamageTypes;
import net.dries007.tfc.common.blocks.wood.TFCLeavesBlock;
import net.dries007.tfc.common.effect.TFCEffects;
import net.dries007.tfc.common.effect.TFCMobEffect;
import net.dries007.tfc.common.fluids.MixingFluid;
import net.dries007.tfc.common.fluids.RiverWaterFluid;
import net.dries007.tfc.common.fluids.TFCFluids;
import net.dries007.tfc.util.registry.RegistrationHelpers;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetAwayFrom;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.fluids.FluidType;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Optional;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(TFCSurvive.MODID)
public class TFCSurvive {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "tfcsurvive";

    public static final ResourceKey<DamageType> DRAIN = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(TFCSurvive.MODID, "drain"));
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // Creates a new food item with the id "tfcsurvive:example_id", nutrition 1 and saturation 2
    public static final DeferredItem<Item> BANDAGE = ITEMS.register("bandage", () -> new Bandage(new Item.Properties()));
    public static final DeferredItem<Item> ALCOHOL_BANDAGE = ITEMS.register("alcohol_bandage", () -> new Bandage(new Item.Properties()));

    // Creates a creative tab with the id "tfcsurvive:example_tab" for the example item, that is placed after the combat tab
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EXAMPLE_TAB = CREATIVE_MODE_TABS.register("example_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.tfcsurvive")) //The language key for the title of your CreativeModeTab
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> BANDAGE.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(BANDAGE.get());
                output.accept(ALCOHOL_BANDAGE.get());
            }).build());

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public TFCSurvive(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        // Register the Deferred Register to the mod event bus so blocks get registered
        BLOCKS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so items get registered
        ITEMS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so tabs get registered
        CREATIVE_MODE_TABS.register(modEventBus);
        TFCSurviveEffects.EFFECTS.register(modEventBus);
        TFCSurviveFluids.FLUIDS.register(modEventBus);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (TFCSurvive) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);
        NeoForge.EVENT_BUS.addListener(TFCSurvive::onBrainAdd);
        NeoForge.EVENT_BUS.addListener(TFCSurvive::onEntityDamage);
        NeoForge.EVENT_BUS.addListener(TFCSurvive::onTick);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // Some common setup code
        LOGGER.info("HELLO FROM COMMON SETUP");

        if (Config.LOG_DIRT_BLOCK.getAsBoolean()) {
            LOGGER.info("DIRT BLOCK >> {}", BuiltInRegistries.BLOCK.getKey(Blocks.DIRT));
        }

        LOGGER.info("{}{}", Config.MAGIC_NUMBER_INTRODUCTION.get(), Config.MAGIC_NUMBER.getAsInt());

        Config.ITEM_STRINGS.get().forEach((item) -> LOGGER.info("ITEM >> {}", item));
    }

    public static void onEntityDamage(LivingDamageEvent.Pre event) {
        if (event.getSource().is(DamageTypes.MOB_ATTACK) || event.getSource().is(DamageTypes.CACTUS) || event.getSource().is(DamageTypes.SWEET_BERRY_BUSH)) {
            var amplifier = event.getNewDamage() / 3;
            TFCSurviveEffect.apply(event.getEntity(), TFCSurviveEffects.BRUISING, (int) amplifier, 9);
            TFCSurviveEffect.apply(event.getEntity(), TFCSurviveEffects.LACERATION, (int) amplifier, 9);
            event.setNewDamage(event.getNewDamage() * 0.25f * (1 + 0.15f * (Optional.ofNullable(event.getEntity().getEffect(TFCSurviveEffects.BRUISING)).map(MobEffectInstance::getAmplifier).orElse(-1) + 2)));
        }
        if (event.getSource().is(DamageTypes.IN_WALL)) {
            event.setNewDamage(event.getNewDamage() * 0.25f);
            TFCSurviveEffect.apply(event.getEntity(), TFCSurviveEffects.CONCUSSION, 0, 3);
            TFCSurviveEffect.apply(event.getEntity(), TFCSurviveEffects.BRUISING, 0, 9);
        }
        if (event.getSource().is(DamageTypes.FALLING_BLOCK)) {
            TFCSurviveEffect.apply(event.getEntity(), TFCSurviveEffects.CONCUSSION, 1, 3);
            TFCSurviveEffect.apply(event.getEntity(), TFCSurviveEffects.BRUISING, 0, 9);
        }
        if (event.getSource().is(DamageTypes.FALL)) {
            if(event.getEntity().getVehicle() != null) {
                event.setNewDamage(0);
                return;
            }
            var newDamage = Math.max(event.getNewDamage() - 4f, 0) * 0.85f;
            var amplifier = newDamage / 3;
            TFCSurviveEffect.apply(event.getEntity(), TFCSurviveEffects.BRUISING, (int) amplifier, 4);
            if (!event.getEntity().hasEffect(TFCSurviveEffects.BROKEN_ANKLE)) {
                newDamage = Math.min((event.getEntity().getHealth() / 4) * 3, newDamage);
            }
            event.setNewDamage(newDamage);
            if (event.getNewDamage() > event.getEntity().getHealth() / 2) {
                event.getEntity().addEffect(new MobEffectInstance(TFCEffects.PINNED.holder(), 100, 0, false, false, false));
                TFCSurviveEffect.apply(event.getEntity(), TFCSurviveEffects.BROKEN_ANKLE, 0, 1);
            }
        }
        if (event.getSource().is(DamageTypes.STARVE)) {
            event.setNewDamage(0);
            TFCSurviveEffect.apply(event.getEntity(), TFCSurviveEffects.STARVATION, 0, 0);
        }
        if (event.getSource().is(TFCDamageTypes.DEHYDRATION)) {
            event.setNewDamage(0);
            TFCSurviveEffect.apply(event.getEntity(), TFCSurviveEffects.DEHYDRATION, 0, 0);
        }
        event.getEntity().sendSystemMessage(Component.literal(event.getSource().type().msgId()));
        if (event.getSource().type().msgId().equals("frostbite")) {
            TFCSurviveEffect.apply(event.getEntity(), TFCSurviveEffects.FROSTBITE, 0, 3);
            event.setNewDamage(0);
        }
        if (event.getSource().type().msgId().equals("heatstroke")) {
            TFCSurviveEffect.apply(event.getEntity(), TFCSurviveEffects.HEATSTROKE, 0, 3);
            event.setNewDamage(0);
        }
    }

    public static void onBrainAdd(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Cow cow) {
            cow.getBrain().addActivity(Activity.AVOID, 999999, ImmutableList.of(BehaviorBuilder.create((BehaviorBuilder.Instance<LivingEntity> e) -> {
                return e.group(
                    e.present(MemoryModuleType.HURT_BY_ENTITY)

                ).apply(e, (a) -> {
                    System.out.println("AAAAAAAAAAAAAAAAAAAAAA");

                    return (srv, mob, x) -> {
                        System.out.println("COOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOW");
                        var attacker = e.get(a);
                        if (attacker instanceof ServerPlayer) {
                            ((ServerPlayer) attacker).sendSystemMessage(Component.literal("ATTACKED COW"));
                        }
                        return false;
                    };
                });
            })));
        }
    }

    public static void onTick(PlayerTickEvent.Post event) {
        var player = event.getEntity();
        var level = player.level();
        if (level.getBlockState(player.getOnPos().above()).getBlock() instanceof TFCLeavesBlock) {
            if (player.isSprinting() || player.getDeltaMovement().y() < -0.4) {
                player.playSound(SoundEvents.AZALEA_LEAVES_BREAK);
                TFCSurviveEffect.apply(player, TFCSurviveEffects.LACERATION, 0, 1);
            }
        }
    }

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
//            event.accept(EXAMPLE_BLOCK_ITEM);
        }
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // Do something when the server starts
        LOGGER.info("HELLO from server starting");
    }
}
