package com.firekatana;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public class FireKatanaMod implements ModInitializer {
	public static final String MOD_ID = "firekatana";
	public static Item FIRE_KATANA;

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id("fire_katana"));
		FIRE_KATANA = Registry.register(BuiltInRegistries.ITEM, key, new FireKatanaItem(
				new Item.Properties().setId(key).sword(ToolMaterial.NETHERITE, 4.0F, -2.4F).fireResistant()));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(e -> e.accept(FIRE_KATANA));

		PayloadTypeRegistry.playC2S().register(ShieldPayload.TYPE, ShieldPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(ShieldPayload.TYPE,
				(payload, context) -> FireShield.activate(context.player()));

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			FlameWave.tickAll();
			FireShield.tickAll(server);
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			FlameWave.clear();
			FireShield.clear();
		});
	}
}
