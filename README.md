# Diamond Ore Outlines

A Minecraft mod that highlights diamond ore blocks with glowing outlines using direct render pipeline injection.

## Features

- **No Fake Entities**: Uses Minecraft's built-in outline rendering system instead of spawning invisible entities
- **High Performance**: Direct integration with the WorldRenderer for optimal performance
- **Glowing Effects**: Multi-layer outlines with glow effects for diamond ore blocks
- **Both Ore Types**: Highlights both regular diamond ore and deepslate diamond ore
- **Configurable Range**: Scans up to 32 blocks around the player by default

## Usage

1. Press `O` key to toggle diamond ore outlines on/off
2. When enabled, the mod will scan for diamond ore blocks within 32 blocks of your position
3. Found diamond ore blocks will be highlighted with bright cyan glowing outlines

## Technical Details

This mod uses advanced rendering techniques:

- **WorldRenderer Mixin**: Injects custom outline rendering directly into Minecraft's main render loop
- **OutlineVertexConsumerProvider**: Leverages Minecraft's existing outline rendering infrastructure  
- **VertexRendering.drawOutline()**: Uses the same method that renders block selection outlines
- **Multi-layer Rendering**: Creates glow effects by rendering multiple outline layers

## Advantages over Entity-based Approaches

- ✅ No entity management overhead
- ✅ No fake entity ID conflicts
- ✅ Perfect integration with Minecraft's rendering pipeline
- ✅ Uses optimized outline rendering system
- ✅ Supports all block shapes automatically
- ✅ Lower memory usage and better performance

## Requirements

- Minecraft 1.21.5
- Fabric Loader 0.16.0+
- Fabric API

## Installation

1. Download the mod JAR file
2. Place it in your `mods` folder
3. Launch Minecraft with Fabric

## Building from Source

```bash
./gradlew build
```

The built mod JAR will be in `build/libs/`.