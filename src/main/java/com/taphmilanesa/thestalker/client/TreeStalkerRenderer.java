package com.taphmilanesa.thestalker.client;

import com.taphmilanesa.thestalker.TheStalker;
import com.taphmilanesa.thestalker.entity.TreeStalkerEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TreeStalkerRenderer extends HumanoidMobRenderer<TreeStalkerEntity, HumanoidModel<TreeStalkerEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(TheStalker.MOD_ID, "textures/entity/tree_stalker.png");
    private static final ResourceLocation EYES =
            new ResourceLocation(TheStalker.MOD_ID, "textures/entity/tree_stalker_eyes.png");

    public TreeStalkerRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5f);
        this.addLayer(new StalkerEyesLayer<>(this, EYES));
    }

    @Override
    public ResourceLocation getTextureLocation(TreeStalkerEntity entity) {
        return TEXTURE;
    }
}
