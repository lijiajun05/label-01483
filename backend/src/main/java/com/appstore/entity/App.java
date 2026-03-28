package com.appstore.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("app")
public class App {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String icon;

    private String description;

    private String category;

    private String developer;

    private String systemRequirements;

    private String screenshots;

    private Integer downloads;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String latestVersion;

    @TableField(exist = false)
    private List<QuickLink> quickLinks;

    @TableField(exist = false)
    private List<Version> versions;
}
