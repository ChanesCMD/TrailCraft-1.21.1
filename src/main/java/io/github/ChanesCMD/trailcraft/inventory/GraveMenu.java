package io.github.ChanesCMD.trailcraft.inventory;

import io.github.ChanesCMD.trailcraft.block.entity.GraveBlockEntity;
import io.github.ChanesCMD.trailcraft.init.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Могила: 6 рядов вещей и живой таймер приватности в нижнем слоте данных. */
public class GraveMenu extends AbstractContainerMenu {
    private static final int ROWS = 6, SIZE = 54;
    private final GraveBlockEntity grave;
    private final Container container;
    private int timer;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return grave != null
                    ? (int) Math.min(Integer.MAX_VALUE, grave.privateFor() / 1000L)
                    : timer;
        }

        @Override
        public void set(int index, int value) {
            timer = value;
        }

        @Override
        public int getCount() {
            return 1;
        }
    };

    public GraveMenu(int id, Inventory inventory) {
        this(id, inventory, null);
    }

    public GraveMenu(int id, Inventory inventory, GraveBlockEntity grave) {
        super(ModMenus.GRAVE.get(), id);
        this.grave = grave;
        this.container = grave != null ? grave : new SimpleContainer(SIZE);
        this.container.startOpen(inventory.player);
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(container, col + row * 9, 8 + col * 18, 18 + row * 18));
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 140 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 198));
        }
        addDataSlots(data);
    }

    public int secondsLeft() {
        return data.get(0);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return result;
        }
        ItemStack stack = slot.getItem();
        result = stack.copy();
        if (index < SIZE) {
            if (!moveItemStackTo(stack, SIZE, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 0, SIZE, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        if (grave == null) {
            return true;
        }
        return player.level().getBlockEntity(grave.getBlockPos()) == grave
                && player.distanceToSqr(grave.getBlockPos().getX() + 0.5,
                grave.getBlockPos().getY() + 0.5, grave.getBlockPos().getZ() + 0.5) <= 64.0;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        container.stopOpen(player);
    }
}
