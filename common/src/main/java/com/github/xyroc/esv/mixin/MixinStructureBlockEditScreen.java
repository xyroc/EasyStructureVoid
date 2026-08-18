package com.github.xyroc.esv.mixin;

import com.github.xyroc.esv.gui.screen.ESVScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.StructureBlockEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.properties.StructureMode;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StructureBlockEditScreen.class)
public abstract class MixinStructureBlockEditScreen extends Screen {
    @Unique
    private Button easyStructureVoid$openMenuButton;

    @Final
    @Shadow
    private StructureBlockEntity structure;

    protected MixinStructureBlockEditScreen(Component title) {
        super(title);
        throw new RuntimeException();
    }

    @Inject(at = @At("HEAD"), method = "init")
    private void onInit(CallbackInfo ci) {
        this.easyStructureVoid$openMenuButton = addRenderableWidget(Button.builder(Component.translatable("structure_block.button.esv"), (button) ->
                        this.minecraft.setScreen(new ESVScreen(this, structure)))
                .bounds(this.width / 2 - 154, 150, 50, 20)
                .tooltip(Tooltip.create(Component.translatable("structure_block.button.esv.tooltip")))
                .build());
    }

    @Inject(at = @At("HEAD"), method = "updateMode")
    private void onUpdateMode(StructureMode mode, CallbackInfo ci) {
        this.easyStructureVoid$openMenuButton.visible = mode == StructureMode.SAVE;
    }
}
