package com.firekatana.client;

import com.firekatana.FireKatanaMod;
import com.firekatana.ShieldPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class FireKatanaClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(FireKatanaMod.id("main"));
		KeyMapping shield = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.firekatana.shield", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (shield.consumeClick()) {
				if (client.player != null) ClientPlayNetworking.send(new ShieldPayload());
			}
		});
	}
}
