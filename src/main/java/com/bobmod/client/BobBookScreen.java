package com.bobmod.client;

import com.bobmod.menu.BobBookMenu;
import com.bobmod.story.BobDiscovery;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;

public class BobBookScreen extends AbstractContainerScreen<BobBookMenu> {
    private static final int ROW_HEIGHT = 11;

    public BobBookScreen(BobBookMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        List<String> keys = new ArrayList<>(BobDiscovery.SPECIES.keySet());
        this.imageHeight = 36 + keys.size() * ROW_HEIGHT;
        this.imageWidth = 220;
    }

    @Override
    protected void renderBg(GuiGraphics gfx, float partialTick, int mouseX, int mouseY) {
        gfx.fill(this.leftPos, this.topPos, this.leftPos + this.imageWidth, this.topPos + this.imageHeight, 0xC0101010);
        gfx.fill(this.leftPos, this.topPos, this.leftPos + this.imageWidth, this.topPos + 2, 0xFFD2A24C);
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(gfx);
        super.render(gfx, mouseX, mouseY, partialTick);
    }

    @Override
    protected void renderLabels(GuiGraphics gfx, int mouseX, int mouseY) {
        gfx.drawString(this.font, this.title, 8, 8, 0xFFD2A24C, false);
        List<String> keys = new ArrayList<>(BobDiscovery.SPECIES.keySet());
        int i = 0;
        for (String key : keys) {
            boolean found = this.menu.isDiscovered(i);
            Component line = found
                    ? Component.translatable("entity.bobmod." + key).withStyle(ChatFormatting.WHITE)
                    : Component.translatable("book.bobmod.locked").withStyle(ChatFormatting.DARK_GRAY);
            gfx.drawString(this.font, line, 8, 22 + i * ROW_HEIGHT, 0xFFFFFF, false);
            i++;
        }
    }
}
