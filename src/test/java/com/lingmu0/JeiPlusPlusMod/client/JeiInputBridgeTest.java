package com.lingmu0.JeiPlusPlusMod.client;

import net.minecraft.client.renderer.Rect2i;

import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class JeiInputBridgeTest {
    public static void main(String[] args) throws Exception {
        checkRecipeTreeSpacerLookup();
        checkAe2ShortcutKeys();
        verifyRecipeButtonRegistration();
        verifyLegacyButtonAreas();
        Method factory = JeiReflectionCompat.class.getDeclaredMethod("mouseOverable", java.util.function.BiPredicate.class);
        factory.setAccessible(true);
        java.util.function.BiPredicate<Double, Double> expected = (x, y) -> x == 7.0 && y == 8.0;
        Object mouse = factory.invoke(null, expected);
        java.util.function.BiPredicate<Double, Double> actual = JeiReflectionCompat.mouseOverPredicate(mouse);
        if (!actual.test(7.0, 8.0) || actual.test(8.0, 7.0)) throw new AssertionError("JEI mouse-over round trip");
        System.out.println("JEI mouse-over compatibility checks passed");
        AtomicInteger calls = new AtomicInteger();
        Object target = JeiReflectionCompat.customInputHandler((proxy, method, values) -> switch (method.getName()) {
            case "toString" -> "JEI++ test input";
            case "hashCode" -> System.identityHashCode(proxy);
            case "equals" -> proxy == values[0];
            case "unfocus" -> null;
            case "handleUserInput" -> { calls.incrementAndGet(); yield Optional.of(proxy); }
            case "handleMouseScrolled" -> Optional.of(proxy);
            default -> Optional.empty();
        });
        Class<?> api = target.getClass().getInterfaces()[0];
        boolean modern = api.getName().endsWith("IInputTarget");
        Method begin = Arrays.stream(api.getMethods()).filter(m -> m.getName().equals(modern ? "beginInput" : "handleUserInput")).findFirst().orElseThrow();
        Object[] inputArgs = new Object[begin.getParameterCount()];
        if (!modern) inputArgs[inputArgs.length - 2] = legacyInput(begin.getParameterTypes()[inputArgs.length - 2]);
        Optional<?> accepted = (Optional<?>) begin.invoke(target, inputArgs);
        if (accepted.isEmpty() || calls.get() != 1) throw new AssertionError("press dispatch");
        if (modern) {
            Object interaction = accepted.get();
            Class<?> action = Class.forName("mezz.jei.common.input.interaction.IInputInteraction");
            Method complete = Arrays.stream(action.getMethods()).filter(m -> m.getName().equals("complete")).findFirst().orElseThrow();
            complete.invoke(interaction, new Object[]{null});
            if (calls.get() != 2) throw new AssertionError("release dispatch");
        }
        Object group = JeiReflectionCompat.combineInputHandlers("test", target);
        Object proxy = JeiReflectionCompat.proxyInputHandler(() -> group);
        if (((Optional<?>) begin.invoke(proxy, inputArgs)).isEmpty()) throw new AssertionError("group/delegate dispatch");
        for (Method method : api.getMethods()) {
            if (method.getName().equals(modern ? "scroll" : "handleMouseScrolled")) {
                Object[] values = new Object[method.getParameterCount()];
                Arrays.fill(values, 1.0);
                Object value = method.invoke(proxy, values);
                if (modern ? !Boolean.TRUE.equals(value) : ((Optional<?>) value).isEmpty()) throw new AssertionError("scroll dispatch");
            }
        }
        if (modern) JeiInputSceneTest.run(target, api, begin, inputArgs);
        System.out.println("JEI input compatibility checks passed against " + api.getName());
    }

    private static void verifyRecipeButtonRegistration() throws Exception {
        boolean hasFactories;
        try {
            Class.forName("mezz.jei.api.recipe.advanced.IRecipeButtonControllerFactory", false,
                JeiInputBridgeTest.class.getClassLoader());
            hasFactories = true;
        } catch (ClassNotFoundException ignored) {
            hasFactories = false;
        }
        if (DirectoryRecipePlugin.supportsRecipeButtonFactories() != hasFactories) {
            throw new AssertionError("Incorrect recipe button routing for installed JEI");
        }
        if (!hasFactories) {
            new DirectoryRecipePlugin().registerAdvanced(null);
            if (DirectoryRecipePlugin.usesNativeRecipeButtons()) throw new AssertionError("Missing legacy button fallback");
        }
    }

    private static void verifyLegacyButtonAreas() {
        Rect2i recipe = new Rect2i(20, 30, 100, 60);
        Rect2i transfer = new Rect2i(102, 47, 13, 13);
        Rect2i bookmark = new Rect2i(102, 32, 13, 13);

        // JEI 15.20 still reserves the bookmark's position when transfer is hidden.
        requirePosition(RecipeTreeOverlay.findButtonArea(recipe, 64, transfer, false, bookmark, 0), 122, 77);
        requirePosition(RecipeTreeOverlay.findButtonArea(recipe, 64, transfer, false, bookmark, 1), 122, 47);
        requirePosition(RecipeTreeOverlay.findButtonArea(recipe, 64, transfer, true, bookmark, 0), 122, 47);
        requirePosition(RecipeTreeOverlay.findButtonArea(recipe, 64, transfer, true, null, 0), 122, 62);

        Rect2i shortRecipe = new Rect2i(20, 30, 100, 13);
        Rect2i shortTransfer = new Rect2i(102, 0, 13, 13);
        requirePosition(RecipeTreeOverlay.findButtonArea(shortRecipe, 13, shortTransfer, true, null, 0), 137, 30);
        System.out.println("JEI button API detection and legacy button positions passed");
    }

    private static void requirePosition(Rect2i area, int x, int y) {
        if (area.getX() != x || area.getY() != y || area.getWidth() != 13 || area.getHeight() != 13) {
            throw new AssertionError("Unexpected recipe button bounds at " + area.getX() + ", " + area.getY());
        }
    }

    private static void checkRecipeTreeSpacerLookup() throws Exception {
        java.lang.reflect.Field field = RecipeTreeFavorites.class.getDeclaredField("ROW_BREAK_INGREDIENT");
        field.setAccessible(true);
        var spacer = (mezz.jei.api.ingredients.ITypedIngredient<?>) field.get(null);
        if (spacer.getIngredient(mezz.jei.api.constants.VanillaTypes.ITEM_STACK).isPresent()
                || spacer.getItemStack().isPresent()) {
            throw new AssertionError("Recipe tree spacers must not supply bookmark ingredients");
        }
    }

    private static void checkAe2ShortcutKeys() {
        var keyboard = Ae2PatternShortcuts.parseKey(" key.keyboard.g ");
        var mouse = Ae2PatternShortcuts.parseKey("key.mouse.4");
        var unknown = com.mojang.blaze3d.platform.InputConstants.UNKNOWN;
        if (keyboard.getValue() != org.lwjgl.glfw.GLFW.GLFW_KEY_G
                || mouse.getValue() != org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_4
                || Ae2PatternShortcuts.parseKey("none") != unknown
                || Ae2PatternShortcuts.parseKey("key.mouse.left") != unknown
                || Ae2PatternShortcuts.parseKey("not-a-binding") != unknown) {
            throw new AssertionError("AE2 batch encode key configuration");
        }
    }

    /** Use a real legacy IMMEDIATE event; CombinedInputHandler reads its phase. */
    private static Object legacyInput(Class<?> type) throws Exception {
        if (Modifier.isAbstract(type.getModifiers())) {
            type = Class.forName(type.getPackageName() + ".MouseUserInput");
        }
        for (Constructor<?> constructor : type.getConstructors()) {
            Class<?>[] types = constructor.getParameterTypes();
            Object[] values = new Object[types.length];
            boolean phase = false;
            for (int i = 0; i < types.length; i++) {
                if (types[i].isEnum()) { values[i] = types[i].getField("IMMEDIATE").get(null); phase = true; }
                else if (types[i] == int.class) values[i] = 0;
                else if (types[i] == double.class) values[i] = 0.0;
                else if (types[i] == boolean.class) values[i] = false;
                else if (types[i].isRecord()) values[i] = recordValue(types[i]);
            }
            if (phase) return constructor.newInstance(values);
        }
        throw new AssertionError("No supported legacy input constructor: " + type);
    }

    private static Object recordValue(Class<?> type) throws Exception {
        Class<?>[] types = Arrays.stream(type.getRecordComponents()).map(RecordComponent::getType).toArray(Class<?>[]::new);
        Object[] values = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            if (types[i] == int.class) values[i] = 0;
            else if (types[i] == double.class) values[i] = 0.0;
            else if (types[i] == boolean.class) values[i] = false;
            else if (types[i].isRecord()) values[i] = recordValue(types[i]);
        }
        return type.getConstructor(types).newInstance(values);
    }
}
