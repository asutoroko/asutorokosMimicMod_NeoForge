package dev.iku.mimic.mixin;

import dev.iku.mimic.worldgen.StructureMimicHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.MonsterRoomFeature;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Predicate;

@Mixin(Feature.class)
public abstract class MixinMonsterRoomFeature {
    @Inject(
            method = "safeSetBlock(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Ljava/util/function/Predicate;)V",
            at = @At("RETURN")
    )
    private void asutorokos_mimic$afterDungeonChest(
            WorldGenLevel level,
            BlockPos pos,
            BlockState state,
            Predicate<BlockState> oldStatePredicate,
            CallbackInfo ci
    ) {
        if ((Object) this instanceof MonsterRoomFeature && state.is(Blocks.CHEST)) {
            StructureMimicHelper.tryScheduleSpawnerAboveChest(level, pos, BuiltInLootTables.SIMPLE_DUNGEON);
        }
    }
}
