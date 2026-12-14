package dev.radioheads.airwaves.integration.kubejs.recipes;

import com.mojang.datafixers.util.Either;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import dev.latvian.mods.kubejs.error.KubeRuntimeException;
import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.RecipeValidationContext;
import dev.latvian.mods.kubejs.util.TickDuration;
import dev.latvian.mods.rhino.Context;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;


@SuppressWarnings("unused")
public final class AirwavesKubeRecipe extends KubeRecipe {
    // item input
    // fluid input
    // item output
    // fluid output
    private static final Map<String, Shape> SHAPES = Map.of(
            "foil_application", new Shape(range(1), range(0), range(1), range(0), true, false)
    );

    @Override
    @HideFromJS
    public void validate(RecipeValidationContext context) {
        validateShape();
        validateSpecialValue("processing_time", get("processing_time"));
        validateSpecialValue("heat_requirement", get("heat_requirement"));
        validateNumericFields();
    }

    @Override
    @HideFromJS
    public <T> AirwavesKubeRecipe setValue(RecipeKey<T> key, T value) {
        validateSpecialValue(key.name, value);

        var previous = getValue(key);
        super.setValue(key, value);

        if ("ingredients".equals(key.name) || "results".equals(key.name)) {
            try {
                validateShapeIfReady();
            } catch (RuntimeException exception) {
                super.setValue(key, previous);
                throw exception;
            }
        }

        return this;
    }

    @Override
    @HideFromJS
    public AirwavesKubeRecipe set(Context context, String key, Object value) {
        validateSpecialValue(key, value);

        var validatesShape = "ingredients".equals(key) || "results".equals(key);
        var previous = validatesShape ? get(key) : null;

        super.set(context, key, value);

        try {
            if (validatesShape) {
                validateShapeIfReady();
            }
        } catch (RuntimeException exception) {
            setSchemaValue(key, previous);
            throw exception;
        }

        return this;
    }

    public AirwavesKubeRecipe processingTime(int ticks) {
        if (ticks <= 0) {
            throw recipeError("Airwaves processing time must be greater than zero");
        }

        return setSchemaValue("processing_time", TickDuration.of(ticks));
    }

    public AirwavesKubeRecipe foilUsage(int amount) {
        requireType("foil_application", "foilUsage");
        if (amount < 0) {
            throw recipeError("Airwaves foil usage cannot be negative");
        }

        return setSchemaValue("foil_usage", amount);
    }

    public AirwavesKubeRecipe heatLevel(int level) {
        return setSchemaValue("heat_level", level);
    }

    private void validateShapeIfReady() {
        if (get("ingredients") != null && get("results") != null) {
            validateShape();
        }
    }

    private void validateShape() {
        var shape = SHAPES.get(recipePath());
        if (shape == null) {
            return;
        }

        var inputs = countEitherList("ingredients");
        var outputs = countEitherList("results");
        try {
            shape.validate(recipePath(), inputs, outputs);
        } catch (KubeRuntimeException exception) {
            markInvalid();
            throw exception;
        }
    }

    private Counts countEitherList(String key) {
        var value = get(key);
        if (!(value instanceof List<?> entries)) {
            throw recipeError("Airwaves recipe '" + recipePath() + "' requires '" + key + "' to be a list");
        }

        var fluids = 0;
        var items = 0;

        for (var entry : entries) {
            if (!(entry instanceof Either<?, ?> either)) {
                throw recipeError("Airwaves recipe '" + recipePath() + "' has an invalid entry in '" + key + "'");
            }

            var payload = either.map(left -> left, right -> right);
            if (payload instanceof SizedFluidIngredient || payload instanceof FluidStack) {
                fluids++;
            } else if (payload instanceof Ingredient || payload instanceof ProcessingOutput) {
                items++;
            } else {
                throw recipeError("Airwaves recipe '" + recipePath() + "' has an empty entry in '" + key + "'");
            }
        }

        return new Counts(items, fluids);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private AirwavesKubeRecipe setSchemaValue(String keyName, Object value) {
        var key = (RecipeKey) type.schemaType.schema.getKey(keyName);
        setValue(key, value);
        return this;
    }

    private void validateSpecialValue(String key, Object value) {
        if ("processing_time".equals(key)) {
            var ticks = value instanceof TickDuration(long ticks1)
                    ? ticks1
                    : value instanceof Number number ? number.longValue() : 1L;
            if (ticks <= 0L) {
                throw recipeError("Processing time must be greater than zero");
            }
        }

        if ("heat_requirement".equals(key) && hasHeatRequirement(value) && !supportsHeat()) {
            throw recipeError(
                    "Airwaves recipe '" + recipePath() + "' does not support .heated() or .superheated()"
            );
        }
    }

    private boolean supportsHeat() {
        var shape = SHAPES.get(recipePath());
        return shape != null && shape.supportsHeat();
    }

    private void validateNumericFields() {
        if ("foil_application".equals(recipePath())) {
            requireNonNegative("foil_usage", "Airwaves foil usage cannot be negative");
        }
    }

    private void requireNonNegative(String key, String message) {
        if (get(key) instanceof Number number && number.longValue() < 0L) {
            throw recipeError(message);
        }
    }

    private static boolean hasHeatRequirement(Object value) {
        if (value instanceof HeatCondition condition) {
            return condition != HeatCondition.NONE;
        }

        return value != null && !"none".equalsIgnoreCase(value.toString());
    }

    private void requireType(String expected, String method) {
        if (!expected.equals(recipePath())) {
            throw recipeError("." + method + "() is only available for airwaves:" + expected + " recipes");
        }
    }

    private void markInvalid() {
        removed = true;
        creationError = true;
    }

    private KubeRuntimeException recipeError(String message) {
        markInvalid();
        return new KubeRuntimeException(message);
    }

    private boolean isVatRecipe() {
        return "vat".equals(recipePath());
    }

    @Contract(pure = true)
    private @NotNull String recipePath() {
        return type == null ? "unknown" : type.id.getPath();
    }

    private record Counts(int items, int fluids) {}

    private record MinMax(int min, int max) { }

    private static MinMax range(int hard) {
        return new MinMax(hard, hard);
    }

    private static MinMax range(int min, int max) {
        return new MinMax(min, max);
    }

    private record Shape(
            MinMax itemInput,
            MinMax fluidsInput,
            MinMax itemOutput,
            MinMax fluidsOutput,
            boolean requireAnyInputAndOutput,
            boolean supportsHeat
    ) {
        private void validate(String type, Counts inputs, Counts outputs) {
            check(type, "item inputs", inputs.items, itemInput);
            check(type, "fluid inputs", inputs.fluids, fluidsInput);
            check(type, "item outputs", outputs.items, itemOutput);
            check(type, "fluid outputs", outputs.fluids, fluidsOutput);

            if (requireAnyInputAndOutput && inputs.items + inputs.fluids == 0) {
                throw new KubeRuntimeException("Airwaves recipe '" + type + "' requires at least one input");
            }

            if (requireAnyInputAndOutput && outputs.items + outputs.fluids == 0) {
                throw new KubeRuntimeException("Airwaves recipe '" + type + "' requires at least one output");
            }
        }

        private static void check(String type, String label, int actual, MinMax range) {
            if (actual < range.min || actual > range.max) {
                var expected = range.min == range.max ? Integer.toString(range.min) : range.min + ".." + range.max;
                throw new KubeRuntimeException(
                        "Airwaves recipe '" + type + "' requires " + expected + " " + label + ", got " + actual
                );
            }
        }
    }
}
