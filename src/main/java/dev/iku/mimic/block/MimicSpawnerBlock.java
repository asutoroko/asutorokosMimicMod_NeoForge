package dev.iku.mimic.block;

import dev.iku.mimic.config.MimicConfig;
import dev.iku.mimic.entity.MimicEntity;
import dev.iku.mimic.entity.MimicVariant;
import dev.iku.mimic.registry.ModEntities;
import dev.iku.mimic.util.MimicContainerHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Temporary invisible marker block placed above a newly generated structure container.
 * Preserves water in underwater structures (Shipwrecks, Ocean Ruins) and rolls the configured chance
 * to replace the container below with a Mimic without deadlocking chunk generation.
 */
public class MimicSpawnerBlock extends Block {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty ENDER_CANDIDATE = BooleanProperty.create("ender_candidate");

    public MimicSpawnerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(WATERLOGGED, false)
                .setValue(ENDER_CANDIDATE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED, ENDER_CANDIDATE);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean waterlogged = state.getValue(WATERLOGGED);
        boolean enderCandidate = state.getValue(ENDER_CANDIDATE);

        // Cleanly restore air or water above the container
        level.setBlock(pos, waterlogged ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);

        int chance = MimicConfig.getMimicSpawnChance();
        if (chance <= 0 || random.nextInt(chance) != 0) {
            return;
        }

        BlockPos containerPos = pos.below();
        BlockState containerState = level.getBlockState(containerPos);

        // STRICT RULE: allowTrapped = false! Trapped Chest Mimics NEVER spawn naturally!
        MimicVariant detected = MimicContainerHelper.detectVariant(
                containerState,
                false,
                false,
                MimicConfig.isEnableBarrelMimicSpawns()
        );
        if (detected == null) {
            return;
        }

        MimicEntity mimic = ModEntities.MIMIC.get().create(level);
        if (mimic == null) {
            return;
        }

        mimic.setPos(containerPos.getX() + 0.5D, containerPos.getY(), containerPos.getZ() + 0.5D);
        if (mimic.consumeContainer(containerPos, true, false, false, false, MimicConfig.isEnableBarrelMimicSpawns())) {
            // Optional End City upgrade: small chance to awaken as an Ender Chest Mimic
            if (enderCandidate
                    && detected == MimicVariant.CHEST
                    && MimicConfig.isEnableEndCityEnderMimicSpawns()
                    && random.nextDouble() < MimicConfig.getEndCityEnderMimicChance()) {
                mimic.setVariant(MimicVariant.ENDER_CHEST);
                mimic.setDisguisedBlockId("minecraft:ender_chest");
            }
            mimic.applyConfigAttributes();
            level.addFreshEntity(mimic);
        }
    }
}
