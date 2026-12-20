package com.bobmod.registry;

import com.bobmod.BobMod;
import com.bobmod.entity.BalamutBobEntity;
import com.bobmod.entity.BellBobEntity;
import com.bobmod.entity.BobEntity;
import com.bobmod.entity.BobInBoxEntity;
import com.bobmod.entity.DemonicBobEntity;
import com.bobmod.entity.GuideBobEntity;
import com.bobmod.entity.HerabobEntity;
import com.bobmod.entity.LiarBobEntity;
import com.bobmod.entity.ManagerBobEntity;
import com.bobmod.entity.MoleBobEntity;
import com.bobmod.entity.RabidBobEntity;
import com.bobmod.entity.FarmerBobEntity;
import com.bobmod.entity.RipperBobEntity;
import com.bobmod.entity.WiseBobEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, BobMod.MODID);

    public static final RegistryObject<EntityType<BobEntity>> BOB = reg("bob", BobEntity::new, 0.4F, 0.7F, false);
    public static final RegistryObject<EntityType<BalamutBobEntity>> BALAMUT_BOB = reg("balamut_bob", BalamutBobEntity::new, 0.4F, 0.7F, false);
    public static final RegistryObject<EntityType<MoleBobEntity>> MOLE_BOB = reg("mole_bob", MoleBobEntity::new, 0.4F, 0.7F, false);
    public static final RegistryObject<EntityType<LiarBobEntity>> LIAR_BOB = reg("liar_bob", LiarBobEntity::new, 0.4F, 0.7F, false);
    public static final RegistryObject<EntityType<ManagerBobEntity>> MANAGER_BOB = reg("manager_bob", ManagerBobEntity::new, 0.4F, 0.7F, false);
    public static final RegistryObject<EntityType<GuideBobEntity>> GUIDE_BOB = reg("guide_bob", GuideBobEntity::new, 0.44F, 0.77F, false);
    public static final RegistryObject<EntityType<DemonicBobEntity>> DEMONIC_BOB = reg("demonic_bob", DemonicBobEntity::new, 0.6F, 1.05F, true);
    public static final RegistryObject<EntityType<BellBobEntity>> BELL_BOB = reg("bell_bob", BellBobEntity::new, 0.4F, 0.7F, false);
    public static final RegistryObject<EntityType<HerabobEntity>> HERABOB = reg("herabob", HerabobEntity::new, 0.9F, 1.55F, true);
    public static final RegistryObject<EntityType<RipperBobEntity>> RIPPER_BOB = reg("ripper_bob", RipperBobEntity::new, 0.42F, 0.74F, false);
    public static final RegistryObject<EntityType<WiseBobEntity>> WISE_BOB = reg("wise_bob", WiseBobEntity::new, 0.46F, 0.8F, false);
    public static final RegistryObject<EntityType<BobInBoxEntity>> BOX_BOB = reg("box_bob", BobInBoxEntity::new, 0.5F, 0.7F, false);
    public static final RegistryObject<EntityType<RabidBobEntity>> RABID_BOB = reg("rabid_bob", RabidBobEntity::new, 0.4F, 0.7F, false);
    public static final RegistryObject<EntityType<FarmerBobEntity>> FARMER_BOB = reg("farmer_bob", FarmerBobEntity::new, 0.4F, 0.7F, false);

    private static <T extends Mob> RegistryObject<EntityType<T>> reg(String name, EntityType.EntityFactory<T> factory,
                                                                     float w, float h, boolean fireImmune) {
        return ENTITIES.register(name, () -> {
            EntityType.Builder<T> b = EntityType.Builder.of(factory, MobCategory.CREATURE)
                    .sized(w, h)
                    .clientTrackingRange(10);
            if (fireImmune) {
                b = b.fireImmune();
            }
            return b.build(BobMod.MODID + ":" + name);
        });
    }
}
