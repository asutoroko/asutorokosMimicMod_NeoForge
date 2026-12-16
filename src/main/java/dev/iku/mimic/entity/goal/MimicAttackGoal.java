package dev.iku.mimic.entity.goal;

import dev.iku.mimic.entity.MimicEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

public class MimicAttackGoal extends Goal {
    private static final double RANGE_SQ = 4.5D;
    private static final int COOLDOWN_TICKS = 6;

    private final MimicEntity mimic;
    private int cooldown = 0;

    public MimicAttackGoal(MimicEntity mimic) {
        this.mimic = mimic;
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        if (!(this.mimic.isAngry() && this.mimic.hasTarget() && this.mimic.getAttackTick() <= 0)) {
            return false;
        }
        if (this.mimic.getRandom().nextInt(3) != 0) {
            return false;
        }
        return this.inRange();
    }

    private boolean inRange() {
        LivingEntity target = this.mimic.getTarget();
        return target != null && this.mimic.distanceToSqr(target) <= RANGE_SQ;
    }

    @Override
    public boolean canContinueToUse() {
        return this.mimic.isAngry() && this.mimic.hasTarget() && this.mimic.getAttackTick() > 0;
    }

    @Override
    public void start() {
        this.mimic.startAttackAnim();
    }

    @Override
    public void stop() {
        // Ensure a brief gap with ATTACK_TICK == 0 so GeckoLib resets the bite animation reliably
        this.cooldown = COOLDOWN_TICKS;
    }

    @Override
    public void tick() {
        LivingEntity target = this.mimic.getTarget();
        if (target != null) {
            this.mimic.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }
        if (this.mimic.getAttackTick() == 6 && this.mimic.hasTarget() && this.inRange()) {
            this.mimic.level().playSound(null, this.mimic.getX(), this.mimic.getY(), this.mimic.getZ(),
                    SoundEvents.EVOKER_FANGS_ATTACK, SoundSource.HOSTILE, 0.8F, 0.9F);
            this.mimic.doHurtTarget(this.mimic.getTarget());
            if (!this.mimic.hasTarget()) {
                this.mimic.setAngry(false);
            }
        }
    }
}
