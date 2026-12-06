package com.lota.passiveskilltreeintegrations.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/**
 * Stores skill-to-guide mappings made in the SkillTreeEditor.
 * This is a local (client-side) registry, separate from datapack guides.
 * Guides are stored as NBT (the full item saved as CompoundTag).
 */
public final class EditorGuideRegistry {
    private static final Map<ResourceLocation, CompoundTag> GUIDES = new HashMap<>();

    private EditorGuideRegistry() {
    }

    public static boolean hasGuide(ResourceLocation skillId) {
        return GUIDES.containsKey(skillId);
    }

    public static CompoundTag getGuideNbt(ResourceLocation skillId) {
        return GUIDES.get(skillId);
    }

    public static ItemStack getGuideStack(ResourceLocation skillId) {
        CompoundTag tag = GUIDES.get(skillId);
        if (tag == null) return ItemStack.EMPTY;
        ItemStack stack = ItemStack.of(tag);
        if (!stack.isEmpty()) return stack;
        // Legacy: direct NBT with "pages"
        if (tag.contains("pages")) {
            stack = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WRITTEN_BOOK);
            stack.setTag(tag);
            return stack;
        }
        return ItemStack.EMPTY;
    }

    public static void setGuide(ResourceLocation skillId, ItemStack stack) {
        if (stack.isEmpty()) {
            GUIDES.remove(skillId);
        } else {
            CompoundTag tag = new CompoundTag();
            stack.save(tag);
            GUIDES.put(skillId, tag);
        }
    }

    public static void removeGuide(ResourceLocation skillId) {
        GUIDES.remove(skillId);
    }

    public static void clear() {
        GUIDES.clear();
    }

    public static boolean isEmpty() {
        return GUIDES.isEmpty();
    }
}