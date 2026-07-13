$ErrorActionPreference = "Stop"

function Get-EntityFieldLines {
    param([string]$EntityPath)

    $content = Get-Content -Path $EntityPath
    $fields = New-Object System.Collections.Generic.List[string]
    $buffer = New-Object System.Collections.Generic.List[string]
    $collecting = $false

    foreach ($line in $content) {
        $trim = $line.Trim()
        if (-not $collecting) {
            if ($trim -match '^public class ' -or $trim -match '^public class .* extends ') {
                $collecting = $true
                continue
            }
            continue
        }

        if ($trim -eq '') {
            if ($buffer.Count -gt 0) {
                $buffer.Add($line)
            }
            continue
        }

        if ($trim.StartsWith('@')) {
            $buffer.Add($line)
            continue
        }

        if ($trim.StartsWith('/**') -or $trim.StartsWith('*') -or $trim.StartsWith('*/')) {
            $buffer.Add($line)
            continue
        }

        if ($trim -match '^private\s+.*;$') {
            foreach ($bufLine in $buffer) {
                $fields.Add($bufLine)
            }
            $fields.Add($line)
            $fields.Add('')
            $buffer.Clear()
            continue
        }

        if ($trim -match '^public\s+') {
            $buffer.Clear()
            continue
        }

        if ($trim -eq '}') {
            break
        }

        $buffer.Clear()
    }

    while ($fields.Count -gt 0 -and [string]::IsNullOrWhiteSpace($fields[$fields.Count - 1])) {
        $fields.RemoveAt($fields.Count - 1)
    }

    return $fields
}

$workspace = 'C:\project\hk'
$baseVoPath = Join-Path $workspace 'hk-common\hk-common-core\src\main\java\com\hk\common\core\web\domain\BaseVO.java'
$baseVoLines = @(
    'package com.hk.common.core.web.domain;',
    '',
    'import java.io.Serializable;',
    'import java.util.Date;',
    '',
    'import com.fasterxml.jackson.annotation.JsonFormat;',
    'import lombok.Getter;',
    'import lombok.Setter;',
    '',
    '/**',
    ' * VO base class.',
    ' *',
    ' * @author hk',
    ' */',
    '@Getter',
    '@Setter',
    'public class BaseVO implements Serializable {',
    '    private static final long serialVersionUID = 1L;',
    '',
    '    private String createBy;',
    '',
    '    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")',
    '    private Date createTime;',
    '',
    '    private String updateBy;',
    '',
    '    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")',
    '    private Date updateTime;',
    '',
    '    private String remark;',
    '}'
)
[System.IO.File]::WriteAllText($baseVoPath, ($baseVoLines -join "`r`n") + "`r`n", [System.Text.UTF8Encoding]::new($false))

$voFiles = Get-ChildItem -Path @(
    (Join-Path $workspace 'hk-system\src\main\java\com\hk\system\domain\vo'),
    (Join-Path $workspace 'hk-job\src\main\java\com\hk\job\domain\vo'),
    (Join-Path $workspace 'hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\vo')
) -Filter *.java -File

foreach ($file in $voFiles) {
    $content = Get-Content -Path $file.FullName -Raw
    if ($content -notmatch 'class .*VO\b') {
        continue
    }

    $content = $content -replace 'import com\.hk\.common\.core\.web\.domain\.BaseEntity;\r?\n', ''
    if ($content -notmatch 'import com\.hk\.common\.core\.web\.domain\.BaseVO;') {
        $content = $content -replace '(package .*;\r?\n\r?\n)', '$1import com.hk.common.core.web.domain.BaseVO;`r`n'
    }
    $content = $content -replace 'class (\w+VO) extends BaseEntity', 'class $1 extends BaseVO'
    $content = $content -replace 'class (\w+VO)\s*\{', 'class $1 extends BaseVO {'
    [System.IO.File]::WriteAllText($file.FullName, $content, [System.Text.UTF8Encoding]::new($false))
}

$dtoMap = @{
    'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\dto\SysConfigDTO.java' = 'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\SysConfig.java'
    'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\dto\SysMenuDTO.java' = 'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\SysMenu.java'
    'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\dto\SysNoticeDTO.java' = 'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\SysNotice.java'
    'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\dto\SysNoticeReadDTO.java' = 'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\SysNoticeRead.java'
    'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\dto\SysPostDTO.java' = 'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\SysPost.java'
    'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\dto\SysRoleDeptDTO.java' = 'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\SysRoleDept.java'
    'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\dto\SysRoleMenuDTO.java' = 'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\SysRoleMenu.java'
    'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\dto\SysUserOnlineDTO.java' = 'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\SysUserOnline.java'
    'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\dto\SysUserPostDTO.java' = 'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\SysUserPost.java'
    'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\dto\SysUserRoleDTO.java' = 'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\SysUserRole.java'
    'C:\project\hk\hk-job\src\main\java\com\hk\job\domain\dto\SysJobDTO.java' = 'C:\project\hk\hk-job\src\main\java\com\hk\job\domain\SysJob.java'
    'C:\project\hk\hk-job\src\main\java\com\hk\job\domain\dto\SysJobLogDTO.java' = 'C:\project\hk\hk-job\src\main\java\com\hk\job\domain\SysJobLog.java'
    'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\dto\SysDeptDTO.java' = 'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\SysDept.java'
    'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\dto\SysDictDataDTO.java' = 'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\SysDictData.java'
    'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\dto\SysDictTypeDTO.java' = 'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\SysDictType.java'
    'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\dto\SysFileDTO.java' = 'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\SysFile.java'
    'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\dto\SysLogininforDTO.java' = 'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\SysLogininfor.java'
    'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\dto\SysOperLogDTO.java' = 'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\SysOperLog.java'
    'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\dto\SysRoleDTO.java' = 'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\SysRole.java'
    'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\dto\SysUserDTO.java' = 'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\SysUser.java'
}

foreach ($entry in $dtoMap.GetEnumerator()) {
    $dtoPath = $entry.Key
    $entityPath = $entry.Value
    $dtoName = [System.IO.Path]::GetFileNameWithoutExtension($dtoPath)
    $packageLine = (Get-Content -Path $dtoPath | Select-Object -First 1)
    $imports = New-Object System.Collections.Generic.List[string]
    $entityContent = Get-Content -Path $entityPath
    foreach ($line in $entityContent) {
        $trim = $line.Trim()
        if ($trim.StartsWith('import ') -and $trim -notmatch 'BaseEntity') {
            $imports.Add($trim)
        }
    }
    $imports.Add('import com.hk.common.core.web.domain.BaseDTO;')
    $imports = $imports | Sort-Object -Unique

    $fields = Get-EntityFieldLines -EntityPath $entityPath
    $hasBaseEntity = (Get-Content -Path $entityPath -Raw) -match 'extends BaseEntity'

    $lines = New-Object System.Collections.Generic.List[string]
    $lines.Add($packageLine)
    $lines.Add('')
    foreach ($importLine in $imports) {
        $lines.Add($importLine)
    }
    $lines.Add('')
    $lines.Add('/**')
    $lines.Add(" * $dtoName DTO")
    $lines.Add(' */')
    $lines.Add("public class $dtoName extends BaseDTO {")
    $lines.Add('    private static final long serialVersionUID = 1L;')
    $lines.Add('')

    if ($hasBaseEntity) {
        $lines.Add('    private String createBy;')
        $lines.Add('')
        $lines.Add('    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")')
        $lines.Add('    private Date createTime;')
        $lines.Add('')
        $lines.Add('    private String updateBy;')
        $lines.Add('')
        $lines.Add('    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")')
        $lines.Add('    private Date updateTime;')
        $lines.Add('')
        $lines.Add('    private String remark;')
        if ($fields.Count -gt 0) {
            $lines.Add('')
        }
    }

    foreach ($fieldLine in $fields) {
        $lines.Add($fieldLine)
    }
    $lines.Add('}')

    $text = ($lines -join "`r`n") + "`r`n"
    [System.IO.File]::WriteAllText($dtoPath, $text, [System.Text.UTF8Encoding]::new($false))
}