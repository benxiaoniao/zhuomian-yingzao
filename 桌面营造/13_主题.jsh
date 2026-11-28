# 主题 —— 默认样式（浅/深两套，Qt-Fusion 的手感）
#
# 类名全是中文（营造-*），颜色走 CSS 变量：body 上的 主题浅/主题深 一换全换。
# 应用.设主题("深") → 宿主发两条操作给 body 删加类；应用.设样式表(自定义CSS) 原样追加在后。

# 主题 CSS（两套变量都放进去 —— body 的 主题浅/主题深 类决定用哪套，
# 应用.设主题("深") 运行时切类即可，不用重发 CSS）
函数 主题_CSS(主题名):
    返回 主题_变量("浅") + 字符(10) + 主题_变量("深") + 字符(10) + 主题_公共()

# 两套变量
函数 主题_变量(主题名):
    如果 主题名 == "深":
        返回 (".主题深{--底:#1e1f22;--面:#2a2b30;--面浮:#33353c;--字:#e8e8ea;--弱:#9a9ca5;--线:#3f4148;"
              + "--主:#4f8cff;--主字:#ffffff;--险:#e5534b;--成:#57ab5a;--注:#c69026;"
              + "--输入底:#232428;--选中底:#2d4a75;--阴影:rgba(0,0,0,.45)}")
    返回 (".主题浅{--底:#f2f3f5;--面:#ffffff;--面浮:#f6f7f9;--字:#1f2328;--弱:#6b7280;--线:#dfe2e6;"
          + "--主:#2563eb;--主字:#ffffff;--险:#b42318;--成:#1a7f37;--注:#9a6700;"
          + "--输入底:#ffffff;--选中底:#dbe6ff;--阴影:rgba(0,0,0,.08)}")

# 公共样式（两套主题共用）
函数 主题_公共():
    令 行们 = [
        # ---- 骨架 ----
        "*{box-sizing:border-box}",
        "html,body{margin:0;height:100%}",
        "body{font:15px/1.55 system-ui,'Segoe UI','Microsoft YaHei',sans-serif;color:var(--字);background:var(--底);overflow:hidden}",
        "#营造根{height:100vh;display:flex;flex-direction:column;padding:0}",
        ".营造-窗口{flex:1;display:flex;flex-direction:column;min-height:0;background:var(--底)}",
        ".营造-窗身{flex:1;display:flex;flex-direction:column;min-height:0;padding:10px}",
        ".营造-窗身>.营造-布局{flex:1;min-height:0}",
        # ---- 通用 ----
        ".营造-禁用{opacity:.45;pointer-events:none}",
        ".营造-项{min-width:0;min-height:0}",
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
        "textarea.营造-多行本体{resize:none;height:100%;min-height:60px}",
        ".营造-表单{margin:0}",
        ".营造-选本体{appearance:auto;cursor:pointer}",
        # ---- 勾选 ----
        ".营造-勾行{display:flex;align-items:center;gap:8px;cursor:pointer;user-select:none}",
        ".营造-勾本体{width:16px;height:16px;accent-color:var(--主);cursor:pointer;flex:0 0 auto}",
        ".营造-勾文{user-select:none}",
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
        ".营造-消息层{position:fixed;inset:0;background:var(--阴影);display:none;align-items:center;justify-content:center;z-index:99}",
        ".营造-消息层.营造-开着{display:flex}",
        ".营造-消息框{background:var(--面);border:1px solid var(--线);border-radius:10px;box-shadow:0 10px 40px var(--阴影);width:min(420px,86vw);padding:18px}",
        ".营造-消息标题{font-weight:700;margin-bottom:8px;user-select:none}",
        ".营造-消息文{white-space:pre-wrap;max-height:50vh;overflow:auto}",
        ".营造-消息钮们{display:flex;justify-content:flex-end;gap:8px;margin-top:16px}",
        # ---- 表格 ----
        ".营造-表格{border:1px solid var(--线);border-radius:6px;background:var(--面);overflow:auto;max-height:100%}",
        ".营造-表本体{width:100%;border-collapse:collapse}",
        ".营造-表头行{background:var(--面浮)}",
        ".营造-表头格{text-align:left;padding:7px 12px;font-size:13px;color:var(--弱);border-bottom:1px solid var(--线);user-select:none;position:sticky;top:0;background:var(--面浮)}",
        ".营造-表行{cursor:pointer;user-select:none}",
        ".营造-表格格{padding:6px 12px;border-bottom:1px solid var(--线)}",
        ".营造-表行:hover{background:var(--面浮)}",
        ".营造-表行.营造-选中{background:var(--选中底)}",
        # ---- 工具栏 ----
        ".营造-工具栏{display:flex;align-items:center;gap:6px;background:var(--面);border:1px solid var(--线);border-radius:8px;padding:6px 8px}",
        "button.营造-工具钮{border:none;background:transparent;color:var(--字);padding:6px 12px;font:inherit;font-size:14px;cursor:pointer;border-radius:6px;user-select:none}",
        "button.营造-工具钮:hover{background:var(--面浮)}",
        ".营造-工具间隔{flex:1}",
        # ---- 图片 ----
        ".营造-图本体{max-width:100%;display:block}",
        # ---- 加载中 ----
        ".营造-加载中{color:var(--弱);padding:24px;user-select:none}"
    ]
    返回 内建_连接(行们, 字符(10))
