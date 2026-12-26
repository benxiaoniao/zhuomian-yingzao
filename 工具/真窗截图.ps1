# usage: powershell -NoProfile -ExecutionPolicy Bypass -File shot2.ps1 -ProcId <winpid> -Out <prefix> [-Count n] [-IntervalMs ms] [-WaitSec s]
# captures ONLY the rectangle of the given process's main window.
# Brings it on top WITHOUT sending any key events: temporarily makes it TOPMOST (so what is captured is really this window),
# captures, then restores the topmost state it had before. (Never tap the ALT key: on Windows a lone Alt press puts the
# window into the system-menu loop and breaks the host->page event channel of jishi windows.)
param([int]$ProcId = 0, [string]$Out = "shot", [int]$Count = 5, [int]$IntervalMs = 2000, [int]$WaitSec = 25)
Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class W {
  [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr h, out R r);
  [DllImport("user32.dll")] public static extern bool IsIconic(IntPtr h);
  [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int c);
  [DllImport("user32.dll")] public static extern int GetWindowLong(IntPtr h, int i);
  [DllImport("user32.dll")] public static extern bool SetWindowPos(IntPtr h, IntPtr after, int x, int y, int cx, int cy, uint f);
  [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
  [StructLayout(LayoutKind.Sequential)] public struct R { public int L, T, Rr, B; }
}
"@
[W]::SetProcessDPIAware() | Out-Null
$h = [IntPtr]::Zero
$deadline = (Get-Date).AddSeconds($WaitSec)
while ((Get-Date) -lt $deadline) {
  $p = Get-Process -Id $ProcId -ErrorAction SilentlyContinue
  if ($p -and $p.MainWindowHandle -ne [IntPtr]::Zero) { $h = $p.MainWindowHandle; break }
  Start-Sleep -Milliseconds 300
}
if ($h -eq [IntPtr]::Zero) { Write-Output "nowindow"; exit 1 }
Start-Sleep -Milliseconds 1000
for ($i = 1; $i -le $Count; $i++) {
  $p = Get-Process -Id $ProcId -ErrorAction SilentlyContinue
  if (-not $p) { break }
  $h = $p.MainWindowHandle
  if ($h -eq [IntPtr]::Zero) { break }
  if ([W]::IsIconic($h)) { [W]::ShowWindow($h, 9) | Out-Null }
  $wasTop = (([W]::GetWindowLong($h, -20) -band 0x8) -ne 0)
  $flags = 0x1 -bor 0x2 -bor 0x10   # NOSIZE | NOMOVE | NOACTIVATE
  if (-not $wasTop) { [void][W]::SetWindowPos($h, [IntPtr](-1), 0, 0, 0, 0, $flags) }
  Start-Sleep -Milliseconds 700
  $r = New-Object W+R
  [void][W]::GetWindowRect($h, [ref]$r)
  $w = $r.Rr - $r.L; $hh = $r.B - $r.T
  if ($w -le 0 -or $hh -le 0) { Write-Output "badrect"; break }
  $bmp = New-Object System.Drawing.Bitmap $w, $hh
  $g = [System.Drawing.Graphics]::FromImage($bmp)
  $g.CopyFromScreen($r.L, $r.T, 0, 0, $bmp.Size)
  $bmp.Save("$Out-$i.png", [System.Drawing.Imaging.ImageFormat]::Png)
  $g.Dispose(); $bmp.Dispose()
  if (-not $wasTop) { [void][W]::SetWindowPos($h, [IntPtr](-2), 0, 0, 0, 0, $flags) }
  Write-Output "saved $Out-$i.png ${w}x${hh}"
  Start-Sleep -Milliseconds $IntervalMs
}
