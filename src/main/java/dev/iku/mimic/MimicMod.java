package dev.iku.mimic;

import com.mojang.logging.LogUtils;
import dev.iku.mimic.config.MimicConfig;
import dev.iku.mimic.entity.MimicEntity;
import dev.iku.mimic.event.MimicConversionManager;
import dev.iku.mimic.registry.ModBlocks;
import dev.iku.mimic.registry.ModCreativeTabs;
import dev.iku.mimic.registry.ModEntities;
import dev.iku.mimic.registry.ModItems;
import dev.iku.mimic.registry.ModMenus;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.slf4j.Logger;

@Mod(MimicMod.MOD_ID)
public class MimicMod {
    public static final String MOD_ID = "asutorokos_mimic";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MimicMod(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);

        modEventBus.addListener(this::onEntityAttributeCreation);

        modContainer.registerConfig(ModConfig.Type.SERVER, MimicConfig.SERVER_SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, MimicConfig.CLIENT_SPEC);

        NeoForge.EVENT_BUS.addListener(this::onLevelTick);
        NeoForge.EVENT_BUS.addListener(this::onServerStopping);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    private void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(ModEntities.MIMIC.get(), MimicEntity.createAttributes().build());
    }

    private void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            MimicConversionManager.tick(serverLevel);
        }
    }

    private void onServerStopping(ServerStoppingEvent event) {
        MimicConversionManager.clear();
    }
}
