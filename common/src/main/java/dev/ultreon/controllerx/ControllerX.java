package dev.ultreon.controllerx;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.client.ClientGuiEvent;
import dev.architectury.event.events.client.ClientLifecycleEvent;
import dev.architectury.event.events.client.ClientScreenInputEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.hooks.client.screen.ScreenAccess;
import dev.architectury.platform.Platform;
import dev.architectury.platform.client.ConfigurationScreenRegistry;
import dev.ultreon.controllerx.api.ICxInternals;
import dev.ultreon.controllerx.api.config.IConfig;
import dev.ultreon.controllerx.api.extension.ICxExtension;
import dev.ultreon.controllerx.api.input.IControllerBackend;
import dev.ultreon.controllerx.gui.screen.ControllerXConfigScreen;
import dev.ultreon.controllerx.gui.widget.SelfTouchScrollable;
import dev.ultreon.controllerx.impl.ControllerMappings;
import dev.ultreon.controllerx.api.IControllerMappings;
import dev.ultreon.controllerx.api.IControllerX;
import dev.ultreon.controllerx.api.input.IControllerInput;
import dev.ultreon.controllerx.config.gui.BindingsScreen;
import dev.ultreon.controllerx.impl.contexts.VirtKeyboardControllerContext;
import dev.ultreon.controllerx.init.ModSounds;
import dev.ultreon.controllerx.backend.sdl.SdlControllerBackend;
import dev.ultreon.controllerx.api.ControllerContext;
import dev.ultreon.controllerx.config.Config;
import dev.ultreon.controllerx.gui.ControllerHud;
import dev.ultreon.controllerx.gui.KeyboardHud;
import dev.ultreon.controllerx.gui.TouchControlsOverlay;
import dev.ultreon.controllerx.input.ControllerInput;
import dev.ultreon.controllerx.input.TouchInput;
import dev.ultreon.controllerx.api.input.InputType;
import dev.ultreon.controllerx.api.input.keyboard.keyboard.KeyboardLayouts;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;

public abstract class ControllerX implements IControllerX {
    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static final Logger LOGGER = LoggerFactory.getLogger("ControllerX");
    public static final String BINDINGS_DIRECTORY = "config/controllerx-bindings";
    /** One wheel notch is worth this many GUI pixels when translating a touch drag. */
    private static final double TOUCH_SCROLL_PIXELS = 32.0D;

    private static ControllerX instance;

    public ControllerInput input;
    public TouchInput touchInput;
    public boolean skippedWarning;
    public ControllerHud controllerHud;
    private KeyboardHud keyboardHud;
    private TouchControlsOverlay touchControlsOverlay;
    private InputType inputType = InputType.KEYBOARD_AND_MOUSE;
    private int inputCooldown;
    private boolean canChangeInput = true;

    @ApiStatus.Internal
    public VirtualKeyboard virtualKeyboard;
    private final CxInternals cxInternals = new CxInternals();
    private final List<ICxExtension> extensions = new ArrayList<>();
    private static IControllerBackend backend;

    protected ControllerX() {
        instance = this;

        ConfigurationScreenRegistry.register(Platform.getMod(MOD_ID), ControllerXConfigScreen::new);
        ModSounds.register();

        backend = new SdlControllerBackend();

        ServiceLoader<ICxExtension> load = ServiceLoader.load(ICxExtension.class);
        for (ICxExtension extension : load) {
            extensions.add(extension);
        }

        ClientLifecycleEvent.CLIENT_STARTED.register(this::clientStarted);

        LOGGER.info("ControllerX initialized");
    }

    private EventResult initGui(Screen screen, ScreenAccess screenAccess) {
        if (input.isVirtualKeyboardOpen()) {
            // SCARY!
            virtualKeyboard.getScreen().resize(Minecraft.getInstance().getWindow().getGuiScaledWidth(), Minecraft.getInstance().getWindow().getGuiScaledHeight());
            return EventResult.pass();
        }

        return EventResult.pass();
    }

    private void postInitGui(Screen screen, ScreenAccess screenAccess) {
        if (screen instanceof AbstractContainerScreen<?> containerScreen) {
            Hooks.hookContainerSlots(containerScreen, screenAccess);
        } else if (screen instanceof ControlsScreen controlsScreen) {
            List<? extends GuiEventListener> children = controlsScreen.children();
            for (GuiEventListener child : children) {
                if (child instanceof Button button) {
                    if (button.getMessage().equals(Component.translatable("gui.done"))) {
                        screenAccess.addRenderableWidget(Button.builder(Component.translatable("controllerx.screen.controller_bindings"), _ -> new BindingsScreen(screen).open()).bounds(button.getX(), button.getY(), button.getWidth(), button.getHeight()).build());
                        button.setY(button.getY() + button.getHeight() + 10);
                        break;
                    }
                }
            }
        }
    }

    private void initKeyboardLayout() {
        input.setLayout(KeyboardLayouts.byName(dev.ultreon.controllerx.Config.get().keyboardLayout));
    }

    private void tickInput(Minecraft minecraft) {
        Screen screen = minecraft.gui.screen();

        // Gameplay input must be sampled on the game tick, before Minecraft
        // consumes key mappings. Sampling it from the HUD renderer meant a tap
        // released between frames queued its click too late for that tick.
        if (screen != null) {
            input.updateScreen(screen);
        } else {
            input.update();
        }

        if (inputCooldown > 0) {
            inputCooldown--;
            if (inputCooldown == 0) {
                canChangeInput = true;
            }
        }
    }

    private void renderGui(Screen screen, GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTicks) {
        if (input.isVirtualKeyboardOpen()) {
            virtualKeyboard.extractRenderState(gfx, mouseX, mouseY, partialTicks);
            return;
        }
        if (screen != null) {
            touchControlsOverlay.extractScreenCloseButton(gfx, mouseX, mouseY);
        }
        controllerHud.extractRenderState(gfx, partialTicks);
    }

    public static Identifier res(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public void initMod() {
        backend.init();

        ClientLifecycleEvent.CLIENT_STOPPING.register(ControllerX::quitGame);
        touchInput = new TouchInput();
        touchInput.init();
        input = new ControllerInput(this);

        controllerHud = new ControllerHud();
        keyboardHud = new KeyboardHud();
        touchControlsOverlay = new TouchControlsOverlay(touchInput);

        registerEvents();

        if (input.isConnected()) {
            inputType = InputType.CONTROLLER;
        }

        initKeyboardLayout();
        virtualKeyboard = new VirtualKeyboard();

        hookInput();

        Iterable<IConfig> configs = ControllerContext.createConfigs();

        Path dir = Paths.get(BINDINGS_DIRECTORY);
        if (!Files.exists(dir)) {
            try {
                Files.createDirectories(dir);
            } catch (IOException e) {
                LOGGER.error("Failed to create config directory", e);
            }

            for (IConfig config : configs) {
                config.save();
            }
        } else for (IConfig config : configs) {
            config.load();
        }
    }

    private void hookInput() {
        ClientScreenInputEvent.KEY_PRESSED_PRE.register(this::keyPressed);
        ClientScreenInputEvent.KEY_RELEASED_PRE.register(this::keyReleased);
        ClientScreenInputEvent.CHAR_TYPED_PRE.register(this::charTyped);
        ClientScreenInputEvent.MOUSE_CLICKED_PRE.register(this::mouseClicked);
        ClientScreenInputEvent.MOUSE_CLICKED_POST.register(this::mouseClickedPost);
        ClientScreenInputEvent.MOUSE_DRAGGED_PRE.register(this::mouseDragged);
        ClientScreenInputEvent.MOUSE_SCROLLED_PRE.register(this::mouseScrolled);
        ClientScreenInputEvent.MOUSE_RELEASED_PRE.register(this::mouseReleased);
    }

    private void registerEvents() {
        ClientGuiEvent.RENDER_HUD.register(this::renderHud);
        ClientGuiEvent.RENDER_POST.register(this::renderGui);
        ClientGuiEvent.INIT_PRE.register(this::initGui);
        ClientGuiEvent.INIT_POST.register(this::postInitGui);
        ClientTickEvent.CLIENT_PRE.register(this::tickInput);
    }

    private static boolean isUsingVirtualKeyboard(Minecraft minecraft) {
        return IControllerX.get().getInput().isVirtualKeyboardOpen();
    }

    /** Touch events are also delivered as mouse events by SDL; don't let those flip the input mode back. */
    private boolean isTouchActive() {
        return dev.ultreon.controllerx.Config.get().enableTouchControls
                && touchInput != null && touchInput.isFingerDown();
    }

    /** Prevent SDL's synthetic mouse events from also clicking widgets under the virtual controls. */
    private boolean isTouchOnControl(MouseButtonEvent event) {
        return Minecraft.getInstance().gui.screen() == null
                && touchInput != null && input != null && !input.isVirtualKeyboardOpen()
                && touchInput.isRecentlyActive() && touchInput.isControlAt(event.x(), event.y());
    }

    /** Let widgets with their own drag handling receive the raw touch-drag event. */
    private static boolean isSelfTouchScrolling(GuiEventListener listener, double x, double y) {
        if (listener instanceof SelfTouchScrollable) return true;
        if (listener instanceof ContainerEventHandler container) {
            return container.getChildAt(x, y)
                    .map(child -> isSelfTouchScrolling(child, x, y))
                    .orElse(false);
        }
        return false;
    }

    /** The screen back button is a touch-only affordance; other input modes keep vanilla screens untouched. */
    private boolean isTouchCloseButtonActive(Screen screen) {
        return screen != null
                && dev.ultreon.controllerx.Config.get().enableTouchControls
                && input != null && !input.isVirtualKeyboardOpen()
                && getInputType() == InputType.TOUCHSCREEN;
    }

    private boolean isTouchCloseButtonClicked(Minecraft client, Screen screen, MouseButtonEvent event) {
        return event.button() == InputConstants.MOUSE_BUTTON_LEFT
                && isTouchCloseButtonActive(screen)
                && TouchControlsOverlay.closeButtonBounds(client.getWindow().getGuiScaledWidth())
                        .contains(event.x(), event.y());
    }

    private void clientStarted(Minecraft instance) {
        ControllerContext.register(VirtKeyboardControllerContext.INSTANCE, ControllerX::isUsingVirtualKeyboard);
        for (ICxExtension extension : extensions) extension.onRegisterContexts();
        ControllerContext.freeze();

        KeyboardHud.addMapping(Minecraft.getInstance().options.keyAttack);
        KeyboardHud.addMapping(Minecraft.getInstance().options.keyUse);
        KeyboardHud.addMapping(Minecraft.getInstance().options.keyJump);
        KeyboardHud.addMapping(Minecraft.getInstance().options.keyShift);
        KeyboardHud.addMapping(Minecraft.getInstance().options.keyChat);
        KeyboardHud.addMapping(Minecraft.getInstance().options.keyCommand);

        initMod();
    }

    private void renderHud(GuiGraphicsExtractor gfx, DeltaTracker partialTicks) {
        if (Minecraft.getInstance().gui.screen() != null) return;

        controllerHud.extractRenderState(gfx, partialTicks.getRealtimeDeltaTicks());
        keyboardHud.extractRenderState(gfx, partialTicks.getRealtimeDeltaTicks());
        touchControlsOverlay.extractRenderState(gfx, partialTicks.getRealtimeDeltaTicks());
    }

    private static void quitGame(Minecraft minecraft) {
        if (ControllerX.instance != null && ControllerX.instance.touchInput != null) {
            ControllerX.instance.touchInput.close();
        }
        backend.quit();
    }

    public static ControllerX get() {
        return instance;
    }

    @Override
    public IControllerMappings createMappings() {
        return new ControllerMappings();
    }

    @Override
    public IControllerInput getInput() {
        return input;
    }

    @Override
    public IConfig createConfig(Identifier id, ControllerContext controllerContext) {
        Config config = new Config(id, controllerContext);
        Config.register(config);
        return config;
    }

    @Override
    public ICxInternals getInternals() {
        return cxInternals;
    }

    public void setInputType(InputType inputType, int cooldown) {
        if (!canChangeInput) return;
        if (inputType == this.inputType) return;

        this.inputType = inputType;
        inputCooldown = cooldown;
        canChangeInput = false;
    }

    @ApiStatus.Experimental
    public void forceSetInputType(InputType inputType, int cooldown) {
        if (inputType == this.inputType) return;

        this.inputType = inputType;
        inputCooldown = cooldown;
        canChangeInput = false;
    }

    public InputType getInputType() {
        return inputType;
    }

    public void setInputType(InputType inputType) {
        setInputType(inputType, 10);
    }

    public IControllerBackend getBackend() {
        return backend;
    }

    private EventResult keyPressed(Minecraft client, Screen screen, KeyEvent event) {
        setInputType(InputType.KEYBOARD_AND_MOUSE);

        if (input.isVirtualKeyboardOpen()) {
            virtualKeyboard.getScreen().keyPressed(event);
            return EventResult.interruptFalse();
        }
        return EventResult.pass();
    }

    private EventResult keyReleased(Minecraft client, Screen screen, KeyEvent event) {
        setInputType(InputType.KEYBOARD_AND_MOUSE);
        if (input.isVirtualKeyboardOpen()) {
            virtualKeyboard.getScreen().keyReleased(event);
            return EventResult.interruptFalse();
        }
        return EventResult.pass();
    }

    private EventResult charTyped(Minecraft client, Screen screen, CharacterEvent event) {
        setInputType(InputType.KEYBOARD_AND_MOUSE);
        if (input.isVirtualKeyboardOpen()) {
            virtualKeyboard.getScreen().charTyped(event);
            return EventResult.interruptFalse();
        }
        return EventResult.pass();
    }

    private EventResult mouseClicked(Minecraft client, Screen screen, MouseButtonEvent event, boolean doubleClick) {
        if (isTouchCloseButtonClicked(client, screen, event)) {
            // Screen.onClose() returns to the parent screen (or the game) just
            // like Escape does, but without synthesising a key event.
            screen.onClose();
            return EventResult.interruptFalse();
        }
        if (isTouchOnControl(event)) return EventResult.interruptFalse();
        if (!isTouchActive()) setInputType(InputType.KEYBOARD_AND_MOUSE);
        if (input.isVirtualKeyboardOpen()) {
            virtualKeyboard.getScreen().mouseClicked(event, doubleClick);
            return EventResult.interruptFalse();
        }
        return EventResult.pass();
    }

    private EventResult mouseClickedPost(Minecraft client, Screen screen, MouseButtonEvent event, boolean doubleClick) {
        input.tryOpenVirtualKeyboard(screen);
        return EventResult.pass();
    }

    private EventResult mouseDragged(Minecraft client, Screen screen, MouseButtonEvent event, double dx, double dy) {
        if (isTouchCloseButtonClicked(client, screen, event)) return EventResult.interruptFalse();
        if (isTouchOnControl(event)) return EventResult.interruptFalse();
        if (!isTouchActive()) setInputType(InputType.KEYBOARD_AND_MOUSE);
        if (input.isVirtualKeyboardOpen()) {
            virtualKeyboard.getScreen().mouseDragged(event, dx, dy);
            return EventResult.interruptFalse();
        }

        if (screen != null && isTouchActive() && isSelfTouchScrolling(screen, event.x(), event.y())) {
            return EventResult.pass();
        }

        // SDL reports a finger drag as a mouse drag. Vanilla only scrolls while
        // dragging the scrollbar itself, so translate the drag into wheel input
        // for whatever scrollable widget is under the finger instead.
        if (screen != null && isTouchActive()) {
            double amountX = dx / TOUCH_SCROLL_PIXELS;
            double amountY = dy / TOUCH_SCROLL_PIXELS;
            if ((amountX != 0.0D || amountY != 0.0D)
                    && screen.mouseScrolled(event.x(), event.y(), amountX, amountY)) {
                // The widget consumed the scroll; don't also run its drag
                // handling for the same motion.
                return EventResult.interruptFalse();
            }
        }

        return EventResult.pass();
    }

    private EventResult mouseScrolled(Minecraft client, Screen screen, double mouseX, double mouseY, double amountX, double amountY) {
        if (!isTouchActive()) setInputType(InputType.KEYBOARD_AND_MOUSE);
        if (input.isVirtualKeyboardOpen()) {
            virtualKeyboard.getScreen().mouseScrolled(mouseX, mouseY, amountX, amountY);
            return EventResult.interruptFalse();
        }
        return EventResult.pass();
    }

    private EventResult mouseReleased(Minecraft client, Screen screen, MouseButtonEvent event) {
        if (isTouchCloseButtonClicked(client, screen, event)) return EventResult.interruptFalse();
        if (isTouchOnControl(event)) return EventResult.interruptFalse();
        if (!isTouchActive()) setInputType(InputType.KEYBOARD_AND_MOUSE);
        if (input.isVirtualKeyboardOpen()) {
            virtualKeyboard.getScreen().mouseReleased(event);
            return EventResult.interruptFalse();
        }
        return EventResult.pass();
    }
}
