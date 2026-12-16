package dev.iku.mimic.config;

import dev.iku.mimic.MimicMod;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public final class MimicConfig {
    public static final ModConfigSpec SERVER_SPEC;
    public static final ModConfigSpec CLIENT_SPEC;

    // Server config values - Spawning
    public static final ModConfigSpec.IntValue MIMIC_SPAWN_CHANCE;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ALLOWED_STRUCTURE_LOOT_TABLES;
    public static final ModConfigSpec.BooleanValue ENABLE_EXTENDED_121_STRUCTURES;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EXTENDED_STRUCTURE_LOOT_TABLES;
    public static final ModConfigSpec.BooleanValue ENABLE_BARREL_MIMIC_SPAWNS;
    public static final ModConfigSpec.BooleanValue ENABLE_END_CITY_ENDER_MIMIC_SPAWNS;
    public static final ModConfigSpec.DoubleValue END_CITY_ENDER_MIMIC_CHANCE;
    public static final ModConfigSpec.BooleanValue ENABLE_MODDED_CONTAINERS;
    public static final ModConfigSpec.ConfigValue<String> DEFAULT_MIMIC_LOOT_TABLE;
    public static final ModConfigSpec.ConfigValue<String> ENDER_MIMIC_LOOT_TABLE;

    // Server config values - Gameplay
    public static final ModConfigSpec.DoubleValue MIMIC_MAX_HEALTH;
    public static final ModConfigSpec.DoubleValue MIMIC_ATTACK_DAMAGE;
    public static final ModConfigSpec.DoubleValue AXE_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue ENDER_PICKAXE_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue TRAPPED_SHOCK_DAMAGE;
    public static final ModConfigSpec.IntValue MIMIC_HEART_DELAY_TICKS;
    public static final ModConfigSpec.DoubleValue LOCKED_FLEE_CHANCE;
    public static final ModConfigSpec.IntValue STEALTH_REVEAL_DELAY_TICKS;
    public static final ModConfigSpec.BooleanValue ENABLE_TAMED_FEED_HEAL;
    public static final ModConfigSpec.BooleanValue OWNER_ONLY_TAMED_INTERACT;

    // Server config values - Stealth
    public static final ModConfigSpec.BooleanValue IGNORE_BLOCK_TRIGGERS;
    public static final ModConfigSpec.BooleanValue SOLID_WHEN_STEALTHED;

    // Client config values
    public static final ModConfigSpec.BooleanValue HIDE_NAMEPLATE_WHEN_STEALTHED;
    public static final ModConfigSpec.BooleanValue DISGUISE_IN_JADE;
    public static final ModConfigSpec.BooleanValue HIDE_SHADOW_WHEN_STEALTHED;

    public static final List<String> DEFAULT_STRUCTURE_LOOT_TABLES = List.of(
            "minecraft:chests/igloo_chest",
            "minecraft:chests/stronghold_corridor",
            "minecraft:chests/stronghold_crossing",
            "minecraft:chests/stronghold_library",
            "minecraft:chests/nether_bridge",
            "minecraft:chests/end_city_treasure",
            "minecraft:chests/jungle_temple",
            "minecraft:chests/simple_dungeon",
            "minecraft:chests/desert_pyramid",
            "minecraft:chests/woodland_mansion"
    );

    public static final List<String> DEFAULT_EXTENDED_121_LOOT_TABLES = List.of(
            "minecraft:chests/ancient_city",
            "minecraft:chests/ancient_city_ice_box",
            "minecraft:chests/trial_chambers/corridor",
            "minecraft:chests/trial_chambers/entrance",
            "minecraft:chests/trial_chambers/intersection",
            "minecraft:chests/trial_chambers/intersection_barrel",
            "minecraft:chests/trial_chambers/supply",
            "minecraft:chests/bastion_bridge",
            "minecraft:chests/bastion_hoglin_stable",
            "minecraft:chests/bastion_other",
            "minecraft:chests/bastion_treasure",
            "minecraft:chests/shipwreck_map",
            "minecraft:chests/shipwreck_supply",
            "minecraft:chests/shipwreck_treasure",
            "minecraft:chests/underwater_ruin_big",
            "minecraft:chests/underwater_ruin_small",
            "minecraft:chests/ruined_portal",
            "minecraft:chests/pillager_outpost"
    );

    static {
        ModConfigSpec.Builder server = new ModConfigSpec.Builder();

        server.comment("Natural structure spawning & container compatibility settings").push("spawning");
        MIMIC_SPAWN_CHANCE = server
                .comment(
                        "When an eligible container generates in a supported structure, it has a 1/x chance of becoming a Mimic.",
                        "Higher value means rarer Mimics. Set to 1 for 100%, or 0 to disable natural Mimic spawning.",
                        "Note: Trapped Chest Mimics NEVER spawn naturally — they are only created via Mimic Heart."
                )
                .defineInRange("mimicSpawnChance", 5, 0, Integer.MAX_VALUE);

        ALLOWED_STRUCTURE_LOOT_TABLES = server
                .comment(
                        "Classic structure loot table IDs eligible to spawn Mimics.",
                        "Defaults to the 8 classic structures: Igloo, Stronghold, Nether Fortress, End City, Jungle Temple, Dungeon, Desert Pyramid, Woodland Mansion."
                )
                .defineListAllowEmpty(
                        "allowedStructureLootTables",
                        DEFAULT_STRUCTURE_LOOT_TABLES,
                        () -> "minecraft:chests/simple_dungeon",
                        obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null
                );

        ENABLE_EXTENDED_121_STRUCTURES = server
                .comment(
                        "If true, also enables natural Mimic spawning in modern 1.21.1 structures listed in extendedStructureLootTables",
                        "(Ancient City, Trial Chambers, Bastion Remnant, Shipwreck, Underwater Ruin, Ruined Portal, Pillager Outpost)."
                )
                .define("enableExtended121Structures", true);

        EXTENDED_STRUCTURE_LOOT_TABLES = server
                .comment(
                        "Additional 1.21.1 / modded structure loot table IDs enabled when enableExtended121Structures is true.",
                        "You may also append modded structure loot table IDs here."
                )
                .defineListAllowEmpty(
                        "extendedStructureLootTables",
                        DEFAULT_EXTENDED_121_LOOT_TABLES,
                        () -> "minecraft:chests/ancient_city",
                        obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null
                );

        ENABLE_BARREL_MIMIC_SPAWNS = server
                .comment("If true, loot barrels in supported structures (such as Trial Chambers & Shipwrecks) can spawn Barrel Mimics.")
                .define("enableBarrelMimicSpawns", true);

        ENABLE_END_CITY_ENDER_MIMIC_SPAWNS = server
                .comment("If true, End City Mimics have a chance to spawn as dangerous teleporting Ender Chest Mimics.")
                .define("enableEndCityEnderMimicSpawns", true);

        END_CITY_ENDER_MIMIC_CHANCE = server
                .comment("Chance (0.0 - 1.0) that a Mimic spawning in an End City becomes an Ender Chest Mimic instead of a regular Chest Mimic.")
                .defineInRange("endCityEnderMimicChance", 0.25D, 0.0D, 1.0D);

        ENABLE_MODDED_CONTAINERS = server
                .comment("If true, supports third-party modded chests & barrels (e.g. Quark variant chests, #c:chests/wooden, #c:barrels/wooden) for Mimic Heart, eating, and Jade disguise.")
                .define("enableModdedContainers", true);

        DEFAULT_MIMIC_LOOT_TABLE = server
                .comment("Fallback loot table used when a Chest/Barrel/Trapped Mimic has no eaten-container items (overridable via datapack).")
                .define(
                        "defaultMimicLootTable",
                        MimicMod.MOD_ID + ":default_mimic_loot",
                        obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null
                );

        ENDER_MIMIC_LOOT_TABLE = server
                .comment("Fallback loot table used when an Ender Chest Mimic has no eaten items (overridable via datapack).")
                .define(
                        "enderMimicLootTable",
                        MimicMod.MOD_ID + ":ender_mimic_loot",
                        obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null
                );
        server.pop();

        server.comment("Combat, variant mechanics, and pet care settings").push("gameplay");
        MIMIC_MAX_HEALTH = server
                .comment("Base maximum health of newly spawned Chest/Trapped Mimics (Barrel adds +15, Ender adds +20).")
                .defineInRange("mimicMaxHealth", 60.0D, 1.0D, 1024.0D);

        MIMIC_ATTACK_DAMAGE = server
                .comment("Base melee attack damage of newly spawned Mimics (Ender adds +2).")
                .defineInRange("mimicAttackDamage", 14.0D, 1.0D, 200.0D);

        AXE_DAMAGE_MULTIPLIER = server
                .comment("Damage multiplier applied when hitting wooden Mimics (Chest, Barrel, Trapped) with an axe.")
                .defineInRange("axeDamageMultiplier", 2.0D, 1.0D, 10.0D);

        ENDER_PICKAXE_DAMAGE_MULTIPLIER = server
                .comment("Damage multiplier applied when hitting an obsidian Ender Chest Mimic with a pickaxe.")
                .defineInRange("enderPickaxeDamageMultiplier", 2.0D, 1.0D, 10.0D);

        TRAPPED_SHOCK_DAMAGE = server
                .comment("Bonus redstone shock burst damage dealt when a Trapped Chest Mimic ambushes a player.")
                .defineInRange("trappedShockDamage", 4.0D, 0.0D, 50.0D);

        MIMIC_HEART_DELAY_TICKS = server
                .comment("Delay in ticks before a container awakened by a Mimic Heart transforms into a Mimic (80 ticks = 4 seconds).")
                .defineInRange("mimicHeartDelayTicks", 80, 1, 1200);

        LOCKED_FLEE_CHANCE = server
                .comment("Chance (0.0 - 1.0) that a locked Mimic panics and runs away each time an item is taken from its inventory.")
                .defineInRange("lockedFleeChance", 0.33D, 0.0D, 1.0D);

        STEALTH_REVEAL_DELAY_TICKS = server
                .comment("Ticks after opening a disguised wild Mimic before it slams shut, knocks the player back, and attacks.")
                .defineInRange("stealthRevealDelayTicks", 15, 1, 200);

        ENABLE_TAMED_FEED_HEAL = server
                .comment("If true, damaged tamed Mimics can be healed by feeding wood planks/logs (or chorus fruit / ender pearls / obsidian for Ender Mimics).")
                .define("enableTamedFeedHeal", true);

        OWNER_ONLY_TAMED_INTERACT = server
                .comment("If true, only the owner can sit/stand or open a tamed Mimic.")
                .define("ownerOnlyTamedInteract", false);
        server.pop();

        server.comment("Stealth realism and anti-spoiler server settings").push("stealth");
        IGNORE_BLOCK_TRIGGERS = server
                .comment("If true, Mimics do not trigger pressure plates or tripwires (prevents blowing up Desert Temples).")
                .define("ignoreBlockTriggers", true);

        SOLID_WHEN_STEALTHED = server
                .comment("If true, disguised Mimics have solid chest-like collision so players can walk against or stand on them like real chests.")
                .define("solidWhenStealthed", true);
        server.pop();

        SERVER_SPEC = server.build();

        ModConfigSpec.Builder client = new ModConfigSpec.Builder();
        client.comment("Client-side stealth anti-spoiler visual settings").push("stealth_visuals");
        HIDE_NAMEPLATE_WHEN_STEALTHED = client
                .comment("Hide floating nameplates on wild disguised Mimics.")
                .define("hideNameplateWhenStealthed", true);

        DISGUISE_IN_JADE = client
                .comment("When Jade (WAILA) is installed, disguise stealthed wild Mimics as their exact container block (Chest, Barrel, Trapped Chest, Ender Chest, or modded chest).")
                .define("disguiseInJade", true);

        HIDE_SHADOW_WHEN_STEALTHED = client
                .comment("Hide the circular entity ground shadow while a Mimic is disguised as a container block.")
                .define("hideShadowWhenStealthed", true);
        client.pop();

        CLIENT_SPEC = client.build();
    }

    private MimicConfig() {
    }

    // ---- Safe Server Config Accessors ----

    public static int getMimicSpawnChance() {
        return SERVER_SPEC.isLoaded() ? MIMIC_SPAWN_CHANCE.get() : MIMIC_SPAWN_CHANCE.getDefault();
    }

    public static boolean isEnableExtended121Structures() {
        return SERVER_SPEC.isLoaded() ? ENABLE_EXTENDED_121_STRUCTURES.get() : ENABLE_EXTENDED_121_STRUCTURES.getDefault();
    }

    public static boolean isEnableBarrelMimicSpawns() {
        return SERVER_SPEC.isLoaded() ? ENABLE_BARREL_MIMIC_SPAWNS.get() : ENABLE_BARREL_MIMIC_SPAWNS.getDefault();
    }

    public static boolean isEnableEndCityEnderMimicSpawns() {
        return SERVER_SPEC.isLoaded() ? ENABLE_END_CITY_ENDER_MIMIC_SPAWNS.get() : ENABLE_END_CITY_ENDER_MIMIC_SPAWNS.getDefault();
    }

    public static double getEndCityEnderMimicChance() {
        return SERVER_SPEC.isLoaded() ? END_CITY_ENDER_MIMIC_CHANCE.get() : END_CITY_ENDER_MIMIC_CHANCE.getDefault();
    }

    public static boolean isEnableModdedContainers() {
        return SERVER_SPEC.isLoaded() ? ENABLE_MODDED_CONTAINERS.get() : ENABLE_MODDED_CONTAINERS.getDefault();
    }

    public static boolean isLootTableAllowed(ResourceKey<LootTable> lootTableKey) {
        if (lootTableKey == null) {
            return false;
        }
        String id = lootTableKey.location().toString();
        List<? extends String> classicList = SERVER_SPEC.isLoaded()
                ? ALLOWED_STRUCTURE_LOOT_TABLES.get()
                : DEFAULT_STRUCTURE_LOOT_TABLES;
        for (String allowed : classicList) {
            if (allowed.equals(id)) {
                return true;
            }
        }
        if (isEnableExtended121Structures()) {
            List<? extends String> extList = SERVER_SPEC.isLoaded()
                    ? EXTENDED_STRUCTURE_LOOT_TABLES.get()
                    : DEFAULT_EXTENDED_121_LOOT_TABLES;
            for (String allowed : extList) {
                if (allowed.equals(id)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static ResourceLocation getDefaultLootTableId() {
        String raw = SERVER_SPEC.isLoaded() ? DEFAULT_MIMIC_LOOT_TABLE.get() : DEFAULT_MIMIC_LOOT_TABLE.getDefault();
        ResourceLocation parsed = ResourceLocation.tryParse(raw);
        return parsed != null ? parsed : MimicMod.id("default_mimic_loot");
    }

    public static ResourceLocation getEnderLootTableId() {
        String raw = SERVER_SPEC.isLoaded() ? ENDER_MIMIC_LOOT_TABLE.get() : ENDER_MIMIC_LOOT_TABLE.getDefault();
        ResourceLocation parsed = ResourceLocation.tryParse(raw);
        return parsed != null ? parsed : MimicMod.id("ender_mimic_loot");
    }

    public static double getMimicMaxHealth() {
        return SERVER_SPEC.isLoaded() ? MIMIC_MAX_HEALTH.get() : MIMIC_MAX_HEALTH.getDefault();
    }

    public static double getMimicAttackDamage() {
        return SERVER_SPEC.isLoaded() ? MIMIC_ATTACK_DAMAGE.get() : MIMIC_ATTACK_DAMAGE.getDefault();
    }

    public static double getAxeDamageMultiplier() {
        return SERVER_SPEC.isLoaded() ? AXE_DAMAGE_MULTIPLIER.get() : AXE_DAMAGE_MULTIPLIER.getDefault();
    }

    public static double getEnderPickaxeDamageMultiplier() {
        return SERVER_SPEC.isLoaded() ? ENDER_PICKAXE_DAMAGE_MULTIPLIER.get() : ENDER_PICKAXE_DAMAGE_MULTIPLIER.getDefault();
    }

    public static double getTrappedShockDamage() {
        return SERVER_SPEC.isLoaded() ? TRAPPED_SHOCK_DAMAGE.get() : TRAPPED_SHOCK_DAMAGE.getDefault();
    }

    public static int getMimicHeartDelayTicks() {
        return SERVER_SPEC.isLoaded() ? MIMIC_HEART_DELAY_TICKS.get() : MIMIC_HEART_DELAY_TICKS.getDefault();
    }

    public static double getLockedFleeChance() {
        return SERVER_SPEC.isLoaded() ? LOCKED_FLEE_CHANCE.get() : LOCKED_FLEE_CHANCE.getDefault();
    }

    public static int getStealthRevealDelayTicks() {
        return SERVER_SPEC.isLoaded() ? STEALTH_REVEAL_DELAY_TICKS.get() : STEALTH_REVEAL_DELAY_TICKS.getDefault();
    }

    public static boolean isEnableTamedFeedHeal() {
        return SERVER_SPEC.isLoaded() ? ENABLE_TAMED_FEED_HEAL.get() : ENABLE_TAMED_FEED_HEAL.getDefault();
    }

    public static boolean isIgnoreBlockTriggers() {
        return SERVER_SPEC.isLoaded() ? IGNORE_BLOCK_TRIGGERS.get() : IGNORE_BLOCK_TRIGGERS.getDefault();
    }

    public static boolean isSolidWhenStealthed() {
        return SERVER_SPEC.isLoaded() ? SOLID_WHEN_STEALTHED.get() : SOLID_WHEN_STEALTHED.getDefault();
    }

    public static boolean isOwnerOnlyTamedInteract() {
        return SERVER_SPEC.isLoaded() ? OWNER_ONLY_TAMED_INTERACT.get() : OWNER_ONLY_TAMED_INTERACT.getDefault();
    }

    // ---- Safe Client Config Accessors ----

    public static boolean isHideNameplateWhenStealthed() {
        return CLIENT_SPEC.isLoaded() ? HIDE_NAMEPLATE_WHEN_STEALTHED.get() : HIDE_NAMEPLATE_WHEN_STEALTHED.getDefault();
    }

    public static boolean isDisguiseInJade() {
        return CLIENT_SPEC.isLoaded() ? DISGUISE_IN_JADE.get() : DISGUISE_IN_JADE.getDefault();
    }

    public static boolean isHideShadowWhenStealthed() {
        return CLIENT_SPEC.isLoaded() ? HIDE_SHADOW_WHEN_STEALTHED.get() : HIDE_SHADOW_WHEN_STEALTHED.getDefault();
    }
}
