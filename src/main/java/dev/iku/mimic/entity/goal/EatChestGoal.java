package dev.iku.mimic.entity.goal;

import dev.iku.mimic.config.MimicConfig;
import dev.iku.mimic.entity.MimicEntity;
import dev.iku.mimic.util.MimicContainerHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;

public class EatChestGoal extends Goal {
    private final MimicEntity mimic;
    private BlockPos targetChestPos;

    public EatChestGoal(MimicEntity mimic) {
        this.mimic = mimic;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public boolean canUse() {
        if (this.mimic.isAngryRaw() || this.mimic.isTamed() || this.mimic.isStealthRaw() || this.mimic.isLocked()) {
            return false;
        }
        BlockPos below = BlockPos.containing(this.mimic.getBoundingBox().getCenter()).below();
        BlockState state = this.mimic.level().getBlockState(below);
        return isConsumableWildContainer(state);
    }

    @Override
    public boolean canContinueToUse() {
        return this.targetChestPos != null
                && !this.mimic.isAngryRaw()
                && !this.mimic.isTamed()
                && !this.mimic.isLocked()
                && this.mimic.getAttackTick() > 0;
    }

    @Override
    public void start() {
        this.targetChestPos = BlockPos.containing(this.mimic.getBoundingBox().getCenter()).below();
        BlockState state = this.mimic.level().getBlockState(this.targetChestPos);
        if (isConsumableWildContainer(state)) {
            Direction facing = MimicContainerHelper.extractHorizontalFacing(state);
            this.mimic.snapToBlock(this.targetChestPos.above(), facing);
            this.mimic.startAttackAnim();
            this.mimic.level().playSound(null, this.targetChestPos,
                    SoundEvents.GENERIC_EAT, SoundSource.HOSTILE, 0.8F, 0.75F);
        }
    }

    @Override
    public void tick() {
        if (this.targetChestPos == null) {
            return;
        }
        if (this.mimic.getAttackTick() <= 4) {
            BlockState state = this.mimic.level().getBlockState(this.targetChestPos);
            if (isConsumableWildContainer(state)) {
                // Wild mimics consume regular/modded chests and barrels (never trapped/ender chests!)
                if (this.mimic.consumeContainer(
                        this.targetChestPos,
                        false,
                        true,
                        false,
                        false,
                        MimicConfig.isEnableBarrelMimicSpawns()
                )) {
                    this.mimic.applyConfigAttributes();
                }
            }
            this.targetChestPos = null;
        }
    }

    @Override
    public void stop() {
        this.targetChestPos = null;
    }

    private static boolean isConsumableWildContainer(BlockState state) {
        return MimicContainerHelper.detectVariant(state, false, false, MimicConfig.isEnableBarrelMimicSpawns()) != null;
    }
}
