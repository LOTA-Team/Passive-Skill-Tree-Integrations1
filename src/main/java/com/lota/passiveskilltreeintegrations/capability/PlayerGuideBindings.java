package com.lota.passiveskilltreeintegrations.capability;

import com.lota.passiveskilltreeintegrations.PassiveSkillTreeIntegrationsMod;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class PlayerGuideBindings implements INBTSerializable<CompoundTag> {
    public static final Capability<PlayerGuideBindings> CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {});

    private final Map<ResourceLocation, ItemStack> bindings = new HashMap<>();

    public ItemStack getGuide(ResourceLocation skillId) {
        ItemStack stack = bindings.get(skillId);
        return stack == null ? ItemStack.EMPTY : stack.copy();
    }

    public void setGuide(ResourceLocation skillId, ItemStack guideStack) {
        if (guideStack.isEmpty()) {
            bindings.remove(skillId);
        } else {
            bindings.put(skillId, guideStack.copy());
        }
    }

    public boolean hasGuide(ResourceLocation skillId) {
        return bindings.containsKey(skillId);
    }

    public Map<ResourceLocation, ItemStack> getAllBindings() {
        Map<ResourceLocation, ItemStack> copy = new HashMap<>();
        bindings.forEach((id, stack) -> copy.put(id, stack.copy()));
        return copy;
    }

    public void clear() {
        bindings.clear();
    }

    public void copyFrom(Map<ResourceLocation, ItemStack> source) {
        bindings.clear();
        source.forEach((id, stack) -> bindings.put(id, stack.copy()));
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        bindings.forEach((skillId, stack) -> {
            CompoundTag entry = new CompoundTag();
            entry.putString("skill", skillId.toString());
            CompoundTag itemTag = new CompoundTag();
            stack.save(itemTag);
            entry.put("item", itemTag);
            list.add(entry);
        });
        tag.put("bindings", list);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        bindings.clear();
        ListTag list = tag.getList("bindings", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            ResourceLocation skillId = ResourceLocation.tryParse(entry.getString("skill"));
            if (skillId == null) continue;
            ItemStack stack = ItemStack.of(entry.getCompound("item"));
            if (!stack.isEmpty()) {
                bindings.put(skillId, stack);
            }
        }
    }

    public static class Provider implements ICapabilityProvider, INBTSerializable<CompoundTag> {
        private final PlayerGuideBindings bindings = new PlayerGuideBindings();
        private final LazyOptional<PlayerGuideBindings> optional = LazyOptional.of(() -> bindings);

        @Override
        public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            return CAPABILITY.orEmpty(cap, optional);
        }

        @Override
        public CompoundTag serializeNBT() {
            return bindings.serializeNBT();
        }

        @Override
        public void deserializeNBT(CompoundTag tag) {
            bindings.deserializeNBT(tag);
        }
    }
}