package com.lingmu0.JeiPlusPlusMod.client;

import com.lingmu0.JeiPlusPlusMod.Ae2PatternNetwork;
import com.lingmu0.JeiPlusPlusMod.Ae2PatternPlan;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Client-only recipe-tree export for AE2's encode button modifier actions. */
public final class Ae2PatternClient {
    private Ae2PatternClient() {}

    public static boolean onEncode() {
        var mode = Ae2PatternShortcuts.pressedMode();
        if (mode == Ae2PatternShortcuts.Mode.NONE) return false;
        var minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.player.containerMenu == null) return false;
        if (!ClientPlayNetworking.canSend(Ae2PatternNetwork.CHANNEL)) {
            minecraft.player.displayClientMessage(Component.translatable("jei_plus_plus.ae2.server_required"), true);
            return true;
        }
        RecipeTreeData.Tree tree = RecipeTreeSession.tree();
        if (tree == null || tree.root() == null) {
            minecraft.player.displayClientMessage(Component.translatable("jei_plus_plus.ae2.no_tree"), true);
            return true;
        }
        List<Ae2PatternPlan> plans = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        collect(tree.root(), plans, seen);
        if (plans.isEmpty()) {
            minecraft.player.displayClientMessage(Component.translatable("jei_plus_plus.ae2.no_patterns"), true);
            return true;
        }
        send(plans, mode == Ae2PatternShortcuts.Mode.ALL, minecraft.player.containerMenu.containerId);
        return true;
    }

    private static void send(List<Ae2PatternPlan> plans, boolean force, int menuId) {
        int batch = java.util.concurrent.ThreadLocalRandom.current().nextInt();
        int count = (plans.size() + 7) / 8;
        for (int i = 0; i < count; i++) {
            var buffer = PacketByteBufs.create();
            new Ae2PatternNetwork.Request(menuId, batch, i, count, force,
                List.copyOf(plans.subList(i * 8, Math.min(plans.size(), (i + 1) * 8)))).write(buffer);
            ClientPlayNetworking.send(Ae2PatternNetwork.CHANNEL, buffer);
        }
    }

    private static void collect(RecipeTreeData.Node node, List<Ae2PatternPlan> plans, Set<String> seen) {
        for (RecipeTreeData.Node child : node.children()) collect(child, plans, seen);
        RecipeTreeData.RecipeSnapshot recipe = node.recipe();
        if (recipe == null || recipe.unsupportedInputs() || recipe.inputs().isEmpty() || recipe.outputs().isEmpty()
                || recipe.inputSlotCount() > 9
                || plans.size() >= RecipeTreeData.MAX_NODES) return;
        ItemStack[] inputs = new ItemStack[Math.min(9, recipe.inputSlotCount())];
        Arrays.fill(inputs, ItemStack.EMPTY);
        String[] inputSignature = new String[inputs.length];
        boolean substitute = false;
        for (RecipeTreeData.RecipeInput input : recipe.inputs()) {
            ItemStack chosen = input.first();
            boolean pinned = false;
            boolean chemicalSlot = MekanismChemicalIngredient.hasChemical(input.alternatives());
            for (RecipeTreeData.Node child : node.children()) {
                if (child.inputSlotIndexes().equals(input.slotIndexes()) && (child.explicitChoice() || chemicalSlot)) {
                    chosen = child.stack();
                    pinned = child.explicitChoice();
                    break;
                }
            }
            if (!pinned && input.alternatives().size() > 1) substitute = true;
            for (int slot : input.slotIndexes()) {
                if (slot >= 0 && slot < inputs.length) {
                    int count = (int) ((chosen.getCount() + (long) input.slotIndexes().size() - 1) / input.slotIndexes().size());
                    inputs[slot] = MekanismChemicalIngredient.patternInput(chosen, count);
                    if (!chosen.isEmpty() && inputs[slot].isEmpty()) return;
                    inputSignature[slot] = RecipeTreeData.ingredientKey(chosen) + "=" + count;
                }
            }
        }
        // JEI can list alternative results in one output slot. Do not encode
        // those variants as simultaneous processing byproducts.
        ItemStack outputStack;
        if (!MekanismChemicalIngredient.key(node.stack()).isEmpty()) {
            int outputAmount = (int) Math.min(Integer.MAX_VALUE, recipe.outputAmount(node.ingredientKey()));
            outputStack = MekanismChemicalIngredient.patternInput(node.stack(), outputAmount);
            if (outputStack.isEmpty()) return;
        } else {
            outputStack = node.stack().copy();
        }
        List<ItemStack> outputs = List.of(outputStack);
        ResourceLocation id = ResourceLocation.tryParse(recipe.ref().registryId());
        // A stable signature avoids producing duplicate patterns for repeated tree nodes.
        String signature = recipe.ref().key() + Arrays.toString(inputSignature) + substitute;
        if (seen.add(signature)) plans.add(new Ae2PatternPlan(id, Arrays.asList(inputs), outputs, substitute));
    }
}
