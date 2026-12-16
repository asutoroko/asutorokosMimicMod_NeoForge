package dev.iku.mimic.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.iku.mimic.config.MimicConfig;
import dev.iku.mimic.entity.MimicEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class MimicRenderer extends GeoEntityRenderer<MimicEntity> {
    public MimicRenderer(EntityRendererProvider.Context context) {
        super(context, new MimicModel());
        this.shadowRadius = 0.45F;
    }

    @Override
    public void render(
            MimicEntity entity,
            float entityYaw,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight
    ) {
        // Real vanilla chests have no circular mob ground shadow; hide shadow while stealthed
        this.shadowRadius = (entity.isStealthRaw() && MimicConfig.isHideShadowWhenStealthed()) ? 0.0F : 0.45F;
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    @Override
    public boolean shouldShowName(MimicEntity entity) {
        if (entity.isStealthRaw() && !entity.isTamed() && !entity.isLocked()
                && MimicConfig.isHideNameplateWhenStealthed()) {
            return false;
        }
        return super.shouldShowName(entity);
    }
}
