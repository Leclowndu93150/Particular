package com.leclowndu93150.particular.mixin;

import com.leclowndu93150.particular.CommonClass;
import com.leclowndu93150.particular.ParticularConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BubbleColumnUpParticleOptions;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChestBlock.class)
public class InjectChestBlock
{
	@Inject(
		method = "useWithoutItem",
		at = @At("HEAD"))
	private void releaseBubbles(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir)
	{
		if (!ParticularConfig.chestBubbles()) { return; }
		if (!state.getValue(BlockStateProperties.WATERLOGGED))
		{
			return;
		}

		if (state.getValue(BlockStateProperties.CHEST_TYPE) == ChestType.SINGLE)
		{
			CommonClass.spawnChestBubbles(new BubbleColumnUpParticleOptions(0.0F), world, pos);
		}
		else
		{
			CommonClass.spawnDoubleChestBubbles(new BubbleColumnUpParticleOptions(0.0F), world, pos, state);
		}
	}
}