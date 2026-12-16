package dev.iku.mimic.registry;

import dev.iku.mimic.MimicMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MimicMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MIMIC_TAB =
            CREATIVE_MODE_TABS.register("mimic_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.asutorokos_mimic"))
                    .icon(() -> ModItems.MIMIC_KEY.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.MIMIC_KEY.get());
                        output.accept(ModItems.MIMIC_LOCK.get());
                        output.accept(ModItems.MIMIC_HEART.get());
                        output.accept(ModItems.MIMIC_SPAWN_EGG.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }
}
