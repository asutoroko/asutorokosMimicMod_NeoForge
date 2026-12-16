package dev.iku.mimic.compat.jade;

import dev.iku.mimic.config.MimicConfig;
import dev.iku.mimic.entity.MimicEntity;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Optional Jade (WAILA) client integration.
 * Disguises stealthed wild Mimics as ordinary vanilla Chests so HUD overlays do not spoil the ambush.
 * Automatically discovered by Jade when installed; safely ignored when Jade is absent.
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
                BlockState fakeChestState = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing);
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
                        .blockState(fakeChestState)
                        .showDetails(entityAccessor.showDetails())
                        .serverConnected(false)
                        .build();
            }
            return accessor;
        });
    }
}
