package dev.iku.mimic.entity.goal;

import dev.iku.mimic.entity.MimicEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class LockedPanicGoal extends Goal {
    private final MimicEntity mob;
    private final double speedModifier;
    private double posX;
    private double posY;
    private double posZ;

    public LockedPanicGoal(MimicEntity mob, double speedModifier) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!this.mob.isLocked() || this.mob.isStealthRaw()) {
            return false;
        }
        if (!this.mob.isScared() && this.mob.getLastHurtByMob() == null && !this.mob.isOnFire()) {
            return false;
        }
        if (this.mob.isOnFire()) {
            BlockPos waterPos = this.lookForWater(this.mob.level(), this.mob, 5, 4);
            if (waterPos != null) {
                this.posX = waterPos.getX();
                this.posY = waterPos.getY();
                this.posZ = waterPos.getZ();
                return true;
            }
        }
        return this.findRandomPosition();
    }

    private boolean findRandomPosition() {
        Vec3 target = LandRandomPos.getPos(this.mob, 8, 4);
        if (target == null) {
            return false;
        }
        this.posX = target.x;
        this.posY = target.y;
        this.posZ = target.z;
        return true;
    }

    @Override
    public void start() {
        this.mob.setStealth(false);
        this.mob.getNavigation().moveTo(this.posX, this.posY, this.posZ, this.speedModifier);
    }

    @Override
    public boolean canContinueToUse() {
        return this.mob.isLocked() && !this.mob.isStealthRaw() && !this.mob.getNavigation().isDone();
    }

    @Nullable
    private BlockPos lookForWater(BlockGetter level, Entity entity, int rangeHorizontal, int rangeVertical) {
        BlockPos origin = entity.blockPosition();
        int ox = origin.getX();
        int oy = origin.getY();
        int oz = origin.getZ();
        float bestDistSq = (float) (rangeHorizontal * rangeHorizontal * rangeVertical * 2);
        BlockPos bestPos = null;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int x = ox - rangeHorizontal; x <= ox + rangeHorizontal; x++) {
            for (int y = oy - rangeVertical; y <= oy + rangeVertical; y++) {
                for (int z = oz - rangeHorizontal; z <= oz + rangeHorizontal; z++) {
                    cursor.set(x, y, z);
                    if (level.getFluidState(cursor).is(FluidTags.WATER)) {
                        float distSq = (float) ((x - ox) * (x - ox) + (y - oy) * (y - oy) + (z - oz) * (z - oz));
                        if (distSq < bestDistSq) {
                            bestDistSq = distSq;
                            bestPos = cursor.immutable();
                        }
                    }
                }
            }
        }
        return bestPos;
    }
}
