package com.bobmod.item;

import com.bobmod.menu.BobBookMenu;
import com.bobmod.story.BobDiscovery;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;

public class BobBookItem extends Item {
    public BobBookItem(Item.Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            NetworkHooks.openScreen(sp, new SimpleMenuProvider(
                    (id, inv, p) -> new BobBookMenu(id, inv, BobDiscovery.containerData(sp)),
                    Component.translatable("item.bobmod.bob_book")));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
