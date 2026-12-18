package com.leclowndu93150.particular.mixin;

import com.leclowndu93150.particular.ParticularConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BubbleColumnUpParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BubbleColumnUpParticle.class)
public abstract class InjectBubbleColumnUpParticle extends SingleQuadParticle
{
	@Shadow @Final private float popChance;

	protected InjectBubbleColumnUpParticle(ClientLevel clientWorld, double d, double e, double f, TextureAtlasSprite sprite)
	{
		super(clientWorld, d, e, f, sprite);
	}

	@Inject(
		method = "tick",
		at = @At("TAIL"))
	private void releaseBubbles(CallbackInfo ci)
	{
		if (!ParticularConfig.poppingBubbles() || popChance > 0f) { return; }

		if (this.removed)
		{
			Particle bubble = Minecraft.getInstance().particleEngine.createParticle(ParticleTypes.BUBBLE_POP, x, y, z, 0, 0, 0);
			if (bubble != null)
			{
				((AccessorBillboardParticle) bubble).setQuadSize(this.quadSize * 2f);
			}
		}
	}
}