package com.diamondoutlines.renderer;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OutlineVertexConsumerProvider;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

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
                
                // Get the appropriate render layer for this block state
                RenderLayer blockLayer = RenderLayers.getBlockLayer(state);
                
                // Check if this render layer can have outlines
                if (blockLayer.getAffectedOutline().isPresent()) {
                    // Render the block using the outline vertex consumer provider
                    // This will automatically create the outline effect
                    blockRenderManager.renderBlockAsEntity(
                        state,
                        matrices,
                        outlineProvider,
                        15728880, // Full brightness
                        0 // No overlay
                    );
                }
                
                matrices.pop();
            }
        }
        
        // Draw all buffered outline vertices
        outlineProvider.draw();
    }
    
    // Simpler version that just renders solid outlines using the entity outline system
    public static void renderDiamondOreOutlines(
        MatrixStack matrices,
        Camera camera,
        OutlineVertexConsumerProvider outlineProvider,
        World world,
        Set<BlockPos> diamondOrePositions
    ) {
        if (diamondOrePositions.isEmpty()) {
            return;
        }
        
        // Set outline color - bright cyan
        outlineProvider.setColor(0, 255, 255, 255);
        
        Vec3d cameraPos = camera.getPos();
        BlockRenderManager blockRenderManager = MinecraftClient.getInstance().getBlockRenderManager();
        
        for (BlockPos pos : diamondOrePositions) {
            BlockState state = world.getBlockState(pos);
            if (!state.isAir()) {
                matrices.push();
                matrices.translate(
                    pos.getX() - cameraPos.x,
                    pos.getY() - cameraPos.y,
                    pos.getZ() - cameraPos.z
                );
                
                // Render using the outline system - this creates the actual glow effect
                blockRenderManager.renderBlockAsEntity(state, matrices, outlineProvider, 15728880, 0);
                
                matrices.pop();
            }
        }
        
        outlineProvider.draw();
    }
}