package dev.ultreon.controllerx.gui.widget;

/**
 * Marks a widget that handles finger drags itself. ControllerX's global
 * touch-drag-to-scroll translation leaves these widgets alone so they can
 * apply their own tap deadzone.
 */
public interface SelfTouchScrollable {
}
