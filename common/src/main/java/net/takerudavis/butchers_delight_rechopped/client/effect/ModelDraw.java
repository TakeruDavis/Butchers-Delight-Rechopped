package net.takerudavis.butchers_delight_rechopped.client.effect;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

abstract public class ModelDraw {

    private final PoseStack poseStack;
    private final MultiBufferSource buffers;
    private final float partialTick;
    private final int overlay;

    private ResourceLocation texture;
    private float[] rgb = {1f, 1f, 1f};
    private int light;
    private int phase;

    public ModelDraw(PoseStack poseStack, MultiBufferSource buffers, float partialTick, int overlay) {
        this.poseStack = poseStack;
        this.buffers = buffers;
        this.partialTick = partialTick;
        this.overlay = overlay;
    }

    public PoseStack getPoseStack() {
        return poseStack;
    }

    protected MultiBufferSource getBuffers() {
        return buffers;
    }

    public float getPartialTick() {
        return partialTick;
    }

    protected int getOverlay() {
        return overlay;
    }

    public ModelDraw setTexture(ResourceLocation texture) {
        this.texture = texture;
        return this;
    }

    protected ResourceLocation getTexture() {
        return texture;
    }

    public ModelDraw setTint(float[] rgb) {
        this.rgb = rgb;
        return this;
    }

    public float[] getTint() {
        return rgb;
    }

    public ModelDraw setLight(int light) {
        this.light = light;
        return this;
    }

    public int getLight() {
        return light;
    }

    public ModelDraw setPhase(int phase) {
        this.phase = phase;
        return this;
    }

    public int getPhase() {
        return phase;
    }

    public int getTicks() {
        Level level = Minecraft.getInstance().level;
        return level != null ? (int) level.getGameTime() : 0;
    }

    protected abstract void draw();

    public void render(NameEffectRenderer effect) {
        poseStack.pushPose();
        effect.apply(this);
        draw();
        poseStack.popPose();
    }

}
