package dev.iku.mimic.entity.goal;

import dev.iku.mimic.config.MimicConfig;
import dev.iku.mimic.entity.MimicEntity;
import dev.iku.mimic.util.MimicContainerHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class FindChestGoal extends MoveToBlockGoal {
    private final MimicEntity mimic;

    public FindChestGoal(MimicEntity mimic, double speedModifier) {
        super(mimic, speedModifier, 8, 2);
        this.mimic = mimic;
    }

    @Override
    public boolean canUse() {
        return !this.mimic.isAngryRaw()
                && !this.mimic.isTamed()
                && !this.mimic.isLocked()
                && !this.mimic.isStealthRaw()
                && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return !this.mimic.isAngryRaw()
                && !this.mimic.isTamed()
                && !this.mimic.isLocked()
                && !this.mimic.isStealthRaw()
                && super.canContinueToUse()
                && !this.isReachedTarget();
    }

    @Override
    public double acceptedDistance() {
        return 1.25D;
    }

    @Override
    public void stop() {
        super.stop();
        if (this.blockPos != null && this.isReachedTarget()) {
            BlockState state = this.mimic.level().getBlockState(this.blockPos);
            if (MimicContainerHelper.detectVariant(state, false, false, MimicConfig.isEnableBarrelMimicSpawns()) != null) {
                Direction facing = MimicContainerHelper.extractHorizontalFacing(state);
                this.mimic.snapToBlock(this.blockPos.above(), facing);
            }
        }
        this.mimic.getNavigation().stop();
    }

    @Override
    protected boolean isValidTarget(LevelReader level, BlockPos pos) {
        if (!level.isEmptyBlock(pos.above())) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        // Wild Mimics can seek out regular/modded chests and barrels (never trapped chests or ender chests)
        if (MimicContainerHelper.detectVariant(state, false, false, MimicConfig.isEnableBarrelMimicSpawns()) == null) {
            return false;
        }
        if (state.getBlock() instanceof ChestBlock) {
            return ChestBlockEntity.getOpenCount(level, pos) < 1;
        }
        return true;
    }
}
