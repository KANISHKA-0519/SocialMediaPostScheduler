package com.schedulerapp;


import java.time.LocalDateTime;


public class Post {
    private final int id;
    private String content;
    private LocalDateTime scheduledTime;
    private String platform;


    public Post(int id, String content, LocalDateTime scheduledTime, String platform) {
        this.id = id;
        this.content = content;
        this.scheduledTime = scheduledTime;
        this.platform = platform;
    }


    public int getId() { return id; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDateTime getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(LocalDateTime scheduledTime) { this.scheduledTime = scheduledTime; }
    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }
}