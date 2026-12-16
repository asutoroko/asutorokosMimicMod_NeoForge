package dev.iku.mimic.compat.jade;

import dev.iku.mimic.config.MimicConfig;
import dev.iku.mimic.entity.MimicEntity;
import dev.iku.mimic.util.MimicContainerHelper;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Optional Jade (WAILA) client integration.
 * Disguises stealthed wild Mimics as their exact container block
 * (Chest, Barrel, Trapped Chest, Ender Chest, or third-party modded chest/barrel).
 */
@WailaPlugin
public class MimicJadePlugin implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.addRayTraceCallback((hitResult, accessor, originalAccessor) -> {
            if (!MimicConfig.isDisguiseInJade()) {
                return accessor;
            }
            if (accessor instanceof EntityAccessor entityAccessor
                    && entityAccessor.getEntity() instanceof MimicEntity mimic
                    && mimic.isStealthRaw()
                    && !mimic.isTamed()
                    && !mimic.isLocked()) {
                Direction facing = mimic.getStealthFacing();
                BlockState fakeState = MimicContainerHelper.buildDisguiseBlockState(
                        mimic.getVariant(),
                        mimic.getDisguisedBlockId(),
                        facing
                );
                BlockHitResult fakeHit = new BlockHitResult(
                        hitResult.getLocation(),
                        facing,
                        mimic.blockPosition(),
                        false
                );
                return registration.blockAccessor()
                        .level(entityAccessor.getLevel())
                        .player(entityAccessor.getPlayer())
                        .serverData(new CompoundTag())
                        .hit(fakeHit)
                        .blockState(fakeState)
                        .showDetails(entityAccessor.showDetails())
                        .serverConnected(false)
                        .build();
            }
            return accessor;
        });
    }
}
