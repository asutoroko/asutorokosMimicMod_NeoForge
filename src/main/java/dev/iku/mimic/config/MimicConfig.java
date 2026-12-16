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

    // Server config values
    public static final ModConfigSpec.IntValue MIMIC_SPAWN_CHANCE;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ALLOWED_STRUCTURE_LOOT_TABLES;
    public static final ModConfigSpec.ConfigValue<String> DEFAULT_MIMIC_LOOT_TABLE;
    public static final ModConfigSpec.DoubleValue MIMIC_MAX_HEALTH;
    public static final ModConfigSpec.DoubleValue MIMIC_ATTACK_DAMAGE;
    public static final ModConfigSpec.DoubleValue AXE_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.IntValue MIMIC_HEART_DELAY_TICKS;
    public static final ModConfigSpec.DoubleValue LOCKED_FLEE_CHANCE;
    public static final ModConfigSpec.IntValue STEALTH_REVEAL_DELAY_TICKS;
    public static final ModConfigSpec.BooleanValue IGNORE_BLOCK_TRIGGERS;
    public static final ModConfigSpec.BooleanValue SOLID_WHEN_STEALTHED;
    public static final ModConfigSpec.BooleanValue OWNER_ONLY_TAMED_INTERACT;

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

    static {
        ModConfigSpec.Builder server = new ModConfigSpec.Builder();

        server.comment("Natural structure spawning settings").push("spawning");
        MIMIC_SPAWN_CHANCE = server
                .comment(
                        "When a chest generates in a supported structure, it has a 1/x chance of becoming a Mimic.",
                        "Higher value means rarer Mimics. Set to 1 for 100%, or 0 to disable natural Mimic spawning."
                )
                .defineInRange("mimicSpawnChance", 5, 0, Integer.MAX_VALUE);

        ALLOWED_STRUCTURE_LOOT_TABLES = server
                .comment(
                        "List of chest loot table IDs eligible to be replaced by a Mimic during structure generation.",
                        "Defaults to the 8 classic structures: Igloo, Stronghold, Nether Fortress, End City, Jungle Temple, Dungeon, Desert Pyramid, Woodland Mansion."
                )
                .defineListAllowEmpty(
                        "allowedStructureLootTables",
                        DEFAULT_STRUCTURE_LOOT_TABLES,
                        () -> "minecraft:chests/simple_dungeon",
                        obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null
                );

        DEFAULT_MIMIC_LOOT_TABLE = server
                .comment("Fallback loot table used when a Mimic has no eaten-chest items (overridable via datapack).")
                .define(
                        "defaultMimicLootTable",
                        MimicMod.MOD_ID + ":default_mimic_loot",
                        obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null
                );
        server.pop();

        server.comment("Combat and gameplay balance settings").push("gameplay");
        MIMIC_MAX_HEALTH = server
                .comment("Base maximum health of newly spawned Mimics.")
                .defineInRange("mimicMaxHealth", 60.0D, 1.0D, 1024.0D);

        MIMIC_ATTACK_DAMAGE = server
                .comment("Base melee attack damage of newly spawned Mimics.")
                .defineInRange("mimicAttackDamage", 14.0D, 1.0D, 200.0D);

        AXE_DAMAGE_MULTIPLIER = server
                .comment("Damage multiplier applied when hitting a Mimic with an axe.")
                .defineInRange("axeDamageMultiplier", 2.0D, 1.0D, 10.0D);

        MIMIC_HEART_DELAY_TICKS = server
                .comment("Delay in ticks before a chest awakened by a Mimic Heart transforms into a Mimic (80 ticks = 4 seconds).")
                .defineInRange("mimicHeartDelayTicks", 80, 1, 1200);

        LOCKED_FLEE_CHANCE = server
                .comment("Chance (0.0 - 1.0) that a locked Mimic panics and runs away each time an item is taken from its inventory.")
                .defineInRange("lockedFleeChance", 0.33D, 0.0D, 1.0D);

        STEALTH_REVEAL_DELAY_TICKS = server
                .comment("Ticks after opening a disguised wild Mimic before it slams shut, knocks the player back, and attacks.")
                .defineInRange("stealthRevealDelayTicks", 15, 1, 200);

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
                .comment("When Jade (WAILA) is installed, disguise stealthed wild Mimics as an ordinary Chest.")
                .define("disguiseInJade", true);

        HIDE_SHADOW_WHEN_STEALTHED = client
                .comment("Hide the circular entity ground shadow while a Mimic is disguised as a chest block.")
                .define("hideShadowWhenStealthed", true);
        client.pop();

        CLIENT_SPEC = client.build();
    }

    private MimicConfig() {
    }

    // ---- Safe Server Config Accessors (never throw before server config sync/load) ----

    public static int getMimicSpawnChance() {
        return SERVER_SPEC.isLoaded() ? MIMIC_SPAWN_CHANCE.get() : MIMIC_SPAWN_CHANCE.getDefault();
    }

    public static boolean isLootTableAllowed(ResourceKey<LootTable> lootTableKey) {
        if (lootTableKey == null) {
            return false;
        }
        String id = lootTableKey.location().toString();
        List<? extends String> allowedList = SERVER_SPEC.isLoaded()
                ? ALLOWED_STRUCTURE_LOOT_TABLES.get()
                : DEFAULT_STRUCTURE_LOOT_TABLES;
        for (String allowed : allowedList) {
            if (allowed.equals(id)) {
                return true;
            }
        }
        return false;
    }

    public static ResourceLocation getDefaultLootTableId() {
        String raw = SERVER_SPEC.isLoaded() ? DEFAULT_MIMIC_LOOT_TABLE.get() : DEFAULT_MIMIC_LOOT_TABLE.getDefault();
        ResourceLocation parsed = ResourceLocation.tryParse(raw);
        return parsed != null ? parsed : MimicMod.id("default_mimic_loot");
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

    public static int getMimicHeartDelayTicks() {
        return SERVER_SPEC.isLoaded() ? MIMIC_HEART_DELAY_TICKS.get() : MIMIC_HEART_DELAY_TICKS.getDefault();
    }

    public static double getLockedFleeChance() {
        return SERVER_SPEC.isLoaded() ? LOCKED_FLEE_CHANCE.get() : LOCKED_FLEE_CHANCE.getDefault();
    }

    public static int getStealthRevealDelayTicks() {
        return SERVER_SPEC.isLoaded() ? STEALTH_REVEAL_DELAY_TICKS.get() : STEALTH_REVEAL_DELAY_TICKS.getDefault();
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
