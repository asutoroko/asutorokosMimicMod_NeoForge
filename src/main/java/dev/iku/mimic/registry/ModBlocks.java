package dev.iku.mimic.registry;

import dev.iku.mimic.MimicMod;
import dev.iku.mimic.block.MimicSpawnerBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MimicMod.MOD_ID);

    public static final DeferredBlock<Block> MIMIC_SPAWNER = BLOCKS.register(
            "mimic_spawner",
            () -> new MimicSpawnerBlock(BlockBehaviour.Properties.of()
                    .noCollission()
                    .noOcclusion()
                    .replaceable()
                    .noLootTable())
    );

    private ModBlocks() {
    }
}
