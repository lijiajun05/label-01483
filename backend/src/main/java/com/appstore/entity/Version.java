package com.appstore.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("version")
public class Version {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long appId;

    private String versionNumber;

    private LocalDate releaseDate;

    private String fileSize;

    private String md5;

    private String changelog;

    private String filePath;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
