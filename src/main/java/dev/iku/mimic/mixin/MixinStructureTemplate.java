package dev.iku.mimic.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.iku.mimic.worldgen.StructureMimicHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * Hooks StructureTemplate.placeInWorld so modern Jigsaw & Template structures
 * (Ancient City, Trial Chambers chests & barrels, Bastion Remnant, Pillager Outpost,
 * Ruined Portal, and modded Jigsaw structures) can spawn Mimics cleanly after all blocks are placed.
 */
@Mixin(StructureTemplate.class)
public abstract class MixinStructureTemplate {
    @Unique
    private static final ThreadLocal<ArrayDeque<List<BlockPos>>> ASUTOROKOS_MIMIC$LOOT_POSITIONS =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(method = "placeInWorld", at = @At("HEAD"))
    private void asutorokos_mimic$beforePlaceInWorld(
            ServerLevelAccessor level,
            BlockPos offset,
            BlockPos pos,
            StructurePlaceSettings settings,
            RandomSource random,
            int flags,
            CallbackInfoReturnable<Boolean> cir
    ) {
        ASUTOROKOS_MIMIC$LOOT_POSITIONS.get().push(new ArrayList<>());
    }

    @WrapOperation(
            method = "placeInWorld",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/BlockEntity;loadWithComponents(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;)V"
            )
    )
    private void asutorokos_mimic$captureLootContainer(
            BlockEntity instance,
            CompoundTag tag,
            HolderLookup.Provider registries,
            Operation<Void> original
    ) {
        original.call(instance, tag, registries);
        if (instance instanceof RandomizableContainer rc && rc.getLootTable() != null) {
            ArrayDeque<List<BlockPos>> stack = ASUTOROKOS_MIMIC$LOOT_POSITIONS.get();
            if (!stack.isEmpty()) {
                stack.peek().add(instance.getBlockPos().immutable());
            }
        }
    }

    @Inject(method = "placeInWorld", at = @At("RETURN"))
    private void asutorokos_mimic$afterPlaceInWorld(
            ServerLevelAccessor level,
            BlockPos offset,
            BlockPos pos,
            StructurePlaceSettings settings,
            RandomSource random,
            int flags,
            CallbackInfoReturnable<Boolean> cir
    ) {
        ArrayDeque<List<BlockPos>> stack = ASUTOROKOS_MIMIC$LOOT_POSITIONS.get();
        if (stack.isEmpty()) {
            return;
        }
        List<BlockPos> positions = stack.pop();
        if (stack.isEmpty()) {
            ASUTOROKOS_MIMIC$LOOT_POSITIONS.remove();
        }
        if (!cir.getReturnValueZ() || positions.isEmpty()) {
            return;
        }
        for (BlockPos containerPos : positions) {
            BlockEntity blockEntity = level.getBlockEntity(containerPos);
            if (blockEntity instanceof RandomizableContainer rc && rc.getLootTable() != null) {
                StructureMimicHelper.tryScheduleSpawnerAboveChest(level, containerPos, rc.getLootTable());
            }
        }
    }
}
