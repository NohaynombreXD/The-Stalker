package com.taphmilanesa.thestalker.client;

import com.taphmilanesa.thestalker.TheStalker;
import com.taphmilanesa.thestalker.entity.StalkerHornedEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class StalkerHornedRenderer extends HumanoidMobRenderer<StalkerHornedEntity, HumanoidModel<StalkerHornedEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(TheStalker.MOD_ID, "textures/entity/thestalker_horned.png");
    private static final ResourceLocation EYES =
            new ResourceLocation(TheStalker.MOD_ID, "textures/entity/thestalker_horned_eyes.png");

    public StalkerHornedRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5f);
        this.addLayer(new StalkerEyesLayer<>(this, EYES));
    }

    @Override
    public ResourceLocation getTextureLocation(StalkerHornedEntity entity) {
        return TEXTURE;
    }
}
