package dev.iku.mimic.util;

import dev.iku.mimic.MimicMod;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class MimicAdvancements {
    public static final ResourceLocation LOCK_MIMIC = MimicMod.id("lock_mimic");
    public static final ResourceLocation TAME_MIMIC = MimicMod.id("tame_mimic");
    public static final ResourceLocation AWAKEN_MIMIC = MimicMod.id("awaken_mimic");
    public static final ResourceLocation KILL_ENDER_MIMIC = MimicMod.id("kill_ender_mimic");

    private MimicAdvancements() {
    }

    public static void award(ServerPlayer player, ResourceLocation advancementId, String criterion) {
        if (player == null || player.getServer() == null) {
            return;
        }
        AdvancementHolder holder = player.getServer().getAdvancements().get(advancementId);
        if (holder != null) {
            player.getAdvancements().award(holder, criterion);
        }
    }
}
