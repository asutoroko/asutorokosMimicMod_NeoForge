package dev.iku.mimic.event;

import dev.iku.mimic.entity.MimicEntity;
import dev.iku.mimic.entity.MimicVariant;
import dev.iku.mimic.registry.ModEntities;
import dev.iku.mimic.util.MimicAdvancements;
import dev.iku.mimic.util.MimicContainerHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Manages persistent Mimic Heart container conversions via per-level SavedData.
 * Supports Chests (including modded wooden chests), Barrels, Trapped Chests, and Ender Chests.
 */
public final class MimicConversionManager {
    private MimicConversionManager() {
    }

    public static boolean scheduleConversion(
            ServerLevel level,
            BlockPos pos,
            int delayTicks,
            MimicVariant variant,
            @Nullable UUID initiatorUuid
    ) {
        return MimicConversionSavedData.get(level).schedule(pos, delayTicks, variant, initiatorUuid);
    }

    public static void tick(ServerLevel level) {
        MimicConversionSavedData data = MimicConversionSavedData.get(level);
        Map<BlockPos, MimicConversionSavedData.PendingConversion> map = data.getPendingMap();
        if (map.isEmpty()) {
            return;
        }

        boolean changed = false;
        Iterator<Map.Entry<BlockPos, MimicConversionSavedData.PendingConversion>> it = map.entrySet().iterator();
        while (it.hasNext()) {
            MimicConversionSavedData.PendingConversion pending = it.next().getValue();
            if (!level.isLoaded(pending.pos)) {
                continue;
            }

            BlockState state = level.getBlockState(pending.pos);
            MimicVariant currentVariant = MimicContainerHelper.detectVariant(state, true, true, true);
            if (currentVariant == null) {
                it.remove();
                changed = true;
                continue;
            }

            pending.ticksRemaining--;
            changed = true;

            if (pending.ticksRemaining > 0 && pending.ticksRemaining % 20 == 0) {
                level.playSound(null, pending.pos, SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, 0.85F, 1.35F);
                ParticleOptions aura = switch (currentVariant) {
                    case ENDER_CHEST -> ParticleTypes.PORTAL;
                    case TRAPPED_CHEST -> DustParticleOptions.REDSTONE;
                    default -> ParticleTypes.CRIMSON_SPORE;
                };
                level.sendParticles(
                        aura,
                        pending.pos.getX() + 0.5D,
                        pending.pos.getY() + 0.65D,
                        pending.pos.getZ() + 0.5D,
                        12,
                        0.35D, 0.25D, 0.35D,
                        0.02D
                );
            }

            if (pending.ticksRemaining <= 0) {
                it.remove();
                transformContainer(level, pending.pos, currentVariant, pending.initiatorUuid);
            }
        }

        if (changed) {
            data.setDirty();
        }
    }

    private static void transformContainer(
            ServerLevel level,
            BlockPos pos,
            MimicVariant variant,
            @Nullable UUID initiatorUuid
    ) {
        MimicEntity mimic = ModEntities.MIMIC.get().create(level);
        if (mimic == null) {
            return;
        }

        mimic.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        // allowTrapped = true & allowEnder = true because this was explicitly awakened by a Mimic Heart!
        if (mimic.consumeContainer(pos, false, false, true, true, true)) {
            mimic.applyConfigAttributes();
            level.addFreshEntity(mimic);

            if (variant == MimicVariant.ENDER_CHEST) {
                level.playSound(null, pos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.9F, 0.75F);
                level.sendParticles(ParticleTypes.PORTAL,
                        pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                        24, 0.35D, 0.35D, 0.35D, 0.08D);
            } else {
                level.playSound(null, pos, SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 0.85F, 0.75F);
                level.sendParticles(ParticleTypes.POOF,
                        pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                        12, 0.3D, 0.3D, 0.3D, 0.03D);
            }

            if (initiatorUuid != null && level.getPlayerByUUID(initiatorUuid) instanceof ServerPlayer player) {
                MimicAdvancements.award(player, MimicAdvancements.AWAKEN_MIMIC, "awakened");
            }
        }
    }
}
