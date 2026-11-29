//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package dev.ultreon.controllerx.gui;

import com.google.common.collect.ImmutableList;
import dev.ultreon.controllerx.api.Icon;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

@Environment(EnvType.CLIENT)
public class ControllerToast implements Toast {
    private final Icon icon;
    private static final Identifier BACKGROUND_SPRITE = Identifier.withDefaultNamespace("toast/system");
    private List<FormattedCharSequence> titleLines;
    private List<FormattedCharSequence> messageLines;
    private long lastChanged;
    private boolean changed;
    private int width;
    private boolean forceHide;
    private Toast.Visibility wantedVisibility;

    public ControllerToast(Icon icon, final Component title,
                           final @Nullable Component message) {
        this.icon = icon;
        this.wantedVisibility = Visibility.HIDE;
        this.update(title, message);
    }

    private static List<FormattedCharSequence> nullToEmpty(final @Nullable Component text) {
        return text == null ? ImmutableList.of() : splitToLength(text);
    }

    private static List<FormattedCharSequence> splitToLength(final Component text) {
        return Minecraft.getInstance().font.split(text, 200);
    }

    public int width() {
        return this.width;
    }

    public int height() {
        int titleHeight = (this.titleLines.size() - 1) * 12;
        int messageHeight = Math.max(this.messageLines.size(), 1) * 12;
        return 20 + titleHeight + messageHeight;
    }

    public void forceHide() {
        this.forceHide = true;
    }

    public Toast.Visibility getWantedVisibility() {
        return this.wantedVisibility;
    }

    public void update(final ToastManager manager, final long fullyVisibleForMs) {
        if (this.changed) {
            this.lastChanged = fullyVisibleForMs;
            this.changed = false;
        }

        double timeToDisplayUpdate = (double) 5000L * manager.getNotificationDisplayTimeMultiplier();
        long timeSinceUpdate = fullyVisibleForMs - this.lastChanged;
        this.wantedVisibility = !this.forceHide && (double) timeSinceUpdate < timeToDisplayUpdate ? Visibility.SHOW : Visibility.HIDE;
    }

    public void extractRenderState(final GuiGraphicsExtractor graphics, final Font font,
                                   final long fullyVisibleForMs) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BACKGROUND_SPRITE, 0, 0, this.width(), this.height());
        if (this.messageLines.isEmpty()) {
            this.extractTextLines(graphics, font, this.titleLines, 12, -256);
        } else {
            this.extractTextLines(graphics, font, this.titleLines, 7, -256);
            this.extractTextLines(graphics, font, this.messageLines, 7 + this.titleLines.size() * 12, -1);
        }

    }

    private void extractTextLines(final GuiGraphicsExtractor graphics, final Font font,
                                  final List<FormattedCharSequence> textLines, final int yStart, final int textColor) {
        for (int i = 0; i < textLines.size(); ++i) {
            graphics.text(font, textLines.get(i), 18, yStart + i * 12, textColor, false);
        }

    }

    public void reset(final Component title, final @org.jspecify.annotations.Nullable Component message) {
        this.update(title, message);
        this.changed = true;
    }

    private void update(final Component title, final @org.jspecify.annotations.Nullable Component message) {
        this.titleLines = splitToLength(title);
        this.messageLines = nullToEmpty(message);
        this.recalculateWidth();
    }

    public void recalculateWidth() {
        Objects.requireNonNull(Minecraft.getInstance().font);
        int width = Math.max(160, Stream.concat(this.titleLines.stream(), this.messageLines.stream()).mapToInt(Minecraft.getInstance().font::width).max().orElse(200));
        this.width = width + 30;
    }

    public Icon getIcon() {
        return icon;
    }
}
