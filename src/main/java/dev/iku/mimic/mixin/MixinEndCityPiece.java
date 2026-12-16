package dev.iku.mimic.mixin;

import dev.iku.mimic.worldgen.StructureMimicHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.structures.EndCityPieces;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EndCityPieces.EndCityPiece.class)
public abstract class MixinEndCityPiece {
    @Inject(method = "handleDataMarker", at = @At("RETURN"))
    private void asutorokos_mimic$afterEndCityChest(
            String name,
            BlockPos pos,
            ServerLevelAccessor level,
            RandomSource random,
            BoundingBox box,
            CallbackInfo ci
    ) {
        if (name.startsWith("Chest")) {
            StructureMimicHelper.tryScheduleSpawnerAboveChest(level, pos.below(), BuiltInLootTables.END_CITY_TREASURE);
        }
    }
}
