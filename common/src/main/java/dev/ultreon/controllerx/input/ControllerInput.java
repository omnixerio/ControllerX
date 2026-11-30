package dev.ultreon.controllerx.input;

import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.impl.ScreenAccessImpl;
import dev.ultreon.controllerx.api.Icon;
import dev.ultreon.controllerx.api.VirtualKeyboardEditCallback;
import dev.ultreon.controllerx.api.input.*;
import dev.ultreon.controllerx.config.gui.tabs.Tabs;
import dev.ultreon.controllerx.impl.contexts.ChatControllerContext;
import dev.ultreon.controllerx.impl.contexts.InGameControllerContext;
import dev.ultreon.controllerx.impl.contexts.MenuControllerContext;
import dev.ultreon.controllerx.*;
import dev.ultreon.controllerx.impl.ControllerAction;
import dev.ultreon.controllerx.api.ControllerContext;
import dev.ultreon.controllerx.impl.ControllerMapping;
import dev.ultreon.controllerx.gui.ControllerInputHandler;
import dev.ultreon.controllerx.gui.ControllerToast;
import dev.ultreon.controllerx.gui.widget.ItemSlot;
import dev.ultreon.controllerx.injection.CreativeModeInventoryScreenInjection;
import dev.ultreon.controllerx.api.input.keyboard.keyboard.KeyboardLayout;
import dev.ultreon.controllerx.mixin.accessors.KeyMappingAccessor;
import dev.ultreon.controllerx.mixin.accessors.ScreenAccessor;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2f;
import org.lwjgl.sdl.SDLKeycode;

public class ControllerInput extends KeyboardInput implements IControllerInput {
    @ApiStatus.Internal public static boolean moddedMappingsLoaded = false;
    private final Vector2f leftStick = new Vector2f();
    private final Vector2f rightStick = new Vector2f();

    private IController connected;
    private final float[] oldAxes = new float[ControllerSignedFloat.values().length];
    private final float[] axes = new float[ControllerSignedFloat.values().length];
    private final Vector2f tmp = new Vector2f();
    private final ControllerX mod;
    private KeyboardLayout layout;
    private String virtualKeyboardValue = "";
    private boolean virtualKeyboardOpen;
    private boolean screenWasOpen;
    private InterceptCallback interceptCallback;
    private IInterceptInvalidation IInterceptInvalidation = new IInterceptInvalidation() {
        @Override
        public void onIntercept(InterceptCallback callback) {
            // Do nothing
        }

        @Override
        public boolean isStillValid() {
            return false;
        }
    };
    private final IControllerBackend backend = ControllerX.get().getBackend();
    private static final long TOUCH_HOLD_MILLIS = TouchInput.TAP_MAX_MILLIS;
    private static final float WASD_ACTIVATION = 0.5F;

    private final TouchInput touch;
    private final Vector2f touchLook = new Vector2f();
    private int lastTouchDirection;
    private boolean touchKeysHeld;
    private boolean touchBreaking;
    private boolean wasdKeysManaged;
    private GuiEventListener lastTouchFocus;
    private Renderable focused;

    public ControllerInput(ControllerX mod) {
        super(Minecraft.getInstance().options);
        this.mod = mod;
        this.touch = mod.touchInput;

        pollEvents();
    }

    @ApiStatus.Internal
    public void update() {
        Minecraft mc = Minecraft.getInstance();
        touch.setWorldInteractionEnabled(true);
        touch.update(mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
        if (pollEvents()) {
            releaseWasdKeys(mc);
            return;
        }

        if (touch.isActive()) {
            ControllerX.get().forceSetInputType(InputType.TOUCHSCREEN, 10);
        }

        if (mod.input.isVirtualKeyboardOpen()) {
            releaseWasdKeys(mc);
            handleScreen(mc.player, mod.virtualKeyboard.getScreen());
            return;
        }

        if (screenWasOpen) {
            screenWasOpen = false;
            releaseWasdKeys(mc);
            releaseTouchState(mc);
            return;
        }

        leftStick.set(getJoystick(ControllerVec2.LeftStick));
        rightStick.set(getJoystick(ControllerVec2.RightStick));
        if ((ControllerContext.get()) instanceof InGameControllerContext context) {
            LocalPlayer player = context.player();

            Vector2f move = context.movePlayer.getAction().get2DValue();
            applyWasdMovement(move.x, move.y, mc);

            player.setXRot(Mth.clamp((float) (player.getXRot() + context.lookPlayer.getAction().get2DValue().y * mc.options.sensitivity().get() * mc.getDeltaTracker().getGameTimeDeltaTicks() * 10), -90, 90));
            player.setYRot((float) (player.getYRot() + context.lookPlayer.getAction().get2DValue().x * mc.options.sensitivity().get() * mc.getDeltaTracker().getGameTimeDeltaTicks() * 10));

            this.keyPresses = new Input(false, false, false, false, context.jump.getAction().isPressed(), context.sneak.getAction().isPressed(), context.run.getAction().isPressed());

            if (context.itemLeft.getAction().isJustPressed()) GameApi.scrollHotbar(-1);
            if (context.itemRight.getAction().isJustPressed()) GameApi.scrollHotbar(1);

            int tappedSlot = touch.consumeHotbarSlot();
            if (tappedSlot >= 0) player.getInventory().setSelectedSlot(tappedSlot);

            // Tapping the hotbar's right-hand inventory button is a toggle, so
            // only one click may be queued per touch. Skip the gamepad mapping
            // this tick as well, or a held Y button would toggle it twice.
            boolean inventoryButtonClicked = touch.consumeInventoryButton();
            if (inventoryButtonClicked) {
                KeyMapping.click(((KeyMappingAccessor) mc.options.keyInventory).getKey());
            }

            for (KeyMapping keyMapping : mc.options.keyMappings) {
                ControllerAction<?> shouldClick = actionFromKeyMap(mc, keyMapping);
                KeyMappingAccessor keyMappingAccessor = (KeyMappingAccessor) keyMapping;

                if (shouldClick == null) continue;

                // Inventory is a toggle: queue one click per press. Holding the button must not
                // queue more clicks, or the press that closes the menu would reopen it.
                if (keyMapping == mc.options.keyInventory) {
                    if (!inventoryButtonClicked && shouldClick.isJustPressed()) {
                        KeyMapping.click(keyMappingAccessor.getKey());
                    }
                    continue;
                }

                if (shouldClick.isPressed()) {
                    keyMapping.setDown(true);

                    if (keyMappingAccessor.getKey().getType() == InputConstants.Type.KEYBOARD ||
                            keyMappingAccessor.getKey().getType() == InputConstants.Type.MOUSE && shouldClick.isJustPressed()) {
                        keyMappingAccessor.setClickCount(keyMappingAccessor.getClickCount() + 1);
                    }
                }

                if (shouldRelease(mc, keyMapping)) {
                    keyMapping.setDown(false);
                    keyMappingAccessor.setClickCount(0);
                }
            }

            if (context.gameMenu.getAction().isJustPressed()) {
                mc.gui.setScreen(new PauseScreen(true));
            }

            // A tap can be released on the final frame, so apply pending taps
            // even after every finger is gone. Release the held keys first so
            // that cleanup doesn't erase the use click queued by the tap.
            if (touch.isActive() || touch.hasPendingTap(TOUCH_HOLD_MILLIS)) {
                if (!touch.isActive()) releaseTouchState(mc);
                applyTouchGameplay(mc, player);
            } else {
                releaseTouchState(mc);
            }
        } else {
            releaseTouchState(mc);
            releaseWasdKeys(mc);
            leftStick.set(0, 0);
            rightStick.set(0, 0);
            keyPresses = new Input(false, false, false, false, false, false, false);
            moveVector = new Vec2(0, 0);
        }
    }

    private void applyTouchGameplay(Minecraft mc, LocalPlayer player) {
        Vector2f move = touch.getMovement();
        applyWasdMovement(move.x, move.y, mc);
        leftStick.set(move.x, -move.y);
        rightStick.set(0, 0);

        Vector2f look = touch.consumeLook(touchLook);
        player.setXRot(Mth.clamp((float) (player.getXRot() + look.y), -90F, 90F));
        player.setYRot((float) (player.getYRot() + look.x));

        this.keyPresses = new Input(false, false, false, false,
                touch.isPressed(TouchButton.JUMP),
                touch.isPressed(TouchButton.SNEAK),
                touch.isPressed(TouchButton.SPRINT));

        // Presses directly on the world use hold to break/attack and short tap
        // to place/use. They are ray-traced from the finger position by
        // TouchInput and substituted into Minecraft's hit result for the tick
        // that consumes these clicks.
        boolean breaking = touch.isWorldGestureActive() && touch.isWorldHeldFor(TOUCH_HOLD_MILLIS);
        if (breaking) {
            KeyMappingAccessor attack = (KeyMappingAccessor) mc.options.keyAttack;
            mc.options.keyAttack.setDown(true);
            if (!touchBreaking) attack.setClickCount(attack.getClickCount() + 1);
        } else {
            releaseTouchKey(mc.options.keyAttack);
        }
        touchBreaking = breaking;

        if (touch.consumeWorldTap()) {
            KeyMapping.click(((KeyMappingAccessor) mc.options.keyUse).getKey());
        }

        setTouchKey(mc.options.keyJump, TouchButton.JUMP);
        setTouchKey(mc.options.keyShift, TouchButton.SNEAK);
        setTouchKey(mc.options.keySprint, TouchButton.SPRINT);

        touchKeysHeld = true;
    }

    /**
     * Sends joystick movement through the vanilla WASD mappings when requested.
     * Movement packets then match keyboard input on multiplayer servers.
     */
    private void applyWasdMovement(float right, float down, Minecraft mc) {
        if (ControllerX.get().getInputType() == InputType.KEYBOARD_AND_MOUSE) {
            // Never touch the physical WASD mappings in keyboard mode. Release
            // previously faked keys once, then let vanilla handle movement.
            if (wasdKeysManaged) releaseWasdKeys(mc);
            moveVector = new Vec2(0F, 0F);
            return;
        }

        if (!Config.get().shouldUseWasdJoystick()) {
            moveVector = new Vec2(-right, -down);
            if (wasdKeysManaged) releaseWasdKeys(mc);
            return;
        }

        float x = Math.abs(right) >= WASD_ACTIVATION ? Math.signum(right) : 0F;
        float y = Math.abs(down) >= WASD_ACTIVATION ? Math.signum(down) : 0F;

        setMovementKey(mc.options.keyLeft, x < 0F);
        setMovementKey(mc.options.keyRight, x > 0F);
        setMovementKey(mc.options.keyUp, y < 0F);
        setMovementKey(mc.options.keyDown, y > 0F);
        wasdKeysManaged = true;

        // KeyboardInput.tick() reads the mappings above, so don't overwrite its vector.
        moveVector = new Vec2(0F, 0F);
    }

    private static void setMovementKey(KeyMapping mapping, boolean down) {
        if (mapping.isDown() == down) return;

        mapping.setDown(down);
        if (!down) ((KeyMappingAccessor) mapping).setClickCount(0);
    }

    private void releaseWasdKeys(Minecraft mc) {
        setMovementKey(mc.options.keyUp, false);
        setMovementKey(mc.options.keyDown, false);
        setMovementKey(mc.options.keyLeft, false);
        setMovementKey(mc.options.keyRight, false);
        wasdKeysManaged = false;
    }

    private void setTouchKey(KeyMapping mapping, TouchButton button) {
        KeyMappingAccessor accessor = (KeyMappingAccessor) mapping;
        mapping.setDown(touch.isPressed(button));
        if (touch.isJustPressed(button)) {
            accessor.setClickCount(accessor.getClickCount() + 1);
        }
        if (touch.isJustReleased(button)) {
            accessor.setClickCount(0);
        }
    }

    private void releaseTouchState(Minecraft mc) {
        touch.consumeLook(touchLook);
        if (!touchKeysHeld) return;

        releaseTouchKey(mc.options.keyAttack);
        releaseTouchKey(mc.options.keyJump);
        releaseTouchKey(mc.options.keyShift);
        releaseTouchKey(mc.options.keySprint);
        touchBreaking = false;
        touchKeysHeld = false;
    }

    private static void releaseTouchKey(KeyMapping mapping) {
        mapping.setDown(false);
        ((KeyMappingAccessor) mapping).setClickCount(0);
    }

    private boolean pollEvents() {
        backend.update();

        for (int i = 0; i < ControllerSignedFloat.values().length; i++) {
            ControllerSignedFloat axis = ControllerSignedFloat.values()[i];
            Float axisValue = getAxis0(axis);
            if (axisValue == null) axisValue = 0.0F;
            oldAxes[i] = axes[i];
            axes[i] = axisValue;

            if (axisValue != 0)
                ControllerX.get().setInputType(InputType.CONTROLLER);
        }
        return false;
    }

    @SuppressWarnings("UnstableApiUsage")
    private void handleScreen(LocalPlayer player, Screen screen) {
        ControllerContext context = ControllerContext.get();

        if (IInterceptInvalidation.isStillValid()) {
            boolean input = false;
            for (ControllerVec2 joystick : ControllerVec2.values()) {
                if (joystick.asBoolean().isJustPressed()) {
                    interceptCallback.onIntercept(new EventObject<>(EventType.JOYSTICK, joystick, joystick.get(tmp)));
                    input = true;
                }
            }

            for (ControllerSignedFloat axis : ControllerSignedFloat.values()) {
                if (axis.asBoolean().isJustPressed()) {
                    interceptCallback.onIntercept(new EventObject<>(EventType.AXIS, axis, axis.getValue()));
                    input = true;
                }
            }

            for (ControllerUnsignedFloat axis : ControllerUnsignedFloat.values()) {
                if (axis.asBoolean().isJustPressed()) {
                    interceptCallback.onIntercept(new EventObject<>(EventType.TRIGGER, axis, axis.getValue()));
                    input = true;
                }
            }

            for (ControllerBoolean button : ControllerBoolean.values()) {
                if (button.isJustPressed()) {
                    interceptCallback.onIntercept(new EventObject<>(EventType.BUTTON, button, true));
                    input = true;
                } else if (button.isJustReleased()) {
                    interceptCallback.onIntercept(new EventObject<>(EventType.BUTTON, button, false));
                }
            }

            if (input) {
                IInterceptInvalidation.onIntercept(interceptCallback);
            }

            return;
        }

        handleTouchScreen(screen);

        if (context instanceof ChatControllerContext ctx) handleChat(screen, ctx);
        if (!(context instanceof MenuControllerContext ctx)) return;

        if (player != null && ctx.closeInventory.getAction().isJustPressed()) {
            player.closeContainer();
            return;
        }

        if (isVirtualKeyboardOpen() && isButtonJustPressed(ControllerBoolean.B))
            closeVirtualKeyboard();
        if (!isVirtualKeyboardOpen() && screen.getFocused() instanceof ControllerInputHandler handler && handler.handleInput(this))
            return;

        if (screen.getFocused() instanceof ItemSlot slot) {
            if (ctx.pickup.getAction().isJustPressed() || ctx.place.getAction().isJustPressed()) slot.pickUpOrPlace();
            if (ctx.split.getAction().isJustPressed() || ctx.putSingle.getAction().isJustPressed()) slot.splitOrPutSingle();
            if (ctx.drop.getAction().isJustPressed()) slot.drop();
        }

        if (screen instanceof CreativeModeInventoryScreen creativeScr) {
            if (ctx.prevPage.getAction().isJustPressed()) {
                ((CreativeModeInventoryScreenInjection) creativeScr).controllerX$prevPage();
                ((ScreenAccessor) creativeScr).getChildren().removeIf(w -> w instanceof ItemSlot);
                ((ScreenAccessor) creativeScr).getRenderables().removeIf(w -> w instanceof ItemSlot);

                Hooks.hookContainerSlots(creativeScr, new ScreenAccessImpl(creativeScr));
            } else if (ctx.nextPage.getAction().isJustPressed()) {
                ((CreativeModeInventoryScreenInjection) creativeScr).controllerX$nextPage();
                ((ScreenAccessor) creativeScr).getChildren().removeIf(w -> w instanceof ItemSlot);
                ((ScreenAccessor) creativeScr).getRenderables().removeIf(w -> w instanceof ItemSlot);
                Hooks.hookContainerSlots(creativeScr, new ScreenAccessImpl(creativeScr));
            }
        }

        if (screen.getFocused() instanceof Tabs tabs) {
            if (ctx.prevPage.getAction().isJustPressed()) {
                tabs.previousTab();
            } else if (ctx.nextPage.getAction().isJustPressed()) {
                tabs.nextTab();
            }
        }

        if (ctx.activate.getAction().isJustPressed()) {
            if (screen.getFocused() instanceof EditBox editBox && !(screen instanceof ChatScreen)) {
                screen.setFocused(true);
                screen.setFocused(editBox);
                openVirtualKeyboard(editBox.getValue(), editBox, input -> {
                    if (input == null) {
                        throw new IllegalArgumentException("Input cannot be null");
                    }

                    editBox.setValue(input);
                });
            } else {
                press(screen, InputConstants.KEY_RETURN);
                release(screen, InputConstants.KEY_RETURN);
            }
        }

        float axisValueX = ctx.scroll.getAction().get2DValue().x;
        float axisValueY = ctx.scroll.getAction().get2DValue().y;
        if (axisValueY != 0) {
            axisValueY = -axisValueY;
            GuiEventListener focused = screen.getFocused();
            if (focused instanceof Tabs widget) {
                screen.mouseScrolled(widget.getX(), widget.getY() + 21, axisValueX, axisValueY);
            } else if (focused instanceof LayoutElement widget) {
                screen.mouseScrolled(widget.getX(), widget.getY(), axisValueX, axisValueY);
            } else if (focused instanceof AbstractSelectionList<?> list) {
                screen.mouseScrolled(list.getX(), list.getY(), axisValueX, axisValueY);
            } else if (focused != null) {
                screen.mouseScrolled(0, 0, axisValueX, axisValueY);
            } else for (GuiEventListener widget : screen.children()) {
                if (widget instanceof LayoutElement w && widget.isFocused()) {
                    screen.mouseScrolled(w.getX(), w.getY(), axisValueX, axisValueY);
                } else if (widget instanceof ContainerEventHandler container && container.isFocused()) {
                    if (container instanceof LayoutElement w) {
                        screen.mouseScrolled(w.getX(), w.getY(), axisValueX, axisValueY);
                    } else {
                        screen.mouseScrolled(0, 0, axisValueX, axisValueY);
                    }
                } else if (widget.isFocused()) {
                    screen.mouseScrolled(0, 0, axisValueX, axisValueY);
                }
            }
        }

        if (ctx.back.getAction().isJustPressed() || ctx.close.getAction().isJustPressed()) {
            press(screen, InputConstants.KEY_ESCAPE);
            release(screen, InputConstants.KEY_ESCAPE);
        } else if (ctx.dpadMove.getAction().isJustPressed()) {
            Minecraft.getInstance().setLastInputType(net.minecraft.client.InputType.KEYBOARD_ARROW);
            if (ctx.dpadMove.getAction().get2DValue().y > 0) {
                press(screen, InputConstants.KEY_UP);
            } else if (ctx.dpadMove.getAction().get2DValue().x < 0) {
                press(screen, InputConstants.KEY_LEFT);
            } else if (ctx.dpadMove.getAction().get2DValue().y < 0) {
                press(screen, InputConstants.KEY_DOWN);
            } else if (ctx.dpadMove.getAction().get2DValue().x > 0) {
                press(screen, InputConstants.KEY_RIGHT);
            }
        } else if (ctx.dpadMove.getAction().isJustReleased()) {
            Minecraft.getInstance().setLastInputType(net.minecraft.client.InputType.KEYBOARD_ARROW);
            if (ctx.dpadMove.getAction().get2DValue().y > 0) {
                release(screen, InputConstants.KEY_UP);
            } else if (ctx.dpadMove.getAction().get2DValue().x < 0) {
                release(screen, InputConstants.KEY_LEFT);
            } else if (ctx.dpadMove.getAction().get2DValue().y < 0) {
                release(screen, InputConstants.KEY_DOWN);
            } else if (ctx.dpadMove.getAction().get2DValue().x > 0) {
                release(screen, InputConstants.KEY_RIGHT);
            }
        }

        if (ctx.joystickMove.getAction().isJustPressed()) {
            Minecraft.getInstance().setLastInputType(net.minecraft.client.InputType.KEYBOARD_ARROW);
            if (ctx.joystickMove.getAction().get2DValue().y < 0) {
                press(screen, InputConstants.KEY_UP);
            } else if (ctx.joystickMove.getAction().get2DValue().x < 0) {
                press(screen, InputConstants.KEY_LEFT);
            } else if (ctx.joystickMove.getAction().get2DValue().y > 0) {
                press(screen, InputConstants.KEY_DOWN);
            } else if (ctx.joystickMove.getAction().get2DValue().x > 0) {
                press(screen, InputConstants.KEY_RIGHT);
            }
        }

        if (ctx.joystickMove.getAction().isJustReleased()) {
            Minecraft.getInstance().setLastInputType(net.minecraft.client.InputType.KEYBOARD_ARROW);
            if (ctx.joystickMove.getAction().get2DValue().y < 0) {
                release(screen, InputConstants.KEY_UP);
            } else if (ctx.joystickMove.getAction().get2DValue().x < 0) {
                release(screen, InputConstants.KEY_LEFT);
            } else if (ctx.joystickMove.getAction().get2DValue().y > 0) {
                release(screen, InputConstants.KEY_DOWN);
            } else if (ctx.joystickMove.getAction().get2DValue().x > 0) {
                release(screen, InputConstants.KEY_RIGHT);
            }
        }
    }

    private static final int TOUCH_DIR_NONE = 0;
    private static final int TOUCH_DIR_UP = 1;
    private static final int TOUCH_DIR_DOWN = 2;
    private static final int TOUCH_DIR_LEFT = 3;
    private static final int TOUCH_DIR_RIGHT = 4;

    private void handleTouchScreen(Screen screen) {
        if (!touch.isActive()) {
            if (lastTouchDirection != TOUCH_DIR_NONE) {
                releaseTouchDirection(screen, lastTouchDirection);
                lastTouchDirection = TOUCH_DIR_NONE;
            }
            return;
        }

        if (touch.isJustPressed(TouchButton.JUMP)) {
            press(screen, InputConstants.KEY_RETURN);
            release(screen, InputConstants.KEY_RETURN);
        }
        if (touch.isJustPressed(TouchButton.SNEAK)) {
            press(screen, InputConstants.KEY_ESCAPE);
            release(screen, InputConstants.KEY_ESCAPE);
        }
        Vector2f move = touch.getMovement();
        int direction = TOUCH_DIR_NONE;
        float absX = Math.abs(move.x);
        float absY = Math.abs(move.y);
        if (Math.max(absX, absY) > 0.35F) {
            if (absY >= absX) {
                direction = move.y < 0 ? TOUCH_DIR_UP : TOUCH_DIR_DOWN;
            } else {
                direction = move.x < 0 ? TOUCH_DIR_LEFT : TOUCH_DIR_RIGHT;
            }
        }

        if (direction != lastTouchDirection) {
            if (direction != TOUCH_DIR_NONE) {
                Minecraft.getInstance().setLastInputType(net.minecraft.client.InputType.KEYBOARD_ARROW);
            }
            releaseTouchDirection(screen, lastTouchDirection);
            pressTouchDirection(screen, direction);
            lastTouchDirection = direction;
        }
    }

    private static void pressTouchDirection(Screen screen, int direction) {
        switch (direction) {
            case TOUCH_DIR_UP -> press(screen, InputConstants.KEY_UP);
            case TOUCH_DIR_DOWN -> press(screen, InputConstants.KEY_DOWN);
            case TOUCH_DIR_LEFT -> press(screen, InputConstants.KEY_LEFT);
            case TOUCH_DIR_RIGHT -> press(screen, InputConstants.KEY_RIGHT);
            default -> {
            }
        }
    }

    private static void releaseTouchDirection(Screen screen, int direction) {
        switch (direction) {
            case TOUCH_DIR_UP -> release(screen, InputConstants.KEY_UP);
            case TOUCH_DIR_DOWN -> release(screen, InputConstants.KEY_DOWN);
            case TOUCH_DIR_LEFT -> release(screen, InputConstants.KEY_LEFT);
            case TOUCH_DIR_RIGHT -> release(screen, InputConstants.KEY_RIGHT);
            default -> {
            }
        }
    }

    /**
     * Minecraft 26.3 uses the first {@link KeyEvent} component for the SDL scancode
     * and the second one for the SDL keycode. Screen navigation reads the keycode,
     * so passing 0 there made all synthetic D-pad/stick navigation no-ops even
     * though activation and escape worked.
     */
    private static KeyEvent keyEvent(int scancode) {
        int keycode = switch (scancode) {
            case InputConstants.KEY_TAB -> SDLKeycode.SDLK_TAB;
            case InputConstants.KEY_RETURN -> SDLKeycode.SDLK_RETURN;
            case InputConstants.KEY_SPACE -> SDLKeycode.SDLK_SPACE;
            case InputConstants.KEY_ESCAPE -> SDLKeycode.SDLK_ESCAPE;
            case InputConstants.KEY_UP -> SDLKeycode.SDLK_UP;
            case InputConstants.KEY_DOWN -> SDLKeycode.SDLK_DOWN;
            case InputConstants.KEY_LEFT -> SDLKeycode.SDLK_LEFT;
            case InputConstants.KEY_RIGHT -> SDLKeycode.SDLK_RIGHT;
            default -> 0;
        };
        return new KeyEvent(scancode, keycode, 0);
    }

    private static boolean release(Screen screen, int scancode) {
        return screen.keyReleased(keyEvent(scancode));
    }

    private static boolean press(Screen screen, int scancode) {
        return screen.keyPressed(keyEvent(scancode));
    }

    private void handleChat(Screen screen, ChatControllerContext chatContext) {
        if (!(screen instanceof ChatScreen)) return;

        EditBox val = screen.children().stream().filter(EditBox.class::isInstance).map(EditBox.class::cast).findAny().orElse(null);
        if (chatContext.openKeyboard.getAction().isJustPressed()) {
            if (val != null) {
                openVirtualKeyboard(val.getValue(), val, input -> {
                    if (input == null) {
                        throw new IllegalArgumentException("Input cannot be null");
                    }

                    val.setValue(input);
                }, () -> {
                    assert Minecraft.getInstance().gui.screen() != null;
                    press(Minecraft.getInstance().gui.screen(), InputConstants.KEY_RETURN);
                });
            } else {
                ControllerX.LOGGER.warn("Chat screen does not contain any edit boxes.");
            }
        } else if (chatContext.send.getAction().isJustPressed()) {
            press(screen, InputConstants.KEY_RETURN);
            release(screen, InputConstants.KEY_RETURN);
        } else if (chatContext.close.getAction().isJustPressed()) {
            press(screen, InputConstants.KEY_RETURN);
            release(screen, InputConstants.KEY_RETURN);
        }
    }

    public void updateScreen(Screen screen) {
        screenWasOpen = screen != null;

        Minecraft mc = Minecraft.getInstance();
        touch.setWorldInteractionEnabled(false);
        touch.update(mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
        if (touch.isActive()) {
            ControllerX.get().forceSetInputType(InputType.TOUCHSCREEN, 10);
        }
        releaseTouchState(mc);
        touch.consumeLook(touchLook);

        if (pollEvents()) return;

        LocalPlayer player = mc.player;

        if (screen != null) {
            if (virtualKeyboardOpen) {
                handleScreen(null, mod.virtualKeyboard.getScreen());
                return;
            }
            handleScreen(player, screen);
            updateTouchKeyboardFocus(screen);
        } else {
            lastTouchFocus = null;
        }
    }

    @Override
    public void closeVirtualKeyboard() {
        virtualKeyboardValue = "";
        virtualKeyboardOpen = false;
        ControllerX.get().virtualKeyboard.close();
    }

    /** Opens the on-screen keyboard when touch input focuses an edit box. */
    @ApiStatus.Internal
    public void tryOpenVirtualKeyboard(Screen screen) {
        if (virtualKeyboardOpen || screen == null || screen == mod.virtualKeyboard.getScreen()) return;
        if (!Config.get().enableVirtualKeyboard) return;
        // Keyboard/mouse input (including clicks on an EditBox) must not bring up
        // the on-screen keyboard; only touch input is allowed to do that.
        if (mod.getInputType() != InputType.TOUCHSCREEN) return;
        if (!touch.isActive() && !touch.isRecentlyActive()) return;
        if (!(screen.getFocused() instanceof EditBox editBox)) return;

        if (screen instanceof ChatScreen) {
            Renderable focused = screen.getFocused() instanceof Renderable r ? r : null;
            openVirtualKeyboard(editBox.getValue(), focused, editBox::setValue, () -> {
                Screen current = Minecraft.getInstance().gui.screen();
                if (current == null) return;
                press(current, InputConstants.KEY_RETURN);
                release(current, InputConstants.KEY_RETURN);
            });
        } else {
            openVirtualKeyboard(editBox.getValue(), editBox, editBox::setValue);
        }
    }

    private void updateTouchKeyboardFocus(Screen screen) {
        GuiEventListener focused = screen == null ? null : screen.getFocused();
        if (focused == lastTouchFocus) return;

        lastTouchFocus = focused;
        // Focus also changes from keyboard and controller navigation. Only a
        // touch gesture that moved focus onto the field may open the keyboard.
        if (touch.isActive() && focused instanceof EditBox) tryOpenVirtualKeyboard(screen);
    }

    @Override
    public void openVirtualKeyboard(VirtualKeyboardEditCallback callback) {
        Screen screen = Minecraft.getInstance().gui.screen();
        Renderable renderable1 = screen.getFocused() instanceof Renderable r ? r : null;
        openVirtualKeyboard("", renderable1, callback);
    }

    @Override
    public void openVirtualKeyboard(@NotNull String value, Renderable renderable, VirtualKeyboardEditCallback callback) {
        if (!Config.get().enableVirtualKeyboard) return;

        virtualKeyboardValue = value;
        virtualKeyboardOpen = true;

        this.focused = renderable;

        ControllerX.get().virtualKeyboard.open(callback, () -> callback.onInput(mod.virtualKeyboard.getScreen().getInput()));
    }

    public void openVirtualKeyboard(@NotNull String value, Renderable renderable, VirtualKeyboardEditCallback callback, VirtualKeyboardSubmitCallback submitCallback) {
        virtualKeyboardValue = value;
        virtualKeyboardOpen = true;

        this.focused = renderable;

        ControllerX.get().virtualKeyboard.open(callback, submitCallback);
    }

    public @NotNull String getVirtualKeyboardValue() {
        return virtualKeyboardValue;
    }

    @Override
    public boolean isVirtualKeyboardOpen() {
        return virtualKeyboardOpen;
    }

    @Override
    public boolean isJoystickRight() {
        return leftStick.x > 0 && isXAxis();
    }

    @Override
    public boolean isJoystickDown() {
        return leftStick.y > 0 && isYAxis();
    }

    @Override
    public boolean isJoystickLeft() {
        return leftStick.x < 0 && isXAxis();
    }

    @Override
    public boolean isJoystickUp() {
        return leftStick.y < 0 && isYAxis();
    }

    @Override
    public boolean isYAxis() {
        return Math.abs(leftStick.x) <= Math.abs(leftStick.y);
    }

    @Override
    public boolean isXAxis() {
        return Math.abs(leftStick.x) > Math.abs(leftStick.y);
    }

    @Override
    public float getAxis1(ControllerSignedFloat controllerAxis) {
        Float v = getAxis0(controllerAxis);
        if (v == null) return 0f;

        if (ControllerX.get().getInputType() == InputType.CONTROLLER) {
            return v;
        }

        return 0;
    }

    private @Nullable Float getAxis0(ControllerSignedFloat controllerAxis) {
        return backend.getAxis(controllerAxis);
    }

    private float getOldAxis(ControllerSignedFloat controllerAxis) {
        return oldAxes[controllerAxis.ordinal()];
    }

    @SuppressWarnings("SameParameterValue")
    public void setController(int deviceIndex) {
        IController controller = backend.getController(deviceIndex);
        if (controller == null) return;

        connected = controller;

        ControllerEvent.CONTROLLER_CONNECTED.invoker().onConnectionStatus(connected);
        Minecraft.getInstance().gui.toastManager().addToast(new ControllerToast(Icon.AnyJoyStick, Component.translatable("controllerx.toast.controller_connected.title"), Component.translatable("controllerx.toast.controller_connected.description", controller.name())));

        ControllerX.LOGGER.info("Controller {} connected", controller.name());
    }

    public void unsetController() {
        if (connected == null) return;

        Minecraft.getInstance().gui.toastManager().addToast(new ControllerToast(Icon.AnyJoyStick, Component.translatable("controllerx.toast.controller_disconnected.title"), Component.translatable("controllerx.toast.controller_disconnected.description", connected.name())));

        connected = null;

        ControllerEvent.CONTROLLER_DISCONNECTED.invoker().onConnectionStatus(connected);
        ControllerX.get().forceSetInputType(InputType.KEYBOARD_AND_MOUSE, 10);

        ControllerX.LOGGER.info("Controller disconnected");
    }

    @Override
    public @Nullable IController getController() {
        return connected;
    }

    @Override
    public boolean isButtonPressed(ControllerBoolean button) {
        return button.isPressed();
    }

    @Override
    public boolean isButtonJustPressed(ControllerBoolean button) {
        return button.isJustPressed();
    }

    @Override
    public boolean isButtonJustReleased(ControllerBoolean button) {
        return button.isJustReleased();
    }

    @Override
    public Vector2f getJoystick(ControllerVec2 joystick) {
        return joystick.get(tmp);
    }

    @Override
    public float getTrigger(ControllerUnsignedFloat trigger) {
        return trigger.getValue();
    }

    @Override
    public boolean isButtonPressed0(ControllerBoolean button) {
        return backend.getButton(button);
    }

    @Override
    public boolean isConnected() {
        return connected != null && backend.isConnected();
    }

    @Override
    public boolean isAvailable() {
        return isConnected() && ControllerX.get().getInputType() == InputType.CONTROLLER;
    }

    @Override
    public ControllerAction<?> actionFromKeyMap(Minecraft mc, KeyMapping mapping) {
        if (ControllerContext.get() instanceof InGameControllerContext context) {
            return getAction(mc, mapping, context);
        }
        return null;
    }

    @Override
    public boolean shouldRelease(Minecraft mc, KeyMapping mapping) {
        if (ControllerContext.get() instanceof InGameControllerContext context) {
            ControllerAction<?> action = getAction(mc, mapping, context);
            if (action != null) {
                return action.isJustReleased();
            }
        }
        return false;
    }

    @Override
    public boolean isDown(Minecraft mc, KeyMapping mapping) {
        if (ControllerContext.get() instanceof InGameControllerContext context) {
            ControllerAction<?> action = getAction(mc, mapping, context);
            if (action != null)
                return action.isPressed();
        }
        return false;
    }

    public static @Nullable ControllerAction<?> getAction(Minecraft mc, KeyMapping mapping, InGameControllerContext context) {
        if (mapping == mc.options.keyPickItem) return context.pickItem.getAction();
        if (mapping == mc.options.keyDrop) return context.drop.getAction();
        if (mapping == mc.options.keyPlayerList) return context.playerList.getAction();
        if (mapping == mc.options.keyChat) return context.chat.getAction();
        if (mapping == mc.options.keyInventory) return context.inventory.getAction();
        if (mapping == mc.options.keyShift) return context.sneak.getAction();
        if (mapping == mc.options.keySwapOffhand) return context.swapHands.getAction();
        if (mapping == mc.options.keySprint) return context.run.getAction();
        if (mapping == mc.options.keyUse) return context.use.getAction();
        if (mapping == mc.options.keyAttack) return context.attack.getAction();

        // Modded mappings
        ControllerMapping<?> controllerMapping = context.getKeyToController().get(mapping);
        if (ControllerInput.moddedMappingsLoaded && controllerMapping != null)
            return controllerMapping.getAction();

        return null;
    }

    @Override
    public ControllerX getMod() {
        return mod;
    }

    @Override
    public void setLayout(KeyboardLayout layout) {
        this.layout = layout;
    }
    
    @Override
    public KeyboardLayout getLayout() {
        return layout;
    }

    public void handleVirtualKeyboardClosed(String value) {
        virtualKeyboardValue = value;
        virtualKeyboardOpen = false;
    }

    public boolean isTriggerJustPressed(ControllerSignedFloat axis) {
        return getAxis1(axis) > 0 && getOldAxis(axis) == 0;
    }

    @Override
    public boolean hasAnyInput() {
        boolean hasButtonInput = backend.isAnyButtonPressed();
        boolean hasAxisInput = isAnyAxisUsed();

        return hasButtonInput || hasAxisInput;
    }

    private boolean isAnyAxisUsed() {
        for (float axis : axes) {
            if (axis != 0)
                return true;
        }

        return false;
    }

    public void interceptInputOnce(InterceptCallback callback) {
        interceptCallback = callback;
        IInterceptInvalidation = new CountInvalidationI(1);
    }

    public Renderable getFocused() {
        return focused;
    }
}
