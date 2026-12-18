package com.leclowndu93150.particular;

import com.leclowndu93150.particular.particles.*;
import com.leclowndu93150.particular.particles.leaves.BigLeafParticle;
import com.leclowndu93150.particular.particles.leaves.ConiferLeafParticle;
import com.leclowndu93150.particular.particles.leaves.LeafParticle;
import com.leclowndu93150.particular.particles.leaves.SpinningLeafParticle;
import com.leclowndu93150.particular.particles.splashes.WaterSplashEmitterParticle;
import com.leclowndu93150.particular.particles.splashes.WaterSplashFoamParticle;
import com.leclowndu93150.particular.particles.splashes.WaterSplashParticle;
import com.leclowndu93150.particular.particles.splashes.WaterSplashRingParticle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.particle.BubblePopParticle;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderHudEvent;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public class NeoForgeClientEvents {

    public static void registerParticleFactories(IEventBus eventBus) {
        DependentDeferredRegister.ParticleProviders providers = DependentDeferredRegister.createParticleProviders(Constants.MOD_ID);
        providers.registerSpriteRegistration(NeoForgeParticles.OAK_LEAF, LeafParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.BIRCH_LEAF, SpinningLeafParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.SPRUCE_LEAF, ConiferLeafParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.JUNGLE_LEAF, LeafParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.ACACIA_LEAF, SpinningLeafParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.DARK_OAK_LEAF, LeafParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.AZALEA_LEAF, LeafParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.MANGROVE_LEAF, LeafParticle.Factory::new);

        providers.registerSpriteRegistration(NeoForgeParticles.WATER_RIPPLE, WaterRippleParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.ENDER_BUBBLE, EnderBubbleParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.ENDER_BUBBLE_POP, BubblePopParticle.Provider::new);
        providers.registerSpriteRegistration(NeoForgeParticles.CAVE_DUST, CaveDustParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.FIREFLY, FireflyParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.WATERFALL_SPRAY, WaterfallSprayParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.CASCADE, CascadeParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.CASCADE_MIST, CascadeMistParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.SNOW_PUFF, SnowPuffParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.SNOW_FLECK, SnowFleckParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.BREATH, BreathParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.DUST_PUFF, DustPuffParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.MOTE, MoteParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.EMBER, EmberParticle.Factory::new);

        providers.registerSpriteRegistration(NeoForgeParticles.WATER_SPLASH_EMITTER, WaterSplashEmitterParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.WATER_SPLASH, WaterSplashParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.WATER_SPLASH_FOAM, WaterSplashFoamParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.WATER_SPLASH_RING, WaterSplashRingParticle.Factory::new);
        providers.registerSpriteRegistration(NeoForgeParticles.CUBOID, CuboidParticle.Factory::new);
        providers.register(eventBus);
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(CommonClass::clientSetup);
    }

    @EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
    public static class ForgeEvents {
        private static int cascadeCleanupTicks = 0;

        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Pre event) {
            Level world = Minecraft.getInstance().level;
            CommonClass.onClientTick(world);

            if (world != null && ++cascadeCleanupTicks >= 10) {
                cascadeCleanupTicks = 0;
                CommonClass.cleanupInvalidCascades(world);
            }
        }

        @SubscribeEvent
        public static void onRenderHUD(RenderHudEvent.Post event) {
            if (FMLLoader.getCurrent().isProduction()) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null) return;

            GuiGraphicsExtractor guiGraphics = event.getGuiGraphics();
            Font font = mc.font;

            String cascadeText = "Cascades: " + CommonClass.cascades.size();
            int textWidth = font.width(cascadeText);
            int x = 10;
            int y = 10;

            guiGraphics.fill(x - 2, y - 2, x + textWidth + 2, y + font.lineHeight + 2, 0x80000000);
            guiGraphics.text(font, cascadeText, x, y, 0xFFFFFFFF);
        }

        @SubscribeEvent
        public static void onChunkLoad(ChunkEvent.Load event) {
            Level world = (Level) event.getLevel();
            CommonClass.onChunkLoad(world, event.getChunk().getPos());
        }

        @SubscribeEvent
        public static void onChunkUnload(ChunkEvent.Unload event) {
            Level world = (Level) event.getLevel();
            if (!ParticularConfig.cascades() || !world.isClientSide()) return;

            var chunkPos = event.getChunk().getPos();
            int minX = chunkPos.getMinBlockX();
            int maxX = chunkPos.getMaxBlockX();
            int minZ = chunkPos.getMinBlockZ();
            int maxZ = chunkPos.getMaxBlockZ();

            CommonClass.onChunkUnload(world, minX, maxX, minZ, maxZ);
        }

        @SubscribeEvent
        public static void onLevelUnload(LevelEvent.Unload event) {
            CommonClass.onLevelUnload((Level) event.getLevel());
        }
    }
}
