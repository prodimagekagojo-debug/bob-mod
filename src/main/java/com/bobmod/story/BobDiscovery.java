package com.bobmod.story;

import com.bobmod.registry.ModEntities;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraftforge.registries.RegistryObject;

public final class BobDiscovery {
    private static final String ROOT = "bobmod:discovered";

    public static final Map<String, RegistryObject<?>> SPECIES = new LinkedHashMap<>();

    static {
        SPECIES.put("bob", ModEntities.BOB);
        SPECIES.put("balamut_bob", ModEntities.BALAMUT_BOB);
        SPECIES.put("mole_bob", ModEntities.MOLE_BOB);
        SPECIES.put("liar_bob", ModEntities.LIAR_BOB);
        SPECIES.put("manager_bob", ModEntities.MANAGER_BOB);
        SPECIES.put("guide_bob", ModEntities.GUIDE_BOB);
        SPECIES.put("demonic_bob", ModEntities.DEMONIC_BOB);
        SPECIES.put("bell_bob", ModEntities.BELL_BOB);
        SPECIES.put("herabob", ModEntities.HERABOB);
        SPECIES.put("ripper_bob", ModEntities.RIPPER_BOB);
        SPECIES.put("wise_bob", ModEntities.WISE_BOB);
        SPECIES.put("box_bob", ModEntities.BOX_BOB);
        SPECIES.put("rabid_bob", ModEntities.RABID_BOB);
        SPECIES.put("farmer_bob", ModEntities.FARMER_BOB);
    }

    public static final int COUNT = SPECIES.size();

    private BobDiscovery() {
    }

    public static boolean isDiscovered(Player player, String key) {
        CompoundTag persisted = player.getPersistentData();
        return persisted.contains(ROOT) && persisted.getCompound(ROOT).getBoolean(key);
    }

    public static boolean markDiscovered(Player player, String key) {
        CompoundTag persisted = player.getPersistentData();
        CompoundTag tag = persisted.contains(ROOT) ? persisted.getCompound(ROOT) : new CompoundTag();
        if (tag.getBoolean(key)) {
            return false;
        }
        tag.putBoolean(key, true);
        persisted.put(ROOT, tag);
        return true;
    }

    public static int[] snapshot(Player player) {
        int[] arr = new int[COUNT];
        int i = 0;
        for (String key : SPECIES.keySet()) {
            arr[i++] = isDiscovered(player, key) ? 1 : 0;
        }
        return arr;
    }

    public static ContainerData containerData(Player player) {
        int[] snap = snapshot(player);
        return new ContainerData() {
            @Override
            public int get(int index) {
                return index >= 0 && index < snap.length ? snap[index] : 0;
            }

            @Override
            public void set(int index, int value) {
            }

            @Override
            public int getCount() {
                return snap.length;
            }
        };
    }
}
