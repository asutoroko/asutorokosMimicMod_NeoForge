package dev.iku.mimic.client.screen;

import dev.iku.mimic.MimicMod;
import dev.iku.mimic.menu.MimicMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class MimicChestScreen extends AbstractContainerScreen<MimicMenu> {
    private static final ResourceLocation EVIL_TEXTURE = MimicMod.id("textures/gui/evil_mimic.png");
    private static final ResourceLocation TAMED_TEXTURE = MimicMod.id("textures/gui/tame_mimic.png");

    private final ResourceLocation texture;

    public MimicChestScreen(MimicMenu menu, Inventory playerInventory, Component title, ResourceLocation texture) {
        super(menu, playerInventory, title);
        this.texture = texture;
        this.imageWidth = 176;
        this.imageHeight = 114 + menu.getRowCount() * 18;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    public static MimicChestScreen createEvil(MimicMenu menu, Inventory playerInventory, Component title) {
        return new MimicChestScreen(menu, playerInventory, title, EVIL_TEXTURE);
    }

    public static MimicChestScreen createTamed(MimicMenu menu, Inventory playerInventory, Component title) {
        return new MimicChestScreen(menu, playerInventory, title, TAMED_TEXTURE);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        guiGraphics.blit(this.texture, x, y, 0, 0, this.imageWidth, this.imageHeight);
    }
}
