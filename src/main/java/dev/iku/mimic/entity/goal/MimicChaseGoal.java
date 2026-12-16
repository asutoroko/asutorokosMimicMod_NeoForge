package dev.iku.mimic.entity.goal;

import dev.iku.mimic.entity.MimicEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class MimicChaseGoal extends Goal {
    private final MimicEntity mimic;
    private final double speedModifier;
    private final double maxRangeSq;
    private int ticksUntilPathRecalc = 0;

    public MimicChaseGoal(MimicEntity mimic, double speedModifier, int maxRange) {
        this.mimic = mimic;
        this.speedModifier = speedModifier;
        this.maxRangeSq = (double) maxRange * (double) maxRange;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public boolean canUse() {
        return this.mimic.isAngry() && this.mimic.hasTarget();
    }

    @Override
    public boolean canContinueToUse() {
        return this.mimic.isAngry() && this.mimic.hasTarget();
    }

    @Override
    public void start() {
        this.ticksUntilPathRecalc = 0;
    }

    @Override
    public void tick() {
        LivingEntity target = this.mimic.getTarget();
        if (target == null) {
            return;
        }

        double distSq = this.mimic.distanceToSqr(target);
        if (distSq > this.maxRangeSq) {
            this.mimic.setAngry(false);
            this.mimic.setTarget(null);
            this.mimic.getNavigation().stop();
            return;
        }

        this.mimic.getLookControl().setLookAt(target.getX(), target.getEyeY(), target.getZ());
        if (distSq < 1.2D) {
            return;
        }

        if (--this.ticksUntilPathRecalc <= 0 || this.mimic.getNavigation().isDone()) {
            this.ticksUntilPathRecalc = 4;
            this.mimic.getNavigation().moveTo(target, this.speedModifier);
        }
    }

    @Override
    public void stop() {
        this.mimic.getNavigation().stop();
    }
}
