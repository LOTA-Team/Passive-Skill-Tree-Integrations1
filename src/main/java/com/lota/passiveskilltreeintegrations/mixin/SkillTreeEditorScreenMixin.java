package com.lota.passiveskilltreeintegrations.mixin;

import com.lota.passiveskilltreeintegrations.data.EditorGuideRegistry;
import daripher.skilltree.client.data.SkillTreeEditorData;
import daripher.skilltree.client.screen.SkillTreeEditorScreen;
import daripher.skilltree.client.widget.editor.SkillTreeEditor;
import daripher.skilltree.skill.PassiveSkill;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SkillTreeEditorScreen.class, remap = false)
public abstract class SkillTreeEditorScreenMixin {

    @Shadow(remap = false)
    @Final
    private SkillTreeEditor editorWidgets;

    @Inject(method = "init", at = @At("TAIL"), remap = true)
    private void onInit(CallbackInfo ci) {
        System.out.println("[INTEGRATIONS] SkillTreeEditorScreen.init() TAIL");

        if (editorWidgets == null) {
            System.out.println("[INTEGRATIONS] editorWidgets is null");
            return;
        }
        if (editorWidgets.getSelectedSkills() == null || editorWidgets.getSelectedSkills().isEmpty()) {
            System.out.println("[INTEGRATIONS] no skills selected");
            return;
        }

        System.out.println("[INTEGRATIONS] selected=" + editorWidgets.getSelectedSkills().size());

        boolean hasGuide = editorWidgets.getSelectedSkills().stream()
                .anyMatch(skill -> EditorGuideRegistry.hasGuide(skill.getId()));

        System.out.println("[INTEGRATIONS] hasGuide=" + hasGuide);

        if (hasGuide) {
            editorWidgets.addButton(0, 0, 200, 14, "Unlink Internal Guide")
                    .setPressFunc(b -> unlinkGuideBook());
        } else {
            editorWidgets.addButton(0, 0, 200, 14, "Link Internal Guide")
                    .setPressFunc(b -> linkGuideBook());
        }
        editorWidgets.increaseHeight(19);
        System.out.println("[INTEGRATIONS] button added");
    }

    @Unique
    private void linkGuideBook() {
        net.minecraft.client.player.LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        ItemStack item = player.getMainHandItem();
        if (item.isEmpty()) {
            player.displayClientMessage(Component.translatable("skill.guidebook.error.no_item"), true);
            return;
        }
        if (!item.hasTag()) {
            player.displayClientMessage(Component.translatable("skill.guidebook.error.no_tag"), true);
            return;
        }

        editorWidgets.getSelectedSkills().forEach(skill -> {
            EditorGuideRegistry.setGuide(skill.getId(), item.copy());
            SkillTreeEditorData.saveEditorSkill(skill);
        });

        player.displayClientMessage(Component.translatable("skill.guidebook.linked"), true);
        editorWidgets.rebuildWidgets();
    }

    @Unique
    private void unlinkGuideBook() {
        editorWidgets.getSelectedSkills().forEach(skill -> {
            EditorGuideRegistry.removeGuide(skill.getId());
            SkillTreeEditorData.saveEditorSkill(skill);
        });

        net.minecraft.client.player.LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            player.displayClientMessage(Component.translatable("skill.guidebook.unlinked"), true);
        }
        editorWidgets.rebuildWidgets();
    }
}