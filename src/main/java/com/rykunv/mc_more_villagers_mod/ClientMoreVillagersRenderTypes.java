package com.rykunv.mc_more_villagers_mod;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderType;

import java.util.OptionalDouble;

public final class ClientMoreVillagersRenderTypes extends RenderType {
    private static final RenderType BED_OUTLINE = create(
            "mc_more_villagers_mod_bed_outline",
            DefaultVertexFormat.POSITION_COLOR_NORMAL,
            VertexFormat.Mode.LINES,
            1536,
            false,
            false,
            CompositeState.builder()
                    .setShaderState(RENDERTYPE_LINES_SHADER)
                    .setLayeringState(VIEW_OFFSET_Z_LAYERING)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setOutputState(ITEM_ENTITY_TARGET)
                    .setWriteMaskState(COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .setDepthTestState(NO_DEPTH_TEST)
                    .setLineState(new LineStateShard(OptionalDouble.of(2.0D)))
                    .createCompositeState(false)
    );

    private ClientMoreVillagersRenderTypes() {
        super("mc_more_villagers_mod_internal", DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES, 0, false, false, () -> {
        }, () -> {
        });
    }

    public static RenderType bedOutline() {
        return BED_OUTLINE;
    }
}
