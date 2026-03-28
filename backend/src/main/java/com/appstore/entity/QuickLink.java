package com.appstore.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("quick_link")
public class QuickLink {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long appId;

    private String linkType;

    private String title;

    private String url;

    private String icon;

    private Integer sortOrder;
}
