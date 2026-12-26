//? if fabric {
package com.wtrapping.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.wtrapping.client.TrappingSettingsPage;
import com.wtrapping.client.WaypointsSupport;

public final class ModMenuEntry implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return WaypointsSupport.active() ? TrappingSettingsPage::screen : parent -> null;
	}
}
//?}
