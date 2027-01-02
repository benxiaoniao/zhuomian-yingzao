# 主题 —— 默认样式（浅/深/跟随三档，Qt-Fusion 的手感）
#
# 类名全是中文（营造-*），颜色走 CSS 变量：body 上的 主题浅/主题深/主题跟随 一换全换。
# 应用.设主题("深") → 宿主给 body 换类 + 窗口.设主题（标题栏也跟着变）；
# "跟随" → body 挂 主题跟随，变量写在媒体查询里，系统切深色页面自己变。
# 应用.设样式表(自定义CSS) 原样追加在后。

# 浅色变量 / 深色变量（各写一份，三档主题都是这两套）
函数 主题_变量文本(深 = 假):
    如果 深:
        返回 ("--底:#1e1f22;--面:#2a2b30;--面浮:#33353c;--字:#e8e8ea;--弱:#9a9ca5;--线:#3f4148;"
              + "--主:#4f8cff;--主字:#ffffff;--险:#e5534b;--成:#57ab5a;--注:#c69026;"
              + "--输入底:#232428;--选中底:#2d4a75;--阴影:rgba(0,0,0,.45);--遮罩:rgba(0,0,0,.55)")
    返回 ("--底:#f2f3f5;--面:#ffffff;--面浮:#f6f7f9;--字:#1f2328;--弱:#6b7280;--线:#dfe2e6;"
          + "--主:#2563eb;--主字:#ffffff;--险:#b42318;--成:#1a7f37;--注:#9a6700;"
          + "--输入底:#ffffff;--选中底:#dbe6ff;--阴影:rgba(0,0,0,.08);--遮罩:rgba(15,23,42,.32)")

# 整份主题 CSS（三档都放进去，运行时只换 body 的类）
函数 主题_CSS():
    令 变量们 = [
        ".主题浅{" + 主题_变量文本(假) + "}",
        ".主题深{" + 主题_变量文本(真) + "}",
        ".主题跟随{" + 主题_变量文本(假) + "}",
        "@media (prefers-color-scheme: dark){.主题跟随{" + 主题_变量文本(真) + "}}"
    ]
    返回 内建_连接(变量们, 字符(10)) + 字符(10) + 主题_公共()

# 公共样式（三档主题共用）
函数 主题_公共():
    令 行们 = [
        # ---- 骨架 ----
        "*{box-sizing:border-box}",
        "html,body{margin:0;height:100%}",
        "body{font:15px/1.55 system-ui,'Segoe UI','Microsoft YaHei',sans-serif;color:var(--字);background:var(--底);overflow:hidden}",
        "#营造根{height:100vh;display:flex;flex-direction:column;padding:0}",
        ".营造-窗口,.营造-主窗口{flex:1;display:flex;flex-direction:column;min-height:0;background:var(--底)}",
        ".营造-窗身{flex:1;display:flex;flex-direction:column;min-height:0;padding:10px}",
        ".营造-窗身>.营造-布局{flex:1;min-height:0}",
        # ---- 通用 ----
        ".营造-禁用{opacity:.45;pointer-events:none}",
        # 布局项：外面的包裹层承接拉伸（flex:N），里面控件的根元素要跟着长 —— 「会撑开的」那几类用 height:100%
        # 跟到包裹层的高度上（包裹层不拉伸时高度由内容定，100% 就等于内容高，不会乱长）。
        # 用 height:100% 而不是 flex-grow：用户自己 设样式("height:…") 是内联的，照样盖得过它
        ".营造-项{min-width:0;min-height:0}",
        ".营造-项>.营造-布局,.营造-项>.营造-列表框,.营造-项>.营造-表格,.营造-项>.营造-滚动区,.营造-项>.营造-标签页,.营造-项>.营造-分组框,.营造-项>.营造-多行输入,.营造-项>.营造-分隔竖,.营造-项>.营造-树,.营造-项>.营造-拆分器{height:100%}",
        # ---- 文本 ----
        ".营造-标签{user-select:none}",
        ".营造-标签.营造-文本{white-space:pre-wrap}",
        ".营造-表单标签{color:var(--弱);user-select:none;padding-top:6px;font-size:13px}",
        # ---- 按钮 ----
        "button.营造-按钮{border:1px solid var(--线);border-radius:6px;background:var(--面);color:var(--字);padding:7px 16px;font:inherit;cursor:pointer;user-select:none}",
        "button.营造-按钮:hover{background:var(--面浮);border-color:var(--弱)}",
        "button.营造-按钮:active{transform:translateY(1px)}",
        "button.营造-按钮:focus-visible{outline:2px solid var(--主);outline-offset:1px}",
        # ---- 输入 ----
        ".营造-输入本体{width:100%;border:1px solid var(--线);border-radius:6px;background:var(--输入底);color:var(--字);padding:7px 10px;font:inherit;outline:none}",
        ".营造-输入本体:focus{border-color:var(--主);box-shadow:0 0 0 2px color-mix(in srgb,var(--主) 25%,transparent)}",
        ".营造-输入本体::placeholder{color:var(--弱)}",
        ".营造-多行输入{display:flex;flex-direction:column}",
        "textarea.营造-多行本体{resize:none;flex:1 1 auto;min-height:60px}",
        ".营造-表单{margin:0}",
        ".营造-选本体{appearance:auto;cursor:pointer}",
        # 日期框/时间框/数字框（0.2.4）：沿用 营造-输入本体 的皮；数字框右对齐更像数字
        ".营造-日期本体{cursor:pointer}",
        ".营造-数字本体{text-align:right}",
        # ---- 勾选 ----
        ".营造-勾行{display:flex;align-items:center;gap:8px;cursor:pointer;user-select:none}",
        ".营造-勾本体{width:16px;height:16px;accent-color:var(--主);cursor:pointer;flex:0 0 auto}",
        ".营造-勾文{user-select:none}",
        # 开关（0.2.5）：藏在 label 里的复选输入 + 两个 span 画的轨与钮
        ".营造-开关行{display:inline-flex;align-items:center;gap:8px;cursor:pointer;user-select:none}",
        ".营造-开基本体{position:absolute;opacity:0;width:1px;height:1px;margin:0;pointer-events:none}",
        ".营造-开关槽{position:relative;display:inline-block;flex:0 0 auto;width:38px;height:22px;border-radius:11px;background:var(--面浮);border:1px solid var(--线);box-sizing:border-box;transition:background .15s,border-color .15s}",
        ".营造-开关钮{position:absolute;left:2px;top:2px;width:16px;height:16px;border-radius:50%;background:var(--面);box-shadow:0 1px 3px var(--阴影);transition:left .15s}",
        ".营造-开基本体:checked+.营造-开关槽{background:var(--主);border-color:var(--主)}",
        ".营造-开基本体:checked+.营造-开关槽 .营造-开关钮{left:18px}",
        ".营造-开基本体:focus-visible+.营造-开关槽{box-shadow:0 0 0 2px color-mix(in srgb,var(--主) 30%,transparent)}",
        ".营造-开关文{user-select:none}",
        # ---- 滑块/进度 ----
        ".营造-滑块本体{width:100%;accent-color:var(--主);cursor:pointer}",
        ".营造-进度轨道{height:8px;border-radius:4px;background:var(--面浮);border:1px solid var(--线);overflow:hidden}",
        ".营造-进度填充{height:100%;background:var(--主);border-radius:3px;transition:width .15s}",
        # ---- 分隔 ----
        ".营造-分隔横{height:1px;background:var(--线);margin:2px 0}",
        ".营造-分隔竖{width:1px;background:var(--线);margin:0 2px;align-self:stretch}",
        # ---- 列表 ----
        ".营造-列表框{border:1px solid var(--线);border-radius:6px;background:var(--面);overflow:auto}",
        ".营造-列表项{padding:6px 12px;cursor:pointer;user-select:none;border-bottom:1px solid var(--线)}",
        ".营造-列表项:last-child{border-bottom:none}",
        ".营造-列表项:hover{background:var(--面浮)}",
        ".营造-列表项.营造-选中{background:var(--选中底)}",
        ".营造-空表{padding:10px 12px;color:var(--弱);user-select:none}",
        # ---- 标签页 ----
        ".营造-页头{display:flex;gap:2px;border-bottom:1px solid var(--线);user-select:none}",
        "button.营造-页钮{border:none;border-bottom:2px solid transparent;background:transparent;color:var(--弱);padding:7px 14px;font:inherit;cursor:pointer}",
        "button.营造-页钮:hover{color:var(--字);background:var(--面浮)}",
        "button.营造-页钮.营造-当前{color:var(--主);border-bottom-color:var(--主)}",
        # 标签页 ×（0.2.6）
        ".营造-页关{display:inline-flex;align-items:center;justify-content:center;width:16px;height:16px;border-radius:8px;margin-left:6px;font-size:12px;line-height:1;color:var(--弱);vertical-align:middle}",
        ".营造-页关:hover{background:var(--面浮);color:var(--险)}",
        ".营造-标签页{display:flex;flex-direction:column;min-height:0}",
        ".营造-页身{flex:1;min-height:0;display:flex;flex-direction:column}",
        ".营造-页面{flex:1;min-height:0;display:flex;flex-direction:column}",
        ".营造-页面>.营造-布局{flex:1;min-height:0}",
        # ---- 分组框 ----
        ".营造-分组框{border:1px solid var(--线);border-radius:8px;background:var(--面);padding:10px;display:flex;flex-direction:column}",
        ".营造-组头{color:var(--弱);font-size:13px;font-weight:600;margin:-2px 0 8px;user-select:none}",
        ".营造-组身{flex:1;min-height:0;display:flex;flex-direction:column}",
        ".营造-组身>.营造-布局{flex:1;min-height:0}",
        # ---- 滚动区 ----
        ".营造-滚动区{border:1px solid var(--线);border-radius:6px;background:var(--面);overflow:hidden;display:flex}",
        ".营造-滚身{flex:1;overflow:auto;min-height:0;display:flex;flex-direction:column}",
        ".营造-滚身>.营造-布局{flex:1;min-height:0}",
        # ---- 状态栏 ----
        ".营造-状态栏{border-top:1px solid var(--线);background:var(--面);color:var(--弱);font-size:13px;padding:4px 12px;user-select:none;min-height:26px}",
        # ---- 消息层（页面内模态）----
        ".营造-消息层{position:fixed;inset:0;background:var(--遮罩);display:none;align-items:center;justify-content:center;z-index:99}",
        ".营造-消息层.营造-开着{display:flex}",
        ".营造-消息框{background:var(--面);border:1px solid var(--线);border-radius:10px;box-shadow:0 10px 40px var(--阴影);width:min(440px,86vw);padding:18px}",
        ".营造-消息标题{font-weight:700;margin-bottom:8px;user-select:none}",
        ".营造-消息标题.营造-消息险{color:var(--险)}",
        ".营造-消息文{white-space:pre-wrap;max-height:50vh;overflow:auto;font-size:14px}",
        ".营造-消息钮们{display:flex;justify-content:flex-end;gap:8px;margin-top:16px}",
        # ---- 对话框（画在页面上的浮层：根 = 遮罩，位 = 位置，板 = 面板；交互脚本管落座/拖动/置顶）----
        ".营造-对话层{position:fixed;inset:0;z-index:60;pointer-events:none}",
        ".营造-对话座{position:absolute;inset:0;pointer-events:none}",
        ".营造-对话根{position:absolute;inset:0;pointer-events:none}",
        ".营造-对话根.营造-模态{pointer-events:auto;background:var(--遮罩)}",
        ".营造-对话框位{position:absolute;left:50%;top:50%;transform:translate(-50%,-50%)}",
        ".营造-对话框板{pointer-events:auto;display:flex;flex-direction:column;background:var(--面);border:1px solid var(--线);border-radius:10px;box-shadow:0 14px 50px var(--阴影);max-width:calc(100vw - 24px);max-height:calc(100vh - 24px);overflow:hidden;min-width:280px}",
        ".营造-对话框题{display:flex;align-items:center;gap:8px;height:40px;padding:0 6px 0 16px;border-bottom:1px solid var(--线);user-select:none;cursor:move;flex:0 0 auto}",
        ".营造-对话框题文{flex:1;min-width:0;font-weight:600;overflow:hidden;white-space:nowrap;text-overflow:ellipsis}",
        "button.营造-对话框关{border:none;background:transparent;color:var(--字);width:30px;height:28px;font:600 16px system-ui,'Segoe UI',sans-serif;cursor:pointer;border-radius:6px;line-height:1;padding:0}",
        "button.营造-对话框关:hover{background:var(--面浮)}",
        ".营造-对话框身{flex:1;min-height:0;display:flex;flex-direction:column;padding:16px;overflow:auto}",
        ".营造-对话框身>.营造-布局{flex:1;min-height:0}",
        ".营造-对话框板.营造-对话框无题 .营造-对话框题{display:none}",
        # ---- 表格 ----
        ".营造-表格{border:1px solid var(--线);border-radius:6px;background:var(--面);overflow:auto;max-height:100%}",
        ".营造-表本体{width:100%;border-collapse:collapse}",
        ".营造-表头行{background:var(--面浮)}",
        ".营造-表头格{text-align:left;padding:7px 12px;font-size:13px;color:var(--弱);border-bottom:1px solid var(--线);user-select:none;position:sticky;top:0;background:var(--面浮)}",
        # 表格列宽与表头排序（0.2.4）
        ".营造-表定宽{table-layout:fixed}",
        ".营造-表头格.营造-可排{cursor:pointer}",
        ".营造-表头格.营造-可排:hover{color:var(--字)}",
        # 列宽拖动柄（0.2.5）：贴表头格右缘的一条细条，鼠标变左右箭头
        ".营造-列宽柄{position:absolute;top:0;right:0;width:6px;height:100%;cursor:col-resize;user-select:none}",
        ".营造-列宽柄:hover,.营造-列宽柄.营造-拖宽中{background:var(--主)}",
        ".营造-表行{cursor:pointer;user-select:none}",
        ".营造-表格格{padding:6px 12px;border-bottom:1px solid var(--线)}",
        # 列对齐（0.2.6）：表头与格一起；可编辑格里的 input 也跟随
        ".营造-对齐中{text-align:center}",
        ".营造-对齐右{text-align:right}",
        ".营造-表行:hover{background:var(--面浮)}",
        ".营造-表行.营造-选中{background:var(--选中底)}",
        # 可编辑格子（0.2.2）：格子里是 input，平时透明，悬停有边、聚焦高亮
        ".营造-表格格.营造-可改{padding:2px 4px}",
        "input.营造-格输入{width:100%;border:1px solid transparent;border-radius:4px;background:transparent;color:var(--字);font:inherit;padding:4px 8px;outline:none;user-select:text}",
        "input.营造-格输入:hover{border-color:var(--线)}",
        "input.营造-格输入:focus{border-color:var(--主);background:var(--输入底);box-shadow:0 0 0 2px color-mix(in srgb,var(--主) 25%,transparent)}",
        # ---- 树（0.2.2）----
        ".营造-树{border:1px solid var(--线);border-radius:6px;background:var(--面);overflow:auto;padding:2px 0}",
        ".营造-树行{display:flex;align-items:center;padding:5px 8px;cursor:pointer;user-select:none}",
        ".营造-树行:hover{background:var(--面浮)}",
        ".营造-树行.营造-选中{background:var(--选中底)}",
        ".营造-树箭{flex:0 0 18px;text-align:center;color:var(--弱);font-size:12px;line-height:1}",
        ".营造-树箭:hover{color:var(--字)}",
        ".营造-树叶{flex:0 0 18px}",
        # 树节点复选框（0.2.5）
        ".营造-树勾盒{width:15px;height:15px;accent-color:var(--主);margin:0 6px 0 0;flex:0 0 auto;cursor:pointer}",
        ".营造-树文{flex:1;min-width:0;overflow:hidden;text-overflow:ellipsis;white-space:nowrap}",
        # 树节点图标与禁用（0.2.6）
        ".营造-树图{flex:0 0 auto;margin:0 4px 0 0;font-size:13px;line-height:1}",
        ".营造-树行.营造-禁用行{color:var(--弱);cursor:default}",
        ".营造-树行.营造-禁用行 .营造-树文,.营造-树行.营造-禁用行 .营造-树箭,.营造-树行.营造-禁用行 .营造-树图{opacity:.55;pointer-events:none}",
        ".营造-树行.营造-禁用行:hover{background:transparent}",
        # ---- 拆分器（0.2.2）：甲乙两区 + 中间 5px 把手（拖动由页面交互脚本管）----
        ".营造-拆分器{display:flex;min-width:0;min-height:0}",
        ".营造-拆分器.营造-拆横{flex-direction:row}",
        ".营造-拆分器.营造-拆竖{flex-direction:column}",
        ".营造-拆区{display:flex;flex-direction:column;min-width:0;min-height:0;overflow:hidden}",
        ".营造-拆区>.营造-布局,.营造-拆区>.营造-列表框,.营造-拆区>.营造-表格,.营造-拆区>.营造-滚动区,.营造-拆区>.营造-标签页,.营造-拆区>.营造-分组框,.营造-拆区>.营造-多行输入,.营造-拆区>.营造-树{flex:1;min-width:0;min-height:0}",
        ".营造-拆把手{flex:0 0 5px;background:var(--线);user-select:none;transition:background .12s}",
        ".营造-拆横>.营造-拆把手{cursor:col-resize}",
        ".营造-拆竖>.营造-拆把手{cursor:row-resize}",
        ".营造-拆把手:hover,.营造-拆把手:active{background:var(--主)}",
        # ---- 工具栏 ----
        ".营造-工具栏{display:flex;align-items:center;gap:6px;background:var(--面);border:1px solid var(--线);border-radius:8px;padding:6px 8px}",
        "button.营造-工具钮{border:none;background:transparent;color:var(--字);padding:6px 12px;font:inherit;font-size:14px;cursor:pointer;border-radius:6px;user-select:none}",
        "button.营造-工具钮:hover{background:var(--面浮)}",
        ".营造-工具间隔{flex:1}",
        # ---- 图片 ----
        ".营造-图本体{max-width:100%;display:block}",
        # ---- 加载中 ----
        ".营造-加载中{color:var(--弱);padding:24px;user-select:none}",
        # ---- 标题栏（无边框窗口的自绘标题条）----
        ".营造-标题栏{display:flex;align-items:center;gap:8px;height:36px;padding:0 4px 0 12px;background:var(--面);border-bottom:1px solid var(--线);user-select:none;flex:0 0 auto}",
        ".营造-标题栏-拖区{flex:1;min-width:0;align-self:stretch;display:flex;align-items:center;font-size:13px;color:var(--弱);overflow:hidden;white-space:nowrap;text-overflow:ellipsis}",
        ".营造-标题栏-钮们{display:flex;gap:2px}",
        "button.营造-标题栏钮{border:none;background:transparent;color:var(--字);width:40px;height:30px;font:600 14px system-ui,'Segoe UI',sans-serif;cursor:pointer;border-radius:6px;line-height:1;padding:0}",
        "button.营造-标题栏钮:hover{background:var(--面浮)}",
        "button.营造-标题栏钮.营造-标题栏关:hover{background:var(--险);color:#fff}",
        # ---- 弹出菜单（右键菜单 / 下拉菜单；交互脚本管开合与定位）----
        ".营造-弹出层{position:fixed;inset:0;display:none;z-index:90}",
        ".营造-弹出层.营造-开着{display:block}",
        ".营造-菜单{position:absolute;min-width:168px;background:var(--面浮);border:1px solid var(--线);border-radius:8px;box-shadow:0 10px 30px var(--阴影);padding:4px;display:flex;flex-direction:column}",
        "button.营造-菜单项{display:flex;align-items:center;gap:6px;width:100%;border:none;background:transparent;color:var(--字);padding:6px 12px 6px 10px;font:inherit;font-size:14px;cursor:pointer;text-align:left;border-radius:5px;white-space:nowrap;user-select:none;line-height:1.4}",
        "button.营造-菜单项:hover{background:var(--选中底)}",
        ".营造-菜单文{flex:1}",
        ".营造-菜单键{color:var(--弱);font-size:12px;margin-left:18px}",
        ".营造-菜单勾{width:14px;flex:0 0 14px;text-align:center;font-size:13px}",
        ".营造-勾选着 .营造-菜单勾::before{content:'✓'}",
        ".营造-菜单有勾 button.营造-菜单项{padding-left:8px}",
        ".营造-菜单分隔{height:1px;background:var(--线);margin:4px 8px}",
        ".营造-子菜单{position:relative;display:flex}",
        ".营造-子菜单>button.营造-菜单项{flex:1}",
        ".营造-子菜单>.营造-菜单{display:none;position:absolute;left:calc(100% - 4px);top:-5px}",
        ".营造-子菜单:hover>.营造-菜单{display:flex}",
        ".营造-子菜单:hover>button.营造-菜单项{background:var(--选中底)}",
        ".营造-菜单箭{color:var(--弱);font-size:11px;margin-left:auto}",
        # ---- 菜单条（页面里的菜单栏；窗.加菜单 缺省挂这里）----
        ".营造-菜单条{display:flex;flex-wrap:wrap;align-items:center;gap:2px;padding:3px 8px;background:var(--面);border-bottom:1px solid var(--线);user-select:none;flex:0 0 auto}",
        "button.营造-菜单条钮{appearance:none;border:0;background:transparent;color:var(--字);font:inherit;font-size:13px;line-height:1;padding:6px 10px;border-radius:6px;cursor:default}",
        "button.营造-菜单条钮:hover{background:var(--面浮)}",
        "button.营造-菜单条钮.营造-开着{background:var(--选中底);color:var(--主)}",
        ".营造-标题栏-拖区 .营造-菜单条{border-bottom:0;padding:0 4px 0 0;background:transparent;flex:0 0 auto}",
        # ---- 画布（自己画的控件）----
        ".营造-画布框{display:flex;min-height:160px;min-width:120px}",
        ".营造-画布框.营造-画布定{min-height:0;min-width:0}",
        "canvas.营造-画布{display:block;width:100%;height:100%;min-height:160px;flex:1;outline:none;cursor:crosshair}",
        ".营造-画布定 canvas.营造-画布{min-height:0}",
        "canvas.营造-画布:focus-visible{outline:2px solid color-mix(in srgb,var(--主) 45%,transparent);outline-offset:-2px}"
    ]
    返回 内建_连接(行们, 字符(10))
