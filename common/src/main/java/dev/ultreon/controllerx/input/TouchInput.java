package dev.ultreon.controllerx.input;

import dev.ultreon.controllerx.Config;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector4f;
import org.lwjgl.PointerBuffer;
import org.lwjgl.sdl.SDL_Finger;

import java.nio.LongBuffer;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.lwjgl.sdl.SDLTouch.SDL_GetTouchDevices;
import static org.lwjgl.sdl.SDLTouch.SDL_GetTouchFingers;

/**
 * Translates SDL touch state into the virtual joystick and on-screen buttons.
 *
 * <p>SDL's current finger state is sampled once per rendered frame. This keeps
 * all Java-side touch handling on the render thread; an SDL event watch would
 * be invoked from SDL's native event threads and can crash the JVM when Java
 * is entered with a different stack layout.</p>
 */
public final class TouchInput {
    public static final int JOYSTICK_RADIUS = 48;
    public static final int THUMB_SIZE = 40;
    public static final int BUTTON_SIZE = 48;
    /** A press shorter than this is a tap (use/place); a longer one is a hold (attack/break). */
    public static final long TAP_MAX_MILLIS = 300L;
    /** Geometry shared with the vanilla HUD hotbar. */
    public static final int HOTBAR_SLOTS = 9;
    public static final int HOTBAR_SLOT_WIDTH = 20;
    public static final int HOTBAR_WIDTH = 182;
    public static final int HOTBAR_HEIGHT = 22;
    public static final int HOTBAR_OFFHAND_WIDTH = 29;
    public static final int HOTBAR_OFFHAND_HEIGHT = 24;

    private static final int MARGIN = 24;
    /** Keep the projected target through the tick that consumes a queued use click. */
    private static final long WORLD_TARGET_NANOS = 500_000_000L;
    private static final int BUTTON_GAP = 12;
    private static final long RECENT_TOUCH_NANOS = 5_000_000_000L;
    /** Window after the last touch frame where SDL's synthetic mouse up/down is still ours. */
    private static final long SYNTHETIC_MOUSE_NANOS = 250_000_000L;
    private static final float LOOK_PIXEL_SCALE = 0.18F;
    /** Movement beyond this many pixels turns a world press into a look drag. */
    private static final float LOOK_SLOP_PIXELS = 16F;

    private final Map<FingerId, Finger> fingers = new LinkedHashMap<>();
    private final Map<FingerId, Point> previousPositions = new HashMap<>();
    private final Map<FingerId, Point> fingerStarts = new HashMap<>();
    private final Vector2f movement = new Vector2f();
    private final Vector2f look = new Vector2f();
    private final Vector2f joystickCenter = new Vector2f();
    private final Vector2f thumbPosition = new Vector2f();
    private final EnumMap<TouchButton, Boolean> pressed = new EnumMap<>(TouchButton.class);
    private final EnumMap<TouchButton, Long> pressStartNanos = new EnumMap<>(TouchButton.class);
    private final EnumMap<TouchButton, Long> lastHoldNanos = new EnumMap<>(TouchButton.class);
    private final EnumSet<TouchButton> justPressed = EnumSet.noneOf(TouchButton.class);
    private final EnumSet<TouchButton> justReleased = EnumSet.noneOf(TouchButton.class);

    private boolean active;
    private volatile long lastTouchNanos = Long.MIN_VALUE;
    private int viewWidth = 1;
    private int viewHeight = 1;

    private boolean worldInteractionEnabled = true;
    private FingerId worldFinger;
    private Point worldPoint;
    private long worldStartNanos;
    private boolean worldTapPending;
    private HitResult worldHitResult;
    private long worldTargetUntilNanos;

    private final Set<FingerId> hotbarFingers = new HashSet<>();
    private Integer pendingHotbarSlot;
    private boolean pendingInventoryButton;

    public void init() {
        // Touch state is sampled from the render thread, so there is no native
        // callback to register here.
        Config.get();
    }

    public void close() {
        clearState();
    }

    private void clearState() {
        synchronized (fingers) {
            fingers.clear();
            previousPositions.clear();
            fingerStarts.clear();
        }
        active = false;
        movement.set(0, 0);
        look.set(0, 0);
        pressed.clear();
        pressStartNanos.clear();
        lastHoldNanos.clear();
        justPressed.clear();
        justReleased.clear();
        clearWorldGesture();
        worldTapPending = false;
        worldHitResult = null;
        worldTargetUntilNanos = 0L;
        hotbarFingers.clear();
        pendingHotbarSlot = null;
        pendingInventoryButton = false;
    }

    private void pollTouchState() {
        Map<FingerId, Point> current = new HashMap<>();
        LongBuffer devices = SDL_GetTouchDevices();
        if (devices != null) {
            for (int i = 0; i < devices.remaining(); i++) {
                long touchId = devices.get(i);
                PointerBuffer touchFingers = SDL_GetTouchFingers(touchId);
                if (touchFingers == null) continue;

                for (int j = 0; j < touchFingers.remaining(); j++) {
                    long address = touchFingers.get(j);
                    if (address == 0L) continue;

                    current.put(new FingerId(touchId, SDL_Finger.nid(address)),
                            new Point(SDL_Finger.nx(address), SDL_Finger.ny(address)));
                }
            }
        }

        synchronized (fingers) {
            for (Map.Entry<FingerId, Point> entry : current.entrySet()) {
                Point point = entry.getValue();
                Finger finger = fingers.get(entry.getKey());
                if (finger == null) {
                    fingers.put(entry.getKey(), new Finger(entry.getKey(), point.x(), point.y()));
                    fingerStarts.put(entry.getKey(), point);
                } else {
                    finger.setX(point.x());
                    finger.setY(point.y());
                }
            }

            boolean removed = fingers.keySet().removeIf(id -> {
                if (current.containsKey(id)) return false;
                previousPositions.remove(id);
                fingerStarts.remove(id);
                hotbarFingers.remove(id);
                return true;
            });
            if (!current.isEmpty() || removed) {
                lastTouchNanos = System.nanoTime();
            }
        }
    }

    /**
     * Recomputes the virtual controls. Call once per frame before reading any
     * of the values exposed by this class.
     */
    public void update(int width, int height) {
        viewWidth = Math.max(1, width);
        viewHeight = Math.max(1, height);

        movement.set(0, 0);
        lastHoldNanos.clear();
        joystickCenter.set(MARGIN + JOYSTICK_RADIUS, viewHeight - MARGIN - JOYSTICK_RADIUS);
        thumbPosition.set(joystickCenter);

        if (!Config.get().enableTouchControls) {
            clearState();
            return;
        }

        if (Config.get().shouldUseCrosshairInTouchMode()) {
            worldHitResult = null;
            worldTargetUntilNanos = 0L;
        }

        pollTouchState();

        List<FingerSnapshot> snapshot;
        synchronized (fingers) {
            snapshot = new ArrayList<>(fingers.size());
            for (Finger finger : fingers.values()) {
                Point previous = previousPositions.getOrDefault(finger.id(), new Point(finger.x(), finger.y()));
                Point start = fingerStarts.getOrDefault(finger.id(), previous);
                snapshot.add(new FingerSnapshot(finger.id(), finger.x(), finger.y(), previous, start));
            }
        }

        active = !snapshot.isEmpty();
        EnumSet<TouchButton> nextPressed = EnumSet.noneOf(TouchButton.class);
        Map<FingerId, Point> nextPrevious = new HashMap<>();
        long now = System.nanoTime();

        // Keep the projected target across the tick that consumes the queued
        // use click; render frames can outnumber game ticks at high FPS.
        if (worldFinger == null && !worldTapPending && now >= worldTargetUntilNanos) {
            worldHitResult = null;
        }

        boolean joystickTaken = false;
        boolean worldFingerStillDown = false;
        for (FingerSnapshot finger : snapshot) {
            float px = finger.x() * viewWidth;
            float py = finger.y() * viewHeight;
            boolean consumed = false;

            TouchButton button = buttonAt(px, py);
            if (button != null) {
                nextPressed.add(button);
                consumed = true;
            }

            float dx = px - joystickCenter.x;
            float dy = py - joystickCenter.y;
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            if (!consumed && !joystickTaken && distance <= JOYSTICK_RADIUS * 1.5F) {
                joystickTaken = true;
                consumed = true;

                float x = dx / JOYSTICK_RADIUS;
                float y = dy / JOYSTICK_RADIUS;
                float magnitude = (float) Math.sqrt(x * x + y * y);
                if (magnitude > 1F) {
                    x /= magnitude;
                    y /= magnitude;
                    magnitude = 1F;
                }

                float deadZone = Mth.clamp(Config.get().touchJoystickDeadZone, 0F, 0.9F);
                if (magnitude > deadZone) {
                    float scaled = (magnitude - deadZone) / (1F - deadZone) / magnitude;
                    x *= scaled;
                    y *= scaled;
                } else {
                    x = 0;
                    y = 0;
                }

                movement.set(x, y);
                thumbPosition.set(joystickCenter.x + x * JOYSTICK_RADIUS * 0.6F,
                        joystickCenter.y + y * JOYSTICK_RADIUS * 0.6F);
            }

            float startPx = finger.start().x() * viewWidth;
            float startPy = finger.start().y() * viewHeight;

            // The vanilla hotbar is drawn as a HUD overlay, so taps on it never
            // reach a screen. Claim them here before they can become world taps.
            if (!consumed && worldInteractionEnabled && !hotbarFingers.contains(finger.id())) {
                if (inventoryButtonBounds(viewWidth, viewHeight).contains(startPx, startPy)) {
                    hotbarFingers.add(finger.id());
                    pendingInventoryButton = true;
                    consumed = true;
                } else if (hotbarBounds(viewWidth, viewHeight).contains(startPx, startPy)) {
                    hotbarFingers.add(finger.id());
                    int slot = hotbarSlotAt(viewWidth, startPx);
                    if (slot >= 0) pendingHotbarSlot = slot;
                    consumed = true;
                }
            }

            if (!consumed && worldInteractionEnabled) {
                float fromStart = distance(px, py, startPx, startPy);

                if (finger.id().equals(worldFinger)) {
                    worldFingerStillDown = true;
                    if (fromStart > LOOK_SLOP_PIXELS) {
                        // It turned into a look drag, so there is no tap/hold.
                        clearWorldGesture();
                        worldHitResult = null;
                        worldTargetUntilNanos = 0L;
                    } else {
                        worldPoint = new Point(px, py);
                        updateWorldTarget(now);
                        consumed = true;
                    }
                } else if (worldFinger == null && fromStart <= LOOK_SLOP_PIXELS) {
                    worldFinger = finger.id();
                    worldFingerStillDown = true;
                    worldStartNanos = now;
                    worldPoint = new Point(px, py);
                    updateWorldTarget(now);
                    consumed = true;
                }
            }

            if (!consumed) {
                float sensitivity = Config.get().touchLookSensitivity;
                look.x += (finger.x() - finger.previous().x()) * viewWidth * LOOK_PIXEL_SCALE * sensitivity;
                look.y += (finger.y() - finger.previous().y()) * viewHeight * LOOK_PIXEL_SCALE * sensitivity;
            }

            nextPrevious.put(finger.id(), new Point(finger.x(), finger.y()));
        }

        if (worldFinger != null && !worldFingerStillDown) {
            if (now - worldStartNanos < TAP_MAX_MILLIS * 1_000_000L) {
                worldTapPending = true;
                worldTargetUntilNanos = now + WORLD_TARGET_NANOS;
            }
            clearWorldGesture();
        }

        synchronized (fingers) {
            previousPositions.clear();
            previousPositions.putAll(nextPrevious);
        }

        justPressed.clear();
        justReleased.clear();
        for (TouchButton button : TouchButton.values()) {
            boolean nowPressed = nextPressed.contains(button);
            boolean wasPressed = pressed.getOrDefault(button, false);
            if (nowPressed && !wasPressed) {
                justPressed.add(button);
                pressStartNanos.put(button, now);
            }
            if (!nowPressed && wasPressed) {
                justReleased.add(button);
                Long start = pressStartNanos.remove(button);
                if (start != null) lastHoldNanos.put(button, now - start);
            }
            pressed.put(button, nowPressed);
        }
    }

    /** Touch look, in degrees, accumulated since the last call. */
    public Vector2f consumeLook(Vector2f out) {
        out.set(look);
        look.set(0, 0);
        return out;
    }

    /** Movement as {@code x = right}, {@code y = down}, each in -1..1. */
    public Vector2f getMovement() {
        return movement;
    }

    public Vector2f getJoystickCenter() {
        return joystickCenter;
    }

    public Vector2f getThumbPosition() {
        return thumbPosition;
    }

    public boolean isActive() {
        return active;
    }

    /** True while at least one finger is down, without waiting for the next update. */
    public boolean isFingerDown() {
        synchronized (fingers) {
            return !fingers.isEmpty();
        }
    }

    /**
     * SDL emits a mouse button event for every finger before this class has
     * sampled that finger on the next frame. Check SDL's live touch state and a
     * short post-touch window so vanilla never sees the synthetic click as a
     * crosshair attack.
     */
    public boolean shouldIgnoreSyntheticMouseButton() {
        if (!Config.get().enableTouchControls) return false;
        if (hasActiveFingerNow()) {
            lastTouchNanos = System.nanoTime();
            return true;
        }
        return System.nanoTime() - lastTouchNanos < SYNTHETIC_MOUSE_NANOS;
    }

    private static boolean hasActiveFingerNow() {
        LongBuffer devices = SDL_GetTouchDevices();
        if (devices == null) return false;
        for (int i = 0; i < devices.remaining(); i++) {
            PointerBuffer touchFingers = SDL_GetTouchFingers(devices.get(i));
            if (touchFingers != null && touchFingers.hasRemaining()) return true;
        }
        return false;
    }

    public boolean isRecentlyActive() {
        return System.nanoTime() - lastTouchNanos < RECENT_TOUCH_NANOS;
    }

    public boolean isPressed(TouchButton button) {
        return pressed.getOrDefault(button, false);
    }

    public boolean isJustPressed(TouchButton button) {
        return justPressed.contains(button);
    }

    public boolean isJustReleased(TouchButton button) {
        return justReleased.contains(button);
    }

    /** True once a button has been held continuously for at least {@code millis}. */
    public boolean isHeldFor(TouchButton button, long millis) {
        Long start = pressStartNanos.get(button);
        return start != null && System.nanoTime() - start >= millis * 1_000_000L;
    }

    /**
     * Consumes a short press/release. Call this once per frame from the same
     * place that applies gameplay input so the tap is not lost to HUD updates.
     */
    public boolean consumeTap(TouchButton button, long maxMillis) {
        Long duration = lastHoldNanos.get(button);
        if (duration == null || duration >= maxMillis * 1_000_000L) return false;
        lastHoldNanos.remove(button);
        return true;
    }

    /** Enables/disables world taps; menus disable them so their own clicks stay untouched. */
    public void setWorldInteractionEnabled(boolean enabled) {
        if (!enabled) {
            clearWorldGesture();
            worldTapPending = false;
            worldHitResult = null;
            worldTargetUntilNanos = 0L;
        }
        worldInteractionEnabled = enabled;
    }

    /** True while a finger is held on the world without turning into a look drag. */
    public boolean isWorldGestureActive() {
        return worldFinger != null;
    }

    /** True once a world press has been held continuously for at least {@code millis}. */
    public boolean isWorldHeldFor(long millis) {
        return worldFinger != null && System.nanoTime() - worldStartNanos >= millis * 1_000_000L;
    }

    /** Consumes the tap produced when a short world press is released. */
    public boolean consumeWorldTap() {
        if (!worldTapPending) return false;
        worldTapPending = false;
        return true;
    }

    /** True if any tap is waiting to be applied, even after the last finger lifted. */
    public boolean hasPendingTap(long maxMillis) {
        long limit = maxMillis * 1_000_000L;
        for (Long duration : lastHoldNanos.values()) {
            if (duration < limit) return true;
        }
        return worldTapPending;
    }

    /**
     * The hit target for the current (or just-released) world gesture. A mixin
     * swaps this into Minecraft's hit result for that tick so vanilla attack and
     * use logic acts on the tapped spot instead of the crosshair. Returns
     * {@code null} when crosshair targeting is enabled.
     */
    public HitResult getWorldHitResult() {
        if (Config.get().shouldUseCrosshairInTouchMode()) return null;
        return worldHitResult;
    }

    public void clearWorldHitResult() {
        worldHitResult = null;
        worldTargetUntilNanos = 0L;
    }

    private static float distance(float x1, float y1, float x2, float y2) {
        float dx = x1 - x2;
        float dy = y1 - y2;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    private void clearWorldGesture() {
        worldFinger = null;
        worldPoint = null;
    }

    /**
     * In crosshair mode the finger still decides when to attack or use, but
     * Minecraft keeps its own view-aligned hit result so server-side checks see
     * a normal crosshair action.
     */
    private void updateWorldTarget(long now) {
        if (Config.get().shouldUseCrosshairInTouchMode()) {
            worldHitResult = null;
            worldTargetUntilNanos = 0L;
            return;
        }

        worldHitResult = projectHit(worldPoint);
        worldTargetUntilNanos = now + WORLD_TARGET_NANOS;
    }

    /** Unprojects a GUI pixel position through the active camera and ray-traces it. */
    private HitResult projectHit(Point point) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        Entity cameraEntity = mc.getCameraEntity();
        if (player == null || cameraEntity == null || mc.level == null || !mc.gameRenderer.mainCamera().isInitialized()) {
            return null;
        }

        Camera camera = mc.gameRenderer.mainCamera();
        Matrix4f inverse = camera.getViewRotationProjectionMatrix(new Matrix4f()).invert();
        float ndcX = (float) (point.x() / viewWidth * 2.0 - 1.0);
        float ndcY = (float) (1.0 - point.y() / viewHeight * 2.0);
        Vector4f offset = inverse.transformProject(new Vector4f(ndcX, ndcY, 0F, 1F));
        if (!Float.isFinite(offset.x) || !Float.isFinite(offset.y) || !Float.isFinite(offset.z)) return null;
        if (offset.x * offset.x + offset.y * offset.y + offset.z * offset.z < 1.0e-12F) return null;

        Vec3 direction = new Vec3(offset.x, offset.y, offset.z).normalize();
        float oldPlayerX = player.getXRot();
        float oldPlayerY = player.getYRot();
        float oldCameraX = cameraEntity.getXRot();
        float oldCameraY = cameraEntity.getYRot();

        float xRot = (float) -Math.toDegrees(Math.asin(Mth.clamp(direction.y, -1F, 1F)));
        float yRot = (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
        player.setXRot(xRot);
        player.setYRot(yRot);
        if (cameraEntity != player) {
            cameraEntity.setXRot(xRot);
            cameraEntity.setYRot(yRot);
        }

        HitResult hit;
        try {
            hit = player.raycastHitResult(1F, cameraEntity);
        } finally {
            player.setXRot(oldPlayerX);
            player.setYRot(oldPlayerY);
            if (cameraEntity != player) {
                cameraEntity.setXRot(oldCameraX);
                cameraEntity.setYRot(oldCameraY);
            }
        }
        return hit;
    }

    public Bounds bounds(TouchButton button) {
        int size = BUTTON_SIZE;
        int right = viewWidth - MARGIN - size;
        int bottom = viewHeight - MARGIN - size;
        int columnWidth = size + BUTTON_GAP;
        int rowHeight = size + BUTTON_GAP;

        bottom = bottom - rowHeight;

        return switch (button) {
            case JUMP -> new Bounds(right, bottom, size, size);
            case SNEAK -> new Bounds(right - columnWidth, bottom - rowHeight / 2, size, size);
            case SPRINT -> new Bounds(right, bottom - rowHeight, size, size);
        };
    }

    /** The vanilla hotbar rectangle: {@code width/2 - 91}, {@code height - 22}, 182x22. */
    public static Bounds hotbarBounds(int width, int height) {
        return new Bounds(width / 2 - HOTBAR_WIDTH / 2, height - HOTBAR_HEIGHT, HOTBAR_WIDTH, HOTBAR_HEIGHT);
    }

    /** Slot under a GUI x coordinate, or {@code -1} when outside the hotbar. */
    public static int hotbarSlotAt(int width, double x) {
        int firstSlotX = width / 2 - 90;
        if (x < firstSlotX || x >= firstSlotX + HOTBAR_SLOTS * HOTBAR_SLOT_WIDTH) return -1;
        return (int) ((x - firstSlotX) / HOTBAR_SLOT_WIDTH);
    }

    /** The inventory button drawn over the right offhand slot sprite. */
    public static Bounds inventoryButtonBounds(int width, int height) {
        int x = width / 2 + HOTBAR_WIDTH / 2;
        LocalPlayer player = Minecraft.getInstance().player;
        // Vanilla claims this spot for the offhand slot when a left-handed
        // player has an offhand item, so move the button past it.
        if (player != null && !player.getOffhandItem().isEmpty()
                && player.getMainArm() == HumanoidArm.LEFT) {
            x += HOTBAR_OFFHAND_WIDTH + 6;
        }
        return new Bounds(x, height - HOTBAR_OFFHAND_HEIGHT + 1,
                HOTBAR_OFFHAND_WIDTH, HOTBAR_OFFHAND_HEIGHT);
    }

    /** Consumes the hotbar slot tapped since the last gameplay tick. */
    public int consumeHotbarSlot() {
        int slot = pendingHotbarSlot == null ? -1 : pendingHotbarSlot;
        pendingHotbarSlot = null;
        return slot;
    }

    /** Consumes the inventory button tap since the last gameplay tick. */
    public boolean consumeInventoryButton() {
        boolean pressed = pendingInventoryButton;
        pendingInventoryButton = false;
        return pressed;
    }

    /** True when a GUI click lands on one of the drawn virtual controls. */
    public boolean isControlAt(double x, double y) {
        if (!Config.get().enableTouchControls) return false;

        for (TouchButton button : TouchButton.values()) {
            if (bounds(button).contains(x, y)) return true;
        }

        if (hotbarBounds(viewWidth, viewHeight).contains(x, y)) return true;
        if (inventoryButtonBounds(viewWidth, viewHeight).contains(x, y)) return true;

        double dx = x - joystickCenter.x;
        double dy = y - joystickCenter.y;
        return dx * dx + dy * dy <= JOYSTICK_RADIUS * JOYSTICK_RADIUS * 2.25D;
    }

    private TouchButton buttonAt(float x, float y) {
        for (TouchButton button : TouchButton.values()) {
            if (bounds(button).contains(x, y)) return button;
        }
        return null;
    }

    public boolean isAnyDown(Bounds bounds) {
        for (Map.Entry<FingerId, Finger> entry : fingers.entrySet()) {
            Finger finger = entry.getValue();
            if (bounds.contains(finger.x(), finger.y())) return true;
        }
        return false;
    }

    private record FingerId(long touchId, long fingerId) {
    }

    private static final class Finger {
        private final FingerId id;
        private float x;
        private float y;

        private Finger(FingerId id, float x, float y) {
            this.id = id;
            this.x = x;
            this.y = y;
        }

        private FingerId id() {
            return id;
        }

        private float x() {
            return x;
        }

        private float y() {
            return y;
        }

        private void setX(float x) {
            this.x = x;
        }

        private void setY(float y) {
            this.y = y;
        }
    }

    private record FingerSnapshot(FingerId id, float x, float y, Point previous, Point start) {
    }

    private record Point(float x, float y) {
    }

    public record Bounds(int x, int y, int width, int height) {
        public boolean contains(double px, double py) {
            return px >= x && px <= x + width && py >= y && py <= y + height;
        }
    }
}
