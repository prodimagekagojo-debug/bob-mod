package com.bobmod.client;

import com.bobmod.BobMod;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ChickenModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Chicken;

public class BobRenderer<T extends Chicken> extends MobRenderer<T, ChickenModel<T>> {
    private final ResourceLocation texture;
    private final float scale;

    public BobRenderer(EntityRendererProvider.Context ctx, String tex, float scale) {
        super(ctx, new ChickenModel<>(ctx.bakeLayer(ModelLayers.CHICKEN)), 0.3F * scale);
        this.texture = new ResourceLocation(BobMod.MODID, "textures/entity/" + tex + ".png");
        this.scale = scale;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }

    @Override
    protected void scale(T entity, PoseStack pose, float partial) {
        pose.scale(scale, scale, scale);
    }

    @Override
    protected float getBob(T entity, float partial) {
        float f = Mth.lerp(partial, entity.oFlap, entity.flap);
        float f1 = Mth.lerp(partial, entity.oFlapSpeed, entity.flapSpeed);
        return (Mth.sin(f) + 1.0F) * f1;
    }
}
