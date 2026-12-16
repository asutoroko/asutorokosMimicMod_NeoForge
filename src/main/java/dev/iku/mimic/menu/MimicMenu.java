package dev.iku.mimic.menu;

import dev.iku.mimic.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class MimicMenu extends AbstractContainerMenu {
    public static final int ROWS = 3;
    public static final int CONTAINER_SLOTS = ROWS * 9;

    private final Container container;

    public static MimicMenu createEvil(int containerId, Inventory playerInventory) {
        return new MimicMenu(ModMenus.EVIL_MIMIC.get(), containerId, playerInventory, new SimpleContainer(CONTAINER_SLOTS));
    }

    public static MimicMenu createEnder(int containerId, Inventory playerInventory) {
        return new MimicMenu(ModMenus.ENDER_MIMIC.get(), containerId, playerInventory, new SimpleContainer(CONTAINER_SLOTS));
    }

    public static MimicMenu createTamed(int containerId, Inventory playerInventory) {
        return new MimicMenu(ModMenus.TAMED_MIMIC.get(), containerId, playerInventory, new SimpleContainer(CONTAINER_SLOTS));
    }

    public MimicMenu(MenuType<?> menuType, int containerId, Inventory playerInventory, Container container) {
        super(menuType, containerId);
        checkContainerSize(container, CONTAINER_SLOTS);
        this.container = container;
        container.startOpen(playerInventory.player);

        // Mimic 3x9 storage slots
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(container, col + row * 9, 8 + col * 18, 18 + row * 18));
            }
        }

        // Player main inventory (3x9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 85 + row * 18));
            }
        }

        // Player hotbar (1x9)
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 143));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copied = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            copied = slotStack.copy();
            if (index < CONTAINER_SLOTS) {
                if (!this.moveItemStackTo(slotStack, CONTAINER_SLOTS, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(slotStack, 0, CONTAINER_SLOTS, false)) {
                return ItemStack.EMPTY;
            }

            if (slotStack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return copied;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.container.stopOpen(player);
    }

    public Container getContainer() {
        return this.container;
    }

    public int getRowCount() {
        return ROWS;
    }
}
