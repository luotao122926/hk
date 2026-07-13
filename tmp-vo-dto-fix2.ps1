$ErrorActionPreference = "Stop"

$workspace = 'C:\project\hk'
$baseVoPath = Join-Path $workspace 'hk-common\hk-common-core\src\main\java\com\hk\common\core\web\domain\BaseVO.java'
$baseVoLines = @(
    'package com.hk.common.core.web.domain;',
    '',
    'import java.io.Serializable;',
    'import java.util.Date;',
    '',
    'import com.fasterxml.jackson.annotation.JsonFormat;',
    '',
    '/**',
    ' * VO base class.',
    ' *',
    ' * @author hk',
    ' */',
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
    '',
    '    public String getCreateBy() {',
    '        return createBy;',
    '    }',
    '',
    '    public void setCreateBy(String createBy) {',
    '        this.createBy = createBy;',
    '    }',
    '',
    '    public Date getCreateTime() {',
    '        return createTime;',
    '    }',
    '',
    '    public void setCreateTime(Date createTime) {',
    '        this.createTime = createTime;',
    '    }',
    '',
    '    public String getUpdateBy() {',
    '        return updateBy;',
    '    }',
    '',
    '    public void setUpdateBy(String updateBy) {',
    '        this.updateBy = updateBy;',
    '    }',
    '',
    '    public Date getUpdateTime() {',
    '        return updateTime;',
    '    }',
    '',
    '    public void setUpdateTime(Date updateTime) {',
    '        this.updateTime = updateTime;',
    '    }',
    '',
    '    public String getRemark() {',
    '        return remark;',
    '    }',
    '',
    '    public void setRemark(String remark) {',
    '        this.remark = remark;',
    '    }',
    '}'
)
[System.IO.File]::WriteAllText($baseVoPath, ($baseVoLines -join "`r`n") + "`r`n", [System.Text.UTF8Encoding]::new($false))

$dtoTypeImports = @{
    'SysUserDTO.java' = @('import com.hk.system.api.domain.SysDept;','import com.hk.system.api.domain.SysRole;')
    'SysDeptDTO.java' = @('import com.hk.system.api.domain.SysDept;')
    'SysRoleDTO.java' = @('import java.util.Set;')
}

$dtoFiles = Get-ChildItem -Path @(
    (Join-Path $workspace 'hk-system\src\main\java\com\hk\system\domain\dto'),
    (Join-Path $workspace 'hk-job\src\main\java\com\hk\job\domain\dto'),
    (Join-Path $workspace 'hk-api\hk-api-system\src\main\java\com\hk\system\api\domain\dto')
) -Filter *.java -File

foreach ($file in $dtoFiles) {
    $lines = Get-Content -Path $file.FullName
    $filtered = New-Object System.Collections.Generic.List[string]
    foreach ($line in $lines) {
        $trim = $line.Trim()
        if ($trim -in @(
            'import lombok.Getter;','import lombok.Setter;',
            'import org.apache.commons.lang3.builder.ToStringBuilder;','import org.apache.commons.lang3.builder.ToStringStyle;',
            'import com.hk.common.core.constant.UserConstants;','import com.hk.common.core.utils.StringUtils;',
            'import com.hk.job.util.CronUtils;'
        )) {
            continue
        }
        $filtered.Add($line)
    }

    $name = $file.Name
    if ($dtoTypeImports.ContainsKey($name)) {
        $importInsert = 0
        for ($i = 0; $i -lt $filtered.Count; $i++) {
            if ($filtered[$i].StartsWith('import ')) {
                $importInsert = $i + 1
            }
        }
        foreach ($extra in $dtoTypeImports[$name]) {
            if (($filtered | Where-Object { $_ -eq $extra }).Count -eq 0) {
                $filtered.Insert($importInsert, $extra)
                $importInsert++
            }
        }
    }

    [System.IO.File]::WriteAllText($file.FullName, (($filtered -join "`r`n") + "`r`n"), [System.Text.UTF8Encoding]::new($false))
}