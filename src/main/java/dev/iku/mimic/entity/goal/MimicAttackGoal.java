package dev.iku.mimic.entity.goal;

import dev.iku.mimic.entity.MimicEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;

public class MimicAttackGoal extends Goal {
    private static final double START_RANGE_SQ = 6.25D; // ~2.5 blocks
    private static final double HIT_RANGE_SQ = 9.0D;    // ~3.0 blocks while lunging/biting
    private static final int COOLDOWN_TICKS = 6;

    private final MimicEntity mimic;
    private int cooldown = 0;
    private boolean hasDealtDamageThisSwing = false;

    public MimicAttackGoal(MimicEntity mimic) {
        this.mimic = mimic;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        // Must tick every server tick so the bite hit window is never skipped by GoalSelector's 2-tick throttle
        return true;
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
        return this.isWithinRange(START_RANGE_SQ, 0.9D);
    }

    private boolean isWithinRange(double maxDistSq, double boxInflate) {
        LivingEntity target = this.mimic.getTarget();
        if (target == null) {
            return false;
        }
        if (this.mimic.distanceToSqr(target) <= maxDistSq) {
            return true;
        }
        AABB reachBox = this.mimic.getBoundingBox().inflate(boxInflate, 0.6D, boxInflate);
        return reachBox.intersects(target.getBoundingBox());
    }

    @Override
    public boolean canContinueToUse() {
        return this.mimic.isAngry() && this.mimic.hasTarget() && this.mimic.getAttackTick() > 0;
    }

    @Override
    public void start() {
        this.hasDealtDamageThisSwing = false;
        this.mimic.startAttackAnim();
    }

    @Override
    public void stop() {
        this.hasDealtDamageThisSwing = false;
        // Brief gap with ATTACK_TICK == 0 so GeckoLib reliably resets and replays the next chomp animation
        this.cooldown = COOLDOWN_TICKS;
    }

    @Override
    public void tick() {
        LivingEntity target = this.mimic.getTarget();
        if (target == null || !this.mimic.hasTarget()) {
            return;
        }

        this.mimic.getLookControl().setLookAt(target, 30.0F, 30.0F);

        // Bite snaps shut around tick 12..14 of the 20-tick attack (ATTACK_TICK <= 8)
        if (!this.hasDealtDamageThisSwing && this.mimic.getAttackTick() <= 8) {
            this.hasDealtDamageThisSwing = true;
            if (this.isWithinRange(HIT_RANGE_SQ, 1.2D)) {
                this.mimic.level().playSound(null, this.mimic.getX(), this.mimic.getY(), this.mimic.getZ(),
                        SoundEvents.EVOKER_FANGS_ATTACK, SoundSource.HOSTILE, 0.95F, 0.85F);
                this.mimic.doHurtTarget(target);
                if (!this.mimic.hasTarget()) {
                    this.mimic.setAngry(false);
                }
            }
        }
    }
}
