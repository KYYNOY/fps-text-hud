package fpstext;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class FpsTextClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		Config.start();
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("fpstext", "main"));
		KeyMapping toggle = key("toggle", InputConstants.KEY_K, category);
		KeyMapping settings = key("settings", InputConstants.KEY_RSHIFT, category);
		KeyMapping profile = key("profile", InputConstants.UNKNOWN.getValue(), category);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggle.consumeClick()) {
				Config.ENABLED.value = !Config.ENABLED.value;
				Config.save();
			}
			while (profile.consumeClick()) {
				Config.nextProfile();
				Overlay.changed();
			}

			boolean open = false;
			while (settings.consumeClick()) open = true;
			if (open && client.gui.screen() == null) client.gui.setScreen(new SettingsScreen(null));
		});
	}

	private static KeyMapping key(String name, int code, KeyMapping.Category category) {
		return KeyMappingHelper.registerKeyMapping(new KeyMapping("key.fpstext." + name, code, category));
	}
}
