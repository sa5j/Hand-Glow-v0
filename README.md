# Held Glow (Fabric, Minecraft 26.2, client-side)

Outer rim glow / bloom around held items and the player's hand.

## Build the .jar on GitHub
1. Create a new GitHub repository.
2. Upload everything in this folder (build.gradle must be at the repo root, and don't forget the hidden `.github` folder).
3. Open the **Actions** tab -> **Build mod** -> latest run -> download the **heldglow-jar** artifact.
4. Unzip it; put `heldglow-1.0.0.jar` in `.minecraft/mods` together with Fabric API (and optionally YACL + Mod Menu for the config screen).

If the build fails, open the log: lines starting with `error:` show which `// VERIFY` call sites need renaming for 26.2.
Settings file: `config/heldglow.json`. Glow is auto-disabled while an Iris shader pack is active.
