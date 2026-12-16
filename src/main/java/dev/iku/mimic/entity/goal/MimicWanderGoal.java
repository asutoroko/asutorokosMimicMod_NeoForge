package dev.iku.mimic.entity.goal;

import dev.iku.mimic.entity.MimicEntity;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class MimicWanderGoal extends RandomStrollGoal {
    private final float probability;
    private final MimicEntity mimic;

    public MimicWanderGoal(MimicEntity mimic, double speedModifier) {
        this(mimic, speedModifier, 0.001F);
    }

    public MimicWanderGoal(MimicEntity mimic, double speedModifier, float probability) {
        super(mimic, speedModifier);
        this.probability = probability;
        this.mimic = mimic;
    }

    @Override
    public boolean canUse() {
        if (this.mimic.isAngry() || this.mimic.isStealthRaw() || this.mimic.isLocked() || this.mimic.isOpen()) {
            return false;
        }
        if (this.mob.getRandom().nextInt(this.mimic.isTamed() ? 100 : 40) != 0) {
            return false;
        }
        if (!this.mob.getNavigation().isDone()) {
            return false;
        }

        Vec3 target = this.getPosition();
        if (target == null) {
            return false;
        }
        this.wantedX = target.x;
        this.wantedY = target.y;
        this.wantedZ = target.z;
        this.forceTrigger = false;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return !this.mimic.isStealthRaw()
                && !this.mimic.isAngry()
                && !this.mimic.isLocked()
                && super.canContinueToUse();
    }

    @Nullable
    @Override
    protected Vec3 getPosition() {
        if (this.mob.isInWaterOrBubble()) {
            Vec3 land = LandRandomPos.getPos(this.mob, this.mimic.isTamed() ? 15 : 5, 7);
            return land == null ? super.getPosition() : land;
        }
        return this.mob.getRandom().nextFloat() >= this.probability
                ? LandRandomPos.getPos(this.mob, this.mimic.isTamed() ? 10 : 5, 7)
                : super.getPosition();
    }
}
