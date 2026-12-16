package dev.iku.mimic.entity.goal;

import dev.iku.mimic.entity.MimicEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

import java.util.EnumSet;

public class TamedFollowGoal extends Goal {
    private static final double TELEPORT_DIST_SQ = 256.0D; // 16 blocks

    private final MimicEntity mimic;
    private final double speedModifier;
    private final PathNavigation navigation;
    private final float startDistance;
    private final float stopDistance;
    private LivingEntity owner;
    private int timeToRecalcPath;
    private float oldWaterCost;

    public TamedFollowGoal(MimicEntity mimic, double speedModifier, float startDistance, float stopDistance) {
        this.mimic = mimic;
        this.speedModifier = speedModifier;
        this.navigation = mimic.getNavigation();
        this.startDistance = startDistance;
        this.stopDistance = stopDistance;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        if (!(mimic.getNavigation() instanceof GroundPathNavigation) && !(mimic.getNavigation() instanceof FlyingPathNavigation)) {
            throw new IllegalArgumentException("Unsupported navigation type for TamedFollowGoal");
        }
    }

    @Override
    public boolean canUse() {
        if (!this.mimic.isTamed() || this.mimic.isStealthRaw()) {
            return false;
        }
        LivingEntity livingOwner = this.mimic.getOwner();
        if (livingOwner == null || livingOwner.isSpectator()) {
            return false;
        }
        if (this.mimic.distanceToSqr(livingOwner) < (double) (this.startDistance * this.startDistance)) {
            return false;
        }
        this.owner = livingOwner;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.owner == null || !this.owner.isAlive() || this.owner.isSpectator() || this.mimic.isStealthRaw()) {
            return false;
        }
        if (this.navigation.isDone() && this.mimic.distanceToSqr(this.owner) < TELEPORT_DIST_SQ) {
            return false;
        }
        return this.mimic.distanceToSqr(this.owner) > (double) (this.stopDistance * this.stopDistance);
    }

    @Override
    public void start() {
        this.timeToRecalcPath = 0;
        this.oldWaterCost = this.mimic.getPathfindingMalus(PathType.WATER);
        this.mimic.setPathfindingMalus(PathType.WATER, 0.0F);
    }

    @Override
    public void stop() {
        this.owner = null;
        this.navigation.stop();
        this.mimic.setPathfindingMalus(PathType.WATER, this.oldWaterCost);
    }

    @Override
    public void tick() {
        if (this.owner == null) {
            return;
        }
        this.mimic.getLookControl().setLookAt(this.owner, 10.0F, (float) this.mimic.getMaxHeadXRot());
        if (--this.timeToRecalcPath <= 0) {
            this.timeToRecalcPath = 10;
            if (!this.mimic.isLeashed() && !this.mimic.isPassenger()) {
                if (this.mimic.distanceToSqr(this.owner) >= TELEPORT_DIST_SQ) {
                    this.teleportToOwner();
                } else {
                    this.navigation.moveTo(this.owner, this.speedModifier);
                }
            }
        }
    }

    private void teleportToOwner() {
        BlockPos ownerPos = this.owner.blockPosition();
        for (int i = 0; i < 10; i++) {
            int dx = this.randomIntInclusive(-3, 3);
            int dy = this.randomIntInclusive(-1, 1);
            int dz = this.randomIntInclusive(-3, 3);
            if (this.maybeTeleportTo(ownerPos.getX() + dx, ownerPos.getY() + dy, ownerPos.getZ() + dz)) {
                return;
            }
        }
    }

    private boolean maybeTeleportTo(int x, int y, int z) {
        if (Math.abs((double) x + 0.5D - this.owner.getX()) < 2.0D
                && Math.abs((double) z + 0.5D - this.owner.getZ()) < 2.0D) {
            return false;
        }
        if (!this.canTeleportTo(new BlockPos(x, y, z))) {
            return false;
        }
        this.mimic.moveTo((double) x + 0.5D, (double) y, (double) z + 0.5D, this.mimic.getYRot(), this.mimic.getXRot());
        this.navigation.stop();
        return true;
    }

    private boolean canTeleportTo(BlockPos pos) {
        Level level = this.mimic.level();
        PathType pathType = WalkNodeEvaluator.getPathTypeStatic(this.mimic, pos);
        if (pathType != PathType.WALKABLE) {
            return false;
        }
        BlockState belowState = level.getBlockState(pos.below());
        if (belowState.getBlock() instanceof LeavesBlock) {
            return false;
        }
        double dx = (double) pos.getX() + 0.5D - this.mimic.getX();
        double dy = (double) pos.getY() - this.mimic.getY();
        double dz = (double) pos.getZ() + 0.5D - this.mimic.getZ();
        return level.noCollision(this.mimic, this.mimic.getBoundingBox().move(dx, dy, dz));
    }

    private int randomIntInclusive(int min, int max) {
        return this.mimic.getRandom().nextInt(max - min + 1) + min;
    }
}
