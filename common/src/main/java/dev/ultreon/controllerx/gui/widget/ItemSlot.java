package dev.ultreon.controllerx.gui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.event.CompoundEventResult;
import dev.ultreon.controllerx.ControllerX;
import dev.ultreon.controllerx.event.ItemSlotGuiEvent;
import dev.ultreon.controllerx.api.input.InputType;
import dev.ultreon.controllerx.mixin.accessors.AbstractContainerScreenAccessor;
import dev.ultreon.controllerx.mixin.accessors.KeyMappingAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.NotNull;

public class ItemSlot extends AbstractWidget {
    private final AbstractContainerScreen<?> screen;
    private final Slot slot;

    protected ItemSlot(int x, int y, int width, int height, AbstractContainerScreen<?> screen, Slot slot) {
        super(x, y, width, height, Component.empty());
        this.screen = screen;
        this.slot = slot;
    }

    public static ItemSlot getSlot(AbstractContainerScreen<?> screen, Slot slot) {
        int x = slot.x + ((AbstractContainerScreenAccessor)screen).leftPos();
        int y = slot.y + ((AbstractContainerScreenAccessor)screen).topPos();

        CompoundEventResult<ItemSlot> eventResult = ItemSlotGuiEvent.EVENT.invoker().onSlot(x, y, screen, slot);
        if (eventResult.isPresent()) return eventResult.object();
        return new ItemSlot(x, y, 16, 16, screen, slot);
    }

    @Override
    protected void extractWidgetRenderState(@NotNull GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTick) {
        InputType type = ControllerX.get().getInputType();
        if (type != InputType.CONTROLLER && type != InputType.TOUCHSCREEN) return;
        if (!isFocused()) return;

        gfx.fill(getX(), getY(), getX() + width, getY() + height, 0xff00ff00);
    }

    @Override
    public boolean mouseClicked(@NotNull MouseButtonEvent event, boolean doubleClick) {
        return false;
    }

    @Override
    public boolean mouseReleased(@NotNull MouseButtonEvent event) {
        return false;
    }

    @Override
    public boolean mouseDragged(@NotNull MouseButtonEvent event, double dx, double dy) {
        return false;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        return false;
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return false;
    }

    @Override
    public boolean isHovered() {
        return false;
    }

    @Override
    protected boolean isValidClickButton(MouseButtonInfo buttonInfo) {
        return false;
    }

    @Override
    protected void updateWidgetNarration(@NotNull NarrationElementOutput output) {
        // Item slots don't have a message
    }

    public boolean pickUpOrPlace() {
        boolean flag = screen.mouseClicked(new MouseButtonEvent(getX() + 8, getY() + 8, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)), false);
        flag |= screen.mouseReleased(new MouseButtonEvent(getX() + 8, getY() + 8, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)));
        return flag;
    }

    public boolean splitOrPutSingle() {
        boolean flag = screen.mouseClicked(new MouseButtonEvent(getX() + 8, getY() + 8, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_RIGHT, 0)), false);
        flag |= screen.mouseReleased(new MouseButtonEvent(getX() + 8, getY() + 8, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_RIGHT, 0)));
        return flag;
    }

    public void drop() {
        screen.keyPressed(new KeyEvent(((KeyMappingAccessor)Minecraft.getInstance().options.keyDrop).getKey().getValue(), 0, 0));
        screen.keyReleased(new KeyEvent(((KeyMappingAccessor)Minecraft.getInstance().options.keyDrop).getKey().getValue(), 0, 0));
    }

    public Slot getSlot() {
        return slot;
    }
}
