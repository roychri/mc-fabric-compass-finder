package name.giacomofurlan.compassfinder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import name.giacomofurlan.compassfinder.components.CompassFinderComponentTypes;
import net.fabricmc.api.ModInitializer;

public class CompassFinder implements ModInitializer {
	public static final String MOD_ID = "gf-compass-finder";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final int SEARCH_RADIUS = 20;

	@Override
	public void onInitialize() {
		CompassFinderComponentTypes.registerDataComponentTypes();
	}
}
