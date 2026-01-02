import org.jnativehook.GlobalScreen;
import org.jnativehook.NativeHookException;
import org.jnativehook.keyboard.NativeKeyEvent;
import org.jnativehook.keyboard.NativeKeyListener;
import org.jnativehook.mouse.NativeMouseEvent;
import org.jnativehook.mouse.NativeMouseInputListener;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MacroToggler implements NativeKeyListener, NativeMouseInputListener {
    private static final AtomicBoolean isListening = new AtomicBoolean(false);
    private static final AtomicBoolean isMacroRunning = new AtomicBoolean(false);
    private static Robot robot;

    public static void main(String[] args) throws Exception {
        // Disable JNativeHook logging
        Logger logger = Logger.getLogger(GlobalScreen.class.getPackage().getName());
        logger.setLevel(Level.OFF);

        robot = new Robot();
        try {
            GlobalScreen.registerNativeHook();
        } catch (NativeHookException e) {
            e.printStackTrace();
            return;
        }

        // Add both keyboard and mouse listeners
        MacroToggler toggler = new MacroToggler();
        GlobalScreen.addNativeKeyListener(toggler);
        GlobalScreen.addNativeMouseListener(toggler);
        GlobalScreen.addNativeMouseMotionListener(toggler);

        System.out.println("Macro is ready. Press B to toggle listening.");
    }

    // Toggle listening with B
    @Override
    public void nativeKeyPressed(NativeKeyEvent e) {
        if (e.getKeyCode() == NativeKeyEvent.VC_B) {
            isListening.set(!isListening.get());
            System.out.println("Listening is now: " + (isListening.get() ? "ON" : "OFF"));
        }
    }

    @Override public void nativeKeyReleased(NativeKeyEvent e) {}
    @Override public void nativeKeyTyped(NativeKeyEvent e) {}

    // Mouse forward button pressed
    @Override
    public void nativeMousePressed(NativeMouseEvent e) {
        if (isListening.get() && e.getButton() == NativeMouseEvent.BUTTON5) {
            if (!isMacroRunning.get()) {
                isMacroRunning.set(true);
                runMacro();
            }
        }
    }

    // Mouse forward button released
    @Override
    public void nativeMouseReleased(NativeMouseEvent e) {
        if (isListening.get() && e.getButton() == NativeMouseEvent.BUTTON5) {
            if (isMacroRunning.get()) {
                isMacroRunning.set(false);
                pressKey(KeyEvent.VK_1);
                System.out.println("Macro OFF");
            }
        }
    }

    private void runMacro() {
        System.out.println("Macro ON");
        pressKey(KeyEvent.VK_2);
        sleep(3);
        rightClick();
    }

    private void pressKey(int keyCode) {
        robot.keyPress(keyCode);
        robot.keyRelease(keyCode);
    }

    private void rightClick() {
        robot.mousePress(KeyEvent.BUTTON3_DOWN_MASK);
        robot.mouseRelease(KeyEvent.BUTTON3_DOWN_MASK);
    }

    private void sleep(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {}
    }

    // Empty mouse listener methods we don't need
    @Override public void nativeMouseClicked(NativeMouseEvent e) {}
    @Override public void nativeMouseMoved(NativeMouseEvent e) {}
    @Override public void nativeMouseDragged(NativeMouseEvent e) {}
}
