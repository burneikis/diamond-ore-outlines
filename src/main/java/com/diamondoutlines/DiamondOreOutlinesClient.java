package com.diamondoutlines;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class DiamondOreOutlinesClient implements ClientModInitializer {
    
    public static final String MOD_ID = "diamond-ore-outlines";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    
    private static DiamondOreOutlinesClient instance;
    
    // Configuration
    private boolean enabled = false;
    private int scanRadius = 32; // Blocks to scan around player
    private int scanRate = 20; // Ticks between scans (20 = 1 second)
    
    // State tracking
    private int tickCounter = 0;
    private final Set<BlockPos> diamondOrePositions = ConcurrentHashMap.newKeySet();
    private final Set<BlockPos> previousPositions = new HashSet<>();
    
    // Keybinding
    private static KeyBinding toggleOutlinesKey;
    
    @Override
    public void onInitializeClient() {
        instance = this;
        
        // Register keybinding
        toggleOutlinesKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.diamond-ore-outlines.toggle",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_O,
            "category.diamond-ore-outlines.general"
        ));
        
        // Register client tick event
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Handle keybinding
            while (toggleOutlinesKey.wasPressed()) {
                toggleOutlines(client);
            }
            
            // Perform periodic scans if enabled
            if (enabled && client.player != null && client.world != null) {
                tickCounter++;
                if (tickCounter % scanRate == 0) {
                    scanForDiamondOre(client);
                    tickCounter = 0; // Reset counter to prevent overflow
                }
            }
        });
        
        LOGGER.info("Diamond Ore Outlines client initialized!");
    }
    
    private void toggleOutlines(MinecraftClient client) {
        enabled = !enabled;
        
        if (!enabled) {
            // Clear all tracked positions when disabled
            diamondOrePositions.clear();
            previousPositions.clear();
        } else {
            // Immediate scan when enabled
            scanForDiamondOre(client);
        }
        
        // Send feedback to player
        if (client.player != null) {
            String status = enabled ? "enabled" : "disabled";
            client.player.sendMessage(
                Text.literal("Diamond Ore Outlines " + status), 
                false
            );
        }
        
        LOGGER.info("Diamond Ore Outlines {}", enabled ? "enabled" : "disabled");
    }
    
    private void scanForDiamondOre(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            return;
        }
        
        ClientWorld world = client.world;
        BlockPos playerPos = client.player.getBlockPos();
        Set<BlockPos> currentPositions = new HashSet<>();
        
        // Scan in a cube around the player
        for (int x = -scanRadius; x <= scanRadius; x++) {
            for (int y = -scanRadius; y <= scanRadius; y++) {
                for (int z = -scanRadius; z <= scanRadius; z++) {
                    BlockPos pos = playerPos.add(x, y, z);
                    
                    // Check if this position has diamond ore
                    BlockState blockState = world.getBlockState(pos);
                    if (blockState.isOf(Blocks.DIAMOND_ORE) || blockState.isOf(Blocks.DEEPSLATE_DIAMOND_ORE)) {
                        currentPositions.add(pos.toImmutable());
                    }
                }
            }
        }
        
        // Update tracked positions
        synchronized (diamondOrePositions) {
            diamondOrePositions.clear();
            diamondOrePositions.addAll(currentPositions);
        }
        
        // Log changes for debugging
        if (!currentPositions.equals(previousPositions)) {
            int found = currentPositions.size();
            if (found > 0) {
                LOGGER.debug("Found {} diamond ore block(s) within {} blocks", found, scanRadius);
            }
            previousPositions.clear();
            previousPositions.addAll(currentPositions);
        }
    }
    
    // Public getters for mixin access
    public static DiamondOreOutlinesClient getInstance() {
        return instance;
    }
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public Set<BlockPos> getDiamondOrePositions() {
        return new HashSet<>(diamondOrePositions);
    }
    
    // Configuration getters/setters
    public int getScanRadius() {
        return scanRadius;
    }
    
    public void setScanRadius(int radius) {
        this.scanRadius = Math.max(8, Math.min(64, radius));
    }
    
    public int getScanRate() {
        return scanRate;
    }
    
    public void setScanRate(int rate) {
        this.scanRate = Math.max(5, Math.min(100, rate));
    }
}