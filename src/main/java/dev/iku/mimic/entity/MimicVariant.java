package dev.iku.mimic.entity;

import dev.iku.mimic.MimicMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Locale;

public enum MimicVariant {
    CHEST(
            0,
            "chest",
            Blocks.CHEST,
            MimicMod.id("textures/entity/evil_mimic.png"),
            MimicMod.id("textures/entity/tamed_mimic.png"),
            SoundEvents.CHEST_OPEN,
            SoundEvents.CHEST_CLOSE,
            SoundEvents.WOOD_HIT,
            SoundEvents.WOOD_BREAK
    ),
    BARREL(
            1,
            "barrel",
            Blocks.BARREL,
            MimicMod.id("textures/entity/barrel_mimic.png"),
            MimicMod.id("textures/entity/tamed_barrel_mimic.png"),
            SoundEvents.BARREL_OPEN,
            SoundEvents.BARREL_CLOSE,
            SoundEvents.WOOD_HIT,
            SoundEvents.WOOD_BREAK
    ),
    TRAPPED_CHEST(
            2,
            "trapped_chest",
            Blocks.TRAPPED_CHEST,
            MimicMod.id("textures/entity/trapped_mimic.png"),
            MimicMod.id("textures/entity/tamed_trapped_mimic.png"),
            SoundEvents.CHEST_OPEN,
            SoundEvents.CHEST_CLOSE,
            SoundEvents.WOOD_HIT,
            SoundEvents.WOOD_BREAK
    ),
    ENDER_CHEST(
            3,
            "ender_chest",
            Blocks.ENDER_CHEST,
            MimicMod.id("textures/entity/ender_mimic.png"),
            MimicMod.id("textures/entity/tamed_ender_mimic.png"),
            SoundEvents.ENDER_CHEST_OPEN,
            SoundEvents.ENDER_CHEST_CLOSE,
            SoundEvents.STONE_HIT,
            SoundEvents.STONE_BREAK
    );

    private final int id;
    private final String serializedName;
    private final Block defaultDisguiseBlock;
    private final ResourceLocation wildTexture;
    private final ResourceLocation tamedTexture;
    private final SoundEvent openSound;
    private final SoundEvent closeSound;
    private final SoundEvent hurtSound;
    private final SoundEvent deathSound;

    MimicVariant(
            int id,
            String serializedName,
            Block defaultDisguiseBlock,
            ResourceLocation wildTexture,
            ResourceLocation tamedTexture,
            SoundEvent openSound,
            SoundEvent closeSound,
            SoundEvent hurtSound,
            SoundEvent deathSound
    ) {
        this.id = id;
        this.serializedName = serializedName;
        this.defaultDisguiseBlock = defaultDisguiseBlock;
        this.wildTexture = wildTexture;
        this.tamedTexture = tamedTexture;
        this.openSound = openSound;
        this.closeSound = closeSound;
        this.hurtSound = hurtSound;
        this.deathSound = deathSound;
    }

    public int getId() {
        return this.id;
    }

    public String getSerializedName() {
        return this.serializedName;
    }

    public Block getDefaultDisguiseBlock() {
        return this.defaultDisguiseBlock;
    }

    public ResourceLocation getWildTexture() {
        return this.wildTexture;
    }

    public ResourceLocation getTamedTexture() {
        return this.tamedTexture;
    }

    public SoundEvent getOpenSound() {
        return this.openSound;
    }

    public SoundEvent getCloseSound() {
        return this.closeSound;
    }

    public SoundEvent getHurtSound() {
        return this.hurtSound;
    }

    public SoundEvent getDeathSound() {
        return this.deathSound;
    }

    public String getEntityNameKey() {
        return "entity.asutorokos_mimic.mimic." + this.serializedName;
    }

    public String getWildContainerKey() {
        return "container.asutorokos_mimic.mimic." + this.serializedName;
    }

    public String getTamedContainerKey() {
        return "container.asutorokos_mimic.tamed_mimic." + this.serializedName;
    }

    public static MimicVariant byId(int id) {
        for (MimicVariant variant : values()) {
            if (variant.id == id) {
                return variant;
            }
        }
        return CHEST;
    }

    public static MimicVariant byName(String name) {
        if (name == null || name.isEmpty()) {
            return CHEST;
        }
        String lower = name.toLowerCase(Locale.ROOT);
        for (MimicVariant variant : values()) {
            if (variant.serializedName.equals(lower)) {
                return variant;
            }
        }
        return CHEST;
    }
}
