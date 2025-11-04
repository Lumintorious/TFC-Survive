package com.lumintorious.tfcsurvive;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import static com.lumintorious.tfcsurvive.TFCSurvive.DRAIN;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = TFCSurvive.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = TFCSurvive.MODID, value = Dist.CLIENT)
public class TFCSurviveClient {
    public TFCSurviveClient(ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
        TFCSurvive.LOGGER.info("HELLO FROM CLIENT SETUP");
        TFCSurvive.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
public static void onClientPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity().getLastDamageSource() != null &&
                event.getEntity().getLastDamageSource().type() == event.getEntity().level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DRAIN).value()) {
            event.getEntity().hurtTime = 0;
            event.getEntity().hurtDuration = 0;
        }
    }
}
