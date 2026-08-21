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
import net.minecraft.tags.FluidTags;
import net.minecraft.world.phys.BlockHitResult;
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
            ClientFarmerFieldPreview.currentPreview()
                    .or(ClientFarmerFieldPreview::assignedField)
                    .ifPresent(field -> renderFieldOutline(event, minecraft, field));
            return;
        }
        if (ClientVillagerAssignmentModeEvents.mode() == VillagerAssignmentMode.PASTURE) {
            ClientShepherdPasturePreview.currentPreview().or(ClientShepherdPasturePreview::current)
                    .filter(McShepherdPasture::fitsMaximumSize)
                    .ifPresent(pasture -> renderPastureOutline(event, minecraft, pasture));
            return;
        }
        if (ClientVillagerAssignmentModeEvents.mode() == VillagerAssignmentMode.FISHING) {
            fishingWaterOutline(minecraft).ifPresent(water -> renderFishingOutline(event, minecraft, water));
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

    private static Optional<BlockPos> fishingWaterOutline(Minecraft minecraft) {
        Optional<BlockPos> assigned = ClientSelectedVillagerHud.selectedBedForDirection()
                .filter(pos -> minecraft.level.getFluidState(pos).is(FluidTags.WATER));
        if (assigned.isPresent() || minecraft.player == null) return assigned;
        if (minecraft.player.pick(6.0D, 0.0F, true) instanceof BlockHitResult hit
                && minecraft.level.getFluidState(hit.getBlockPos()).is(FluidTags.WATER)) return Optional.of(hit.getBlockPos());
        return Optional.empty();
    }

    private static void renderFishingOutline(RenderLevelStageEvent event, Minecraft minecraft, BlockPos water) {
        Vec3 camera = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        LevelRenderer.renderLineBox(event.getPoseStack(), lines,
                new AABB(water).inflate(0.002D).move(-camera.x, -camera.y, -camera.z),
                0.20F, 0.60F, 1.0F, 1.0F);
        buffers.endBatch(RenderType.lines());
    }

    private static void renderFieldOutline(RenderLevelStageEvent event, Minecraft minecraft, McFarmerField field) {
        Vec3 camera = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        for (int x = field.minX(); x <= field.maxX(); x++) {
            for (int y = field.minY(); y <= field.maxY(); y++) {
                for (int z = field.minZ(); z <= field.maxZ(); z++) {
                    BlockPos ground = new BlockPos(x, y, z);
                    if (!minecraft.level.hasChunkAt(ground)
                            || !McFarmerFieldBlockEligibility.isEligible(minecraft.level.getBlockState(ground),
                            minecraft.level.getBlockState(ground.above()).isAir(),
                            minecraft.level.getBlockState(ground.above(2)).isAir())) {
                        continue;
                    }
                    LevelRenderer.renderLineBox(event.getPoseStack(), lines,
                            new AABB(ground).inflate(0.002D).move(-camera.x, -camera.y, -camera.z),
                            1.0F, 0.84F, 0.0F, 1.0F);
                }
            }
        }
        buffers.endBatch(RenderType.lines());
    }

    private static void renderPastureOutline(RenderLevelStageEvent event, Minecraft minecraft, McShepherdPasture pasture) {
        Vec3 camera = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        for (int x = pasture.minX(); x <= pasture.maxX(); x++) for (int y = pasture.minY(); y <= pasture.maxY(); y++) for (int z = pasture.minZ(); z <= pasture.maxZ(); z++) {
            BlockPos position = new BlockPos(x, y, z);
            if (!minecraft.level.hasChunkAt(position) || !McShepherdPastureBlockEligibility.isEligible(minecraft.level.getBlockState(position), minecraft.level.getBlockState(position.above()).isAir(), minecraft.level.getBlockState(position.above(2)).isAir())) continue;
            LevelRenderer.renderLineBox(event.getPoseStack(), lines, new AABB(position).inflate(.002D).move(-camera.x, -camera.y, -camera.z), .35F, .95F, .35F, 1F);
        }
        buffers.endBatch(RenderType.lines());
    }
}
