# Particular Reforged 1.21.1

## 1.6.2

- **Temperature mods.** With Cold Sweat, Tough As Nails or TerraFirmaCraft installed, cold breath follows that mod's temperature where the player or mob is, instead of only checking whether the biome is cold enough to snow ([#68](https://github.com/Leclowndu93150/Particular/issues/68)).
- **Ember blocks.** New `advancedSettings.emberSettings.emberBlocks` list makes more blocks give off campfire embers. It accepts block ids and `#tags`, and blocks with a lit state only give off embers while lit ([#66](https://github.com/Leclowndu93150/Particular/issues/66)).
- **Fix.** Rainbows now show up properly with shader packs instead of rendering dark or not at all. With a shader pack active they go through the textured sky layer that packs keep for custom skyboxes, and their light is added to the sky instead of blended over it.
- **Fix.** Rainbows now work in TerraFirmaCraft worlds. TerraFirmaCraft draws its own sky, so the rainbow was never drawn, and it reports no precipitation as soon as rain stops, so it was never triggered either. The rainbow is now drawn after TerraFirmaCraft's sky, sits opposite TerraFirmaCraft's real sun position, and uses its rain-or-snow temperature check.
