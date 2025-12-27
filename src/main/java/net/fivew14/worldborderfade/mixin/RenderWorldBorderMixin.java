package net.fivew14.worldborderfade.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.level.border.WorldBorder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class RenderWorldBorderMixin {
    @Shadow @Final private Minecraft minecraft;

    @Redirect(method = "renderWorldBorder", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderColor(FFFF)V", ordinal = 0))
    public void a(float r, float g, float b, float a) {
        Camera camera = this.minecraft.gameRenderer.getMainCamera();
        WorldBorder worldBorder = this.minecraft.level.getWorldBorder();

        float borderWarningStrength = 0.0f;
        if (camera != null) {
            float distToBorder = (float)worldBorder.getDistanceToBorder(camera.getEntity());
            double movingBlocksThreshold = Math.min(worldBorder.getLerpSpeed() * (double)worldBorder.getWarningTime(),
                    Math.abs(worldBorder.getLerpTarget() - worldBorder.getSize()));
            double warningDistance = Math.max((double)worldBorder.getWarningBlocks(), movingBlocksThreshold);
            if ((double)distToBorder < warningDistance + 10) {
                borderWarningStrength = 1.0f - (float)((double)distToBorder / warningDistance);
            }
        }


        RenderSystem.setShaderColor(r, g, b, borderWarningStrength);
    }
}
