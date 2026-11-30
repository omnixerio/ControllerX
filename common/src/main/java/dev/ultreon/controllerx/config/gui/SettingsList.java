package dev.ultreon.controllerx.config.gui;

import dev.ultreon.controllerx.Config;
import dev.ultreon.controllerx.gui.widget.SelfTouchScrollable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.Function;

public class SettingsList extends ContainerObjectSelectionList<SettingsList.SettingEntry>
        implements SelfTouchScrollable {
    private final DoubleSupplier touchDeadzone;

    private double pressStartX;
    private double pressStartY;
    private boolean pressPending;
    private boolean contentDragging;

    public SettingsList(Minecraft minecraft, int width, int height, int y0, int y1,
                        DoubleSupplier touchDeadzone) {
        super(minecraft, width, height, y0, 28);
        this.touchDeadzone = touchDeadzone;

        centerListVertically = false;
        updateSizeAndPosition(width, y1 - y0, 0, y0);
    }

    public void addToggle(Component label, BooleanSupplier getter, Consumer<Boolean> setter) {
        addToggle(label, getter, setter, () -> true);
    }

    public void addToggle(Component label, BooleanSupplier getter, Consumer<Boolean> setter,
                          BooleanSupplier enabled) {
        ToggleEntry entry = new ToggleEntry(label, getter, setter, enabled);
        addEntry(entry, entry.preferredHeight());
    }

    public void addSlider(String translationKey, double min, double max, double initial,
                          DoubleConsumer setter, Function<Double, String> formatter) {
        SliderEntry entry = new SliderEntry(translationKey, min, max, initial, setter, formatter);
        addEntry(entry, entry.preferredHeight());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        clearPress();

        if (isValidClickButton(event.buttonInfo()) && !isOverScrollbar(event.x(), event.y())) {
            SettingEntry entry = getEntryAtPosition(event.x(), event.y());
            if (entry != null && !entry.isControlAt(event.x(), event.y())) {
                pressStartX = event.x();
                pressStartY = event.y();
                pressPending = true;
            }
        }

        return super.mouseClicked(event, doubleClick) || pressPending;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        if (pressPending) {
            double deadzone = Math.max(0, touchDeadzone.getAsDouble());
            double dx = event.x() - pressStartX;
            double dy = event.y() - pressStartY;

            if (dx * dx + dy * dy > deadzone * deadzone) {
                pressPending = false;
                contentDragging = true;
                setDragging(true);
            } else {
                // Ignore small moves on the list background so a previously
                // focused slider cannot be dragged by accident.
                return true;
            }
        }

        if (contentDragging) {
            setScrollAmount(scrollAmount() - deltaY);
            return true;
        }

        return super.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        boolean handled = super.mouseReleased(event);

        clearPress();
        return handled;
    }

    private void clearPress() {
        pressPending = false;
        contentDragging = false;
        setDragging(false);
    }

    @Override
    public int getRowWidth() {
        return Math.max(100, width - 20);
    }

    protected abstract static class SettingEntry extends ContainerObjectSelectionList.Entry<SettingEntry> {
        protected abstract AbstractWidget widget();

        protected abstract int preferredHeight();

        protected void extractHoverBackground(GuiGraphicsExtractor gfx, boolean hovered) {
            if (hovered || isFocused()) {
                gfx.fill(getX() - 4, getY(), getX() + getWidth(), getY() + getHeight(), 0x40ffffff);
            }
        }

        boolean isControlAt(double x, double y) {
            return widget().isMouseOver(x, y);
        }

        @Override
        public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
            return widget().mouseDragged(event, deltaX, deltaY);
        }

        @Override
        public boolean mouseReleased(MouseButtonEvent event) {
            return widget().mouseReleased(event);
        }

        @NotNull
        @Override
        public List<? extends GuiEventListener> children() {
            return List.of(widget());
        }

        @NotNull
        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of(widget());
        }
    }

    private static class ToggleEntry extends SettingEntry {
        private static final int HEIGHT = 28;
        private static final int CONTROL_HEIGHT = 20;

        private final Component label;
        private final CycleButton<Boolean> toggle;
        private final BooleanSupplier enabled;

        private ToggleEntry(Component label, BooleanSupplier getter, Consumer<Boolean> setter,
                            BooleanSupplier enabled) {
            this.label = label;
            this.enabled = enabled;
            this.toggle = CycleButton.<Boolean>builder(
                            value -> Component.translatable(value
                                    ? "controllerx.config.on" : "controllerx.config.off"),
                            getter::getAsBoolean)
                    .withValues(List.of(false, true))
                    .displayOnlyValue()
                    .create(0, 0, 200, CONTROL_HEIGHT, label, (button, value) -> {
                        setter.accept(value);
                        Config.get().save();
                    });
        }

        @Override
        protected AbstractWidget widget() {
            return toggle;
        }

        @Override
        protected int preferredHeight() {
            return HEIGHT;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor gfx, int mouseX, int mouseY,
                                   boolean hovered, float a) {
            extractHoverBackground(gfx, hovered);

            int controlWidth = 50;
            toggle.active = enabled.getAsBoolean();
            toggle.setX(getX() + getWidth() - controlWidth - 4);
            toggle.setY(getY() + (getHeight() - CONTROL_HEIGHT) / 2);
            toggle.setWidth(controlWidth);
            toggle.setHeight(CONTROL_HEIGHT);
            toggle.extractRenderState(gfx, mouseX, mouseY, a);

            int lineY = getY() + (getHeight() - Minecraft.getInstance().font.lineHeight) / 2;
            gfx.textRenderer().accept(TextAlignment.LEFT, getX() + 4, lineY, label);
        }
    }

    private static class SliderEntry extends SettingEntry {
        private static final int HEIGHT = 44;
        private static final int SLIDER_HEIGHT = 20;

        private final Component label;
        private final ValueSliderButton slider;

        private SliderEntry(String translationKey, double min, double max, double initial,
                            DoubleConsumer setter, Function<Double, String> formatter) {
            this.label = Component.translatable(translationKey, Component.empty());
            this.slider = new ValueSliderButton(0, 0, 200, SLIDER_HEIGHT,
                    Component.literal(formatter.apply(initial)), initial, min, max) {
                {
                    updateMessage();
                }

                @Override
                protected void updateMessage() {
                    setMessage(Component.literal(formatter.apply(getValue())));
                }

                @Override
                protected void applyValue() {
                    setter.accept(getValue());
                    Config.get().save();
                }
            };
        }

        @Override
        protected AbstractWidget widget() {
            return slider;
        }

        @Override
        protected int preferredHeight() {
            return HEIGHT;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor gfx, int mouseX, int mouseY,
                                   boolean hovered, float a) {
            extractHoverBackground(gfx, hovered);

            slider.setX(getX() + 4);
            slider.setY(getY() + 20);
            slider.setWidth(getWidth() - 8);
            slider.setHeight(Math.min(SLIDER_HEIGHT, getHeight() - 24));
            slider.extractRenderState(gfx, mouseX, mouseY, a);

            gfx.textRenderer().accept(TextAlignment.LEFT, getX() + 4, getY() + 4, label);
        }
    }
}
