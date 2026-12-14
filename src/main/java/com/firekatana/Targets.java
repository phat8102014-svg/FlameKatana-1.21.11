package com.firekatana;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class Targets {
	/** Mọi sinh vật trong bán kính (trừ người dùng chiêu, người chơi creative/spectator). */
	static List<LivingEntity> around(ServerLevel level, Vec3 center, double radius, LivingEntity owner) {
		AABB box = new AABB(center, center).inflate(radius);
		return level.getEntitiesOfClass(LivingEntity.class, box, e -> e != owner && e.isAlive()
				&& !(e instanceof ArmorStand)
				&& !(e instanceof Player p && (p.isCreative() || p.isSpectator()))
				&& e.position().distanceTo(center) <= radius);
	}
}
