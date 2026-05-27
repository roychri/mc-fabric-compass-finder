package name.giacomofurlan.compassfinder.components;

import java.util.function.UnaryOperator;

import com.mojang.serialization.Codec;

import name.giacomofurlan.compassfinder.CompassFinder;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

public class CompassFinderComponentTypes {
	public static final DataComponentType<String> ORE_TYPE = register("ore_type", builder -> builder.persistent(Codec.STRING));

	private static <T> DataComponentType<T> register(String name, UnaryOperator<DataComponentType.Builder<T>> buildOperator) {
		return Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			Identifier.fromNamespaceAndPath(CompassFinder.MOD_ID, name),
			buildOperator.apply(DataComponentType.<T>builder()).build()
		);
	}

	public static void registerDataComponentTypes() {
		CompassFinder.LOGGER.info("Registering data component types for " + CompassFinder.MOD_ID);
	}
}
