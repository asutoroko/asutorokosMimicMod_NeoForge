package dev.iku.mimic.block;

import dev.iku.mimic.config.MimicConfig;
import dev.iku.mimic.entity.MimicEntity;
import dev.iku.mimic.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Temporary invisible marker block placed above a newly generated structure chest.
 * On the next server tick, it safely removes itself and rolls the configured chance to
 * transform the chest below into a stealthed Mimic without deadlocking chunk generation.
 */
public class MimicSpawnerBlock extends Block {
    public MimicSpawnerBlock(Properties properties) {
        super(properties);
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
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);

        int chance = MimicConfig.getMimicSpawnChance();
        if (chance <= 0 || random.nextInt(chance) != 0) {
            return;
        }

        BlockPos chestPos = pos.below();
        BlockState chestState = level.getBlockState(chestPos);
        if (!chestState.is(Blocks.CHEST)) {
            return;
        }
        if (chestState.hasProperty(ChestBlock.TYPE) && chestState.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            return;
        }

        MimicEntity mimic = ModEntities.MIMIC.get().create(level);
        if (mimic == null) {
            return;
        }

        mimic.setPos(chestPos.getX() + 0.5D, chestPos.getY(), chestPos.getZ() + 0.5D);
        mimic.applyConfigAttributes();
        if (mimic.consumeChest(chestPos, true, false)) {
            level.addFreshEntity(mimic);
        }
    }
}
