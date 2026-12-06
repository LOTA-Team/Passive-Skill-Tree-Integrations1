package com.lota.passiveskilltreeintegrations.mixin;

import com.lota.passiveskilltreeintegrations.PassiveSkillTreeIntegrationsMod;
import com.lota.passiveskilltreeintegrations.client.ClientGuideBindingsHandler;
import com.lota.passiveskilltreeintegrations.client.GuideScreenOpener;
import com.lota.passiveskilltreeintegrations.data.EditorGuideRegistry;
import com.lota.passiveskilltreeintegrations.data.SkillGuideRegistry;
import com.lota.passiveskilltreeintegrations.network.BindSkillGuideMessage;
import com.lota.passiveskilltreeintegrations.network.NetworkHandler;
import daripher.skilltree.client.data.SkillTreeEditorData;
import daripher.skilltree.client.widget.SkillTreeWidgets;
import daripher.skilltree.client.widget.skill.SkillButton;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = SkillTreeWidgets.class, remap = false)
public abstract class SkillTreeWidgetsMixin {
    @Shadow(remap = false)
    protected abstract void skillButtonPressed(SkillButton button);

    @Redirect(
        method = "m_6375_",
        at = @At(
            value = "INVOKE",
            target = "Ldaripher/skilltree/client/widget/SkillTreeWidgets;skillButtonPressed(Ldaripher/skilltree/client/widget/skill/SkillButton;)V"
        ),
        remap = false
    )
    private void redirectSkillButtonPressed(SkillTreeWidgets widgetController, SkillButton skillButton) {
        ResourceLocation skillId = skillButton.skill.getId();
        Minecraft mc = Minecraft.getInstance();

        // Ctrl+Shift+клик = привязать/отвязать книгу
        if (Screen.hasShiftDown() && Screen.hasControlDown()) {
            ItemStack heldItem = mc.player != null ? mc.player.getMainHandItem() : ItemStack.EMPTY;
            boolean hasGuide = EditorGuideRegistry.hasGuide(skillId);
            
            // Если в руке предмет с NBT — привязать, иначе отвязать
            if (!heldItem.isEmpty() && heldItem.hasTag()) {
                EditorGuideRegistry.setGuide(skillId, heldItem.copy());
                SkillTreeEditorData.saveEditorSkill(skillButton.skill);
                if (mc.player != null) mc.player.displayClientMessage(
                    Component.literal("§a[Guide] Bound book to " + skillId.getPath()), true);
                PassiveSkillTreeIntegrationsMod.LOGGER.info("Bound guide to {} from hand", skillId);
            } else if (hasGuide) {
                EditorGuideRegistry.removeGuide(skillId);
                SkillTreeEditorData.saveEditorSkill(skillButton.skill);
                if (mc.player != null) mc.player.displayClientMessage(
                    Component.literal("§e[Guide] Unbound from " + skillId.getPath()), true);
                PassiveSkillTreeIntegrationsMod.LOGGER.info("Unbound guide from {}", skillId);
            } else {
                if (mc.player != null) mc.player.displayClientMessage(
                    Component.literal("§c[Guide] Hold an item with NBT to bind"), true);
            }
            return;
        }

        // Shift+клик = открыть гайд (существующая логика)
        if (Screen.hasShiftDown()) {
            PassiveSkillTreeIntegrationsMod.LOGGER.info("Intercepted click for skill: {}", skillId);
            
            ItemStack guideStack = SkillGuideRegistry.getClientGuide(skillId);
            if (guideStack.isEmpty()) guideStack = EditorGuideRegistry.getGuideStack(skillId);
            if (guideStack.isEmpty()) guideStack = ClientGuideBindingsHandler.getBinding(skillId);

            if (!guideStack.isEmpty()) {
                Screen returnScreen = mc.screen;
                if (returnScreen != null && GuideScreenOpener.openGuide(guideStack, returnScreen)) {
                    mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    return;
                }
            }
        }

        // Fallback к обычному клику
        skillButtonPressed(skillButton);
    }
}
