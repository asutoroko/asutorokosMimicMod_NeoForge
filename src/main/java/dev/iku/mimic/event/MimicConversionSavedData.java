package dev.iku.mimic.event;

import dev.iku.mimic.entity.MimicVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Persists pending Mimic Heart container conversions across world reloads and server restarts.
 */
public class MimicConversionSavedData extends SavedData {
    private static final String DATA_NAME = "asutorokos_mimic_conversions";

    private final Map<BlockPos, PendingConversion> pending = new LinkedHashMap<>();

    public static MimicConversionSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new Factory<>(MimicConversionSavedData::new, MimicConversionSavedData::load),
                DATA_NAME
        );
    }

    public static MimicConversionSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        MimicConversionSavedData data = new MimicConversionSavedData();
        ListTag list = tag.getList("Conversions", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            BlockPos pos = new BlockPos(entry.getInt("X"), entry.getInt("Y"), entry.getInt("Z"));
            int ticks = entry.getInt("Ticks");
            MimicVariant variant = MimicVariant.byName(entry.getString("Variant"));
            UUID initiator = entry.hasUUID("Initiator") ? entry.getUUID("Initiator") : null;
            data.pending.put(pos, new PendingConversion(pos, ticks, variant, initiator));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (PendingConversion p : this.pending.values()) {
            CompoundTag entry = new CompoundTag();
            entry.putInt("X", p.pos.getX());
            entry.putInt("Y", p.pos.getY());
            entry.putInt("Z", p.pos.getZ());
            entry.putInt("Ticks", p.ticksRemaining);
            entry.putString("Variant", p.variant.getSerializedName());
            if (p.initiatorUuid != null) {
                entry.putUUID("Initiator", p.initiatorUuid);
            }
            list.add(entry);
        }
        tag.put("Conversions", list);
        return tag;
    }

    public Map<BlockPos, PendingConversion> getPendingMap() {
        return this.pending;
    }

    public boolean schedule(BlockPos pos, int delayTicks, MimicVariant variant, @Nullable UUID initiatorUuid) {
        BlockPos immutable = pos.immutable();
        if (this.pending.containsKey(immutable)) {
            return false;
        }
        this.pending.put(immutable, new PendingConversion(immutable, delayTicks, variant, initiatorUuid));
        this.setDirty();
        return true;
    }

    public static final class PendingConversion {
        public final BlockPos pos;
        public int ticksRemaining;
        public final MimicVariant variant;
        @Nullable
        public final UUID initiatorUuid;

        public PendingConversion(BlockPos pos, int ticksRemaining, MimicVariant variant, @Nullable UUID initiatorUuid) {
            this.pos = pos;
            this.ticksRemaining = ticksRemaining;
            this.variant = variant;
            this.initiatorUuid = initiatorUuid;
        }
    }
}
