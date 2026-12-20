package com.bobmod.registry;

import com.bobmod.BobMod;
import com.bobmod.item.BobInBoxItem;
import com.bobmod.item.BobPhoneItem;
import com.bobmod.item.BobInjectionItem;
import com.bobmod.item.BobBookItem;
import com.bobmod.item.PrisekatelAxeItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, BobMod.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BobMod.MODID);

    public static final RegistryObject<Item> PRISEKATEL_AXE = ITEMS.register("prisekatel_axe",
            () -> new PrisekatelAxeItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> BOB_IN_BOX = ITEMS.register("bob_in_box",
            () -> new BobInBoxItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> BOB_PHONE = ITEMS.register("bob_phone",
            () -> new BobPhoneItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> BOB_INJECTION = ITEMS.register("bob_injection",
            () -> new BobInjectionItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> BOB_BOOK = ITEMS.register("bob_book",
            () -> new BobBookItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> BOB_EGG = egg("bob", ModEntities.BOB, 0xF5EBD2, 0xD83A34);
    public static final RegistryObject<Item> BALAMUT_EGG = egg("balamut_bob", ModEntities.BALAMUT_BOB, 0xF5EBD2, 0x9A1B1B);
    public static final RegistryObject<Item> MOLE_EGG = egg("mole_bob", ModEntities.MOLE_BOB, 0x7D583A, 0xFACD28);
    public static final RegistryObject<Item> LIAR_EGG = egg("liar_bob", ModEntities.LIAR_BOB, 0x7D583A, 0x3C3C3C);
    public static final RegistryObject<Item> MANAGER_EGG = egg("manager_bob", ModEntities.MANAGER_BOB, 0x9698A5, 0xBE1E1E);
    public static final RegistryObject<Item> GUIDE_EGG = egg("guide_bob", ModEntities.GUIDE_BOB, 0x96C8F0, 0xFAD23C);
    public static final RegistryObject<Item> DEMONIC_EGG = egg("demonic_bob", ModEntities.DEMONIC_BOB, 0x731419, 0xFFDC00);
    public static final RegistryObject<Item> BELL_EGG = egg("bell_bob", ModEntities.BELL_BOB, 0xF0C83C, 0x5A3C14);
    public static final RegistryObject<Item> HERABOB_EGG = egg("herabob", ModEntities.HERABOB, 0x0E0E12, 0xFFFFFF);
    public static final RegistryObject<Item> RIPPER_EGG = egg("ripper_bob", ModEntities.RIPPER_BOB, 0x3E3E44, 0xAA1414);
    public static final RegistryObject<Item> WISE_EGG = egg("wise_bob", ModEntities.WISE_BOB, 0xE2E2EC, 0x9090A8);
    public static final RegistryObject<Item> BOX_EGG = egg("box_bob", ModEntities.BOX_BOB, 0xAC804E, 0xD7C391);
    public static final RegistryObject<Item> RABID_EGG = egg("rabid_bob", ModEntities.RABID_BOB, 0xF5EBD2, 0x8B0000);
    public static final RegistryObject<Item> FARMER_EGG = egg("farmer_bob", ModEntities.FARMER_BOB, 0x6B8E4E, 0xD2B48C);

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("bobmod", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.bobmod"))
            .icon(() -> new ItemStack(PRISEKATEL_AXE.get()))
            .displayItems((params, output) -> ITEMS.getEntries().forEach(r -> output.accept(r.get())))
            .build());

    private static RegistryObject<Item> egg(String name, RegistryObject<? extends EntityType<? extends Mob>> type, int c1, int c2) {
        return ITEMS.register(name + "_spawn_egg", () -> new ForgeSpawnEggItem(type, c1, c2, new Item.Properties()));
    }
}
