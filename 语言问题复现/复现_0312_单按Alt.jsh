# 复现 D29：窗口里单独按一下 Alt 再松开 → 宿主↔页面的事件通道间歇出问题
# （基石 0.3.12 实测；详见《语言问题记录.md》D29）
#
# 要真窗口，约 8 秒。在仓库根跑：jishi 语言问题复现\复现_0312_单按Alt.jsh
#
# 做法：宿主先叫页面点一下按钮（页面会报回来，计数 +1）→ 脚本代按一次 Alt（按下、松开）→
#   宿主再叫页面点一下 → 再等 4 秒。正常：一共收到 2 下。出问题：卡在 1 下（宿主推过去的事件
#   被挂住）或者收到 3 下以上（页面报回来的事件被重复投递 —— 实测见过 5 下、16 下）。
# 收到的不是 2 下 = 复现，脚本以非零退出。
#
# ⚠️ 这是间歇的：没带缓解时实测 5 轮里 3 轮出问题，一次正常就多跑两轮。
# ⚠️ 「桌面营造」的桥在页面侧吃掉了孤零零的 Alt 松键（19_桥.jsh 里搜「光按了Alt」）——
#    带着这段缓解本脚本应该是 2 下（会打印「带着缓解」）。要看引擎本身的行为：
#    先把那两段监听临时注释掉再跑，跑完恢复。
# ⚠️ 窗口不在前台时代按会直接跳过（结果里写 notforeground），不会把按键发到别的程序上 ——
#    从终端里直接跑本脚本，窗口通常会自己跳到前面；被别的窗口挡住就再跑一次。
#
# 同时观察到的根因侧现象（本脚本不查）：出问题的那几轮，用 GetGUIThreadInfo 查本进程，
# GUI 线程带着 GUI_INMENUMODE（0x4），菜单属于 WebView2 的宿主窗口（窗口类「Window Class」）
# —— 也就是单按 Alt 让窗口进了「系统菜单」的模态循环。

导入 桌面营造 从 本地包 为 营造
导入 json
导入 路径
导入 进程
导入 系统
导入 窗口

令 带着缓解 = 营造.桥_交互脚本(1).包含("光按了Alt")

令 应用 = 营造.应用()
应用.设身份("桌面营造复现", "D29单按Alt")
令 窗 = 营造.主窗口("D29 复现：单按 Alt")
窗.设大小(360, 200)
令 布 = 营造.垂直布局()
窗.设布局(布)
令 牌 = 营造.标签("点了 0 下")
布.加(牌)
令 钮 = 营造.按钮("点我")
布.加(钮)
令 盒 = {"步": 0, "下": 0, "按键": ""}

函数 被点了():
    盒["下"] = 盒["下"] + 1
    牌.设文本("点了 " + 文本(盒["下"]) + " 下")

函数 点():
    窗口.调用页面(窗.句柄, "调用", json.转文本([["点击", 钮.选择器()]]))

# 把本窗口置前、确认它真在前台之后，按放一次 Alt
函数 按一下Alt():
    尝试:
        令 回 = 系统.执行详细(["powershell", "-NoProfile", "-ExecutionPolicy", "Bypass", "-Command",
            "$p = Get-Process -Id " + 文本(进程.进程号()) + "; Add-Type -Name K -Namespace N -MemberDefinition "
            + "'[DllImport(\"user32.dll\")] public static extern void keybd_event(byte k, byte s, uint f, System.UIntPtr e); "
            + "[DllImport(\"user32.dll\")] public static extern bool SetForegroundWindow(System.IntPtr h); "
            + "[DllImport(\"user32.dll\")] public static extern System.IntPtr GetForegroundWindow();'; "
            + "[N.K]::SetForegroundWindow($p.MainWindowHandle) | Out-Null; Start-Sleep -Milliseconds 600; "
            + "if ([N.K]::GetForegroundWindow() -ne $p.MainWindowHandle) { Write-Output 'notforeground'; exit 0 }; "
            + "[N.K]::keybd_event(0x12, 0, 0, [UIntPtr]::Zero); [N.K]::keybd_event(0x12, 0, 2, [UIntPtr]::Zero); "
            + "Start-Sleep -Milliseconds 600; Write-Output 'tapped'"], 30, "utf-8")
        盒["按键"] = 文本(回.获取("输出", "")).去空白()
    捕获 为 错:
        盒["按键"] = "按键脚本没跑成：" + 文本(错)

函数 拍():
    盒["步"] = 盒["步"] + 1
    如果 盒["步"] == 2:
        点()
    如果 盒["步"] == 4:
        按一下Alt()
    如果 盒["步"] == 6:
        点()
    如果 盒["步"] == 16:
        窗.直接关闭()

钮.当点击(被点了)
令 钟 = 营造.定时器(400)
钟.当超时(拍)
钟.开始()
应用.运行()

如果 带着缓解:
    打印("（桥里带着「光按了Alt」的缓解 —— 这轮看到的只是缓解之后的行为）")
打印("D29 单按 Alt：按键脚本回话「", 盒["按键"], "」；按 Alt 前后各点一下，一共收到 ", 盒["下"], " 下（正常 2）")
如果 盒["按键"].包含("notforeground"):
    打印("    窗口不在前台，这次没按 —— 关掉挡着的窗口再跑一次")
否则如果 盒["下"] != 2:
    抛出 "D29 复现了：单按 Alt 之后宿主与页面之间的事件数不对"
