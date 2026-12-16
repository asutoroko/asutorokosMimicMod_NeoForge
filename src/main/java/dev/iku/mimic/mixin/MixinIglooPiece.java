package dev.iku.mimic.mixin;

import dev.iku.mimic.worldgen.StructureMimicHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.structures.IglooPieces;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(IglooPieces.IglooPiece.class)
public abstract class MixinIglooPiece {
    @Inject(method = "handleDataMarker", at = @At("RETURN"))
    private void asutorokos_mimic$afterIglooChest(
            String name,
            BlockPos pos,
            ServerLevelAccessor level,
            RandomSource random,
            BoundingBox box,
            CallbackInfo ci
    ) {
        if ("chest".equals(name)) {
            StructureMimicHelper.tryScheduleSpawnerAboveChest(level, pos.below(), BuiltInLootTables.IGLOO_CHEST);
        }
    }
}
