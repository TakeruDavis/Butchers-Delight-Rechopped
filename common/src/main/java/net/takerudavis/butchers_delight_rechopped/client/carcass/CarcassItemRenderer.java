package net.takerudavis.butchers_delight_rechopped.client.carcass;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.client.effect.BodyDraw;
import net.takerudavis.butchers_delight_rechopped.client.effect.NameEffectRenderer;
import net.takerudavis.butchers_delight_rechopped.common.dict.CarcassDictionary;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import net.takerudavis.butchers_delight_rechopped.client.addon.ItemAddonRenderLayer;

public class CarcassItemRenderer extends GeoItemRenderer<CarcassBlockItem> {

    public CarcassItemRenderer() {
        super(new CarcassItemGeoModel());
        addRenderLayer(new CarcassOverlayLayer<>(this));
        addRenderLayer(new ItemAddonRenderLayer(this));
        CarcassDictionary.getAll().forEach(block -> block.attachItemRenderLayers(this));
    }

    @Override
    public void preRender(PoseStack poseStack, CarcassBlockItem animatable, BakedGeoModel model,
                          MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender,
                          float partialTick, int packedLight, int packedOverlay,
                          float red, float green, float blue, float alpha) {
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender,
                partialTick, packedLight, packedOverlay, red, green, blue, alpha);
        if (isReRender || !(animatable.getBlock() instanceof AbstractCarcassBlock carcass)) return;

        BodyDraw draw = new BodyDraw(poseStack);
        draw.setPivot(0f, carcass.getHeight(carcass.defaultBlockState()) / 32f, 0f)
                .render(NameEffectRenderer.get(CarcassBlockItem.getCarcassData(currentItemStack)
                        .getString(AbstractCarcassBlock.NAME_EFFECT_KEY)));
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (!(stack.getItem() instanceof CarcassBlockItem item)
                || !(item.getBlock() instanceof AbstractCarcassBlock acb)
                || !CarcassGeoModel.hasGeoModel(acb.getGeoId())) {
            return;
        }
        ((CarcassItemGeoModel) getGeoModel()).currentStack = stack;
        super.renderByItem(stack, displayContext, poseStack, buffer, packedLight, packedOverlay);
    }
}
