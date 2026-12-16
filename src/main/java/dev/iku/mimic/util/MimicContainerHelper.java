package dev.iku.mimic.util;

import dev.iku.mimic.config.MimicConfig;
import dev.iku.mimic.entity.MimicVariant;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.TrappedChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

/**
 * Resolves vanilla and third-party modded container blocks (e.g. Quark variant chests, modded barrels)
 * into their matching MimicVariant and horizontal facing direction.
 */
public final class MimicContainerHelper {
    public static final TagKey<Block> COMMON_WOODEN_CHESTS =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "chests/wooden"));
    public static final TagKey<Block> COMMON_TRAPPED_CHESTS =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "chests/trapped"));
    public static final TagKey<Block> COMMON_ENDER_CHESTS =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "chests/ender"));
    public static final TagKey<Block> COMMON_WOODEN_BARRELS =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "barrels/wooden"));

    private MimicContainerHelper() {
    }

    /**
     * Checks whether a block is a single (non-double) chest/container.
     */
    public static boolean isSingleContainer(BlockState state) {
        if (state.hasProperty(ChestBlock.TYPE)) {
            return state.getValue(ChestBlock.TYPE) == ChestType.SINGLE;
        }
        return true;
    }

    /**
     * Detects which MimicVariant corresponds to a given container BlockState.
     *
     * @param state        BlockState to inspect.
     * @param allowTrapped Must be false for natural worldgen / wild eating (Trapped Mimics ONLY come from Mimic Heart!).
     * @param allowEnder   Whether Ender Chests are eligible (true for Mimic Heart).
     * @param allowBarrel  Whether Barrels are eligible.
     */
    @Nullable
    public static MimicVariant detectVariant(
            BlockState state,
            boolean allowTrapped,
            boolean allowEnder,
            boolean allowBarrel
    ) {
        if (!isSingleContainer(state)) {
            return null;
        }

        boolean allowModded = MimicConfig.isEnableModdedContainers();
        Block block = state.getBlock();

        // 1. Trapped Chests (MUST check before generic ChestBlock because TrappedChestBlock extends ChestBlock!)
        if (block instanceof TrappedChestBlock || (allowModded && state.is(COMMON_TRAPPED_CHESTS))) {
            return allowTrapped ? MimicVariant.TRAPPED_CHEST : null;
        }

        // 2. Ender Chests
        if (block instanceof EnderChestBlock || (allowModded && state.is(COMMON_ENDER_CHESTS))) {
            return allowEnder ? MimicVariant.ENDER_CHEST : null;
        }

        // 3. Barrels (vanilla BarrelBlock + modded barrels via c:barrels/wooden)
        if (block instanceof BarrelBlock || (allowModded && state.is(COMMON_WOODEN_BARRELS))) {
            return allowBarrel ? MimicVariant.BARREL : null;
        }

        // 4. Regular & Modded Wooden Chests (vanilla ChestBlock, Quark VariantChestBlock, c:chests/wooden)
        if (block instanceof ChestBlock || (allowModded && state.is(COMMON_WOODEN_CHESTS))) {
            if (!allowModded && !BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals("minecraft")) {
                return null;
            }
            return MimicVariant.CHEST;
        }

        return null;
    }

    /**
     * Extracts a horizontal facing direction from any chest, barrel, ender chest, or modded container.
     */
    public static Direction extractHorizontalFacing(BlockState state) {
        if (state.hasProperty(ChestBlock.FACING)) {
            Direction dir = state.getValue(ChestBlock.FACING);
            if (dir.getAxis().isHorizontal()) {
                return dir;
            }
        }
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            Direction dir = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            if (dir.getAxis().isHorizontal()) {
                return dir;
            }
        }
        if (state.hasProperty(BarrelBlock.FACING)) {
            Direction dir = state.getValue(BarrelBlock.FACING);
            if (dir.getAxis().isHorizontal()) {
                return dir;
            }
        }
        for (Property<?> prop : state.getProperties()) {
            if (prop instanceof DirectionProperty dirProp && prop.getName().equals("facing")) {
                Direction dir = state.getValue(dirProp);
                if (dir.getAxis().isHorizontal()) {
                    return dir;
                }
            }
        }
        return Direction.NORTH;
    }

    /**
     * Builds the disguised BlockState for Jade (WAILA) overlays, preserving third-party modded
     * block identity (e.g. Quark Spruce Chest) when known.
     */
    public static BlockState buildDisguiseBlockState(MimicVariant variant, String disguisedBlockId, Direction facing) {
        Block block = variant.getDefaultDisguiseBlock();
        if (disguisedBlockId != null && !disguisedBlockId.isEmpty()) {
            ResourceLocation loc = ResourceLocation.tryParse(disguisedBlockId);
            if (loc != null && BuiltInRegistries.BLOCK.containsKey(loc)) {
                Block resolved = BuiltInRegistries.BLOCK.get(loc);
                if (resolved != net.minecraft.world.level.block.Blocks.AIR) {
                    block = resolved;
                }
            }
        }

        BlockState state = block.defaultBlockState();
        if (state.hasProperty(ChestBlock.FACING) && facing.getAxis().isHorizontal()) {
            return state.setValue(ChestBlock.FACING, facing);
        }
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING) && facing.getAxis().isHorizontal()) {
            return state.setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
        }
        if (state.hasProperty(BarrelBlock.FACING)) {
            return state.setValue(BarrelBlock.FACING, facing);
        }
        return state;
    }

    public static String getBlockIdString(BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
    }
}
