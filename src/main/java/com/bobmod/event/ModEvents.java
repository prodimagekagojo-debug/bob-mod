package com.bobmod.event;

import com.bobmod.BobMod;
import com.bobmod.entity.BossBobEntity;
import com.bobmod.registry.ModEntities;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BobMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEvents {
    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent e) {
        AttributeSupplier plain = Chicken.createAttributes().build();
        AttributeSupplier sturdy = Chicken.createAttributes().add(Attributes.MAX_HEALTH, 10.0D).build();
        AttributeSupplier rabid = Chicken.createAttributes()
                .add(Attributes.MAX_HEALTH, 14.0D).add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D).add(Attributes.FOLLOW_RANGE, 24.0D).build();
        AttributeSupplier liar = Chicken.createAttributes()
                .add(Attributes.MAX_HEALTH, 12.0D).add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.FOLLOW_RANGE, 32.0D).build();
        AttributeSupplier farmer = Chicken.createAttributes()
                .add(Attributes.MAX_HEALTH, 16.0D).add(Attributes.MOVEMENT_SPEED, 0.22D).build();
        e.put(ModEntities.BOB.get(), plain);
        e.put(ModEntities.BALAMUT_BOB.get(), sturdy);
        e.put(ModEntities.MOLE_BOB.get(), sturdy);
        e.put(ModEntities.LIAR_BOB.get(), liar);
        e.put(ModEntities.MANAGER_BOB.get(), sturdy);
        e.put(ModEntities.GUIDE_BOB.get(), sturdy);
        e.put(ModEntities.BELL_BOB.get(), sturdy);
        e.put(ModEntities.RIPPER_BOB.get(), sturdy);
        e.put(ModEntities.BOX_BOB.get(), sturdy);
        e.put(ModEntities.WISE_BOB.get(), Chicken.createAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D).add(Attributes.MOVEMENT_SPEED, 0.15D).build());
        e.put(ModEntities.DEMONIC_BOB.get(), BossBobEntity.bossAttributes(60.0D, 6.0D, 0.30D).build());
        e.put(ModEntities.HERABOB.get(), BossBobEntity.bossAttributes(220.0D, 10.0D, 0.33D).build());
        e.put(ModEntities.RABID_BOB.get(), rabid);
        e.put(ModEntities.FARMER_BOB.get(), farmer);
    }

    @SubscribeEvent
    public static void spawns(SpawnPlacementRegisterEvent e) {
        registerGround(e, ModEntities.BOB.get());
        registerGround(e, ModEntities.BELL_BOB.get());
        registerGround(e, ModEntities.BOX_BOB.get());
        registerGround(e, ModEntities.MOLE_BOB.get());
        registerGround(e, ModEntities.LIAR_BOB.get());
        registerGround(e, ModEntities.RIPPER_BOB.get());
        registerGround(e, ModEntities.WISE_BOB.get());
        registerGround(e, ModEntities.RABID_BOB.get());
        e.register(ModEntities.FARMER_BOB.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> pos.getY() < 40 && level.getRawBrightness(pos, 0) <= 4
                        && Animal.checkAnimalSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.OR);
    }

    private static void registerGround(SpawnPlacementRegisterEvent e, net.minecraft.world.entity.EntityType<? extends Animal> type) {
        e.register(type, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, SpawnPlacementRegisterEvent.Operation.OR);
    }
}
