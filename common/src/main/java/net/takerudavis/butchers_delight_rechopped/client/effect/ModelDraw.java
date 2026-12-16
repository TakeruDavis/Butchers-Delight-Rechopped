package net.takerudavis.butchers_delight_rechopped.client.effect;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.joml.Quaternionf;
import org.joml.Vector3f;

abstract public class ModelDraw {

    private final PoseStack poseStack;
    private final MultiBufferSource buffers;
    private final float partialTick;
    private final int overlay;

    private ResourceLocation texture;
    private float[] rgb = {1f, 1f, 1f};
    private Axis axis = Axis.ZP;
    private Vector3f pivot = new Vector3f(0.5f, 0.5f, 0.5f);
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

    public ModelDraw setPivot(float x, float y, float z) {
        this.pivot = new Vector3f(x, y, z);
        return this;
    }

    public ModelDraw setAxis(Axis axis) {
        this.axis = axis;
        return this;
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

    public void rotate(Quaternionf rotation) {
        poseStack.rotateAround(rotation, pivot.x, pivot.y, pivot.z);
    }

    public void rotate(float degrees) {
        rotate(axis.rotationDegrees(degrees));
    }

    public void flip() {
        rotate(180);
    }

    protected abstract void draw();

    public void render(NameEffectRenderer effect) {
        poseStack.pushPose();
        effect.apply(this);
        draw();
        poseStack.popPose();
    }

}
