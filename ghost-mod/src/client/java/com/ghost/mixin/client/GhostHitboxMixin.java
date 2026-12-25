package com.ghost.mixin.client;

import com.ghost.entity.GhostPlayerEntity;
//? if >=1.21.11 {
/*import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
*///?} else {
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
//?}
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F3+B のデバッグヒットボックス表示から {@link GhostPlayerEntity} を除外するクライアント専用 Mixin。
 */
//? if >=1.21.11 {
/*@Mixin(EntityHitboxDebugRenderer.class)
*///?} else {
@Mixin(EntityRenderDispatcher.class)
//?}
public class GhostHitboxMixin {

    //? if >=1.21.11 {
    /*@Inject(method = "showHitboxes", at = @At("HEAD"), cancellable = true)
    private void ghost$hideHitbox(Entity entity, float partialTicks, boolean isServerEntity, CallbackInfo ci) {
        if (entity instanceof GhostPlayerEntity) {
            ci.cancel();
        }
    }
    *///?} elif >=1.21.4 {
    /*@Inject(method = "renderHitbox", at = @At("HEAD"), cancellable = true)
    private static void ghost$hideHitbox(
            PoseStack poseStack,
            VertexConsumer buffer,
            Entity entity,
            float partialTicks,
            float red,
            float green,
            float blue,
            CallbackInfo ci) {
        if (entity instanceof GhostPlayerEntity) {
            ci.cancel();
        }
    }
    *///?} else {
    @Inject(method = "renderHitbox", at = @At("HEAD"), cancellable = true)
    private static void ghost$hideHitbox(
            PoseStack poseStack,
            VertexConsumer buffer,
            Entity entity,
            float partialTicks,
            CallbackInfo ci) {
        if (entity instanceof GhostPlayerEntity) {
            ci.cancel();
        }
    }
    //?}
}
