package com.rykunv.mc_more_villagers_mod;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Optional;

/** Client-only fishing line and bobber for a fisherman currently holding an active rod. */
@Mod.EventBusSubscriber(modid = MoreVillagersMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientFisherFishingRenderer {
    private static final int WATER_SEARCH_RADIUS = 4;

    private ClientFisherFishingRenderer() {}

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return;
        for (Villager villager : minecraft.level.getEntitiesOfClass(Villager.class,
                new AABB(event.getCamera().getPosition(), event.getCamera().getPosition()).inflate(64.0D))) {
            if (villager.getVillagerData().getProfession() != net.minecraft.world.entity.npc.VillagerProfession.FISHERMAN
                    || !McFisherFishingVisualPolicy.shouldRender(BuiltInRegistries.ITEM.getKey(villager.getMainHandItem().getItem()))) continue;
            nearestWater(minecraft.level, villager.blockPosition()).ifPresent(water -> renderFishing(event, minecraft, villager, water));
        }
    }

    private static Optional<BlockPos> nearestWater(Level level, BlockPos center) {
        BlockPos nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-WATER_SEARCH_RADIUS, -1, -WATER_SEARCH_RADIUS),
                center.offset(WATER_SEARCH_RADIUS, 1, WATER_SEARCH_RADIUS))) {
            if (!level.getFluidState(pos).is(FluidTags.WATER)
                    || !level.getFluidState(pos).isSource()
                    || !level.getBlockState(pos.above()).isAir()) continue;
            double distance = pos.distSqr(center);
            if (distance < nearestDistance) {
                nearest = pos.immutable();
                nearestDistance = distance;
            }
        }
        return Optional.ofNullable(nearest);
    }

    private static void renderFishing(RenderLevelStageEvent event, Minecraft minecraft, Villager villager, BlockPos water) {
        Vec3 camera = event.getCamera().getPosition();
        Vec3 hand = villager.position().add(0.0D, villager.getBbHeight() * .68D, 0.0D);
        Vec3 bobber = Vec3.atCenterOf(water).add(0.0D, .42D, 0.0D);
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        PoseStack poseStack = event.getPoseStack();
        PoseStack.Pose pose = poseStack.last();
        for (int segment = 0; segment < 16; segment++) {
            double t0 = segment / 16.0D;
            double t1 = (segment + 1) / 16.0D;
            Vec3 from = fishingLinePoint(hand, bobber, t0).subtract(camera);
            Vec3 to = fishingLinePoint(hand, bobber, t1).subtract(camera);
            lines.vertex(pose.pose(), (float) from.x, (float) from.y, (float) from.z).color(.45F, .45F, .45F, 1.0F).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
            lines.vertex(pose.pose(), (float) to.x, (float) to.y, (float) to.z).color(.45F, .45F, .45F, 1.0F).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
        }
        renderVanillaBobber(poseStack, buffers, minecraft, bobber.subtract(camera));
        buffers.endBatch(RenderType.lines());
    }

    private static void renderVanillaBobber(PoseStack poseStack, MultiBufferSource.BufferSource buffers, Minecraft minecraft, Vec3 position) {
        RenderType renderType = RenderType.entityCutoutNoCull(McFisherFishingVisualPolicy.bobberTexture());
        VertexConsumer texture = buffers.getBuffer(renderType);
        poseStack.pushPose();
        try {
            poseStack.translate(position.x, position.y, position.z);
            poseStack.mulPose(minecraft.getEntityRenderDispatcher().cameraOrientation());
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            PoseStack.Pose pose = poseStack.last();
            texturedVertex(texture, pose, -.25F, -.25F, 0.0F, 0.0F, 1.0F);
            texturedVertex(texture, pose, .25F, -.25F, 0.0F, 1.0F, 1.0F);
            texturedVertex(texture, pose, .25F, .25F, 0.0F, 1.0F, 0.0F);
            texturedVertex(texture, pose, -.25F, .25F, 0.0F, 0.0F, 0.0F);
        } finally {
            poseStack.popPose();
        }
        buffers.endBatch(renderType);
    }

    private static void texturedVertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z, float u, float v) {
        consumer.vertex(pose.pose(), x, y, z).color(255, 255, 255, 255).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
    }

    private static Vec3 fishingLinePoint(Vec3 hand, Vec3 bobber, double progress) {
        return hand.lerp(bobber, progress).add(0.0D, -0.18D * Math.sin(Math.PI * progress), 0.0D);
    }
}
