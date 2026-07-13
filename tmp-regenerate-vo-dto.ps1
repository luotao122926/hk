$ErrorActionPreference = "Stop"

function Get-EntityFieldInfos {
    param([string]$EntityPath)

    $content = Get-Content -Path $EntityPath
    $infos = New-Object System.Collections.Generic.List[object]
    $buffer = New-Object System.Collections.Generic.List[string]
    $collecting = $false

    foreach ($line in $content) {
        $trim = $line.Trim()
        if (-not $collecting) {
            if ($trim -match '^public class ' -or $trim -match '^public class .* extends ') {
                $collecting = $true
            }
            continue
        }

        if ($trim.StartsWith('/**') -or $trim.StartsWith('*') -or $trim.StartsWith('*/')) {
            $buffer.Add($line.TrimEnd())
            continue
        }

        if ($trim -match '^private\s+.*;$') {
            if ($trim -match '^private static final long serialVersionUID = ') {
                $buffer.Clear()
                continue
            }
            $infos.Add([pscustomobject]@{
                Comments = @($buffer)
                Field    = $trim
            })
            $buffer.Clear()
            continue
        }

        if ($trim -eq '}') {
            break
        }

        if ($trim -ne '') {
            $buffer.Clear()
        }
    }

    return $infos
}

function Get-NeededImports {
    param(
        [string]$EntityPackage,
        [object[]]$FieldInfos,
        [bool]$IncludeAudit,
        [string]$BaseImport
    )

    $imports = New-Object System.Collections.Generic.List[string]
    $imports.Add($BaseImport)
    $imports.Add('import lombok.Getter;')
    $imports.Add('import lombok.Setter;')
    $imports.Add("import $EntityPackage.*;")

    $fieldText = ($FieldInfos | ForEach-Object { $_.Field }) -join "`n"
    if ($IncludeAudit -or $fieldText -match '\bDate\b') {
        $imports.Add('import java.util.Date;')
    }
    if ($IncludeAudit) {
        $imports.Add('import com.fasterxml.jackson.annotation.JsonFormat;')
    }
    if ($fieldText -match '\bList<') {
        $imports.Add('import java.util.List;')
    }
    if ($fieldText -match '\bArrayList<') {
        $imports.Add('import java.util.ArrayList;')
    }
    if ($fieldText -match '\bSet<') {
        $imports.Add('import java.util.Set;')
    }

    return ($imports | Sort-Object -Unique)
}

function Write-DataClass {
    param(
        [string]$TargetPath,
        [string]$PackageLine,
        [string[]]$Imports,
        [string]$ClassName,
        [string]$BaseClass,
        [object[]]$FieldInfos,
        [bool]$IncludeAudit
    )

    $lines = New-Object System.Collections.Generic.List[string]
    $lines.Add($PackageLine)
    $lines.Add('')
    foreach ($importLine in $Imports) {
        $lines.Add($importLine)
    }
    $lines.Add('')
    $lines.Add('/**')
    $lines.Add(" * $ClassName")
    $lines.Add(' */')
    $lines.Add('@Getter')
    $lines.Add('@Setter')
    $lines.Add("public class $ClassName extends $BaseClass {")
    $lines.Add('    private static final long serialVersionUID = 1L;')
    $lines.Add('')

    if ($IncludeAudit) {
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
        if ($FieldInfos.Count -gt 0) {
            $lines.Add('')
        }
    }

    foreach ($info in $FieldInfos) {
        foreach ($commentLine in $info.Comments) {
            $lines.Add('    ' + $commentLine.Trim())
        }
        $lines.Add('    ' + $info.Field)
        $lines.Add('')
    }

    while ($lines.Count -gt 0 -and [string]::IsNullOrWhiteSpace($lines[$lines.Count - 1])) {
        $lines.RemoveAt($lines.Count - 1)
    }
    $lines.Add('}')

    [System.IO.File]::WriteAllText($TargetPath, (($lines -join "`r`n") + "`r`n"), [System.Text.UTF8Encoding]::new($false))
}

$voMap = @{
    'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\vo\SysConfigVO.java' = 'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\SysConfig.java'
    'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\vo\SysMenuVO.java' = 'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\SysMenu.java'
    'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\vo\SysNoticeVO.java' = 'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\SysNotice.java'
    'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\vo\SysPostVO.java' = 'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\SysPost.java'
    'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\vo\SysNoticeReadVO.java' = 'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\SysNoticeRead.java'
    'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\vo\SysRoleDeptVO.java' = 'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\SysRoleDept.java'
    'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\vo\SysRoleMenuVO.java' = 'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\SysRoleMenu.java'
    'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\vo\SysUserOnlineVO.java' = 'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\SysUserOnline.java'
    'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\vo\SysUserPostVO.java' = 'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\SysUserPost.java'
    'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\vo\SysUserRoleVO.java' = 'C:\project\hk\hk-system\src\main\java\com\hk\system\domain\SysUserRole.java'
    'C:\project\hk\hk-job\src\main\java\com\hk\job\domain\vo\SysJobVO.java' = 'C:\project\hk\hk-job\src\main\java\com\hk\job\domain\SysJob.java'
    'C:\project\hk\hk-job\src\main\java\com\hk\job\domain\vo\SysJobLogVO.java' = 'C:\project\hk\hk-job\src\main\java\com\hk\job\domain\SysJobLog.java'
    'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\vo\SysDeptVO.java' = 'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\SysDept.java'
    'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\vo\SysDictDataVO.java' = 'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\SysDictData.java'
    'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\vo\SysDictTypeVO.java' = 'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\SysDictType.java'
    'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\vo\SysFileVO.java' = 'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\SysFile.java'
    'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\vo\SysLogininforVO.java' = 'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\SysLogininfor.java'
    'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\vo\SysOperLogVO.java' = 'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\SysOperLog.java'
    'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\vo\SysRoleVO.java' = 'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\SysRole.java'
    'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\vo\SysUserVO.java' = 'C:\project\hk\hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\SysUser.java'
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

foreach ($entry in $voMap.GetEnumerator()) {
    $target = $entry.Key
    $entity = $entry.Value
    $packageLine = (Get-Content -Path $target | Select-Object -First 1)
    $entityPackage = ((Get-Content -Path $entity | Select-Object -First 1) -replace '^package\s+', '') -replace ';$',''
    $className = [System.IO.Path]::GetFileNameWithoutExtension($target)
    $fieldInfos = Get-EntityFieldInfos -EntityPath $entity
    $includeAudit = (Get-Content -Path $entity -Raw) -match 'extends BaseEntity'
    $imports = Get-NeededImports -EntityPackage $entityPackage -FieldInfos $fieldInfos -IncludeAudit:$false -BaseImport 'import com.hk.common.core.web.domain.BaseVO;'
    Write-DataClass -TargetPath $target -PackageLine $packageLine -Imports $imports -ClassName $className -BaseClass 'BaseVO' -FieldInfos $fieldInfos -IncludeAudit:$false
}

foreach ($entry in $dtoMap.GetEnumerator()) {
    $target = $entry.Key
    $entity = $entry.Value
    $packageLine = (Get-Content -Path $target | Select-Object -First 1)
    $entityPackage = ((Get-Content -Path $entity | Select-Object -First 1) -replace '^package\s+', '') -replace ';$',''
    $className = [System.IO.Path]::GetFileNameWithoutExtension($target)
    $fieldInfos = Get-EntityFieldInfos -EntityPath $entity
    $includeAudit = (Get-Content -Path $entity -Raw) -match 'extends BaseEntity'
    $imports = Get-NeededImports -EntityPackage $entityPackage -FieldInfos $fieldInfos -IncludeAudit:$includeAudit -BaseImport 'import com.hk.common.core.web.domain.BaseDTO;'
    Write-DataClass -TargetPath $target -PackageLine $packageLine -Imports $imports -ClassName $className -BaseClass 'BaseDTO' -FieldInfos $fieldInfos -IncludeAudit:$includeAudit
}