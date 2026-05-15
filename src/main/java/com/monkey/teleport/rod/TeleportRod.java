package com.monkey.teleport.rod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.world.entity.player.Player;

public class TeleportRod implements ModInitializer {
	public static final String MOD_ID = "teleport_rod";

	@Override
	public void onInitialize() {
		System.out.println("[Teleport Rod] 模组加载成功！");

		// 记录攻击者（宿怨追踪用）
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, amount, dealt, critical) -> {
			if (entity instanceof Player victim && source.getEntity() instanceof Player attacker) {
				AttackTracker.recordAttack(victim.getUUID(), attacker.getUUID());
			}
		});
	}
}