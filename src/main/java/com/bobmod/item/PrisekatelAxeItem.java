package com.bobmod.item;

import com.bobmod.entity.BalamutBobEntity;
import com.bobmod.entity.BobEntity;
import com.bobmod.story.BobStory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;

public class PrisekatelAxeItem extends AxeItem {
    public PrisekatelAxeItem(Item.Properties props) {
        super(Tiers.IRON, 4.0F, -3.0F, props);
    }

    @Override
    public boolean canBeDepleted() {
        return false;
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (player.level().isClientSide || !(player instanceof ServerPlayer sp)) {
            return false;
        }
        if (entity instanceof BalamutBobEntity bal && bal.alpha) {
            bal.forceTransform();
            return true;
        }
        if (entity instanceof BobEntity bob && !bob.isBoss()) {
            if (bob.isPresekaemy()) {
                bob.presech(sp);
                return true;
            }
            if (bob.countsAsMistake()) {
                BobStory.get(sp.serverLevel()).onWrongCut(sp, bob);
                return true;
            }
        }
        return false;
    }
}
