package dev.ultreon.controllerx.config.gui.tabs;

import dev.ultreon.controllerx.init.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

public class Tabs extends AbstractContainerEventHandler implements Renderable, NarratableEntry {
    private final List<Tab> tabs = new ArrayList<>();
    private final Consumer<Tabs> focusSetter;
    private Tab currentTab;
    private int current;
    private int tabWidth = 100;
    private final TabsHeader header = new TabsHeader(this);
    private int x, y;
    private int width, height;

    public Tabs(int x, int y, int width, int height, Consumer<Tabs> focusSetter) {
        super();
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.focusSetter = focusSetter;

        header.setPosition(x, y);
        header.setSize(width, header.getHeight());
    }

    public void addTab(Tab tab) {
        tabs.add(tab);

        tab.setPosition(x, y + header.getHeight());
        tab.resize(width, height);

        if (currentTab == null) {
            currentTab = tab;
            current = tabs.indexOf(tab);
            focusSetter.accept(this);
        }

        tab.nextFocusPath(new FocusNavigationEvent.InitialFocus());
    }

    public void selectTab(int index) {
        if (index < 0 || index >= tabs.size() || current == index) return;

        currentTab = tabs.get(index);
        current = index;
        focusSetter.accept(this);
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.MENU_TICK.get(), 1));
    }

    public void previousTab() {
        selectTab((current - 1 + tabs.size()) % tabs.size());
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.MENU_TICK.get(), 1));
    }

    public void nextTab() {
        selectTab((current + 1) % tabs.size());
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.MENU_TICK.get(), 1));
    }

    public int getTabWidth() {
        return tabWidth;
    }

    public void setTabWidth(int tabWidth) {
        if (tabWidth < 15) throw new IllegalArgumentException("Tab width must be at least 15");
        this.tabWidth = tabWidth;
    }

    @Override
    public @Nullable ComponentPath nextFocusPath(FocusNavigationEvent event) {
        if (currentTab != null) {
            ComponentPath currentFocusPath = currentTab.getCurrentFocusPath();
            if (event instanceof FocusNavigationEvent.InitialFocus) {
                if (currentFocusPath == null) {
                    currentTab.setFocused(true);
                }
                currentFocusPath = currentTab.getCurrentFocusPath();
                return ComponentPath.path(this, currentFocusPath == null ? currentTab.nextFocusPath(event) : currentFocusPath);
            } else {
                return ComponentPath.path(this, currentTab.nextFocusPath(event));
            }
        }

        return null;
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + header.getHeight() + height;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (header.isMouseOver(event.x(), event.y())) {
            return header.mouseClicked(event, doubleClick);
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (header.isMouseOver(x, y) && header.mouseScrolled(x, y, scrollX, scrollY)) return true;

        return currentTab != null && currentTab.mouseScrolled(x, y, scrollX, scrollY);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor GuiGraphicsExtractor, int mouseX, int mouseY, float partialTick) {
        header.setPosition(x, y);
        header.setSize(width, header.getHeight());
        if (currentTab != null) {
            currentTab.setPosition(x, y + header.getHeight());
        }

        header.extractRenderState(GuiGraphicsExtractor, mouseX, mouseY, partialTick);
        if (currentTab != null) {
            currentTab.extractRenderState(GuiGraphicsExtractor, mouseX, mouseY, partialTick);
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return super.keyPressed(event);
    }

    @Override
    public @NotNull List<? extends GuiEventListener> children() {
        if (currentTab == null) return Collections.emptyList();;
        return Collections.singletonList(currentTab);
    }

    public void resize(int width, int height) {
        this.width = width;
        this.height = height;

        header.setPosition(x, y);
        header.setSize(width, header.getHeight());

        for (Tab tab : tabs) {
            tab.setPosition(x, y + header.getHeight());
            tab.resize(width, height);
        }
    }

    public int getHeaderHeight() {
        return header.getHeight();
    }

    public int getTabCount() {
        return tabs.size();
    }

    public Tab getCurrentTab() {
        return currentTab;
    }

    public Tab getTabAt(int idx) {
        if (idx < 0 || idx >= tabs.size()) throw new IndexOutOfBoundsException("Tab index out of bounds: " + idx);
        return tabs.get(idx);
    }

    public int getSelectedTab() {
        return current;
    }

    public ComponentPath focusTab() {
        return ComponentPath.path(this, currentTab.nextFocusPath(new FocusNavigationEvent.InitialFocus()));
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    @Override
    public @NotNull NarrationPriority narrationPriority() {
        return NarrationPriority.NONE;
    }

    @Override
    public void updateNarration(NarrationElementOutput narrationElementOutput) {

    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public Component getMessage() {
        TabsHeader header = this.header;
        if (header == null) return Component.empty();
        return header.getMessage();
    }
}
