package com.lingmu0.JeiPlusPlusMod.client;
import java.util.*;

/** Runs without loading Minecraft, JEI, registries or graphics. */
public final class RecipeTreeOutputChoicesTest {
    record Output(String key, long amount) {}
    public static void main(String[] args) {
        Output iron = new Output("cell:iron", 1), gold = new Output("cell:gold", 1), slag = new Output("slag", 1);
        var slots = List.of(List.of(iron, gold), List.of(slag));
        check(RecipeTreeOutputChoices.select(slots, "cell:iron", Output::key).equals(List.of(iron, slag)), "one output per slot");
        check(RecipeTreeOutputChoices.select(slots, "cell:gold", Output::key).equals(List.of(gold, slag)), "selected output retained");
        check(RecipeTreeOutputChoices.select(List.<List<Output>>of(), "none", Output::key).isEmpty(), "empty slots");
        check(RecipeTreeOutputChoices.select(List.of(List.<Output>of(), List.of(iron)), "cell:iron", Output::key).equals(List.of(iron)), "empty slot ignored");
        check(RecipeTreeOutputChoices.select(List.of(List.of(iron), List.of(iron)), "cell:iron", Output::key).size() == 2, "real repeated output slots retained");
        check(RecipeTreeOutputChoices.amount(slots, "cell:iron", Output::key, Output::amount) == 1, "alternative output count");
        check(RecipeTreeOutputChoices.amount(List.of(List.of(iron), List.of(new Output("cell:iron", 3))), "cell:iron", Output::key, Output::amount) == 4, "sum real repeated outputs");
        check(RecipeTreeOutputChoices.amount(List.of(List.of(new Output("cell:iron", Long.MAX_VALUE)), List.of(iron)), "cell:iron", Output::key, Output::amount) == Long.MAX_VALUE, "saturating output count");

        // Duplicate display-only output slots (e.g. Farmer's Delight cooking pot meal preview + served slot)
        Output dish = new Output("farmersdelight:dumplings", 1);
        Output dishTwo = new Output("farmersdelight:dumplings", 2);
        Output bottle = new Output("minecraft:glass_bottle", 1);
        var duplicatedDish = List.of(List.of(dish), List.of(dish));
        var dedupWithCanonical = RecipeTreeOutputChoices.deduplicateDisplaySlots(duplicatedDish, dish.key(), 1, Output::key, Output::amount);
        check(dedupWithCanonical.size() == 1 && RecipeTreeOutputChoices.amount(dedupWithCanonical, dish.key(), Output::key, Output::amount) == 1,
            "duplicate cooking pot output slots collapse to canonical 1");
        var dedupCountTwo = RecipeTreeOutputChoices.deduplicateDisplaySlots(List.of(List.of(dishTwo), List.of(dishTwo)), dishTwo.key(), 2, Output::key, Output::amount);
        check(dedupCountTwo.size() == 1 && RecipeTreeOutputChoices.amount(dedupCountTwo, dishTwo.key(), Output::key, Output::amount) == 2,
            "duplicate count-2 output slots collapse to canonical 2");
        var dedupWithByproduct = RecipeTreeOutputChoices.deduplicateDisplaySlots(List.of(List.of(dish), List.of(dish), List.of(bottle)), dish.key(), 1, Output::key, Output::amount);
        check(dedupWithByproduct.size() == 2 && RecipeTreeOutputChoices.amount(dedupWithByproduct, dish.key(), Output::key, Output::amount) == 1
            && RecipeTreeOutputChoices.amount(dedupWithByproduct, bottle.key(), Output::key, Output::amount) == 1,
            "byproduct preserved while collapsing duplicate canonical slot");
        var trueDoubleSlot = RecipeTreeOutputChoices.deduplicateDisplaySlots(duplicatedDish, dish.key(), 2, Output::key, Output::amount);
        check(trueDoubleSlot.size() == 2 && RecipeTreeOutputChoices.amount(trueDoubleSlot, dish.key(), Output::key, Output::amount) == 2,
            "real two-slot output matching canonical total is preserved");
        var dedupWithoutCanonical = RecipeTreeOutputChoices.deduplicateDisplaySlots(duplicatedDish, "", 0, Output::key, Output::amount);
        check(dedupWithoutCanonical.size() == 1 && RecipeTreeOutputChoices.amount(dedupWithoutCanonical, dish.key(), Output::key, Output::amount) == 1,
            "identical cloned output slots collapse without canonical recipe");
        var distinctCounts = RecipeTreeOutputChoices.deduplicateDisplaySlots(List.of(List.of(iron), List.of(new Output("cell:iron", 3))), "", 0, Output::key, Output::amount);
        check(distinctCounts.size() == 2 && RecipeTreeOutputChoices.amount(distinctCounts, iron.key(), Output::key, Output::amount) == 4,
            "distinct count slots remain separate without canonical recipe");
        var distinctOutputs = RecipeTreeOutputChoices.deduplicateDisplaySlots(List.of(List.of(iron), List.of(slag)), "", 0, Output::key, Output::amount);
        check(distinctOutputs.size() == 2, "distinct outputs remain separate");

        long first = nestedCost(slots, List.of("cell:iron", "cell:gold"));
        long reversed = nestedCost(slots, List.of("cell:gold", "cell:iron"));
        check(first == 36 && reversed == 36, "nested recipe cannot consume a phantom alternative output");
        for (int i = 0; i < 100; i++) check(nestedCost(slots, List.of("cell:iron", "cell:gold")) == first, "repeatable nested material cost");
        try {
            RecipeTreeOutputChoices.select(slots, "cell:iron", Output::key).clear();
            throw new AssertionError("mutable result");
        } catch (UnsupportedOperationException expected) { }
        System.out.println("Recipe output-choice regression checks passed: nested variants, duplicate display slots, real byproducts, order and 100 rebuilds.");
    }
    static long nestedCost(List<List<Output>> slots, List<String> targets) {
        Map<String, Long> available = new HashMap<>();
        long ingots = 0;
        for (String target : targets) {
            long needed = Math.max(0, 2 - available.getOrDefault(target, 0L));
            ingots += needed * 9;
            for (Output output : RecipeTreeOutputChoices.select(slots, target, Output::key))
                available.merge(output.key(), output.amount() * needed, Long::sum);
            available.merge(target, -2L, Long::sum);
        }
        return ingots;
    }
    static void check(boolean valid, String message) { if (!valid) throw new AssertionError(message); }
}
