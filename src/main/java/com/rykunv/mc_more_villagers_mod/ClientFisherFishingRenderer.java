package com.rykunv.mc_more_villagers_mod;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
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
        for (int segment = 0; segment < 12; segment++) {
            double t0 = segment / 12.0D;
            double t1 = (segment + 1) / 12.0D;
            Vec3 from = fishingLinePoint(hand, bobber, t0).subtract(camera);
            Vec3 to = fishingLinePoint(hand, bobber, t1).subtract(camera);
            lines.vertex(pose.pose(), (float) from.x, (float) from.y, (float) from.z).color(.92F, .92F, .92F, 1.0F).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
            lines.vertex(pose.pose(), (float) to.x, (float) to.y, (float) to.z).color(.92F, .92F, .92F, 1.0F).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
        }
        AABB redTop = new AABB(bobber.x - .075D, bobber.y, bobber.z - .075D, bobber.x + .075D, bobber.y + .09D, bobber.z + .075D).move(-camera.x, -camera.y, -camera.z);
        AABB whiteBottom = new AABB(bobber.x - .075D, bobber.y - .09D, bobber.z - .075D, bobber.x + .075D, bobber.y, bobber.z + .075D).move(-camera.x, -camera.y, -camera.z);
        LevelRenderer.renderLineBox(poseStack, lines, redTop, 1.0F, .16F, .16F, 1.0F);
        LevelRenderer.renderLineBox(poseStack, lines, whiteBottom, 1.0F, 1.0F, 1.0F, 1.0F);
        buffers.endBatch(RenderType.lines());
    }

    private static Vec3 fishingLinePoint(Vec3 hand, Vec3 bobber, double progress) {
        return hand.lerp(bobber, progress).add(0.0D, -0.18D * Math.sin(Math.PI * progress), 0.0D);
    }
}
