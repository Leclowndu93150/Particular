# Particular Reforged 1.21.1

## 1.6.3

- **Ember blocks.** Blocks in `advancedSettings.emberSettings.emberBlocks` that face sideways, like furnaces, bloomeries and ovens from other mods, now spit their embers out of the front like a vanilla furnace instead of out of the top ([#66](https://github.com/Leclowndu93150/Particular/issues/66)).
- **Fix.** Tumbling bushes only pick up plants now. Blocks from other mods that are not plants could get picked up and roll around as a tumbling bush ([#65](https://github.com/Leclowndu93150/Particular/issues/65)).
- **Rainbows with shaders.** Rainbows are now hidden while a shader pack is on, since shader packs handle the sky themselves and some draw their own rainbow. Turn on `advancedSettings.rainbowSettings.rainbowsWithShaders` to show them anyway. They now come through bright and colorful with packs like Complementary and BSL, but packs like Photon and Bliss still hide them.
- **Removed.** The chat message listing the effects added in 1.6.0 no longer shows up when you join a world, and its `updateNotice` option is gone.
