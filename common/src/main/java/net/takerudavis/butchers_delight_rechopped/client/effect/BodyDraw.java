package net.takerudavis.butchers_delight_rechopped.client.effect;

import com.mojang.blaze3d.vertex.PoseStack;

public class BodyDraw extends ModelDraw {

    public BodyDraw(PoseStack poseStack) {
        super(poseStack, null, 0f, 0);
    }

    @Override
    public void render(NameEffectRenderer effect) {
        effect.apply(this);
    }

    @Override
    protected void draw() {

    }

}
