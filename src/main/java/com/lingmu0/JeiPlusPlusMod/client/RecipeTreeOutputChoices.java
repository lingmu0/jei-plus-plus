package com.lingmu0.JeiPlusPlusMod.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.ToLongFunction;

/** A cycling slot yields one alternative, not every alternative as a byproduct. */
final class RecipeTreeOutputChoices {
    private RecipeTreeOutputChoices() {}

    static <T> long amount(List<? extends List<T>> slots, String wanted, Function<T, String> key, ToLongFunction<T> count) {
        long total = 0;
        for (T output : select(slots, wanted, key)) {
            if (!key.apply(output).equals(wanted)) continue;
            long addition = Math.max(0, count.applyAsLong(output));
            total = total > Long.MAX_VALUE - addition ? Long.MAX_VALUE : total + addition;
        }
        return Math.max(1, total);
    }

    static <T> List<T> select(List<? extends List<T>> slots, String wanted, Function<T, String> key) {
        List<T> selected = new ArrayList<>();
        for (List<T> alternatives : slots) {
            if (alternatives.isEmpty()) continue;
            T output = alternatives.get(0);
            for (T candidate : alternatives) {
                if (key.apply(candidate).equals(wanted)) {
                    output = candidate;
                    break;
                }
            }
            selected.add(output);
        }
        return List.copyOf(selected);
    }

    /**
     * Removes duplicate display-only output slots (such as cooking pot layouts
     * that register the same meal in both a pot preview slot and a served
     * output slot as RecipeIngredientRole.OUTPUT).
     */
    static <T> List<List<T>> deduplicateDisplaySlots(
        List<? extends List<T>> slots,
        String canonicalKey,
        long canonicalCount,
        Function<T, String> key,
        ToLongFunction<T> count
    ) {
        if (slots == null || slots.isEmpty()) {
            return List.of();
        }
        List<List<T>> nonEmpty = new ArrayList<>();
        for (List<T> slot : slots) {
            if (slot != null && !slot.isEmpty()) {
                nonEmpty.add(List.copyOf(slot));
            }
        }
        if (nonEmpty.size() <= 1) {
            return List.copyOf(nonEmpty);
        }

        if (canonicalKey != null && !canonicalKey.isEmpty() && canonicalCount > 0) {
            long total = amount(nonEmpty, canonicalKey, key, count);
            if (total <= canonicalCount) {
                return List.copyOf(nonEmpty);
            }
            String canonicalSignature = null;
            for (List<T> slot : nonEmpty) {
                if (matchesCanonicalSlot(slot, canonicalKey, canonicalCount, key, count)) {
                    canonicalSignature = slotSignature(slot, key, count);
                    break;
                }
            }
            if (canonicalSignature != null) {
                List<List<T>> filtered = new ArrayList<>(nonEmpty.size());
                boolean keptCanonical = false;
                long remaining = total;
                for (List<T> slot : nonEmpty) {
                    if (remaining > canonicalCount
                        && slotSignature(slot, key, count).equals(canonicalSignature)) {
                        if (!keptCanonical) {
                            keptCanonical = true;
                            filtered.add(slot);
                        } else {
                            remaining -= canonicalCount;
                        }
                    } else {
                        filtered.add(slot);
                    }
                }
                return List.copyOf(filtered);
            }
        }

        String firstSignature = slotSignature(nonEmpty.get(0), key, count);
        for (int i = 1; i < nonEmpty.size(); i++) {
            if (!slotSignature(nonEmpty.get(i), key, count).equals(firstSignature)) {
                return List.copyOf(nonEmpty);
            }
        }
        return List.of(nonEmpty.get(0));
    }

    private static <T> boolean matchesCanonicalSlot(
        List<T> slot,
        String canonicalKey,
        long canonicalCount,
        Function<T, String> key,
        ToLongFunction<T> count
    ) {
        for (T candidate : slot) {
            if (key.apply(candidate).equals(canonicalKey) && count.applyAsLong(candidate) == canonicalCount) {
                return true;
            }
        }
        return false;
    }

    private static <T> String slotSignature(List<T> slot, Function<T, String> key, ToLongFunction<T> count) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < slot.size(); i++) {
            if (i > 0) builder.append('\u001F');
            T candidate = slot.get(i);
            builder.append(key.apply(candidate)).append('=').append(Math.max(0L, count.applyAsLong(candidate)));
        }
        return builder.toString();
    }
}
