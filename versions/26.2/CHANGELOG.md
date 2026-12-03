# Particular Reforged 26.2

## 1.6.2

- **Temperature mods.** With Cold Sweat or Tough As Nails installed, cold breath follows that mod's temperature where the player or mob is, instead of only checking whether the biome is cold enough to snow ([#68](https://github.com/Leclowndu93150/Particular/issues/68)).
- **Ember blocks.** New `advancedSettings.emberSettings.emberBlocks` list makes more blocks give off campfire embers. It accepts block ids and `#tags`, and blocks with a lit state only give off embers while lit ([#66](https://github.com/Leclowndu93150/Particular/issues/66)).
- **Fix.** Rainbows now show up properly with shader packs instead of rendering dark or not at all. With a shader pack active they go through the textured sky layer that packs keep for custom skyboxes, and their light is added to the sky instead of blended over it.
