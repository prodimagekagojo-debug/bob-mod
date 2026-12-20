package com.bobmod.client;

import com.bobmod.BobMod;
import com.bobmod.registry.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import com.bobmod.registry.ModMenus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BobMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        reg(e, ModEntities.BOB.get(), "bob", 1.0F);
        reg(e, ModEntities.BALAMUT_BOB.get(), "bob", 1.0F);
        reg(e, ModEntities.MOLE_BOB.get(), "mole", 1.0F);
        reg(e, ModEntities.LIAR_BOB.get(), "mole", 1.0F);
        reg(e, ModEntities.MANAGER_BOB.get(), "manager", 1.0F);
        reg(e, ModEntities.GUIDE_BOB.get(), "guide", 1.1F);
        reg(e, ModEntities.DEMONIC_BOB.get(), "demonic", 1.5F);
        reg(e, ModEntities.BELL_BOB.get(), "bell", 1.0F);
        reg(e, ModEntities.HERABOB.get(), "hera", 2.2F);
        reg(e, ModEntities.RIPPER_BOB.get(), "ripper", 1.05F);
        reg(e, ModEntities.WISE_BOB.get(), "wise", 1.15F);
        reg(e, ModEntities.BOX_BOB.get(), "box", 1.0F);
        reg(e, ModEntities.RABID_BOB.get(), "bob", 1.0F);
        reg(e, ModEntities.FARMER_BOB.get(), "farmer", 1.0F);
    }

    private static <T extends Chicken> void reg(EntityRenderersEvent.RegisterRenderers e, EntityType<T> type, String tex, float scale) {
        e.registerEntityRenderer(type, ctx -> new BobRenderer<T>(ctx, tex, scale));
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent e) {
        e.enqueueWork(() -> MenuScreens.register(ModMenus.BOB_BOOK.get(), BobBookScreen::new));
    }
}
