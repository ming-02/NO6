package com.cl.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.entity.YishengEntity;
import com.cl.entity.YonghuEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.NotificationService;
import com.cl.service.YishengService;
import com.cl.service.YonghuService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 通知服务实现类
 * 负责处理就诊通知的发送、重试、状态跟踪等功能
 */
@Service("notificationService")
public class NotificationServiceImpl implements NotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationServiceImpl.class);
    
    // 通知状态常量
    public static final int STATUS_PENDING = 0;      // 待发送
    public static final int STATUS_SUCCESS = 1;      // 发送成功
    public static final int STATUS_FAILED = 2;       // 发送失败
    
    // 通知类型常量
    public static final int TYPE_APPOINTMENT_SUCCESS = 1;   // 预约成功通知
    public static final int TYPE_REMIND_24H = 2;            // 就诊前24小时提醒
    public static final int TYPE_REMIND_1H = 3;             // 就诊前1小时提醒
    public static final int TYPE_APPOINTMENT_START = 4;     // 就诊开始提醒
    
    // 最大重试次数
    private static final int MAX_RETRY_COUNT = 3;
    
    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;
    
    @Autowired
    private YishengService yishengService;
    
    @Autowired
    private YonghuService yonghuService;
    
    /**
     * 预约成功后立即创建所有后续提醒通知
     * 用户预约成功后，系统立即生成所有需要的通知记录
     */
    @Override
    @Transactional
    public boolean createNotificationsForAppointment(YishengyuyueEntity yuyue) {
        try {
            if (yuyue == null || yuyue.getYuyueshijian() == null) {
                logger.error("预约信息为空或预约时间为空，无法创建通知");
                return false;
            }
            
            Date yuyueTime = yuyue.getYuyueshijian();
            Date now = new Date();
            
            // 1. 创建预约成功通知（立即发送）
            createNotificationRecord(yuyue, TYPE_APPOINTMENT_SUCCESS, now, "预约成功通知");
            
            // 2. 创建就诊前24小时提醒
            Date remind24hTime = new Date(yuyueTime.getTime() - 24 * 60 * 60 * 1000);
            if (remind24hTime.after(now)) {
                createNotificationRecord(yuyue, TYPE_REMIND_24H, remind24hTime, "就诊前24小时提醒");
            }
            
            // 3. 创建就诊前1小时提醒
            Date remind1hTime = new Date(yuyueTime.getTime() - 60 * 60 * 1000);
            if (remind1hTime.after(now)) {
                createNotificationRecord(yuyue, TYPE_REMIND_1H, remind1hTime, "就诊前1小时提醒");
            }
            
            // 4. 创建就诊开始提醒
            createNotificationRecord(yuyue, TYPE_APPOINTMENT_START, yuyueTime, "就诊开始提醒");
            
            logger.info("成功为预约ID:{}创建所有通知记录", yuyue.getId());
            return true;
            
        } catch (Exception e) {
            logger.error("创建通知记录失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 创建单条通知记录
     */
    private void createNotificationRecord(YishengyuyueEntity yuyue, int type, Date notifyTime, String remark) {
        JiuzhentongzhiEntity tongzhi = new JiuzhentongzhiEntity();
        tongzhi.setTongzhibianhao(generateNotifyNo());
        tongzhi.setYishengzhanghao(yuyue.getYishengzhanghao());
        tongzhi.setDianhua(yuyue.getDianhua());
        tongzhi.setJiuzhenshijian(yuyue.getYuyueshijian());
        tongzhi.setTongzhishijian(notifyTime);
        tongzhi.setZhanghao(yuyue.getZhanghao());
        tongzhi.setShouji(yuyue.getShouji());
        tongzhi.setTongzhibeizhu(remark);
        tongzhi.setTongzhizhuangtai(STATUS_PENDING);  // 待发送
        tongzhi.setFasongcishu(0);
        tongzhi.setTongzhileixing(type);
        tongzhi.setGuanlianyuyueid(yuyue.getId());
        tongzhi.setAddtime(new Date());
        
        jiuzhentongzhiService.insert(tongzhi);
        
        // 如果是预约成功通知，立即发送
        if (type == TYPE_APPOINTMENT_SUCCESS) {
            sendNotification(tongzhi);
        }
    }
    
    /**
     * 生成通知编号
     */
    private String generateNotifyNo() {
        return "TZ" + System.currentTimeMillis();
    }
    
    /**
     * 发送单个通知
     * 包含实际的发送逻辑和状态更新
     */
    @Override
    @Async
    public boolean sendNotification(JiuzhentongzhiEntity tongzhi) {
        if (tongzhi == null) {
            return false;
        }
        
        try {
            logger.info("开始发送通知[ID:{}], 类型:{}, 接收人:{}", 
                tongzhi.getId(), tongzhi.getTongzhileixing(), tongzhi.getZhanghao());
            
            // 模拟发送通知（实际项目中这里可以调用短信接口、推送服务等）
            boolean sendResult = doSendNotification(tongzhi);
            
            // 更新通知状态
            tongzhi.setFasongcishu(tongzhi.getFasongcishu() + 1);
            tongzhi.setZuihoufasongshijian(new Date());
            
            if (sendResult) {
                tongzhi.setTongzhizhuangtai(STATUS_SUCCESS);
                tongzhi.setShibaiyuanyin(null);
                logger.info("通知发送成功[ID:{}]", tongzhi.getId());
            } else {
                tongzhi.setTongzhizhuangtai(STATUS_FAILED);
                tongzhi.setShibaiyuanyin("发送失败，未知错误");
                logger.error("通知发送失败[ID:{}]", tongzhi.getId());
            }
            
            jiuzhentongzhiService.updateById(tongzhi);
            return sendResult;
            
        } catch (Exception e) {
            logger.error("发送通知时发生异常[ID:{}]: {}", tongzhi.getId(), e.getMessage(), e);
            
            // 更新失败状态
            tongzhi.setTongzhizhuangtai(STATUS_FAILED);
            tongzhi.setShibaiyuanyin(e.getMessage());
            tongzhi.setFasongcishu(tongzhi.getFasongcishu() + 1);
            tongzhi.setZuihoufasongshijian(new Date());
            jiuzhentongzhiService.updateById(tongzhi);
            
            return false;
        }
    }
    
    /**
     * 实际发送通知的方法
     * 这里可以集成短信网关、推送服务等
     */
    private boolean doSendNotification(JiuzhentongzhiEntity tongzhi) {
        try {
            // 获取通知类型描述
            String typeDesc = getNotificationTypeDesc(tongzhi.getTongzhileixing());
            
            // 构建通知内容
            String content = buildNotificationContent(tongzhi, typeDesc);
            
            // TODO: 实际项目中这里调用短信接口或推送服务
            // 例如：SMSUtil.send(tongzhi.getShouji(), content);
            // 或者：PushService.push(tongzhi.getZhanghao(), content);
            
            logger.info("通知内容: {}", content);
            
            // 模拟发送成功（实际项目中根据接口返回结果判断）
            return true;
            
        } catch (Exception e) {
            logger.error("构建或发送通知内容失败: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * 获取通知类型描述
     */
    private String getNotificationTypeDesc(Integer type) {
        if (type == null) return "未知通知";
        switch (type) {
            case TYPE_APPOINTMENT_SUCCESS: return "预约成功";
            case TYPE_REMIND_24H: return "24小时提醒";
            case TYPE_REMIND_1H: return "1小时提醒";
            case TYPE_APPOINTMENT_START: return "就诊开始";
            default: return "未知通知";
        }
    }
    
    /**
     * 构建通知内容
     */
    private String buildNotificationContent(JiuzhentongzhiEntity tongzhi, String typeDesc) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        StringBuilder sb = new StringBuilder();
        sb.append("【医院预约系统】").append(typeDesc).append("\n");
        sb.append("医生账号：").append(tongzhi.getYishengzhanghao()).append("\n");
        sb.append("就诊时间：").append(sdf.format(tongzhi.getJiuzhenshijian())).append("\n");
        sb.append("联系方式：").append(tongzhi.getShouji()).append("\n");
        if (tongzhi.getTongzhibeizhu() != null) {
            sb.append("备注：").append(tongzhi.getTongzhibeizhu());
        }
        return sb.toString();
    }
    
    /**
     * 定时任务：批量发送待发送的通知
     * 每分钟执行一次
     */
    @Override
    @Scheduled(cron = "0 * * * * ?")
    public void batchSendPendingNotifications() {
        try {
            List<JiuzhentongzhiEntity> pendingList = getPendingNotifications();
            
            if (pendingList != null && !pendingList.isEmpty()) {
                logger.info("发现{}条待发送通知", pendingList.size());
                
                for (JiuzhentongzhiEntity tongzhi : pendingList) {
                    // 检查是否到达发送时间
                    if (tongzhi.getTongzhishijian() != null && 
                        tongzhi.getTongzhishijian().before(new Date())) {
                        sendNotification(tongzhi);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("批量发送通知时发生异常: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 定时任务：重试发送失败的通知
     * 每5分钟执行一次
     */
    @Override
    @Scheduled(cron = "0 */5 * * * ?")
    public void retryFailedNotifications() {
        try {
            List<JiuzhentongzhiEntity> failedList = getFailedNotifications();
            
            if (failedList != null && !failedList.isEmpty()) {
                logger.info("发现{}条失败通知需要重试", failedList.size());
                
                for (JiuzhentongzhiEntity tongzhi : failedList) {
                    // 检查重试次数
                    if (tongzhi.getFasongcishu() < MAX_RETRY_COUNT) {
                        sendNotification(tongzhi);
                    } else {
                        logger.warn("通知[ID:{}]已达到最大重试次数，不再重试", tongzhi.getId());
                    }
                }
            }
        } catch (Exception e) {
            logger.error("重试发送通知时发生异常: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 获取待发送的通知列表
     */
    @Override
    public List<JiuzhentongzhiEntity> getPendingNotifications() {
        EntityWrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("tongzhizhuangtai", STATUS_PENDING);
        wrapper.orderBy("tongzhishijian", true);
        return jiuzhentongzhiService.selectList(wrapper);
    }
    
    /**
     * 获取发送失败的通知列表
     */
    @Override
    public List<JiuzhentongzhiEntity> getFailedNotifications() {
        EntityWrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("tongzhizhuangtai", STATUS_FAILED);
        wrapper.lt("fasongcishu", MAX_RETRY_COUNT);  // 未达到最大重试次数
        wrapper.orderBy("zuihoufasongshijian", true);
        return jiuzhentongzhiService.selectList(wrapper);
    }
    
    /**
     * 更新通知状态
     */
    @Override
    public boolean updateNotificationStatus(Long tongzhiId, Integer status, String failReason) {
        try {
            JiuzhentongzhiEntity tongzhi = jiuzhentongzhiService.selectById(tongzhiId);
            if (tongzhi == null) {
                return false;
            }
            
            tongzhi.setTongzhizhuangtai(status);
            if (failReason != null) {
                tongzhi.setShibaiyuanyin(failReason);
            }
            tongzhi.setZuihoufasongshijian(new Date());
            
            return jiuzhentongzhiService.updateById(tongzhi);
        } catch (Exception e) {
            logger.error("更新通知状态失败: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * 手动重试发送通知（供管理员使用）
     */
    @Override
    public boolean manualRetryNotification(Long tongzhiId) {
        try {
            JiuzhentongzhiEntity tongzhi = jiuzhentongzhiService.selectById(tongzhiId);
            if (tongzhi == null) {
                logger.error("通知记录不存在[ID:{}]", tongzhiId);
                return false;
            }
            
            // 重置状态为待发送
            tongzhi.setTongzhizhuangtai(STATUS_PENDING);
            tongzhi.setShibaiyuanyin(null);
            jiuzhentongzhiService.updateById(tongzhi);
            
            // 立即发送
            return sendNotification(tongzhi);
            
        } catch (Exception e) {
            logger.error("手动重试通知失败[ID:{}]: {}", tongzhiId, e.getMessage());
            return false;
        }
    }
    
    /**
     * 获取通知统计信息
     */
    @Override
    public Map<String, Object> getNotificationStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            // 待发送数量
            int pendingCount = jiuzhentongzhiService.selectCount(
                new EntityWrapper<JiuzhentongzhiEntity>().eq("tongzhizhuangtai", STATUS_PENDING));
            stats.put("pendingCount", pendingCount);
            
            // 发送成功数量
            int successCount = jiuzhentongzhiService.selectCount(
                new EntityWrapper<JiuzhentongzhiEntity>().eq("tongzhizhuangtai", STATUS_SUCCESS));
            stats.put("successCount", successCount);
            
            // 发送失败数量
            int failedCount = jiuzhentongzhiService.selectCount(
                new EntityWrapper<JiuzhentongzhiEntity>().eq("tongzhizhuangtai", STATUS_FAILED));
            stats.put("failedCount", failedCount);
            
            // 总数量
            int totalCount = jiuzhentongzhiService.selectCount(new EntityWrapper<JiuzhentongzhiEntity>());
            stats.put("totalCount", totalCount);
            
            // 成功率
            if (totalCount > 0) {
                double successRate = (double) successCount / totalCount * 100;
                stats.put("successRate", String.format("%.2f%%", successRate));
            } else {
                stats.put("successRate", "0.00%");
            }
            
        } catch (Exception e) {
            logger.error("获取通知统计信息失败: {}", e.getMessage());
        }
        
        return stats;
    }
}