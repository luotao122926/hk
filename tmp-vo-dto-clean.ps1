$ErrorActionPreference = "Stop"

$workspace = 'C:\project\hk'

$voFiles = Get-ChildItem -Path @(
    (Join-Path $workspace 'hk-system\src\main\java\com\hk\system\domain\vo'),
    (Join-Path $workspace 'hk-job\src\main\java\com\hk\job\domain\vo'),
    (Join-Path $workspace 'hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\vo')
) -Filter *.java -File

foreach ($file in $voFiles) {
    $content = Get-Content -Path $file.FullName -Raw
    $content = $content.Replace('import com.hk.common.core.web.domain.BaseVO;`r`n', "import com.hk.common.core.web.domain.BaseVO;`r`n")
    $content = $content.Replace('import com.hk.common.core.web.domain.BaseVO;`n', "import com.hk.common.core.web.domain.BaseVO;`r`n")
    [System.IO.File]::WriteAllText($file.FullName, $content, [System.Text.UTF8Encoding]::new($false))
}

$dtoFiles = Get-ChildItem -Path @(
    (Join-Path $workspace 'hk-system\src\main\java\com\hk\system\domain\dto'),
    (Join-Path $workspace 'hk-job\src\main\java\com\hk\job\domain\dto'),
    (Join-Path $workspace 'hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\dto')
) -Filter *.java -File

foreach ($file in $dtoFiles) {
    $lines = Get-Content -Path $file.FullName
    $out = New-Object System.Collections.Generic.List[string]
    $serialSeen = $false
    foreach ($line in $lines) {
        if ($line -match '^\s*private static final long serialVersionUID = 1L;') {
            if ($serialSeen) {
                continue
            }
            $serialSeen = $true
        }
        $out.Add($line)
    }

    $needsDate = ($out | Where-Object { $_ -match '\bDate\b' }).Count -gt 0
    $needsJsonFormat = ($out | Where-Object { $_ -match '@JsonFormat' }).Count -gt 0
    $hasDateImport = ($out | Where-Object { $_ -eq 'import java.util.Date;' }).Count -gt 0
    $hasJsonFormatImport = ($out | Where-Object { $_ -eq 'import com.fasterxml.jackson.annotation.JsonFormat;' }).Count -gt 0

    $insertIndex = 0
    for ($i = 0; $i -lt $out.Count; $i++) {
        if ($out[$i].StartsWith('import ')) {
            $insertIndex = $i + 1
        }
    }

    if ($needsJsonFormat -and -not $hasJsonFormatImport) {
        $out.Insert($insertIndex, 'import com.fasterxml.jackson.annotation.JsonFormat;')
        $insertIndex++
    }
    if ($needsDate -and -not $hasDateImport) {
        $out.Insert($insertIndex, 'import java.util.Date;')
        $insertIndex++
    }

    [System.IO.File]::WriteAllText($file.FullName, (($out -join "`r`n") + "`r`n"), [System.Text.UTF8Encoding]::new($false))
}