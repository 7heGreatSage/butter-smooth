# ButterSmooth (Minecraft 1.21.11 Fabric)

A lightweight, client-side Fabric mod that makes camera movement, mouse look, and frame-to-frame motion feel significantly smoother and less choppy—especially at low or unstable FPS.

## What It Does
- **Velocity-Adaptive Mouse Smoothing**: Smooths out jagged low-FPS mouse steps using frame-time-independent exponential damping while keeping fast flicks snappy.
- **Camera Position & Step Smoothing**: Smooths micro-stutter on camera movement, stair/slab step-ups, and eye-height transitions without lagging behind teleports.
- **Low-FPS Boost & Spike Dampening**: Automatically detects low FPS (< 45 FPS) and frame-time spikes, gently increasing smoothing only when your frame rate drops.
- **Zero FPS Overhead**: Pure math and Mixin interpolation—no heavy post-processing shaders.

## Controls & Commands
- **`F9`**: Toggle ButterSmooth ON/OFF
- **`F10`**: Cycle smoothing presets (`SUBTLE`, `BALANCED`, `CINEMATIC`, `LOW_FPS_BOOST`)
- **`/buttersmooth status`**: View current FPS, smoothing state, and active preset
- **`/buttersmooth toggle`**: Toggle smoothing on or off
- **`/buttersmooth preset <name>`**: Switch preset directly

Config file is saved automatically at `.minecraft/config/buttersmooth.json`.

## How to Build the `.jar`
1. Make sure **Java 21** is installed.
2. Open a terminal in this folder and run:
   - **Windows**: `gradlew.bat build` (or `gradle build` if Gradle is installed)
   - **macOS / Linux**: `./gradlew build` (or `gradle build`)
   > Note: If the Gradle wrapper isn't generated yet, run `gradle wrapper --gradle-version 8.12` once, or open the folder directly in **IntelliJ IDEA** and run the `build` Gradle task.
3. Grab the compiled mod from `build/libs/buttersmooth-1.0.0.jar` and drop it into your `.minecraft/mods/` folder alongside **Fabric Loader 0.18.1+** and **Fabric API 0.141.7+1.21.11**.
