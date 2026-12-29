package dev.velix.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** VELIX's own shaders: rounded shapes, SDF text and images. */
public final class Pipelines {
    private static final VertexFormat SHAPE_FORMAT = VertexFormat.builder(0)
            .addAttribute("Position", GpuFormat.RGB32_FLOAT)
            .addAttribute("Color", GpuFormat.RGBA8_UNORM)
            .addAttribute("UV0", GpuFormat.RG32_FLOAT)
            .addAttribute("UV3", GpuFormat.RG32_FLOAT)
            .addAttribute("LineWidth", GpuFormat.R32_FLOAT)
            .addAttribute("UV1", GpuFormat.RG16_SINT)
            .build();

    static final RenderPipeline SHAPE = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
            .withLocation(id("pipeline/shape"))
            .withVertexShader(id("core/shape"))
            .withFragmentShader(id("core/shape"))
            .withVertexBinding(0, SHAPE_FORMAT)
            .build());
    static final RenderPipeline SDF = textured("sdf");
    static final RenderPipeline IMAGE = textured("image");

    private static RenderPipeline textured(String name) {
        return RenderPipelines.register(RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
                .withLocation(id("pipeline/" + name))
                .withVertexShader(id("core/tex"))
                .withFragmentShader(id("core/" + name))
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
                .build());
    }

    static Identifier id(String path) { return Identifier.fromNamespaceAndPath("velix", path); }

    /** Call at startup so the pipelines exist before shaders are compiled. */
    public static void init() {}
}
