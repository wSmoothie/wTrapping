//? if fabric {
package com.wtrapping.fabric;

import com.wtrapping.client.WTrapping;
import net.fabricmc.api.ClientModInitializer;

public final class WTrappingFabric implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		WTrapping.init();
	}
}
//?}
