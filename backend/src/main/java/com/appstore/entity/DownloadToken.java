package com.appstore.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DownloadToken {
    private Long versionId;
    private Long userId;
    private String token;
    private LocalDateTime expireTime;
    private boolean used;
}
