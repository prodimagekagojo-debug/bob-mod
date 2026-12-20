package com.bobmod.registry;

import com.bobmod.BobMod;
import com.bobmod.menu.BobBookMenu;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.world.inventory.MenuType;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, BobMod.MODID);

    public static final RegistryObject<MenuType<BobBookMenu>> BOB_BOOK = MENUS.register("bob_book",
            () -> IForgeMenuType.create((id, inv, buf) -> new BobBookMenu(id, inv)));
}
