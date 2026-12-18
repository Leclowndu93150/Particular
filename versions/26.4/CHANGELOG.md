# Particular Reforged 26.4

## 1.6.3

- **Minecraft 26.4 and 26.4.1.** Particular Reforged is now available for Minecraft 26.4 and 26.4.1.
- **Popping bubbles.** Minecraft 26.4 now pops the bubbles of bubble columns on its own, so Particular no longer adds a second pop to them. Bubbles from chests, barrels and ender chests still pop like before.
- **Ember blocks.** Blocks in `advancedSettings.emberSettings.emberBlocks` that face sideways, like furnaces, bloomeries and ovens from other mods, now spit their embers out of the front like a vanilla furnace instead of out of the top ([#66](https://github.com/Leclowndu93150/Particular/issues/66)).
- **Fix.** Tumbling bushes take the look of the plant they spawn on again, such as grass, dry grass, ferns, flowers and dead bushes. They used to pick up leaves, vines and blocks from other mods that are not plants instead, which then rolled around as a tumbling bush ([#65](https://github.com/Leclowndu93150/Particular/issues/65)).
- **Rainbows with shaders.** Rainbows are now hidden while a shader pack is on, since shader packs handle the sky themselves and some draw their own rainbow. Turn on `advancedSettings.rainbowSettings.rainbowsWithShaders` to show them anyway. They now come through bright and colorful with packs like Complementary and BSL, but packs like Photon and Bliss still hide them.
- **Removed.** The chat message listing the effects added in 1.6.0 no longer shows up when you join a world, and its `updateNotice` option is gone.
