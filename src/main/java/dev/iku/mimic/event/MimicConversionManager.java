package dev.iku.mimic.event;

import dev.iku.mimic.entity.MimicEntity;
import dev.iku.mimic.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tracks chests awakened by a Mimic Heart and transforms them into stealthed Mimics
 * after the configured delay (default 4 seconds / 80 ticks) with eerie audio-visual feedback.
 */
public final class MimicConversionManager {
    private static final Map<ConversionKey, PendingConversion> PENDING = new LinkedHashMap<>();

    private MimicConversionManager() {
    }

    public static boolean scheduleConversion(ServerLevel level, BlockPos pos, int delayTicks) {
        ConversionKey key = new ConversionKey(level.dimension(), pos.immutable());
        if (PENDING.containsKey(key)) {
            return false;
        }
        PENDING.put(key, new PendingConversion(level, pos.immutable(), delayTicks));
        return true;
    }

    public static void tick(ServerLevel level) {
        if (PENDING.isEmpty()) {
            return;
        }

        Iterator<Map.Entry<ConversionKey, PendingConversion>> it = PENDING.entrySet().iterator();
        while (it.hasNext()) {
            PendingConversion pending = it.next().getValue();
            if (pending.level != level) {
                continue;
            }

            if (!level.isLoaded(pending.pos)) {
                continue;
            }

            BlockState state = level.getBlockState(pending.pos);
            if (!state.is(Blocks.CHEST)
                    || (state.hasProperty(ChestBlock.TYPE) && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE)) {
                it.remove();
                continue;
            }

            pending.ticksRemaining--;

            // Periodic heartbeat & crimson spore aura while awakening
            if (pending.ticksRemaining > 0 && pending.ticksRemaining % 20 == 0) {
                level.playSound(null, pending.pos, SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, 0.85F, 1.35F);
                level.sendParticles(
                        ParticleTypes.CRIMSON_SPORE,
                        pending.pos.getX() + 0.5D,
                        pending.pos.getY() + 0.6D,
                        pending.pos.getZ() + 0.5D,
                        10,
                        0.35D, 0.25D, 0.35D,
                        0.02D
                );
            }

            if (pending.ticksRemaining <= 0) {
                it.remove();
                transformChest(level, pending.pos);
            }
        }
    }

    private static void transformChest(ServerLevel level, BlockPos pos) {
        MimicEntity mimic = ModEntities.MIMIC.get().create(level);
        if (mimic == null) {
            return;
        }

        mimic.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        mimic.applyConfigAttributes();

        // Keep existing chest items if non-empty; if the chest was empty, leave hasGeneratedLoot=false
        // so opening or killing this awakened Mimic rolls the datapack-configurable default loot table.
        if (mimic.consumeChest(pos, false, false)) {
            level.addFreshEntity(mimic);
            level.playSound(null, pos, SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 0.8F, 0.7F);
            level.sendParticles(
                    ParticleTypes.POOF,
                    pos.getX() + 0.5D,
                    pos.getY() + 0.5D,
                    pos.getZ() + 0.5D,
                    12,
                    0.3D, 0.3D, 0.3D,
                    0.03D
            );
        }
    }

    public static void clear() {
        PENDING.clear();
    }

    private record ConversionKey(ResourceKey<Level> dimension, BlockPos pos) {
    }

    private static final class PendingConversion {
        final ServerLevel level;
        final BlockPos pos;
        int ticksRemaining;

        PendingConversion(ServerLevel level, BlockPos pos, int ticksRemaining) {
            this.level = level;
            this.pos = pos;
            this.ticksRemaining = ticksRemaining;
        }
    }
}
