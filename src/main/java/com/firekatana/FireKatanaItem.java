package com.firekatana;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class FireKatanaItem extends Item {
	private static final int SKILL_COOLDOWN = 200; // 10 giây

	public FireKatanaItem(Properties properties) {
		super(properties);
	}

	/** Chuột phải: Hơi Thở Của Lửa. */
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player.getCooldowns().isOnCooldown(stack)) {
			return InteractionResult.FAIL;
		}
		if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
			FlameWave.start(serverLevel, serverPlayer);
			player.getCooldowns().addCooldown(stack, SKILL_COOLDOWN);
			player.swing(hand, true);
		}
		return InteractionResult.SUCCESS;
	}

	/** Đánh thường: chém lửa. Hồi đòn giống kiếm netherite. */
	@Override
	public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		target.igniteForSeconds(4.0F);
		if (target.level() instanceof ServerLevel level) {
			double y = target.getY() + target.getBbHeight() * 0.5;
			level.sendParticles(ParticleTypes.FLAME, target.getX(), y, target.getZ(), 30, 0.3, 0.4, 0.3, 0.08);
			level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), y, target.getZ(), 1, 0, 0, 0, 0);
			level.playSound(null, target.getX(), y, target.getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.6F, 1.4F);
		}
	}
}
