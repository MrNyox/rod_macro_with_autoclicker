import org.jnativehook.GlobalScreen;
import org.jnativehook.NativeHookException;
import org.jnativehook.keyboard.NativeKeyEvent;
import org.jnativehook.keyboard.NativeKeyListener;
import org.jnativehook.mouse.NativeMouseEvent;
import org.jnativehook.mouse.NativeMouseInputListener;

import java.awt.*;
import java.awt.event.InputEvent;
import java.util.concurrent.atomic.AtomicBoolean;

public class AutoClicker implements NativeKeyListener, NativeMouseInputListener {

    private final Robot robot;
    private final AtomicBoolean enabled = new AtomicBoolean(false);
    private final AtomicBoolean clicking = new AtomicBoolean(false);
    private Thread clickThread;

    public AutoClicker() throws AWTException {
        this.robot = new Robot();
    }

    @Override
    public void nativeKeyPressed(NativeKeyEvent e) {
        // Press F to toggle listening
        if (e.getKeyCode() == NativeKeyEvent.VC_F) {
            enabled.set(!enabled.get());
            System.out.println("Listening mode: " + enabled.get());
        }
    }

    @Override
    public void nativeKeyReleased(NativeKeyEvent e) {}

    @Override
    public void nativeKeyTyped(NativeKeyEvent e) {}

    @Override
    public void nativeMousePressed(NativeMouseEvent e) {
        if (enabled.get() && e.getButton() == NativeMouseEvent.BUTTON1) {
            if (!clicking.get()) {
                clicking.set(true);
                startClicking();
            }
        }
    }

    @Override
    public void nativeMouseReleased(NativeMouseEvent e) {
        if (enabled.get() && e.getButton() == NativeMouseEvent.BUTTON1) {
            stopClicking();
        }
    }

    @Override
    public void nativeMouseClicked(NativeMouseEvent e) {}

    @Override
    public void nativeMouseDragged(NativeMouseEvent e) {}

    @Override
    public void nativeMouseMoved(NativeMouseEvent e) {}

    private void startClicking() {
        clickThread = new Thread(() -> {
            try {
                while (clicking.get()) {
                    robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
                    robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
                    Thread.sleep(65); // delay between clicks
                }
            } catch (InterruptedException ignored) {}
        });
        clickThread.start();
    }

    private void stopClicking() {
        clicking.set(false);
        if (clickThread != null) {
            clickThread.interrupt();
        }
    }

    public static void main(String[] args) {
        try {
            GlobalScreen.registerNativeHook();
            AutoClicker autoClicker = new AutoClicker();
            GlobalScreen.addNativeKeyListener(autoClicker);
            GlobalScreen.addNativeMouseListener(autoClicker);
            GlobalScreen.addNativeMouseMotionListener(autoClicker);
        } catch (NativeHookException | AWTException e) {
            e.printStackTrace();
        }
    }
}
