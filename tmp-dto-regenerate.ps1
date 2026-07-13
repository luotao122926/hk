$ErrorActionPreference = "Stop"

function Get-EntityFieldDecls {
    param([string]$EntityPath)

    $content = Get-Content -Path $EntityPath
    $fields = New-Object System.Collections.Generic.List[string]
    $collecting = $false

    foreach ($line in $content) {
        $trim = $line.Trim()
        if (-not $collecting) {
            if ($trim -match '^public class ' -or $trim -match '^public class .* extends ') {
                $collecting = $true
            }
            continue
        }

        if ($trim -match '^private\s+.*;$') {
            $fields.Add($line.Trim())
            continue
        }

        if ($trim -eq '}') {
            break
        }
    }

    return $fields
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
    $entityRaw = Get-Content -Path $entityPath -Raw
    $entityLines = Get-Content -Path $entityPath

    $imports = New-Object System.Collections.Generic.List[string]
    foreach ($line in $entityLines) {
        $trim = $line.Trim()
        if ($trim.StartsWith('import ') -and $trim -notmatch 'BaseEntity' -and $trim -notmatch 'lombok' -and $trim -notmatch 'org\.apache\.commons\.lang3' -and $trim -notmatch 'CronUtils' -and $trim -notmatch 'StringUtils' -and $trim -notmatch 'UserConstants') {
            $imports.Add($trim)
        }
    }
    $imports.Add('import com.hk.common.core.web.domain.BaseDTO;')
    $imports.Add('import lombok.Getter;')
    $imports.Add('import lombok.Setter;')
    if ($entityRaw -match 'extends BaseEntity') {
        $imports.Add('import com.fasterxml.jackson.annotation.JsonFormat;')
        $imports.Add('import java.util.Date;')
    }
    $imports = $imports | Sort-Object -Unique

    $fields = Get-EntityFieldDecls -EntityPath $entityPath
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
    $lines.Add('@Getter')
    $lines.Add('@Setter')
    $lines.Add("public class $dtoName extends BaseDTO {")
    $lines.Add('    private static final long serialVersionUID = 1L;')
    $lines.Add('')

    if ($entityRaw -match 'extends BaseEntity') {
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

    foreach ($field in $fields) {
        $lines.Add('    ' + $field)
    }
    $lines.Add('}')

    [System.IO.File]::WriteAllText($dtoPath, (($lines -join "`r`n") + "`r`n"), [System.Text.UTF8Encoding]::new($false))
}