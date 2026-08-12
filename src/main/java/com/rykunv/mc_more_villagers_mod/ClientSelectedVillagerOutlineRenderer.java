package com.rykunv.mc_more_villagers_mod;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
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
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        Optional<BlockPos> selectedBed = ClientSelectedVillagerHud.selectedBedForOutline();
        if (selectedBed.isEmpty()) {
            return;
        }

        BlockPos savedHome = selectedBed.orElseThrow();
        BlockState savedHomeState = minecraft.level.getBlockState(savedHome);
        if (!(savedHomeState.getBlock() instanceof BedBlock)) {
            return;
        }
        BlockPos head = SelectedVillagerBedOutline.headPosition(
                savedHome,
                savedHomeState.getValue(BedBlock.FACING),
                savedHomeState.getValue(BedBlock.PART)
        );
        BlockState headState = minecraft.level.getBlockState(head);
        if (!(headState.getBlock() instanceof BedBlock)
                || headState.getValue(BedBlock.PART) != BedPart.HEAD) {
            return;
        }
        BlockPos foot = head.relative(headState.getValue(BedBlock.FACING).getOpposite());
        BlockState footState = minecraft.level.getBlockState(foot);
        if (!(footState.getBlock() instanceof BedBlock)
                || footState.getValue(BedBlock.PART) != BedPart.FOOT
                || footState.getValue(BedBlock.FACING) != headState.getValue(BedBlock.FACING)) {
            return;
        }

        SelectedVillagerBedOutline outline = new SelectedVillagerBedOutline(
                head,
                headState.getValue(BedBlock.FACING)
        );
        Vec3 cameraPosition = event.getCamera().getPosition();
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getRendertypeLinesShader);
        RenderSystem.lineWidth(2.0F);
        try {
            buffer.begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR_NORMAL);
            for (BlockPos bedPart : outline.bedParts()) {
                BlockState state = minecraft.level.getBlockState(bedPart);
                if (state.getBlock() instanceof BedBlock) {
                    LevelRenderer.renderVoxelShape(
                            event.getPoseStack(),
                            buffer,
                            state.getShape(minecraft.level, bedPart, CollisionContext.empty()),
                            bedPart.getX() - cameraPosition.x,
                            bedPart.getY() - cameraPosition.y,
                            bedPart.getZ() - cameraPosition.z,
                            1.0F, 1.0F, 1.0F, 1.0F,
                            true
                    );
                }
            }
            BufferUploader.drawWithShader(buffer.end());
        } finally {
            RenderSystem.lineWidth(1.0F);
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
        }
    }
}
