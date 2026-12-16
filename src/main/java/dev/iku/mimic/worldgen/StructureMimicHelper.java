package dev.iku.mimic.worldgen;

import dev.iku.mimic.config.MimicConfig;
import dev.iku.mimic.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.storage.loot.LootTable;

public final class StructureMimicHelper {
    private StructureMimicHelper() {
    }

    /**
     * Places a temporary invisible MimicSpawnerBlock above a newly placed structure chest
     * if its loot table is in the configured allowlist.
     *
     * @param level     The level accessor during structure generation.
     * @param chestPos  The position of the chest block itself.
     * @param lootTable The chest's loot table key.
     */
    public static void tryScheduleSpawnerAboveChest(
            ServerLevelAccessor level,
            BlockPos chestPos,
            ResourceKey<LootTable> lootTable
    ) {
        if (!MimicConfig.isLootTableAllowed(lootTable)) {
            return;
        }

        BlockState chestState = level.getBlockState(chestPos);
        if (!chestState.is(Blocks.CHEST)) {
            return;
        }
        if (chestState.hasProperty(ChestBlock.TYPE) && chestState.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            return;
        }

        BlockPos markerPos = chestPos.above();
        BlockState aboveState = level.getBlockState(markerPos);
        if (aboveState.isAir()
                || aboveState.is(Blocks.STRUCTURE_BLOCK)
                || aboveState.is(Blocks.VINE)
                || aboveState.is(Blocks.CAVE_AIR)) {
            Block spawnerBlock = ModBlocks.MIMIC_SPAWNER.get();
            level.setBlock(markerPos, spawnerBlock.defaultBlockState(), Block.UPDATE_ALL);
            level.scheduleTick(markerPos, spawnerBlock, 1);
        }
    }
}
