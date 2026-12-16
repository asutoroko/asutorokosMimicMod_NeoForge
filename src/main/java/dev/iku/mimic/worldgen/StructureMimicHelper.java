package dev.iku.mimic.worldgen;

import dev.iku.mimic.block.MimicSpawnerBlock;
import dev.iku.mimic.config.MimicConfig;
import dev.iku.mimic.entity.MimicVariant;
import dev.iku.mimic.registry.ModBlocks;
import dev.iku.mimic.util.MimicContainerHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;

public final class StructureMimicHelper {
    private StructureMimicHelper() {
    }

    /**
     * Places a temporary invisible MimicSpawnerBlock above a newly placed structure container
     * (chest, barrel, or compatible modded container) if its loot table is in the configured allowlist.
     *
     * Note: Trapped Chests are NEVER scheduled here — Trapped Chest Mimics are strictly player-awakened via Mimic Heart.
     */
    public static void tryScheduleSpawnerAboveChest(
            ServerLevelAccessor level,
            BlockPos containerPos,
            ResourceKey<LootTable> lootTable
    ) {
        if (!MimicConfig.isLootTableAllowed(lootTable)) {
            return;
        }

        BlockState containerState = level.getBlockState(containerPos);
        // allowTrapped = false, allowEnder = false: strictly never auto-replace trapped/ender chests!
        MimicVariant detected = MimicContainerHelper.detectVariant(
                containerState,
                false,
                false,
                MimicConfig.isEnableBarrelMimicSpawns()
        );
        if (detected == null) {
            return;
        }

        BlockPos markerPos = containerPos.above();
        BlockState aboveState = level.getBlockState(markerPos);
        boolean isWater = aboveState.is(Blocks.WATER);
        if (aboveState.isAir()
                || aboveState.is(Blocks.STRUCTURE_BLOCK)
                || aboveState.is(Blocks.VINE)
                || aboveState.is(Blocks.CAVE_AIR)
                || isWater) {
            Block spawnerBlock = ModBlocks.MIMIC_SPAWNER.get();
            boolean enderCandidate = BuiltInLootTables.END_CITY_TREASURE.equals(lootTable);
            BlockState markerState = spawnerBlock.defaultBlockState()
                    .setValue(MimicSpawnerBlock.WATERLOGGED, isWater)
                    .setValue(MimicSpawnerBlock.ENDER_CANDIDATE, enderCandidate);
            level.setBlock(markerPos, markerState, Block.UPDATE_ALL);
            level.scheduleTick(markerPos, spawnerBlock, 1);
        }
    }
}
