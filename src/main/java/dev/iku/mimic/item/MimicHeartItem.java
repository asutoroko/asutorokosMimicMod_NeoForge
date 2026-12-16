package dev.iku.mimic.item;

import dev.iku.mimic.config.MimicConfig;
import dev.iku.mimic.entity.MimicVariant;
import dev.iku.mimic.event.MimicConversionManager;
import dev.iku.mimic.util.MimicContainerHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

import java.util.List;

public class MimicHeartItem extends Item {
    public MimicHeartItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) {
            return super.useOn(context);
        }

        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);

        // Give helpful feedback if player clicked a double chest
        if (state.hasProperty(ChestBlock.TYPE) && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            if (!level.isClientSide()) {
                player.displayClientMessage(Component.translatable("message.asutorokos_mimic.heart_single_chest_only"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        // Mimic Heart can awaken Chests (incl. modded), Barrels, Trapped Chests, AND Ender Chests!
        MimicVariant variant = MimicContainerHelper.detectVariant(state, true, true, true);
        if (variant == null) {
            return super.useOn(context);
        }

        if (level instanceof ServerLevel serverLevel) {
            int delayTicks = MimicConfig.getMimicHeartDelayTicks();
            if (!MimicConversionManager.scheduleConversion(serverLevel, pos, delayTicks, variant, player.getUUID())) {
                player.displayClientMessage(Component.translatable("message.asutorokos_mimic.heart_already_converting"), true);
                return InteractionResult.FAIL;
            }

            if (!player.getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }

            serverLevel.playSound(null, pos, SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, 1.0F, 1.2F);
            player.displayClientMessage(Component.translatable("message.asutorokos_mimic.heart_awakening"), true);
        }

        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("tooltip.asutorokos_mimic.mimic_heart").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
