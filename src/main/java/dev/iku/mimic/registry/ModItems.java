package dev.iku.mimic.registry;

import dev.iku.mimic.MimicMod;
import dev.iku.mimic.item.MimicHeartItem;
import dev.iku.mimic.item.TooltipItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MimicMod.MOD_ID);

    public static final DeferredItem<Item> MIMIC_KEY = ITEMS.register(
            "mimic_key",
            () -> new TooltipItem(
                    new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON),
                    "tooltip.asutorokos_mimic.mimic_key"
            )
    );

    public static final DeferredItem<Item> MIMIC_LOCK = ITEMS.register(
            "mimic_lock",
            () -> new TooltipItem(
                    new Item.Properties().stacksTo(16),
                    "tooltip.asutorokos_mimic.mimic_lock"
            )
    );

    public static final DeferredItem<Item> MIMIC_HEART = ITEMS.register(
            "mimic_heart",
            () -> new MimicHeartItem(
                    new Item.Properties().stacksTo(16).rarity(Rarity.RARE)
            )
    );

    public static final DeferredItem<Item> MIMIC_SPAWN_EGG = ITEMS.register(
            "mimic_spawn_egg",
            () -> new DeferredSpawnEggItem(
                    ModEntities.MIMIC,
                    0x8E5E2E,
                    0x8B1A1A,
                    new Item.Properties()
            )
    );

    private ModItems() {
    }
}
