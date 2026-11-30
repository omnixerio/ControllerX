package dev.ultreon.controllerx.config.gui.tabs;

import dev.ultreon.controllerx.ControllerX;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class TabsHeader extends AbstractWidget {
    public static final int OFFSET = 50;
    private static final Identifier TEXTURE = ControllerX.res("tab_ui/tab");
    private static final Identifier TEXTURE_SELECTED = ControllerX.res("tab_ui/tab_selected");
    private final Font font = Minecraft.getInstance().font;
    private final Tabs tabs;
    private double scrollPosition;
    private double tabScroll;

    public TabsHeader(Tabs tabs) {
        super(0, 0, tabs.getWidth(), 20, tabs.getMessage());
        this.tabs = tabs;
    }

    @Override
    protected void extractWidgetRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int tabWidth = tabs.getTabWidth();
        int tabIndex = tabs.getSelectedTab();

        int expectedX = tabWidth * -tabIndex;

        if (tabScroll > expectedX) {
            tabScroll = Math.max(tabScroll + ((expectedX - tabScroll) / 1.0 * partialTick), expectedX);
        } else if (tabScroll < expectedX) {
            tabScroll = Math.min(tabScroll - ((tabScroll - expectedX) / 1.0 * partialTick), expectedX);
        }

        int x = (int) tabScroll;

        graphics.fill(getX(), 0, getWidth(), getY() + getHeight() - 1, 0xff000000);
        graphics.fill(getX(), getY() + getHeight() - 1, getWidth(), getY() + getHeight(), 0x80ffffff);

        for (int i = 0; i < tabs.getTabCount(); i++) {
            int tabX = OFFSET + x - (tabWidth * -i);
            int tabY = getY() + 1;

            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, tabIndex == i ? TEXTURE_SELECTED : TEXTURE, tabX, tabY, tabWidth, height - 2);
            graphics.textRenderer().acceptScrolling(tabs.getTabAt(i).getMessage(), tabX + tabWidth / 2, tabX, tabX + tabWidth, tabY, tabY + height);
        }
    }

    @Override
    public @NotNull Component getMessage() {
        return tabs.getCurrentTab().getMessage();
    }

    @Override
    protected void updateWidgetNarration(@NotNull NarrationElementOutput narrationElementOutput) {
        // Tab headers don't have narration
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (!isValidClickButton(event.buttonInfo())) return false;

        int tabCount = tabs.getTabCount();
        if (tabCount == 0) return false;

        int relativeY = (int) (event.y() - getY());
        if (relativeY < 0 || relativeY >= height) return false;

        int relativeX = (int) (event.x() - getX()) - OFFSET;
        int index = (int) Math.floor((relativeX - tabScroll) / (double) tabs.getTabWidth());
        if (index < 0 || index >= tabCount) return false;

        selectTab(index);
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        double oldScrollPosition = scrollPosition;
        scrollPosition += deltaY / 2.0;

        int index = (int) scrollPosition;
        if (index != (int) oldScrollPosition) {
            int tabCount = tabs.getTabCount();
            index = Mth.clamp(index, 0, tabCount - 1);
            scrollPosition = Mth.clamp(scrollPosition, 0, tabCount);
            selectTab((index + tabCount) % tabCount);
            return true;
        }

        return super.mouseScrolled(mouseX, mouseY, deltaX, deltaY);
    }

    public void selectTab(int index) {
        scrollPosition = index;
        tabs.selectTab(index);
    }

    public void resize(int width) {
        setWidth(width);
    }
}
