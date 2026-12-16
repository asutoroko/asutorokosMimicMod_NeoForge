package dev.iku.mimic.client.render;

import dev.iku.mimic.MimicMod;
import dev.iku.mimic.entity.MimicEntity;
import dev.iku.mimic.entity.MimicVariant;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MimicModel extends GeoModel<MimicEntity> {
    private static final ResourceLocation MODEL_LOC = MimicMod.id("geo/mimic.geo.json");
    private static final ResourceLocation ANIM_LOC = MimicMod.id("animations/mimic.animation.json");

    @Override
    public ResourceLocation getModelResource(MimicEntity mimic) {
        return MODEL_LOC;
    }

    @Override
    public ResourceLocation getTextureResource(MimicEntity mimic) {
        MimicVariant variant = mimic.getVariant();
        return mimic.isTamed() ? variant.getTamedTexture() : variant.getWildTexture();
    }

    @Override
    public ResourceLocation getAnimationResource(MimicEntity mimic) {
        return ANIM_LOC;
    }
}
