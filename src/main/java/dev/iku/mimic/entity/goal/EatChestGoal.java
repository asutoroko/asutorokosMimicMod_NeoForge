package dev.iku.mimic.entity.goal;

import dev.iku.mimic.entity.MimicEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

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
        if (this.mimic.isAngry() || this.mimic.isTamed() || this.mimic.isStealthRaw() || this.mimic.isLocked()) {
            return false;
        }
        BlockPos below = BlockPos.containing(this.mimic.getBoundingBox().getCenter()).below();
        BlockState state = this.mimic.level().getBlockState(below);
        return isConsumableSingleChest(state);
    }

    @Override
    public boolean canContinueToUse() {
        return this.targetChestPos != null
                && !this.mimic.isAngry()
                && !this.mimic.isTamed()
                && !this.mimic.isLocked()
                && this.mimic.getAttackTick() > 0;
    }

    @Override
    public void start() {
        this.targetChestPos = BlockPos.containing(this.mimic.getBoundingBox().getCenter()).below();
        BlockState state = this.mimic.level().getBlockState(this.targetChestPos);
        if (isConsumableSingleChest(state)) {
            Direction facing = state.getOptionalValue(ChestBlock.FACING).orElse(Direction.NORTH);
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
            if (isConsumableSingleChest(state)) {
                this.mimic.consumeChest(this.targetChestPos, false, true);
            }
            this.targetChestPos = null;
        }
    }

    @Override
    public void stop() {
        this.targetChestPos = null;
    }

    private static boolean isConsumableSingleChest(BlockState state) {
        return state.is(Blocks.CHEST)
                && (!state.hasProperty(ChestBlock.TYPE) || state.getValue(ChestBlock.TYPE) == ChestType.SINGLE);
    }
}
