package com.monkey.teleport.rod;

import net.fabricmc.api.ClientModInitializer;

public class TeleportRodClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		System.out.println("[Teleport Rod] 客户端加载成功！");
	}
}