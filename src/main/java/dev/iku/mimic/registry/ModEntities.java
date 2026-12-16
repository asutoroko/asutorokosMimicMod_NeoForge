package dev.iku.mimic.registry;

import dev.iku.mimic.MimicMod;
import dev.iku.mimic.entity.MimicEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, MimicMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<MimicEntity>> MIMIC =
            ENTITY_TYPES.register("mimic", () -> EntityType.Builder.of(MimicEntity::new, MobCategory.MONSTER)
                    .sized(0.875F, 0.875F)
                    .eyeHeight(0.65F)
                    .clientTrackingRange(10)
                    .updateInterval(2)
                    .build(MimicMod.id("mimic").toString()));

    private ModEntities() {
    }
}
