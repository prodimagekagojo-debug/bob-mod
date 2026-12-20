package com.bobmod.menu;

import com.bobmod.registry.ModMenus;
import com.bobmod.story.BobDiscovery;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.entity.player.Player;

public class BobBookMenu extends AbstractContainerMenu {
    private final ContainerData data;

    public BobBookMenu(int id, Inventory inv) {
        this(id, inv, new SimpleContainerData(BobDiscovery.COUNT));
    }

    public BobBookMenu(int id, Inventory inv, ContainerData data) {
        super(ModMenus.BOB_BOOK.get(), id);
        checkContainerDataCount(data, BobDiscovery.COUNT);
        this.data = data;
        addDataSlots(data);
    }

    public boolean isDiscovered(int index) {
        return this.data.get(index) != 0;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public net.minecraft.world.item.ItemStack quickMoveStack(Player player, int index) {
        return net.minecraft.world.item.ItemStack.EMPTY;
    }
}
