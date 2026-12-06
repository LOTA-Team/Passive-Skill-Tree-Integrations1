package com.lota.passiveskilltreeintegrations.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

public final class ClientGuideBindingsHandler {
    private static final Map<ResourceLocation, ItemStack> CLIENT_BINDINGS = new HashMap<>();

    private ClientGuideBindingsHandler() {
    }

    public static void receiveBindings(Map<ResourceLocation, ItemStack> bindings) {
        CLIENT_BINDINGS.clear();
        CLIENT_BINDINGS.putAll(bindings);
    }

    public static boolean hasBinding(ResourceLocation skillId) {
        return CLIENT_BINDINGS.containsKey(skillId);
    }

    public static ItemStack getBinding(ResourceLocation skillId) {
        ItemStack stack = CLIENT_BINDINGS.get(skillId);
        return stack == null ? ItemStack.EMPTY : stack.copy();
    }

    public static void clear() {
        CLIENT_BINDINGS.clear();
    }
}