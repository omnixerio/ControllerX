package dev.ultreon.controllerx.config.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.ultreon.controllerx.api.input.keyboard.keyboard.KeyboardLayouts;
import dev.ultreon.controllerx.gui.widget.SelfTouchScrollable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.DoubleSupplier;

public class KeyboardLayoutList extends ContainerObjectSelectionList<KeyboardLayoutList.LayoutEntry>
        implements SelfTouchScrollable {
    private final Consumer<String> onSelect;
    private final DoubleSupplier touchDeadzone;
    private String selected;

    private LayoutEntry pressedEntry;
    private double pressStartX;
    private double pressStartY;
    private boolean pressPending;
    private boolean contentDragging;

    public KeyboardLayoutList(Minecraft minecraft, int width, int height, int y0, int y1,
                              String selected, Consumer<String> onSelect, DoubleSupplier touchDeadzone) {
        super(minecraft, width, height, y0, 28);
        this.selected = selected == null ? "" : selected;
        this.onSelect = onSelect;
        this.touchDeadzone = touchDeadzone;

        centerListVertically = false;
        updateSizeAndPosition(width, y1 - y0, 0, y0);

        for (String name : KeyboardLayouts.names()) {
            LayoutEntry entry = new LayoutEntry(this, name);
            addEntry(entry);
            if (name.equals(this.selected)) setSelected(entry);
        }
    }

    @Override
    public void setSelected(LayoutEntry entry) {
        super.setSelected(entry);
        if (entry != null) select(entry.name);
    }

    private void select(String name) {
        if (name == null || name.equals(selected)) return;
        selected = name;
        onSelect.accept(name);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        clearPress();

        if (isValidClickButton(event.buttonInfo()) && !isOverScrollbar(event.x(), event.y())) {
            LayoutEntry entry = getEntryAtPosition(event.x(), event.y());
            if (entry != null) {
                pressedEntry = entry;
                pressStartX = event.x();
                pressStartY = event.y();
                pressPending = true;
            }
        }

        boolean handled = super.mouseClicked(event, doubleClick);
        return handled || pressPending;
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
                pressedEntry = null;
                setDragging(true);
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
        if (pressPending && pressedEntry != null
                && getEntryAtPosition(event.x(), event.y()) == pressedEntry) {
            setSelected(pressedEntry);
        }

        if (contentDragging) {
            contentDragging = false;
            setDragging(false);
        }

        clearPress();
        return super.mouseReleased(event);
    }

    private void clearPress() {
        pressedEntry = null;
        pressPending = false;
        contentDragging = false;
        setDragging(false);
    }

    public int getRowWidth() {
        return width - 4;
    }

    protected int getScrollbarPosition() {
        return width - 5;
    }

    protected static class LayoutEntry extends Entry<LayoutEntry> {
        private final KeyboardLayoutList list;
        private final String name;
        private final Component label;
        private final Component preview;
        private final LayoutWidget widget;

        private LayoutEntry(KeyboardLayoutList list, String name) {
            this.list = list;
            this.name = name;
            this.label = Component.translatable("controllerx.config.keyboard_layout."
                    + name.toLowerCase(Locale.ROOT));
            this.preview = createPreview(name);
            this.widget = new LayoutWidget(this);
        }

        private static Component createPreview(String name) {
            char[][] rows = KeyboardLayouts.byName(name)
                    .getLayout(false, false, false);
            StringBuilder text = new StringBuilder();

            for (int row = 1; row < Math.min(4, rows.length); row++) {
                if (row > 1) text.append(' ');

                char[] keys = rows[row];
                for (int column = 1; column < keys.length - 1; column++) {
                    char c = keys[column];
                    if (c == '\0' || Character.isISOControl(c)) continue;
                    text.append(c);
                }
            }

            return Component.literal(text.toString());
        }

        @Override
        public void extractContent(GuiGraphicsExtractor gfx, int mouseX, int mouseY, boolean hovered, float a) {
            widget.setX(getX());
            widget.setY(getY());
            widget.setWidth(getWidth());
            widget.setHeight(getHeight());

            if (hovered || widget.isFocused() || name.equals(list.selected) || this == list.pressedEntry) {
                gfx.fill(getX() - 4, getY(), getX() + getWidth(), getY() + getHeight(), 0x40ffffff);
            }

            int lineHeight = Minecraft.getInstance().font.lineHeight;
            int x = getX() + 4;
            int y = getY() + 4;

            gfx.textRenderer().accept(TextAlignment.LEFT, x, y, label);
            gfx.textRenderer().accept(TextAlignment.LEFT, x, y + lineHeight + 2, preview);
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            // Selection is deferred until mouseReleased so a touch drag can scroll.
            return false;
        }

        @Override
        public boolean keyPressed(KeyEvent event) {
            return widget.keyPressed(event);
        }

        @NotNull
        @Override
        public List<? extends GuiEventListener> children() {
            return List.of(widget);
        }

        @NotNull
        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of(widget);
        }
    }

    private static class LayoutWidget extends AbstractWidget {
        private final LayoutEntry entry;

        private LayoutWidget(LayoutEntry entry) {
            super(0, 0, 1, 1, entry.label);
            this.entry = entry;
        }

        @Override
        protected void extractWidgetRenderState(@NotNull GuiGraphicsExtractor gfx, int mouseX, int mouseY, float a) {
            // The entry renders the label and preview directly.
        }

        @Override
        protected void updateWidgetNarration(@NotNull NarrationElementOutput output) {
            output.add(NarratedElementType.TITLE, entry.label);
        }

        @Override
        public boolean keyPressed(KeyEvent event) {
            if (event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER) {
                entry.list.setSelected(entry);
                return true;
            }
            return super.keyPressed(event);
        }
    }
}
