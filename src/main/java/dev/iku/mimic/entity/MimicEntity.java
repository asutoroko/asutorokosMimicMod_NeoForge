package dev.iku.mimic.entity;

import dev.iku.mimic.config.MimicConfig;
import dev.iku.mimic.entity.goal.EatChestGoal;
import dev.iku.mimic.entity.goal.FindChestGoal;
import dev.iku.mimic.entity.goal.LockedPanicGoal;
import dev.iku.mimic.entity.goal.MimicAttackGoal;
import dev.iku.mimic.entity.goal.MimicChaseGoal;
import dev.iku.mimic.entity.goal.MimicWanderGoal;
import dev.iku.mimic.entity.goal.TamedFollowGoal;
import dev.iku.mimic.menu.MimicMenu;
import dev.iku.mimic.registry.ModItems;
import dev.iku.mimic.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.UUID;

public class MimicEntity extends PathfinderMob implements GeoEntity, MenuProvider, Container {
    private static final EntityDataAccessor<Boolean> IS_TAMED =
            SynchedEntityData.defineId(MimicEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_STEALTH =
            SynchedEntityData.defineId(MimicEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_LOCKED =
            SynchedEntityData.defineId(MimicEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_ANGRY =
            SynchedEntityData.defineId(MimicEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_OPEN =
            SynchedEntityData.defineId(MimicEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ATTACK_TICK =
            SynchedEntityData.defineId(MimicEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> UP_DOWN_TICK =
            SynchedEntityData.defineId(MimicEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> OPEN_CLOSE_TICK =
            SynchedEntityData.defineId(MimicEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STEALTH_FACING =
            SynchedEntityData.defineId(MimicEntity.class, EntityDataSerializers.INT);

    // Cached GeckoLib 4 RawAnimations matching assets/asutorokos_mimic/animations/mimic.animation.json
    private static final RawAnimation ANIM_ATTACK = RawAnimation.begin().thenPlayAndHold("animation.mimic.attack");
    private static final RawAnimation ANIM_OPEN = RawAnimation.begin().thenPlayAndHold("animation.mimic.chest.open");
    private static final RawAnimation ANIM_LOCKED_OPEN = RawAnimation.begin().thenPlayAndHold("animation.locked.mimic.chest.open");
    private static final RawAnimation ANIM_CLOSE = RawAnimation.begin().thenPlayAndHold("animation.mimic.chest.close");
    private static final RawAnimation ANIM_LOCKED_CLOSE = RawAnimation.begin().thenPlayAndHold("animation.locked.mimic.chest.close");
    private static final RawAnimation ANIM_LOCK = RawAnimation.begin().thenPlayAndHold("animation.mimic.lock");
    private static final RawAnimation ANIM_LOCK_IDLE = RawAnimation.begin().thenLoop("animation.mimic.lockidle");
    private static final RawAnimation ANIM_LOCKED_GETUP = RawAnimation.begin().thenPlayAndHold("animation.locked.mimic.getup");
    private static final RawAnimation ANIM_SIT = RawAnimation.begin().thenPlayAndHold("animation.mimic.sit");
    private static final RawAnimation ANIM_IDLE_CHEST = RawAnimation.begin().thenLoop("animation.mimic.idle.chest");
    private static final RawAnimation ANIM_GETUP = RawAnimation.begin().thenPlayAndHold("animation.mimic.getup");
    private static final RawAnimation ANIM_LOCKED_RUN = RawAnimation.begin().thenLoop("animation.locked.mimic.run");
    private static final RawAnimation ANIM_RUN = RawAnimation.begin().thenLoop("animation.mimic.run");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.mimic.walkcycle");
    private static final RawAnimation ANIM_LOCKED_IDLE = RawAnimation.begin().thenLoop("animation.locked.mimic.idle");
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.mimic.idle");

    private static final int BORED_OF_WANDERING_CHANCE = 2 * 60 * 20;
    private static final int CONTAINER_SIZE = 27;

    private final AnimatableInstanceCache animCache = GeckoLibUtil.createInstanceCache(this);
    private final NonNullList<ItemStack> heldItems = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY);

    @Nullable
    private UUID ownerUuid;
    @Nullable
    private Player playerLooking;
    private int playerLookTicks = 0;
    private int scaredTicks = 0;
    private int angryNoTargetTicks = 0;
    private int openViewerCount = 0;
    private boolean hasAlreadyGeneratedLoot = false;
    private boolean hasBeenEmptied = false;

    public MimicEntity(EntityType<? extends MimicEntity> type, Level level) {
        super(type, level);
        this.xpReward = 15;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.ATTACK_DAMAGE, 14.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.55D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    public void applyConfigAttributes() {
        double maxHealth = MimicConfig.getMimicMaxHealth();
        double attackDamage = MimicConfig.getMimicAttackDamage();

        AttributeInstance healthAttr = this.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null && healthAttr.getBaseValue() != maxHealth) {
            healthAttr.setBaseValue(maxHealth);
            this.setHealth((float) maxHealth);
        }

        AttributeInstance damageAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (damageAttr != null && damageAttr.getBaseValue() != attackDamage) {
            damageAttr.setBaseValue(attackDamage);
        }
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            MobSpawnType spawnType,
            @Nullable SpawnGroupData spawnGroupData
    ) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
        this.applyConfigAttributes();
        return data;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(IS_TAMED, false);
        builder.define(IS_STEALTH, false);
        builder.define(IS_LOCKED, false);
        builder.define(IS_ANGRY, false);
        builder.define(IS_OPEN, false);
        builder.define(ATTACK_TICK, 0);
        builder.define(UP_DOWN_TICK, 0);
        builder.define(OPEN_CLOSE_TICK, 0);
        builder.define(STEALTH_FACING, Direction.NORTH.get2DDataValue());
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(
                this,
                Player.class,
                true,
                target -> this.isAngry() && !this.isTamed() && !this.isLocked()
                        && !(target instanceof Player p && p.isCreative())
                        && !target.isSpectator()
        ));
        this.goalSelector.addGoal(2, new MimicChaseGoal(this, 0.72D, 24));
        this.goalSelector.addGoal(2, new MimicAttackGoal(this));
        this.goalSelector.addGoal(2, new LockedPanicGoal(this, 0.65D));

        this.goalSelector.addGoal(3, new EatChestGoal(this));
        this.goalSelector.addGoal(3, new FindChestGoal(this, 0.55D));

        this.goalSelector.addGoal(6, new TamedFollowGoal(this, 0.75D, 8.0F, 2.5F));
        this.goalSelector.addGoal(7, new MimicWanderGoal(this, 0.5D));
    }

    @Override
    public void tick() {
        super.tick();

        // Keep disguised Mimics strictly aligned to the cardinal chest grid on both client and server
        if (this.isStealthRaw()) {
            float yaw = this.getStealthFacing().toYRot();
            this.setYRot(yaw);
            this.setYBodyRot(yaw);
            this.setYHeadRot(yaw);
            this.yRotO = yaw;
            this.yBodyRotO = yaw;
            this.yHeadRotO = yaw;
            this.setXRot(0.0F);
            this.xRotO = 0.0F;
        }

        if (!this.level().isClientSide()) {
            if (this.getAttackTick() > 0) {
                this.entityData.set(ATTACK_TICK, this.getAttackTick() - 1);
            }
            if (this.getUpDownTick() > 0) {
                this.entityData.set(UP_DOWN_TICK, this.getUpDownTick() - 1);
            }
            if (this.getOpenCloseTick() > 0) {
                this.entityData.set(OPEN_CLOSE_TICK, this.getOpenCloseTick() - 1);
            }
            if (this.scaredTicks > 0) {
                this.scaredTicks--;
            }

            // Trigger ambush after the player peeks into a wild disguised Mimic
            if (this.playerLookTicks > 0) {
                this.playerLookTicks--;
                if (this.playerLookTicks == 0 && !this.isLocked() && !this.isTamed()) {
                    Player victim = this.playerLooking;
                    this.playerLooking = null;
                    this.closeViewerContainer(victim);
                    if (victim != null && victim.isAlive() && !victim.isCreative() && !victim.isSpectator()) {
                        this.setAngry(true);
                        this.setTarget(victim);
                        Vec3 away = victim.position().subtract(this.position());
                        double dx = away.x;
                        double dz = away.z;
                        double len = Math.sqrt(dx * dx + dz * dz);
                        if (len > 1.0E-4D) {
                            victim.knockback(0.65D, -dx / len, -dz / len);
                        } else {
                            float rad = this.getYRot() * ((float) Math.PI / 180.0F);
                            victim.knockback(0.65D, Math.sin(rad), -Math.cos(rad));
                        }
                        victim.hurtMarked = true;
                        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                                SoundEvents.EVOKER_FANGS_ATTACK, SoundSource.HOSTILE, 0.9F, 0.85F);
                    }
                }
            }

            // Calm down if angry with no valid target for 3 seconds (prevents soft-locking in angry state)
            if (this.entityData.get(IS_ANGRY)) {
                if (this.hasTarget()) {
                    this.angryNoTargetTicks = 0;
                } else {
                    this.angryNoTargetTicks++;
                    if (this.angryNoTargetTicks >= 60) {
                        this.setAngry(false);
                        this.setTarget(null);
                        this.angryNoTargetTicks = 0;
                    }
                }
            } else {
                this.angryNoTargetTicks = 0;
            }

            // Locked Mimics settle back into stealth after they stop panicking
            if (this.isLocked() && !this.isStealthRaw() && !this.isScared() && !this.isOnFire()
                    && this.getNavigation().isDone() && this.random.nextInt(40) == 0) {
                this.snapToBlock(this.blockPosition(), Direction.fromYRot(this.getYRot()));
                this.setStealth(true);
            }

            // Wild Mimics get tired of wandering and disguise themselves as a chest
            if (!this.isAngryRaw() && !this.isStealthRaw() && !this.isTamed() && !this.isLocked()
                    && this.getAttackTick() == 0 && this.getUpDownTick() == 0 && this.playerLookTicks == 0
                    && this.getRandom().nextInt(BORED_OF_WANDERING_CHANCE) == 0) {
                this.snapToBlock(this.blockPosition(), Direction.fromYRot(this.getYRot()));
                this.setStealth(true);
            }

            // Wild Mimics freeze into stealth when a survival player approaches within 10 blocks
            // IMPORTANT: check isAngryRaw() and getUpDownTick() == 0 so an awakened Mimic never re-freezes mid-standup!
            if (!this.isAngryRaw() && !this.isStealthRaw() && !this.isTamed() && !this.isLocked()
                    && this.getAttackTick() == 0 && this.getUpDownTick() == 0 && this.playerLookTicks == 0
                    && this.getRandom().nextInt(5) == 0) {
                AABB detectBox = this.getBoundingBox().inflate(10.0D);
                for (Player nearby : this.level().players()) {
                    if (!nearby.isCreative() && !nearby.isSpectator()
                            && detectBox.contains(nearby.getX(), nearby.getY(), nearby.getZ())) {
                        this.snapToBlock(this.blockPosition(), null);
                        this.setStealth(true);
                        break;
                    }
                }
            }

            // Safety: avoid getting stuck inside a solid block when stealthed
            if (this.isInWall() && this.isStealthRaw()) {
                BlockPos above = this.blockPosition().above();
                if (this.level().getBlockState(above).isAir()) {
                    this.snapToBlock(above, this.getStealthFacing());
                }
            }
        }
    }

    public void snapToBlock(BlockPos pos, @Nullable Direction dir) {
        if (dir == null || dir.getAxis() == Direction.Axis.Y) {
            dir = Direction.from2DDataValue(this.getRandom().nextInt(4));
        }
        float yaw = dir.toYRot();
        this.entityData.set(STEALTH_FACING, dir.get2DDataValue());
        this.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
        this.setDeltaMovement(Vec3.ZERO);
        this.setYRot(yaw);
        this.setYBodyRot(yaw);
        this.setYHeadRot(yaw);
        this.yRotO = yaw;
        this.yBodyRotO = yaw;
        this.yHeadRotO = yaw;
        this.getNavigation().stop();
    }

    public Direction getStealthFacing() {
        return Direction.from2DDataValue(this.entityData.get(STEALTH_FACING));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand == InteractionHand.OFF_HAND) {
            return InteractionResult.PASS;
        }

        ItemStack stack = player.getItemInHand(hand);

        // 1. Tamed sit / stand toggle via Shift + Right-click
        if (this.isTamed() && player.isShiftKeyDown()) {
            if (!this.level().isClientSide()) {
                if (MimicConfig.isOwnerOnlyTamedInteract() && !this.isOwnedBy(player)) {
                    player.displayClientMessage(Component.translatable("message.asutorokos_mimic.not_owner"), true);
                    return InteractionResult.CONSUME;
                }
                boolean sit = !this.isStealthRaw();
                if (sit) {
                    this.snapToBlock(this.blockPosition(), Direction.fromYRot(this.getYRot()));
                }
                this.setStealth(sit);
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                        sit ? SoundEvents.WOOD_PLACE : SoundEvents.WOOD_STEP,
                        SoundSource.NEUTRAL, 0.6F, sit ? 0.9F : 1.15F);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }

        // 2. Lock a wild Mimic with Mimic Lock
        if (this.canItemLock(stack) && !this.isTamed() && !this.isLocked()) {
            if (!this.level().isClientSide()) {
                this.setLocked(true);
                this.setTarget(null);
                this.snapToBlock(this.blockPosition(), Direction.fromYRot(this.getYRot()));
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.HOSTILE, 0.9F, 1.1F);
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 0.9F, 1.0F);
                if (this.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.CRIT,
                            this.getX(), this.getY() + 0.65D, this.getZ(),
                            10, 0.3D, 0.25D, 0.3D, 0.05D);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }

        // 3. Tame with Mimic Key (locked Mimics cannot be tamed)
        if (this.canItemTame(stack) && !this.isTamed()) {
            if (this.isLocked()) {
                if (!this.level().isClientSide()) {
                    player.displayClientMessage(Component.translatable("message.asutorokos_mimic.locked_cannot_tame"), true);
                    this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                            SoundEvents.CHEST_LOCKED, SoundSource.HOSTILE, 0.7F, 1.0F);
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide());
            }

            if (!this.level().isClientSide()) {
                this.setTamed(true);
                this.ownerUuid = player.getUUID();
                this.setTarget(null);
                this.playerLookTicks = 0;
                this.playerLooking = null;
                this.setPersistenceRequired();
                this.setHealth(this.getMaxHealth());
                this.snapToBlock(this.blockPosition(), Direction.fromYRot(this.getYRot()));
                this.setStealth(true);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                // Broadcast vanilla heart particles to all tracking clients
                this.level().broadcastEntityEvent(this, (byte) 7);
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.NEUTRAL, 0.85F, 1.25F);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }

        // 4. Open Mimic storage (only while genuinely sitting/stealthed, never mid-standup)
        if (this.isStealthRaw() && !player.isShiftKeyDown()) {
            if (!this.level().isClientSide()) {
                if (this.isTamed() && MimicConfig.isOwnerOnlyTamedInteract() && !this.isOwnedBy(player)) {
                    player.displayClientMessage(Component.translatable("message.asutorokos_mimic.not_owner"), true);
                    return InteractionResult.CONSUME;
                }
                if (!this.isTamed() && this.isEmpty()) {
                    this.generateDefaultLoot();
                }
                player.openMenu(this);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }

        // 5. Inform player that standing Mimics cannot be opened
        if (!this.isStealthRaw() && !player.isShiftKeyDown() && this.isTamed()) {
            if (!this.level().isClientSide()) {
                player.displayClientMessage(Component.translatable("message.asutorokos_mimic.no_open_standing"), true);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }

        return InteractionResult.PASS;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 7) {
            for (int i = 0; i < 9; i++) {
                double vx = this.random.nextGaussian() * 0.02D;
                double vy = this.random.nextGaussian() * 0.02D;
                double vz = this.random.nextGaussian() * 0.02D;
                this.level().addParticle(
                        ParticleTypes.HEART,
                        this.getRandomX(1.0D),
                        this.getRandomY() + 0.5D,
                        this.getRandomZ(1.0D),
                        vx, vy, vz
                );
            }
        } else {
            super.handleEntityEvent(id);
        }
    }

    protected boolean canItemTame(ItemStack stack) {
        return stack.is(ModItems.MIMIC_KEY.get());
    }

    protected boolean canItemLock(ItemStack stack) {
        return stack.is(ModItems.MIMIC_LOCK.get());
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) {
            return false;
        }

        // Extra damage when attacked with any axe
        if (source.getDirectEntity() instanceof LivingEntity attacker) {
            ItemStack weapon = attacker.getMainHandItem();
            if (weapon.getItem() instanceof AxeItem || weapon.is(ItemTags.AXES)) {
                amount *= (float) MimicConfig.getAxeDamageMultiplier();
                if (!this.level().isClientSide()) {
                    this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                            SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundSource.HOSTILE, 0.55F, 1.25F);
                }
            }
        }

        if (!this.level().isClientSide() && !this.isTamed()) {
            if (this.isLocked()) {
                boolean creativeHit = source.getEntity() instanceof Player p && (p.isCreative() || p.isSpectator());
                if (!creativeHit) {
                    this.scaredTicks = 300;
                    this.setStealth(false);
                }
            } else if (source.getEntity() instanceof Player attackerPlayer
                    && !attackerPlayer.isCreative() && !attackerPlayer.isSpectator()) {
                this.playerLookTicks = 0;
                this.playerLooking = null;
                this.setAngry(true);
                this.setTarget(attackerPlayer);
            }
        }

        return super.hurt(source, amount);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        if (!this.isTamed() && this.isEmpty()) {
            this.generateDefaultLoot();
        }
        for (int i = 0; i < this.heldItems.size(); i++) {
            ItemStack stack = this.heldItems.get(i);
            if (!stack.isEmpty()) {
                this.spawnAtLocation(stack.copy());
                this.heldItems.set(i, ItemStack.EMPTY);
            }
        }
    }

    public void addItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        this.hasAlreadyGeneratedLoot = true;
        this.hasBeenEmptied = false;

        for (int i = 0; i < this.heldItems.size(); i++) {
            if (this.heldItems.get(i).isEmpty()) {
                this.heldItems.set(i, stack.copy());
                this.setPersistenceRequired();
                return;
            }
        }

        ItemEntity drop = new ItemEntity(this.level(), this.getX(), this.getY() + 0.5D, this.getZ(), stack.copy());
        this.level().addFreshEntity(drop);
    }

    private void generateDefaultLoot() {
        if (!(this.level() instanceof ServerLevel serverLevel) || this.hasAlreadyGeneratedLoot) {
            return;
        }

        ResourceKey<LootTable> lootKey = ResourceKey.create(Registries.LOOT_TABLE, MimicConfig.getDefaultLootTableId());
        LootTable lootTable = serverLevel.getServer().reloadableRegistries().getLootTable(lootKey);
        LootParams params = new LootParams.Builder(serverLevel)
                .withParameter(LootContextParams.ORIGIN, this.position())
                .create(LootContextParamSets.CHEST);

        lootTable.fill(this, params, this.getRandom().nextLong());
        this.hasAlreadyGeneratedLoot = true;
        if (!this.isEmpty()) {
            this.hasBeenEmptied = false;
        }
    }

    /**
     * Absorbs items from a single chest block, removes the chest, and snaps into its position & facing.
     *
     * @param pos                   The chest block position.
     * @param forceMarkLootHandled  If true, marks loot as generated even when the chest was empty
     *                              (used when replacing structure chests that already had their own loot table).
     * @param playSitAnimation      If true, plays the sitting transition animation; false stays silently disguised.
     */
    public boolean consumeChest(BlockPos pos, boolean forceMarkLootHandled, boolean playSitAnimation) {
        BlockState state = this.level().getBlockState(pos);
        if (!state.is(Blocks.CHEST)) {
            return false;
        }
        if (state.hasProperty(ChestBlock.TYPE) && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            return false;
        }

        BlockEntity blockEntity = this.level().getBlockEntity(pos);
        if (!(blockEntity instanceof BaseContainerBlockEntity container)) {
            return false;
        }

        // Unpack any pending structure loot table before transferring items
        if (blockEntity instanceof RandomizableContainerBlockEntity randomizable) {
            randomizable.unpackLootTable(null);
        }

        boolean absorbedAny = false;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack item = container.getItem(i);
            if (!item.isEmpty()) {
                this.addItem(item.copy());
                container.setItem(i, ItemStack.EMPTY);
                absorbedAny = true;
            }
        }

        if (absorbedAny || forceMarkLootHandled) {
            this.hasAlreadyGeneratedLoot = true;
            this.setPersistenceRequired();
        }

        Direction chestFacing = state.getOptionalValue(ChestBlock.FACING).orElse(Direction.NORTH);
        if (chestFacing.getAxis() == Direction.Axis.Y) {
            chestFacing = Direction.NORTH;
        }

        this.level().setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        this.snapToBlock(pos, chestFacing);
        if (playSitAnimation) {
            this.setStealth(true);
        } else {
            this.setStealthImmediate(true);
        }
        return true;
    }

    // ---- NBT Persistence ----

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        ContainerHelper.saveAllItems(tag, this.heldItems, this.registryAccess());
        tag.putBoolean("Tamed", this.isTamed());
        tag.putBoolean("Locked", this.isLocked());
        tag.putBoolean("Angry", this.entityData.get(IS_ANGRY));
        tag.putBoolean("Stealth", this.isStealthRaw());
        tag.putInt("StealthFacing", this.entityData.get(STEALTH_FACING));
        tag.putBoolean("GeneratedLoot", this.hasAlreadyGeneratedLoot);
        tag.putBoolean("HasBeenEmptied", this.hasBeenEmptied);
        tag.putInt("ScaredTicks", this.scaredTicks);
        if (this.ownerUuid != null) {
            tag.putUUID("Owner", this.ownerUuid);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.heldItems.clear();
        ContainerHelper.loadAllItems(tag, this.heldItems, this.registryAccess());

        this.entityData.set(IS_TAMED, tag.getBoolean("Tamed"));
        this.entityData.set(IS_LOCKED, tag.getBoolean("Locked"));
        this.entityData.set(IS_STEALTH, tag.getBoolean("Stealth"));
        this.entityData.set(IS_ANGRY, tag.getBoolean("Angry"));
        if (tag.contains("StealthFacing")) {
            this.entityData.set(STEALTH_FACING, tag.getInt("StealthFacing"));
        }
        this.hasAlreadyGeneratedLoot = tag.getBoolean("GeneratedLoot");
        this.hasBeenEmptied = tag.getBoolean("HasBeenEmptied");
        this.scaredTicks = tag.getInt("ScaredTicks");
        if (tag.hasUUID("Owner")) {
            this.ownerUuid = tag.getUUID("Owner");
        } else {
            this.ownerUuid = null;
        }
    }

    // ---- Ownership ----

    @Nullable
    public UUID getOwnerUuid() {
        return this.ownerUuid;
    }

    public boolean isOwnedBy(LivingEntity entity) {
        return this.ownerUuid != null && this.ownerUuid.equals(entity.getUUID());
    }

    @Nullable
    public LivingEntity getOwner() {
        if (!this.isTamed() || this.ownerUuid == null || !(this.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        Player player = serverLevel.getPlayerByUUID(this.ownerUuid);
        if (player != null) {
            return player;
        }
        Entity entity = serverLevel.getEntity(this.ownerUuid);
        return entity instanceof LivingEntity living ? living : null;
    }

    // ---- Stealth Realism & Anti-Spoiler Physics ----

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPushedByFluid(FluidType type) {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public void push(Entity entity) {
        // Immovable like a chest
    }

    @Override
    public void push(double x, double y, double z) {
        // Immovable like a chest
    }

    @Override
    public boolean canBeCollidedWith() {
        return this.isStealthRaw() && MimicConfig.isSolidWhenStealthed();
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return MimicConfig.isIgnoreBlockTriggers();
    }

    @Override
    public boolean shouldShowName() {
        if (this.isStealthRaw() && !this.isTamed() && !this.isLocked()) {
            return false;
        }
        return super.shouldShowName();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        if (this.isTamed() || this.isLocked() || this.isPersistenceRequired()) {
            return false;
        }
        // Keep Mimics alive like real treasure chests until all items have been taken out
        if (!this.isEmpty() || !this.hasBeenEmptied) {
            return false;
        }
        return super.removeWhenFarAway(distanceToClosestPlayer);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        if (!this.isStealthRaw()) {
            this.playSound(SoundEvents.WOOD_STEP, 0.2F, 0.95F);
        }
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.WOOD_HIT;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WOOD_BREAK;
    }

    // ---- State Accessors & Mutators ----

    public boolean isScared() {
        return this.scaredTicks > 0;
    }

    public boolean isOpen() {
        return this.entityData.get(IS_OPEN);
    }

    public boolean isTamed() {
        return this.entityData.get(IS_TAMED);
    }

    public boolean isLocked() {
        return this.entityData.get(IS_LOCKED);
    }

    public boolean isStealthRaw() {
        return this.entityData.get(IS_STEALTH);
    }

    public boolean isStealth() {
        boolean flag = this.entityData.get(IS_STEALTH);
        if (!flag && this.getUpDownTick() > 0) {
            // Still transitioning from sitting to standing
            return true;
        }
        return flag;
    }

    public boolean isAngryRaw() {
        return this.entityData.get(IS_ANGRY);
    }

    public boolean isAngry() {
        boolean flag = this.entityData.get(IS_ANGRY);
        if (flag && this.isStealth()) {
            return false;
        }
        return flag;
    }

    public boolean hasTarget() {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || target.isSpectator()) {
            return false;
        }
        return !(target instanceof Player player && player.isCreative());
    }

    public int getAttackTick() {
        return this.entityData.get(ATTACK_TICK);
    }

    public int getUpDownTick() {
        return this.entityData.get(UP_DOWN_TICK);
    }

    public int getOpenCloseTick() {
        return this.entityData.get(OPEN_CLOSE_TICK);
    }

    public void startAttackAnim() {
        this.entityData.set(ATTACK_TICK, 20);
    }

    public void setAngry(boolean angry) {
        if (angry) {
            if (this.isTamed() || this.isLocked()) {
                return;
            }
            this.setStealth(false);
        }
        this.entityData.set(IS_ANGRY, angry);
    }

    public void setStealth(boolean stealth) {
        boolean wasStealth = this.isStealthRaw();
        if (!wasStealth && stealth) {
            this.entityData.set(UP_DOWN_TICK, 20);
        } else if (wasStealth && !stealth) {
            this.entityData.set(UP_DOWN_TICK, 10);
            this.entityData.set(IS_OPEN, false);
            this.entityData.set(OPEN_CLOSE_TICK, 0);
        }
        this.entityData.set(IS_STEALTH, stealth);
    }

    public void setStealthImmediate(boolean stealth) {
        this.entityData.set(UP_DOWN_TICK, 0);
        if (!stealth) {
            this.entityData.set(IS_OPEN, false);
            this.entityData.set(OPEN_CLOSE_TICK, 0);
        }
        this.entityData.set(IS_STEALTH, stealth);
    }

    public void setLocked(boolean locked) {
        boolean wasLocked = this.isLocked();
        if (locked) {
            this.entityData.set(IS_ANGRY, false);
            this.setStealth(true);
        }
        if (!wasLocked && locked) {
            this.entityData.set(UP_DOWN_TICK, 28);
        }
        this.entityData.set(IS_LOCKED, locked);
    }

    public void setTamed(boolean tamed) {
        if (tamed) {
            this.entityData.set(IS_ANGRY, false);
        }
        this.entityData.set(IS_TAMED, tamed);
    }

    // ---- MenuProvider & Container ----

    @Override
    public Component getDisplayName() {
        if (this.hasCustomName()) {
            return this.getCustomName();
        }
        return Component.translatable(this.isTamed()
                ? "container.asutorokos_mimic.tamed_mimic"
                : "container.asutorokos_mimic.mimic");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        if (!this.isTamed() && !player.isCreative() && !player.isSpectator()) {
            this.playerLooking = player;
            if (!this.isLocked() && this.playerLookTicks <= 0) {
                this.playerLookTicks = MimicConfig.getStealthRevealDelayTicks();
            }
        }
        return new MimicMenu(
                this.isTamed() ? ModMenus.TAMED_MIMIC.get() : ModMenus.EVIL_MIMIC.get(),
                containerId,
                playerInventory,
                this
        );
    }

    private void closeViewerContainer(@Nullable Player player) {
        if (player instanceof ServerPlayer serverPlayer
                && serverPlayer.containerMenu instanceof MimicMenu menu
                && menu.getContainer() == this) {
            serverPlayer.closeContainer();
        }
    }

    @Override
    public void startOpen(Player player) {
        if (!this.level().isClientSide()) {
            this.openViewerCount++;
            this.entityData.set(OPEN_CLOSE_TICK, 13);
            this.entityData.set(IS_OPEN, true);
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.5F,
                    this.random.nextFloat() * 0.1F + 0.9F);
        }
    }

    @Override
    public void stopOpen(Player player) {
        if (!this.level().isClientSide()) {
            this.openViewerCount = Math.max(0, this.openViewerCount - 1);
            if (this.openViewerCount == 0) {
                this.entityData.set(IS_OPEN, false);
                if (this.isStealthRaw()) {
                    this.entityData.set(OPEN_CLOSE_TICK, 10);
                }
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.5F,
                        this.random.nextFloat() * 0.1F + 0.9F);
            }
        }
    }

    private void onTakeItem() {
        if (this.level().isClientSide()) {
            return;
        }

        if (this.isEmpty() && this.hasAlreadyGeneratedLoot && !this.isTamed()) {
            this.hasBeenEmptied = true;
        }

        if (!this.isTamed() && !this.isLocked() && this.playerLookTicks > 2) {
            this.playerLookTicks = 2;
        }

        if (this.isLocked() && !this.isTamed()
                && this.random.nextDouble() < MimicConfig.getLockedFleeChance()) {
            this.closeViewerContainer(this.playerLooking);
            this.playerLooking = null;
            this.scaredTicks = 400;
            this.setStealth(false);
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.SHULKER_HURT_CLOSED, SoundSource.HOSTILE, 0.85F, 1.3F);
        }
    }

    @Override
    public int getContainerSize() {
        return CONTAINER_SIZE;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.heldItems) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.heldItems.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack stack = ContainerHelper.removeItem(this.heldItems, slot, amount);
        if (!stack.isEmpty()) {
            this.setChanged();
            this.onTakeItem();
        }
        return stack;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = ContainerHelper.takeItem(this.heldItems, slot);
        if (!stack.isEmpty()) {
            this.onTakeItem();
        }
        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        ItemStack previous = this.heldItems.get(slot);
        this.heldItems.set(slot, stack);
        if (stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }
        boolean itemRemovedOrSwapped = !previous.isEmpty()
                && (stack.isEmpty() || !ItemStack.isSameItemSameComponents(previous, stack) || stack.getCount() < previous.getCount());
        if (itemRemovedOrSwapped) {
            this.onTakeItem();
        } else if (!stack.isEmpty()) {
            this.hasBeenEmptied = false;
        }
        this.setChanged();
    }

    @Override
    public void setChanged() {
        // Items are persisted directly via Entity NBT
    }

    @Override
    public boolean stillValid(Player player) {
        return this.isAlive() && this.isStealthRaw() && this.distanceToSqr(player) <= 64.0D;
    }

    @Override
    public void clearContent() {
        this.heldItems.clear();
    }

    // ---- GeckoLib 4 Animation Controller ----

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main_controller", 2, this::animationPredicate));
    }

    private PlayState animationPredicate(AnimationState<MimicEntity> state) {
        if (this.getAttackTick() > 0) {
            return state.setAndContinue(ANIM_ATTACK);
        }

        if (this.isStealthRaw()) {
            if (this.isOpen()) {
                return state.setAndContinue(this.isLocked() ? ANIM_LOCKED_OPEN : ANIM_OPEN);
            } else if (this.getOpenCloseTick() > 0) {
                return state.setAndContinue(this.isLocked() ? ANIM_LOCKED_CLOSE : ANIM_CLOSE);
            }

            if (this.isLocked()) {
                if (this.getUpDownTick() > 0) {
                    return state.setAndContinue(ANIM_LOCK);
                }
                return state.setAndContinue(ANIM_LOCK_IDLE);
            }

            if (this.getUpDownTick() > 0) {
                return state.setAndContinue(ANIM_SIT);
            }
            return state.setAndContinue(ANIM_IDLE_CHEST);
        }

        if (this.getUpDownTick() > 0) {
            return state.setAndContinue(this.isLocked() ? ANIM_LOCKED_GETUP : ANIM_GETUP);
        }

        float limbAmount = state.getLimbSwingAmount();
        if (state.isMoving() || limbAmount > 0.12F || limbAmount < -0.12F) {
            if (this.isLocked()) {
                return state.setAndContinue(ANIM_LOCKED_RUN);
            }
            if (this.isAngry()) {
                return state.setAndContinue(ANIM_RUN);
            }
            return state.setAndContinue(ANIM_WALK);
        }

        return state.setAndContinue(this.isLocked() ? ANIM_LOCKED_IDLE : ANIM_IDLE);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.animCache;
    }
}
