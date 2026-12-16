package dev.iku.mimic.client.render;

import dev.iku.mimic.MimicMod;
import dev.iku.mimic.entity.MimicEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MimicModel extends GeoModel<MimicEntity> {
    private static final ResourceLocation MODEL_LOC = MimicMod.id("geo/mimic.geo.json");
    private static final ResourceLocation ANIM_LOC = MimicMod.id("animations/mimic.animation.json");
    private static final ResourceLocation EVIL_TEXTURE_LOC = MimicMod.id("textures/entity/evil_mimic.png");
    private static final ResourceLocation TAMED_TEXTURE_LOC = MimicMod.id("textures/entity/tamed_mimic.png");

    @Override
    public ResourceLocation getModelResource(MimicEntity mimic) {
        return MODEL_LOC;
    }

    @Override
    public ResourceLocation getTextureResource(MimicEntity mimic) {
        return mimic.isTamed() ? TAMED_TEXTURE_LOC : EVIL_TEXTURE_LOC;
    }

    @Override
    public ResourceLocation getAnimationResource(MimicEntity mimic) {
        return ANIM_LOC;
    }
}
