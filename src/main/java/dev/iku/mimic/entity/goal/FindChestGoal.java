package dev.iku.mimic.entity.goal;

import dev.iku.mimic.entity.MimicEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

public class FindChestGoal extends MoveToBlockGoal {
    private final MimicEntity mimic;

    public FindChestGoal(MimicEntity mimic, double speedModifier) {
        super(mimic, speedModifier, 8, 2);
        this.mimic = mimic;
    }

    @Override
    public boolean canUse() {
        return !this.mimic.isAngry()
                && !this.mimic.isTamed()
                && !this.mimic.isLocked()
                && !this.mimic.isStealthRaw()
                && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return !this.mimic.isAngry()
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
            if (state.is(Blocks.CHEST)
                    && (!state.hasProperty(ChestBlock.TYPE) || state.getValue(ChestBlock.TYPE) == ChestType.SINGLE)) {
                Direction facing = state.getOptionalValue(ChestBlock.FACING).orElse(Direction.NORTH);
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
        if (!state.is(Blocks.CHEST)) {
            return false;
        }
        if (state.hasProperty(ChestBlock.TYPE) && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            return false;
        }
        return ChestBlockEntity.getOpenCount(level, pos) < 1;
    }
}
