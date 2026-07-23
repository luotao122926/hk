# HK 项目 Java 代码空行格式化脚本
# 规则：
#  1. 成员代码块结束符 `    }` 与下一成员之间空一行
#  2. 以 `;` 结尾的成员声明与以 `/**` 或 `@` 开头的下一成员之间空一行
#  3. 以 `;` 结尾的成员声明与包含 `(` 的下一成员声明（方法）之间空一行
# 幂等：只插入空行，可重复执行；保留原换行符与 BOM。

$ErrorActionPreference = 'Stop'

$root = (Resolve-Path (Join-Path $PSScriptRoot '..\..\..\..')).Path

$javaDirs = Get-ChildItem -Path $root -Recurse -Directory -Filter 'java' |
        Where-Object { $_.FullName -replace '/', '\' -match '\\src\\main\\java$' }

$files = $javaDirs | Get-ChildItem -Recurse -Filter '*.java' -File

$changed = 0
$changedFiles = @()

foreach ($file in $files)
{
    $bytes = [System.IO.File]::ReadAllBytes($file.FullName)
    $hasBom = $bytes.Length -ge 3 -and $bytes[0] -eq 0xEF -and $bytes[1] -eq 0xBB -and $bytes[2] -eq 0xBF
    $raw = [System.IO.File]::ReadAllText($file.FullName, [System.Text.Encoding]::UTF8)
    if ($hasBom -and $raw.Length -gt 0 -and $raw[0] -eq [char]0xFEFF)
    {
        $raw = $raw.Substring(1)
    }

    $eol = if ( $raw.Contains("`r`n"))
    {
        "`r`n"
    }
    else
    {
        "`n"
    }
    $lines = $raw -split "`r`n|`n"

    $out = New-Object System.Collections.Generic.List[string]
    for ($i = 0; $i -lt $lines.Count; $i++) {
        $out.Add($lines[$i])
        if ($i -ge $lines.Count - 1)
        {
            break
        }
        $L = $lines[$i]
        $N = $lines[$i + 1]
        if ($L -notmatch '\S' -or $N -notmatch '\S')
        {
            continue
        }

        $need = $false
        if ($L -match '^    \}\s*$' -and $N -match '^    \S')
        {
            $need = $true
        }
        elseif ($L -match '^    \S.*;\s*$' -and $N -match '^    (/\*\*|@)')
        {
            $need = $true
        }
        elseif ($L -match '^    \S.*;\s*$' -and $N -match '^    \S.*\(')
        {
            $need = $true
        }
        if ($need)
        {
            $out.Add('')
        }
    }

    $newRaw = ($out -join $eol)
    if ($newRaw -ne $raw)
    {
        $prefix = if ( $raw.StartsWith($newRaw))
        {
            ''
        }
        else
        {
            ''
        }
        [System.IO.File]::WriteAllText($file.FullName, $newRaw, (New-Object System.Text.UTF8Encoding($hasBom)))
        $changed++
        $changedFiles += $file.FullName.Substring($root.Length + 1)
    }
}

Write-Output "Scanned files: $( $files.Count )"
Write-Output "Formatted files: $changed"
$changedFiles | ForEach-Object { Write-Output "  $_" }
