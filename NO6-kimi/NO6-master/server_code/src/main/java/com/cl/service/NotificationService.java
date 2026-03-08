package com.cl.service;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.entity.YishengEntity;
import com.cl.entity.YonghuEntity;

import java.util.Date;
import java.util.List;

/**
 * 通知服务接口
 * 负责处理就诊通知的发送、重试、状态跟踪等功能
 */
public interface NotificationService {
    
    /**
     * 预约成功后立即发送所有后续提醒
     * @param yuyue 预约信息
     * @return 是否成功创建通知记录
     */
    boolean createNotificationsForAppointment(YishengyuyueEntity yuyue);
    
    /**
     * 发送单个通知
     * @param tongzhi 通知实体
     * @return 发送结果
     */
    boolean sendNotification(JiuzhentongzhiEntity tongzhi);
    
    /**
     * 批量发送待发送的通知
     */
    void batchSendPendingNotifications();
    
    /**
     * 重试发送失败的通知
     */
    void retryFailedNotifications();
    
    /**
     * 获取待发送的通知列表
     * @return 通知列表
     */
    List<JiuzhentongzhiEntity> getPendingNotifications();
    
    /**
     * 获取发送失败的通知列表
     * @return 通知列表
     */
    List<JiuzhentongzhiEntity> getFailedNotifications();
    
    /**
     * 更新通知状态
     * @param tongzhiId 通知ID
     * @param status 状态
     * @param failReason 失败原因
     * @return 是否成功
     */
    boolean updateNotificationStatus(Long tongzhiId, Integer status, String failReason);
    
    /**
     * 手动重试发送通知（供管理员使用）
     * @param tongzhiId 通知ID
     * @return 发送结果
     */
    boolean manualRetryNotification(Long tongzhiId);
    
    /**
     * 获取通知统计信息
     * @return 统计数据
     */
    java.util.Map<String, Object> getNotificationStatistics();
}