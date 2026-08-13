package com.rykunv.mc_more_villagers_mod;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Optional;

@Mod.EventBusSubscriber(modid = MoreVillagersMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientSelectedVillagerOutlineRenderer {
    private ClientSelectedVillagerOutlineRenderer() {
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        if (ClientVillagerAssignmentModeEvents.mode() == VillagerAssignmentMode.FIELD) {
            renderFieldPreview(event, minecraft);
            return;
        }
        Optional<BlockPos> selectedBed = ClientSelectedVillagerHud.selectedBedForDirection();
        if (selectedBed.isEmpty()) {
            return;
        }

        BlockState savedHomeState = minecraft.level.getBlockState(selectedBed.orElseThrow());
        if (ClientVillagerAssignmentModeEvents.mode() == VillagerAssignmentMode.PROFESSION) {
            if (savedHomeState.isAir()) return;
            Vec3 camera = event.getCamera().getPosition();
            MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
            VertexConsumer lines = buffers.getBuffer(RenderType.lines());
            LevelRenderer.renderLineBox(event.getPoseStack(), lines,
                    new AABB(selectedBed.orElseThrow()).inflate(0.002D).move(-camera.x, -camera.y, -camera.z),
                    0.33F, 1.0F, 1.0F, 1.0F);
            buffers.endBatch(RenderType.lines());
            return;
        }
        if (!(savedHomeState.getBlock() instanceof BedBlock)) {
            return;
        }
        BlockPos head = SelectedVillagerBedOutline.headPosition(
                selectedBed.orElseThrow(),
                savedHomeState.getValue(BedBlock.FACING),
                savedHomeState.getValue(BedBlock.PART)
        );
        BlockState headState = minecraft.level.getBlockState(head);
        if (!(headState.getBlock() instanceof BedBlock) || headState.getValue(BedBlock.PART) != BedPart.HEAD) {
            return;
        }
        BlockPos foot = head.relative(headState.getValue(BedBlock.FACING).getOpposite());
        BlockState footState = minecraft.level.getBlockState(foot);
        if (!(footState.getBlock() instanceof BedBlock)
                || footState.getValue(BedBlock.PART) != BedPart.FOOT
                || footState.getValue(BedBlock.FACING) != headState.getValue(BedBlock.FACING)) {
            return;
        }

        SelectedVillagerBedOutline outline = new SelectedVillagerBedOutline(head, headState.getValue(BedBlock.FACING));
        Vec3 cameraPosition = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        event.getPoseStack().pushPose();
        try {
            LevelRenderer.renderLineBox(
                    event.getPoseStack(),
                    lines,
                    outline.renderBounds().move(-cameraPosition.x, -cameraPosition.y, -cameraPosition.z),
                    1.0F, 1.0F, 1.0F, 1.0F
            );
            buffers.endBatch(RenderType.lines());
        } finally {
            event.getPoseStack().popPose();
        }
    }

    private static void renderFieldPreview(RenderLevelStageEvent event, Minecraft minecraft) {
        Optional<McFarmerField> preview = ClientFarmerFieldPreview.currentPreview();
        if (preview.isEmpty()) return;
        McFarmerField field = preview.orElseThrow();
        net.minecraft.world.phys.BlockHitResult hit = (net.minecraft.world.phys.BlockHitResult) minecraft.hitResult;
        double y = hit.getBlockPos().getY() + 1.002D;
        Vec3 camera = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        float red = field.fitsMaximumSize() ? 1.0F : 1.0F;
        float green = field.fitsMaximumSize() ? 0.84F : 0.18F;
        LevelRenderer.renderLineBox(event.getPoseStack(), lines,
                new AABB(field.minX(), y, field.minZ(), field.maxX() + 1.0D, y + 0.02D, field.maxZ() + 1.0D)
                        .move(-camera.x, -camera.y, -camera.z), red, green, 0.0F, 1.0F);
        buffers.endBatch(RenderType.lines());
    }
}
