package com.appstore.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("download_record")
public class DownloadRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long versionId;

    private Long userId;

    private String ipAddress;

    private Integer status; // 0-失败 1-成功

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime downloadTime;

    // 非数据库字段，用于返回给前端
    @TableField(exist = false)
    private Version version;

    @TableField(exist = false)
    private String appName;

    @TableField(exist = false)
    private String appIcon;
}
