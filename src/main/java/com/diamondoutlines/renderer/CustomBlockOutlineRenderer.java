package com.diamondoutlines.renderer;

import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OutlineVertexConsumerProvider;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

import java.util.List;

import java.util.Set;

public class CustomBlockOutlineRenderer {
    
    public static void renderGlowingDiamondOreOutlines(
        MatrixStack matrices,
        Camera camera,
        OutlineVertexConsumerProvider outlineProvider,
        World world,
        Set<BlockPos> diamondOrePositions
    ) {
        if (diamondOrePositions.isEmpty()) {
            return;
        }
        
        // Set bright cyan outline color
        outlineProvider.setColor(0, 255, 255, 255); // RGBA: Cyan with full opacity
        
        // Get camera position for relative positioning
        Vec3d cameraPos = camera.getPos();
        
        // Get block render manager
        BlockRenderManager blockRenderManager = MinecraftClient.getInstance().getBlockRenderManager();
        
        // Render each diamond ore block using the outline system
        for (BlockPos pos : diamondOrePositions) {
            BlockState state = world.getBlockState(pos);
            if (!state.isAir()) {
                
                matrices.push();
                
                // Translate to block position relative to camera
                matrices.translate(
                    pos.getX() - cameraPos.x,
                    pos.getY() - cameraPos.y,
                    pos.getZ() - cameraPos.z
                );
                
                // Use the exact same approach as block-outlines-mod: render model parts invisibly
                // This avoids z-fighting with the real blocks in the world
                renderInvisibleBlock(state, pos, matrices, outlineProvider, blockRenderManager, world);
                
                matrices.pop();
            }
        }
        
        // Draw all buffered outline vertices - this triggers the real glow post-processing
        outlineProvider.draw();
    }
    
    // Render invisible block method copied from block-outlines-mod approach
    private static void renderInvisibleBlock(
        BlockState blockState, 
        BlockPos blockPos, 
        MatrixStack matrixStack, 
        OutlineVertexConsumerProvider outlineProvider,
        BlockRenderManager blockRenderManager,
        World world
    ) {
        if (blockState.getRenderType() != BlockRenderType.MODEL) {
            return;
        }

        // Generate the block model parts using the block's render seed (like block-outlines-mod)
        List<BlockModelPart> modelParts = blockRenderManager
                .getModel(blockState)
                .getParts(Random.create(blockState.getRenderingSeed(blockPos)));

        // Use EntityTranslucent render layer - supports outlines and alpha blending
        RenderLayer renderLayer = RenderLayer.getEntityTranslucent(
            Identifier.of("minecraft", "textures/atlas/blocks.png"), 
            true
        );
        VertexConsumer vertexConsumer = outlineProvider.getBuffer(renderLayer);

        // Wrap with InvisibleVertexConsumer to make faces transparent (exact copy from block-outlines-mod)
        InvisibleVertexConsumer invisibleConsumer = new InvisibleVertexConsumer(vertexConsumer);

        // Render using model renderer directly (like block-outlines-mod)
        blockRenderManager.getModelRenderer().render(
            world,
            modelParts,
            blockState,
            blockPos,
            matrixStack,
            invisibleConsumer,
            false,
            OverlayTexture.DEFAULT_UV
        );
    }
    
    // Wrapper class that makes blocks invisible while preserving outline capability
    private static class OutlineOnlyVertexConsumerProvider implements net.minecraft.client.render.VertexConsumerProvider {
        private final OutlineVertexConsumerProvider delegate;
        
        public OutlineOnlyVertexConsumerProvider(OutlineVertexConsumerProvider delegate) {
            this.delegate = delegate;
        }
        
        @Override
        public VertexConsumer getBuffer(RenderLayer layer) {
            // For outline-compatible layers, use the outline provider
            if (layer.isOutline() || layer.getAffectedOutline().isPresent()) {
                return delegate.getBuffer(layer);
            } else {
                // For normal block rendering layers, make them invisible but still render
                // This ensures geometry exists for outline processing but is invisible
                VertexConsumer normalBuffer = delegate.getBuffer(layer);
                return new InvisibleVertexConsumer(normalBuffer);
            }
        }
    }
    
    // InvisibleVertexConsumer that makes block faces transparent (copied from block-outlines-mod)
    private static class InvisibleVertexConsumer implements VertexConsumer {
        private final VertexConsumer delegate;

        public InvisibleVertexConsumer(VertexConsumer delegate) {
            this.delegate = delegate;
        }

        @Override
        public VertexConsumer vertex(float x, float y, float z) {
            return this.delegate.vertex(x, y, z);
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            // Set alpha to 0 to make it completely transparent
            return this.delegate.color(red, green, blue, 0);
        }

        @Override
        public VertexConsumer texture(float u, float v) {
            return this.delegate.texture(u, v);
        }

        @Override
        public VertexConsumer overlay(int u, int v) {
            return this.delegate.overlay(u, v);
        }

        @Override
        public VertexConsumer light(int u, int v) {
            return this.delegate.light(u, v);
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            return this.delegate.normal(x, y, z);
        }
    }
    
    // Simpler fallback method 
    public static void renderDiamondOreOutlines(
        MatrixStack matrices,
        Camera camera,
        OutlineVertexConsumerProvider outlineProvider,
        World world,
        Set<BlockPos> diamondOrePositions
    ) {
        // Just call the main method
        renderGlowingDiamondOreOutlines(matrices, camera, outlineProvider, world, diamondOrePositions);
    }
}