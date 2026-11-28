@echo off
chcp 65001 >nul
echo === 桌面营造 准备环境 ===
cd /d "%~dp0"
if not exist .jishi\packages mkdir .jishi\packages
if not exist .jishi\packages\桌面营造 (
  mklink /J .jishi\packages\桌面营造 桌面营造
)
echo === 回归冒烟 ===
jishi 语言问题复现\冒烟_语言前提.jsh
jishi 语言问题复现\冒烟_包加载.jsh
jishi tests\冒烟_渲染.jsh
echo === 完成（示例: jishi 示例\计算器.jsh）===
pause
