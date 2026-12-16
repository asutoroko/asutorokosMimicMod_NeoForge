package dev.iku.mimic.registry;

import dev.iku.mimic.MimicMod;
import dev.iku.mimic.menu.MimicMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, MimicMod.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<MimicMenu>> EVIL_MIMIC =
            MENUS.register("evil_mimic", () -> new MenuType<>(MimicMenu::createEvil, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<MimicMenu>> ENDER_MIMIC =
            MENUS.register("ender_mimic", () -> new MenuType<>(MimicMenu::createEnder, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<MimicMenu>> TAMED_MIMIC =
            MENUS.register("tamed_mimic", () -> new MenuType<>(MimicMenu::createTamed, FeatureFlags.VANILLA_SET));

    private ModMenus() {
    }
}
