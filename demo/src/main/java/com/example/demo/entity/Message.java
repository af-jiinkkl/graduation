package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 消息表
 */
@TableName("message")
public class Message implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    /**
     * 消息标题
     */
    private String title;
    
    /**
     * 消息内容
     */
    private String content;
    
    /**
     * 消息类型
     */
    private String messageType;
    
    /**
     * 发送者id
     */
    @TableField("from_user_id")
    private Integer fromUserId;
    
    /**
     * 接收者id
     */
    @TableField("to_user_id")
    private Integer toUserId;
    
    /**
     * 读取状态 0-未读 1-已读
     */
    @TableField("send_status")
    private Integer readStatus;
    
    /**
     * 发送状态
     */
    @TableField(exist = false)
    private Integer sendStatus;
    
    /**
     * 失败原因
     */
    @TableField(exist = false)
    private String failureReason;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @TableField(exist = false)
    private LocalDateTime updateTime;
    
    /**
     * 关联业务ID
     */
    private Integer relatedId;
    
    // Getters and Setters
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public String getMessageType() {
        return messageType;
    }
    
    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }
    
    public Integer getFromUserId() {
        return fromUserId;
    }
    
    public void setFromUserId(Integer fromUserId) {
        this.fromUserId = fromUserId;
    }
    
    public Integer getToUserId() {
        return toUserId;
    }
    
    public void setToUserId(Integer toUserId) {
        this.toUserId = toUserId;
    }
    
    public Integer getReadStatus() {
        return readStatus;
    }
    
    public void setReadStatus(Integer readStatus) {
        this.readStatus = readStatus;
    }
    
    public Integer getSendStatus() {
        return sendStatus;
    }
    
    public void setSendStatus(Integer sendStatus) {
        this.sendStatus = sendStatus;
    }
    
    public String getFailureReason() {
        return failureReason;
    }
    
    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getRelatedId() {
        return relatedId;
    }

    public void setRelatedId(Integer relatedId) {
        this.relatedId = relatedId;
    }
}
