; --- Rapid-fire toggle with F key ---
toggle := false   ; start OFF

F::                 ; Press F to toggle on/off
    toggle := !toggle
return

~LButton::
    While (toggle && GetKeyState("LButton", "P"))  ; only run if toggle is ON
    {
        Click
        Sleep 15
    }
return
