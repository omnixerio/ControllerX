package dev.ultreon.controllerx.config.gui;

import dev.ultreon.controllerx.ControllerX;
import dev.ultreon.controllerx.impl.ControllerMapping;
import dev.ultreon.controllerx.config.Config;
import dev.ultreon.controllerx.config.entries.ControllerBindingEntry;
import dev.ultreon.controllerx.impl.contexts.InGameControllerContext;
import dev.ultreon.controllerx.text.Texts;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class BindingsList extends ContainerObjectSelectionList<BindingsList.ListEntry> {
    private final List<ListEntry> entries = new ArrayList<>();
    private final Config config;

    public BindingsList(Minecraft minecraft, int width, int height, int y0, int y1, Config config) {
        super(minecraft, width, height, y0, 28);
        this.setHeight(y1 - y0);
        this.config = config;
        centerListVertically = false;
    }

    public void addEntries(ConfigEntry<?>[] options, KeyMapping.Category keyMapCategory) {
        for (ConfigEntry<?> option : options) {
            if (!(option instanceof ControllerBindingEntry<?> entry)) continue;
            ListEntry of = ListEntry.of(this, config, getRowWidth(), option);
            ControllerMapping<?> mapping = entry.getMapping();
            if (keyMapCategory != null) {
                KeyMapping keyMapping = InGameControllerContext.INSTANCE.getControllerToKey().get(mapping);
                if (keyMapping != null && keyMapping.getCategory().equals(keyMapCategory)) {
                    entries.add(of);
                    addEntry(of);
                }
                continue;
            }
            entries.add(of);
            addEntry(of);
        }
    }

    @Override
    protected void clearEntries() {
        super.clearEntries();
        entries.clear();
    }

    public int getRowWidth() {
        return width - 4;
    }

    protected int getScrollbarPosition() {
        return width - 5;
    }

    public void save() {
        for (ListEntry entry : entries) {
            entry.configEntry.setFromWidget(entry.widget);
        }
        config.save();
    }

    public void setSize(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    protected static class ListEntry extends Entry<ListEntry> {
        private final BindingsList list;
        final ControllerBindingEntry<?> configEntry;
        final Button resetBtn;
        AbstractWidget widget;

        private ListEntry(BindingsList list, Config config, ConfigEntry<?> configEntry, int rowWidth) {
            this.list = list;
            this.configEntry = (ControllerBindingEntry<?>) configEntry;
            widget = configEntry.createButton(config, rowWidth - 160, 0, 150);

            resetBtn = new ImageButton(0, 0, 20, 20, new WidgetSprites(ControllerX.res("reset"), ControllerX.res("reset_focus")), button -> {
                configEntry.reset();
                widget = configEntry.createButton(config, list.getRowWidth() - 160, 0, 150);
            }, Texts.GUI_RESET);
        }

        public static ListEntry of(BindingsList list, Config config, int rowWidth, ConfigEntry<?> entry) {
            return new ListEntry(list, config, entry, rowWidth);
        }

        public void select() {
            list.setFocused(this);
            setFocused(widget);
        }

        @Override
        public void extractContent(GuiGraphicsExtractor gfx, int mouseX, int mouseY, boolean hovered, float a) {
            if (list.isMouseOver(mouseX, mouseY) && isMouseOver(mouseX, mouseY)) {
                gfx.fill(getX() - 4, getY(), getX() + getWidth(), getY() + getHeight(), 0x40ffffff);
            }

            int rowWidth = getWidth();
            int rowHeight = getHeight();

            Minecraft mc = Minecraft.getInstance();
            gfx.textRenderer().accept(TextAlignment.LEFT, 2 + getX(), getY() + rowHeight / 2 - mc.font.lineHeight / 2, configEntry.getDescription());

            widget.setX(getX() + rowWidth - widget.getWidth() - 2 - 22);
            widget.setY(getY() + 2);
            widget.extractRenderState(gfx, mouseX, mouseY, a);

            resetBtn.setX(getX() + rowWidth - resetBtn.getWidth() - 2);
            resetBtn.setY(getY() + 2);
            resetBtn.extractRenderState(gfx, mouseX, mouseY, a);
        }

        @NotNull
        public List<? extends GuiEventListener> children() {
            return List.of(widget, resetBtn);
        }

        @NotNull
        public List<? extends NarratableEntry> narratables() {
            return List.of(widget, resetBtn);
        }
    }
}
