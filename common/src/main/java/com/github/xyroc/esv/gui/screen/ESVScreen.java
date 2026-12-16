package com.github.xyroc.esv.gui.screen;

import com.github.xyroc.esv.Constants;
import com.github.xyroc.esv.ESVMode;
import com.github.xyroc.esv.payload.ESVTriggerPlacementC2SPayload;
import com.github.xyroc.esv.platform.Services;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.StructureBlockEntity;

import java.util.Set;

public class ESVScreen extends Screen {
    private final Screen lastScreen;
    private final StructureBlockEntity structureBlockEntity;

    private CycleButton<ESVMode> esvMode;

    public ESVScreen(Screen lastScreen, StructureBlockEntity structureBlockEntity) {
        super(Component.literal(Constants.MOD_NAME));
        this.lastScreen = lastScreen;
        this.structureBlockEntity = structureBlockEntity;
    }

    private void place(Direction direction) {
        Services.PLATFORM.triggerStructureVoidPlacement(new ESVTriggerPlacementC2SPayload(structureBlockEntity.getBlockPos(), esvMode.getValue(), Set.of(direction)));
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Down"), (button) -> place(Direction.DOWN))
                .bounds(this.width / 2 - 150, 30, 60, 20)
                .build());

        addRenderableWidget(Button.builder(Component.literal("Up"), (button) -> place(Direction.UP))
                .bounds(this.width / 2 - 150, 60, 60, 20)
                .build());

        addRenderableWidget(Button.builder(Component.literal("East"), (button) -> place(Direction.EAST))
                .bounds(this.width / 2, 30, 60, 20)
                .build());

        addRenderableWidget(Button.builder(Component.literal("West"), (button) -> place(Direction.WEST))
                .bounds(this.width / 2, 60, 60, 20)
                .build());

        addRenderableWidget(Button.builder(Component.literal("North"), (button) -> place(Direction.NORTH))
                .bounds(this.width / 2 - 65, 45, 60, 20)
                .build());

        addRenderableWidget(Button.builder(Component.literal("South"), (button) -> place(Direction.SOUTH))
                .bounds(this.width / 2 + 65, 45, 60, 20)
                .build());

        this.esvMode = addRenderableWidget(CycleButton.builder(ESVMode::displayName)
                .withValues(ESVMode.values())
                .displayOnlyValue()
                .withInitialValue(ESVMode.PLACE_STRUCTURE_VOID)
                .create(this.width / 2 - 4 - 150, 90, 100, 20, Component.literal("Mode"))
        );

        addRenderableWidget(Button.builder(CommonComponents.GUI_BACK, (p_99460_) -> this.onClose())
                .bounds(this.width / 2 - 4 - 150, 210, 150, 20)
                .build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, (button) -> minecraft.setScreen(null))
                .bounds(this.width / 2 + 4, 210, 150, 20)
                .build());
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.lastScreen);
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderTransparentBackground(guiGraphics);
    }

    @Override
    public void resize(Minecraft minecraft, int width, int height) {
        super.resize(minecraft, width, height);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 10, 16777215);
        guiGraphics.drawWordWrap(this.font, Component.translatable("gui.esv.description"),
                this.width / 2 - 150, 150, 300, 0xBBBBBB);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
