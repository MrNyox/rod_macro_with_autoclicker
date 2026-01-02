import com.sun.jna.platform.win32.*;
import com.sun.jna.platform.win32.WinDef.*;
import com.sun.jna.platform.win32.WinUser.*;

public class AutoClickerNative {
    private static final int WM_LBUTTONDOWN = 0x0201;
    private static final int WM_LBUTTONUP   = 0x0202;

    private static HHOOK hhk;
    private static LowLevelMouseProc mouseHook;

    public static void main(String[] args) {
        final User32 user32 = User32.INSTANCE;

        mouseHook = new LowLevelMouseProc() {
            @Override
            public LRESULT callback(int nCode, WPARAM wParam, MSLLHOOKSTRUCT info) {
                if (nCode >= 0) {
                    int msg = wParam.intValue();
                    if (msg == WM_LBUTTONDOWN) {
                        System.out.println("Left button down");
                    } else if (msg == WM_LBUTTONUP) {
                        System.out.println("Left button up");
                    }
                }
                return user32.CallNextHookEx(hhk, nCode, wParam, new LPARAM(0));
            }
        };

        hhk = user32.SetWindowsHookEx(WinUser.WH_MOUSE_LL, mouseHook, Kernel32.INSTANCE.GetModuleHandle(null), 0);

        // message loop
        MSG msg = new MSG();
        while (user32.GetMessage(msg, null, 0, 0) != 0) {
            user32.TranslateMessage(msg);
            user32.DispatchMessage(msg);
        }

        user32.UnhookWindowsHookEx(hhk);
    }
}
