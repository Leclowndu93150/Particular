package com.leclowndu93150.particular;

import com.leclowndu93150.particular.api.ParticularApi;
import com.leclowndu93150.particular.mixin.AccessorBiome;
import com.leclowndu93150.particular.utils.CascadeCache;
import com.leclowndu93150.particular.utils.CascadeData;
import com.leclowndu93150.particular.utils.CustomFireflySupport;
import com.leclowndu93150.particular.utils.CustomFluidSupport;
import com.leclowndu93150.particular.particles.TumbleweedParticle;
import com.leclowndu93150.particular.utils.ColdBreath;
import com.leclowndu93150.particular.utils.FootstepDust;
import com.leclowndu93150.particular.utils.Rainbow;
import com.leclowndu93150.particular.utils.ScreenShake;
import com.leclowndu93150.particular.utils.Tumbleweeds;
import com.leclowndu93150.particular.utils.WetDrips;
import com.leclowndu93150.baguettelib.util.BlockColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

public class CommonClass {
    private static final int LEAF_SNOW_MAX_CANOPY_DEPTH = 12;
    public static Identifier currentDimension;
    public static ConcurrentHashMap<BlockPos, CascadeData> cascades = new ConcurrentHashMap<>();
    private static float fireflyFrequency = 1f;
    private static Map<Block, LeafData> leavesData = new HashMap<>();

    public static void init() {
        Constants.LOG.info("I am quite particular about the effects I choose to add :3");
    }

    public static void clientSetup() {
//        leavesData.put(Blocks.OAK_LEAVES, new LeafData(Particles.OAK_LEAF()));
//        leavesData.put(Blocks.BIRCH_LEAVES, new LeafData(Particles.BIRCH_LEAF(), new Color(FoliageColor.FOLIAGE_BIRCH)));
//        leavesData.put(Blocks.SPRUCE_LEAVES, new LeafData(Particles.SPRUCE_LEAF(), new Color(FoliageColor.FOLIAGE_EVERGREEN)));
//        leavesData.put(Blocks.JUNGLE_LEAVES, new LeafData(Particles.JUNGLE_LEAF()));
//        leavesData.put(Blocks.ACACIA_LEAVES, new LeafData(Particles.ACACIA_LEAF()));
//        leavesData.put(Blocks.DARK_OAK_LEAVES, new LeafData(Particles.DARK_OAK_LEAF()));
//        leavesData.put(Blocks.AZALEA_LEAVES, new LeafData(Particles.AZALEA_LEAF(), Color.white));
//        leavesData.put(Blocks.FLOWERING_AZALEA_LEAVES, new LeafData(Particles.AZALEA_LEAF(), Color.white));
//        leavesData.put(Blocks.MANGROVE_LEAVES, new LeafData(Particles.MANGROVE_LEAF()));
//        leavesData.put(Blocks.CHERRY_LEAVES, new LeafData(null));

        for (Block block : BuiltInRegistries.BLOCK) {
            Identifier id = BuiltInRegistries.BLOCK.getKey(block);

            if (leavesData.containsKey(block)) {
                continue;
            }

            boolean isLeafBlock = block instanceof LeavesBlock ||
                    id.getPath().contains("leaves") ||
                    id.getPath().contains("leaf");

            if (isLeafBlock) {
                ParticleOptions particle = Particles.OAK_LEAF();

                if (id.getPath().contains("spruce") || id.getPath().contains("pine") ||
                        id.getPath().contains("fir") || id.getPath().contains("conifer")) {
                    particle = Particles.SPRUCE_LEAF();
                } else if (id.getPath().contains("birch")) {
                    particle = Particles.BIRCH_LEAF();
                } else if (id.getPath().contains("jungle")) {
                    particle = Particles.JUNGLE_LEAF();
                } else if (id.getPath().contains("acacia")) {
                    particle = Particles.ACACIA_LEAF();
                } else if (id.getPath().contains("dark_oak")) {
                    particle = Particles.DARK_OAK_LEAF();
                } else if (id.getPath().contains("mangrove")) {
                    particle = Particles.MANGROVE_LEAF();
                }

                LeafData leafData = new LeafData(particle);
                leavesData.put(block, leafData);
            }
        }
    }

    public static Color extractLeafColor(Level world, BlockPos pos, Block block) {
        BlockState state = block.defaultBlockState();
        try {
            if (world.getBlockState(pos).getBlock() == block) {
                state = world.getBlockState(pos);
            }
            double[] colorValues = BlockColorUtil.getBlockTextureColor(state, world, pos);
            return BlockColorUtil.getColorFromValues(colorValues);
        } catch (Exception e) {
            Constants.LOG.error("Failed to extract leaf color", e);
            return new Color(BiomeColors.getAverageFoliageColor((BlockAndTintGetter) world, pos));
        }
    }

    public static void registerLeafData(Block block, LeafData leafData) {
        leavesData.put(block, leafData);
    }

    public static void registerLeafData(Identifier id, LeafData leafData) {
        BuiltInRegistries.BLOCK.getOptional(id).ifPresent(block -> leavesData.put(block, leafData));
    }

    public static LeafData getLeafData(Block block) {
        return leavesData.getOrDefault(block, new LeafData(Particles.OAK_LEAF()));
    }

    public static class LeafData {
        private final ParticleOptions particle;
        private final BiFunction<Level, BlockPos, Color> colorBiFunc;

        public LeafData(ParticleOptions particle, BiFunction<Level, BlockPos, Color> colorBiFunc) {
            this.particle = particle;
            this.colorBiFunc = colorBiFunc;
        }

        public LeafData(ParticleOptions particle, Color color) {
            this(particle, (world, pos) -> color);
        }

        public LeafData(ParticleOptions particle) {
            this(particle, (world, pos) -> {
                Block block = world.getBlockState(pos).getBlock();
                return extractLeafColor(world, pos, block);
            });
        }

        public ParticleOptions getParticle() {
            return particle;
        }

        public Color getColor(Level world, BlockPos pos) {
            return colorBiFunc.apply(world, pos);
        }
    }

    private static boolean hasSnowToShed(Level world, BlockPos pos) {
        BlockPos.MutableBlockPos cursor = pos.mutable();
        for (int i = 0; i < LEAF_SNOW_MAX_CANOPY_DEPTH; i++) {
            cursor.move(Direction.UP);
            BlockState state = world.getBlockState(cursor);
            if (state.getBlock() instanceof LeavesBlock) continue;
            if (state.is(BlockTags.SNOW)) return true;

            return world.isRaining()
                    && world.getBiome(cursor).value().coldEnoughToSnow(cursor, world.getSeaLevel())
                    && world.getHeight(Heightmap.Types.MOTION_BLOCKING, cursor.getX(), cursor.getZ()) <= cursor.getY();
        }
        return false;
    }

    public static void shedLeafSnow(Level world, BlockPos pos, RandomSource random) {
        if (!ParticularConfig.leafSnow()) return;

        int chance = ParticularConfig.COMMON.leafSnowSpawnChance.get();
        if (world.isRaining()) {
            chance = Math.max(1, chance / 2);
        }
        if (random.nextInt(chance) != 0) return;

        if (!hasSnowToShed(world, pos)) return;

        BlockPos below = pos.below();
        if (Block.isFaceFull(world.getBlockState(below).getCollisionShape(world, below), Direction.UP)) return;

        double x = pos.getX() + 0.2 + random.nextDouble() * 0.6;
        double y = pos.getY() - 0.1;
        double z = pos.getZ() + 0.2 + random.nextDouble() * 0.6;
        world.addParticle(Particles.SNOW_PUFF(), x, y, z, random.nextDouble() * 0.02 - 0.01, -0.02, random.nextDouble() * 0.02 - 0.01);

        int flecks = 2 + random.nextInt(4);
        for (int i = 0; i < flecks; i++) {
            world.addParticle(Particles.SNOW_FLECK(),
                    x + random.nextDouble() * 0.6 - 0.3,
                    y - random.nextDouble() * 0.2,
                    z + random.nextDouble() * 0.6 - 0.3,
                    random.nextDouble() * 0.04 - 0.02,
                    -0.01 - random.nextDouble() * 0.04,
                    random.nextDouble() * 0.04 - 0.02);
        }
    }

    public static boolean isCascadeLocation(Level world, BlockPos pos) {
        FluidState state = world.getFluidState(pos);
        FluidState above = world.getFluidState(pos.above());
        FluidState below = world.getFluidState(pos.below());

        if (state.isSourceOfType(Fluids.WATER) && above.is(Fluids.WATER) && !above.isSource() && below.isSourceOfType(Fluids.WATER)) {
            return ParticularApi.allowsCascade(world, pos);
        }
        Fluid sourceForAbove = CustomFluidSupport.sourceFor(above);
        return sourceForAbove != null && !above.isSource() && state.isSourceOfType(sourceForAbove) && below.isSourceOfType(sourceForAbove) && ParticularApi.allowsCascade(world, pos);
    }

    public static int cascadeStrength(Level world, BlockPos pos) {
        FluidState state = world.getFluidState(pos);
        int strength = 0;
        if (world.getFluidState(pos.north()).is(state.getType())) { ++strength; }
        if (world.getFluidState(pos.east()).is(state.getType())) { ++strength; }
        if (world.getFluidState(pos.south()).is(state.getType())) { ++strength; }
        if (world.getFluidState(pos.west()).is(state.getType())) { ++strength; }
        return strength;
    }

    public static int cascadeFallHeight(Level world, BlockPos pos) {
        BlockPos.MutableBlockPos cursor = pos.mutable();
        int maxFallHeight = ParticularConfig.COMMON.cascadeMaxFallHeight.get();
        int fallHeight = 0;
        while (fallHeight < maxFallHeight) {
            cursor.move(Direction.UP);
            FluidState fluid = world.getFluidState(cursor);
            if (fluid.isEmpty() || fluid.isSource()) {
                break;
            }
            fallHeight++;
        }
        return fallHeight;
    }

    public static float cascadeIntensity(int fallHeight) {
        if (!ParticularConfig.COMMON.cascadeHeightScaling.get()) {
            return 1f;
        }

        float minIntensity = ParticularConfig.COMMON.cascadeMinIntensity.get().floatValue();
        float maxIntensity = ParticularConfig.COMMON.cascadeMaxIntensity.get().floatValue();
        int maxFallHeight = ParticularConfig.COMMON.cascadeMaxFallHeight.get();
        if (maxFallHeight <= 1) {
            return maxIntensity;
        }

        float progress = Math.clamp((fallHeight - 1) / (float) (maxFallHeight - 1), 0f, 1f);
        return Mth.lerp(progress, minIntensity, maxIntensity);
    }

    public static void updateCascade(Level world, BlockPos pos, FluidState state) {
        BlockPos immutablePos = pos.immutable();
        if (cascades.containsKey(immutablePos)) {
            return;
        }

        if (!isCascadeLocation(world, immutablePos)) {
            return;
        }

        int strength = cascadeStrength(world, immutablePos);
        if (strength == 0) {
            return;
        }

        boolean isEncased = !world.getBlockState(pos.above().north()).isAir() &&
                !world.getBlockState(pos.above().east()).isAir() &&
                !world.getBlockState(pos.above().south()).isAir() &&
                !world.getBlockState(pos.above().west()).isAir();

        if (!isEncased) {
            cascades.put(immutablePos, new CascadeData(strength, cascadeFallHeight(world, immutablePos), world.getGameTime() - 101));
            CascadeCache.add(world, immutablePos, strength);
        }
    }

    public static void spawnBubble(ParticleOptions particle, Level world, BlockPos pos) {
        double x = pos.getX() + 0.25d + world.getRandom().nextDouble() * 0.5d;
        double y = pos.getY() + 0.25d + world.getRandom().nextDouble() * 0.5d;
        double z = pos.getZ() + 0.25d + world.getRandom().nextDouble() * 0.5d;

        world.addParticle(particle, x, y, z, 0, 0, 0);
    }

    private static void spawnFireflyParticle(Level world, BlockPos pos, net.minecraft.core.Holder<Biome> biomeHolder, RandomSource random) {
        int rgb = CustomFireflySupport.resolveColor(biomeHolder, random, -1);
        double r, g, b;
        if (rgb < 0) {
            r = 2.0; g = 2.0; b = 2.0;
        } else {
            r = ((rgb >> 16) & 0xFF) / 255.0;
            g = ((rgb >> 8) & 0xFF) / 255.0;
            b = (rgb & 0xFF) / 255.0;
        }
        world.addParticle(Particles.FIREFLY(), pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f, r, g, b);
    }

    public static void spawnFirefly(Level world, BlockPos pos, RandomSource random) {
        if (random.nextDouble() > fireflyFrequency) {
            return;
        }

        var biomeHolder = world.getBiome(pos);
        Biome biome = biomeHolder.value();
        float downfall = ((AccessorBiome)(Object) biome).getWeather().downfall();
        if ((!world.isRaining() || ParticularConfig.COMMON.fireflyCanSpawnInRain.get()) &&
                random.nextInt(30 - (int)(10 * downfall)) == 0) {
            long timeOfDay = world.getOverworldClockTime() % 24000;
            if (timeOfDay < ParticularConfig.COMMON.fireflyStartTime.get() || timeOfDay > ParticularConfig.COMMON.fireflyEndTime.get()) {
                return;
            }
            if (CustomFireflySupport.isFireflyBiome(biomeHolder)) {
                spawnFireflyParticle(world, pos, biomeHolder, random);
                return;
            }
            float temp = biome.getBaseTemperature();
            if (temp >= ParticularConfig.COMMON.fireflyMinTemp.get() &&
                    temp <= ParticularConfig.COMMON.fireflyMaxTemp.get()) {
                spawnFireflyParticle(world, pos, biomeHolder, random);
            }
        }
    }

    public static void spawnDoubleBubbles(ParticleOptions particle, Level world, BlockPos pos, BlockState state) {
        ChestType chestType = state.getValue(BlockStateProperties.CHEST_TYPE);

        int xLen = 0;
        int zLen = 0;
        int xOffset = 0;
        int zOffset = 0;

        switch (state.getValue(BlockStateProperties.HORIZONTAL_FACING)) {
            case NORTH -> {
                xLen = 1;
                if (chestType == ChestType.RIGHT) {
                    xOffset = -1;
                }
            }
            case SOUTH -> {
                xLen = 1;
                if (chestType == ChestType.LEFT) {
                    xOffset = -1;
                }
            }
            case EAST -> {
                zLen = 1;
                if (chestType == ChestType.RIGHT) {
                    zOffset = -1;
                }
            }
            case WEST -> {
                zLen = 1;
                if (chestType == ChestType.LEFT) {
                    zOffset = -1;
                }
            }
        }

        for (int i = 0; i < 2; ++i) {
            double x = pos.getX() + 0.25d + world.getRandom().nextDouble() * (0.5d + xLen) + xOffset;
            double y = pos.getY() + 0.25d + world.getRandom().nextDouble() * 0.5d;
            double z = pos.getZ() + 0.25d + world.getRandom().nextDouble() * (0.5d + zLen) + zOffset;

            world.addParticle(particle, x, y, z, 0, 0, 0);
        }
    }

    public static void spawnChestBubbles(ParticleOptions particle, Level world, BlockPos pos) {
        for (int i = 0; i < 10; ++i) {
            spawnBubble(particle, world, pos);
        }
    }

    public static void spawnDoubleChestBubbles(ParticleOptions particle, Level world, BlockPos pos, BlockState state) {
        ChestType chestType = state.getValue(BlockStateProperties.CHEST_TYPE);

        int xLen = 0;
        int zLen = 0;
        int xOffset = 0;
        int zOffset = 0;

        switch (state.getValue(BlockStateProperties.HORIZONTAL_FACING)) {
            case NORTH -> {
                xLen = 1;
                if (chestType == ChestType.RIGHT) {
                    xOffset = -1;
                }
            }
            case SOUTH -> {
                xLen = 1;
                if (chestType == ChestType.LEFT) {
                    xOffset = -1;
                }
            }
            case EAST -> {
                zLen = 1;
                if (chestType == ChestType.RIGHT) {
                    zOffset = -1;
                }
            }
            case WEST -> {
                zLen = 1;
                if (chestType == ChestType.LEFT) {
                    zOffset = -1;
                }
            }
        }

        for (int i = 0; i < 20; ++i) {
            double x = pos.getX() + 0.25d + world.getRandom().nextDouble() * (0.5d + xLen) + xOffset;
            double y = pos.getY() + 0.25d + world.getRandom().nextDouble() * 0.5d;
            double z = pos.getZ() + 0.25d + world.getRandom().nextDouble() * (0.5d + zLen) + zOffset;

            world.addParticle(particle, x, y, z, 0, 0, 0);
        }
    }

    public static void onClientTick(Level world) {
        if (world == null) return;

        ScreenShake.tick();
        if (world instanceof ClientLevel clientLevel) {
            ColdBreath.tick(clientLevel);
            WetDrips.tick(clientLevel);
            FootstepDust.tick(clientLevel);
            Tumbleweeds.tick(clientLevel);
            Rainbow.tick(clientLevel);
        }

        RandomSource random = world.getRandom();

        if (world.getOverworldClockTime() % 24000 == ParticularConfig.COMMON.fireflyStartTime.get()) {
            var dailyRandomList = ParticularConfig.COMMON.fireflyDailyRandom.get();
            fireflyFrequency = dailyRandomList.get(random.nextInt(dailyRandomList.size())).floatValue();
        }

        if (!ParticularConfig.cascades()) return;

        Minecraft mc = Minecraft.getInstance();
        if (Minecraft.getInstance().player == null || mc.isPaused()) return;
        int renderDistance = mc.options.renderDistance().get();
        BlockPos playerPos = mc.player.blockPosition();
        long currentTime = world.getGameTime();
        List<BlockPos> expired = new ArrayList<>();
        float foamDensity = ParticularConfig.COMMON.cascadeFoamDensity.get().floatValue();
        float puffSize = ParticularConfig.COMMON.cascadePuffSize.get().floatValue();
        boolean mistEnabled = ParticularConfig.COMMON.cascadeMist.get();
        float mistDensity = ParticularConfig.COMMON.cascadeMistDensity.get().floatValue();

        cascades.entrySet().removeIf(entry -> {
            BlockPos pos = entry.getKey();
            CascadeData cascadeData = entry.getValue();

            int chunkDistance = Math.max(
                    Math.abs((pos.getX() >> 4) - (playerPos.getX() >> 4)),
                    Math.abs((pos.getZ() >> 4) - (playerPos.getZ() >> 4))
            );

            if (chunkDistance > renderDistance + 2) {
                return true;
            }

            if (currentTime - cascadeData.createdTime > 100) {
                expired.add(pos);
                return true;
            }

            if (!isCascadeLocation(world, pos)) {
                CascadeCache.remove(world, pos);
                return true;
            }

            Fluid hereType = world.getFluidState(pos).getType();
            float height = world.getFluidState(pos.above()).getOwnHeight();
            float intensity = cascadeIntensity(cascadeData.fallHeight);
            int particles = Math.max(1, Math.round((2 + cascadeData.strength) * 2 * intensity * foamDensity));
            for (int i = 0; i < particles; i++) {
                double x = pos.getX();
                double y = (double) pos.getY() + random.nextDouble() * height + 1;
                double z = pos.getZ();
                int side = random.nextInt(4);

                if (side == 0 && world.getFluidState(pos.north()).is(hereType)) {
                    x += random.nextDouble();
                    z += 0.5 + (random.nextDouble() * 0.25 - 0.5) * 1.5;
                } else if (side == 1 && world.getFluidState(pos.east()).is(hereType)) {
                    x += 0.5 + (0.25 + random.nextDouble() * 0.25) * 1.5;
                    z += random.nextDouble();
                } else if (side == 2 && world.getFluidState(pos.south()).is(hereType)) {
                    x += random.nextDouble();
                    z += 0.5 + (0.25 + random.nextDouble() * 0.25) * 1.5;
                } else if (world.getFluidState(pos.west()).is(hereType)) {
                    x += 0.5 + (random.nextDouble() * 0.25 - 0.5) * 1.5;
                    z += random.nextDouble();
                } else if (random.nextBoolean()) {
                    x += random.nextDouble();
                    z += random.nextIntBetweenInclusive(0, 1);
                } else {
                    x += random.nextIntBetweenInclusive(0, 1);
                    z += random.nextDouble();
                }

                double outX = x - (pos.getX() + 0.5);
                double outZ = z - (pos.getZ() + 0.5);
                double length = Math.max(0.001, Math.sqrt(outX * outX + outZ * outZ));

                var cascade = mc.particleEngine.createParticle(Particles.CASCADE(), x, y, z, 0, 0, 0);
                if (cascade != null) {
                    float size = Math.max(0.75f, cascadeData.strength / 4f * height);
                    cascade.scale((1f - (1f - size) / 2f) * (0.8f + 0.2f * intensity) * puffSize);
                    double burst = (0.02 + random.nextDouble() * 0.07) * intensity;
                    cascade.setParticleSpeed(
                            outX / length * burst + random.nextDouble() * 0.04 - 0.02,
                            (0.02 + random.nextDouble() * 0.08) * intensity,
                            outZ / length * burst + random.nextDouble() * 0.04 - 0.02);
                }

                if (i == 0 && mistEnabled && random.nextFloat() < 0.5f * intensity * mistDensity) {
                    double speed = (0.02 + random.nextDouble() * 0.03) * intensity;
                    world.addParticle(Particles.CASCADE_MIST(), x, y, z, outX / length * speed, 0.01 + random.nextDouble() * 0.03, outZ / length * speed);
                }
            }

            return false;
        });

        for (BlockPos pos : expired) {
            updateCascade(world, pos, world.getFluidState(pos));
            CascadeData refreshed = cascades.get(pos);
            if (refreshed == null) {
                CascadeCache.remove(world, pos);
            } else {
                cascades.put(pos, new CascadeData(refreshed.strength, refreshed.fallHeight, currentTime));
            }
        }
    }

    public static void onChunkLoad(Level world, ChunkPos chunk) {
        if (!ParticularConfig.cascades() || !world.isClientSide()) return;

        Identifier newDimension = world.dimension().identifier();
        if (currentDimension != null && !newDimension.equals(currentDimension)) {
            Constants.LOG.debug("Dimension changed from {} to {}, clearing cascades", currentDimension, newDimension);
            cascades.clear();
            CascadeCache.onDimensionChange(world);
        } else {
            CascadeCache.init(world);
        }
        currentDimension = newDimension;

        CascadeCache.getChunk(world, chunk).forEach((pos, strength) -> {
            if (cascades.containsKey(pos)) return;
            updateCascade(world, pos, world.getFluidState(pos));
            if (!cascades.containsKey(pos)) {
                CascadeCache.remove(world, pos);
            }
        });
    }

    public static void onChunkUnload(Level world, int minX, int maxX, int minZ, int maxZ) {
        if (!ParticularConfig.cascades() || !world.isClientSide()) return;

        cascades.entrySet().removeIf(entry -> {
            BlockPos pos = entry.getKey();
            return pos.getX() >= minX && pos.getX() <= maxX &&
                    pos.getZ() >= minZ && pos.getZ() <= maxZ;
        });
    }

    public static void onLevelUnload(Level world) {
        if (world.isClientSide()) {
            cascades.clear();
            CascadeCache.onLevelUnload();
            ScreenShake.clear();
            TumbleweedParticle.reset();
            Rainbow.clear();
            WetDrips.clear();
        }
    }

    public static void cleanupInvalidCascades(Level world) {
        if (!ParticularConfig.cascades()) {
            cascades.clear();
            return;
        }

        long currentTime = world.getGameTime();

        cascades.entrySet().removeIf(entry -> {
            BlockPos pos = entry.getKey();

            if (!world.hasChunkAt(pos)) {
                return true;
            }

            boolean isValid = isCascadeLocation(world, pos);

            if (!isValid) {
                CascadeCache.remove(world, pos);
            }
            return !isValid;
        });
    }
}
