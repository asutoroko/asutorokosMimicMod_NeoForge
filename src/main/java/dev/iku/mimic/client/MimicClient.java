package dev.iku.mimic.client;

import dev.iku.mimic.MimicMod;
import dev.iku.mimic.client.render.MimicRenderer;
import dev.iku.mimic.client.screen.MimicChestScreen;
import dev.iku.mimic.registry.ModEntities;
import dev.iku.mimic.registry.ModMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = MimicMod.MOD_ID, value = Dist.CLIENT)
public final class MimicClient {
    private MimicClient() {
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.MIMIC.get(), MimicRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.EVIL_MIMIC.get(), MimicChestScreen::createEvil);
        event.register(ModMenus.ENDER_MIMIC.get(), MimicChestScreen::createEnder);
        event.register(ModMenus.TAMED_MIMIC.get(), MimicChestScreen::createTamed);
    }
}
