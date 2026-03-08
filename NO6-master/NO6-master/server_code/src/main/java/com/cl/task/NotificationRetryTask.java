package com.cl.task;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.TongzhisongjiluEntity;
import com.cl.service.TongzhisongjiluService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * 通知重试定时任务
 */
@Component
@EnableScheduling
public class NotificationRetryTask {

    @Autowired
    private TongzhisongjiluService tongzhisongjiluService;

    /**
     * 每5分钟执行一次，重试发送失败的通知
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void retryFailedNotifications() {
        System.out.println("[定时任务] 开始执行通知重试任务 - " + new Date());
        
        try {
            // 查询发送失败且未超过最大重试次数的通知
            EntityWrapper<TongzhisongjiluEntity> wrapper = new EntityWrapper<>();
            wrapper.eq("songzhuangtai", "2"); // 发送失败状态
            wrapper.andNew("shibaicishu < maxshibaicishu"); // 未超过最大重试次数
            
            List<TongzhisongjiluEntity> failedList = tongzhisongjiluService.selectList(wrapper);
            
            System.out.println("[定时任务] 找到 " + failedList.size() + " 条需要重试的通知");
            
            for (TongzhisongjiluEntity record : failedList) {
                retrySendNotification(record);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        System.out.println("[定时任务] 通知重试任务执行完成 - " + new Date());
    }
    
    /**
     * 重试发送单个通知
     */
    private void retrySendNotification(TongzhisongjiluEntity record) {
        try {
            System.out.println("[重试] 正在重试发送通知: ID=" + record.getId() + ", 类型=" + record.getTongzhileixing());
            
            // 这里是发送通知的逻辑（短信、邮件等）
            // 模拟发送过程
            
            // 模拟发送成功概率：70%
            boolean sendSuccess = Math.random() > 0.3; 
            
            if(sendSuccess) {
                record.setSongzhuangtai("1"); // 发送成功
                record.setZuihousongshijian(new Date());
                record.setBeizhu(record.getBeizhu() + " [重试成功]");
                System.out.println("[重试] 通知发送成功: ID=" + record.getId());
            } else {
                record.setShibaicishu(record.getShibaicishu() + 1);
                record.setShibaiyuanyin("重试发送失败");
                record.setZuihousongshijian(new Date());
                
                // 如果达到最大重试次数，标记为最终失败
                if(record.getShibaicishu() >= record.getMaxshibaicishu()) {
                    record.setBeizhu(record.getBeizhu() + " [已达最大重试次数]");
                    System.out.println("[重试] 通知已达最大重试次数: ID=" + record.getId());
                } else {
                    System.out.println("[重试] 通知发送失败，将继续重试: ID=" + record.getId());
                }
            }
            
            tongzhisongjiluService.updateById(record);
            
        } catch (Exception e) {
            record.setShibaicishu(record.getShibaicishu() + 1);
            record.setShibaiyuanyin(e.getMessage());
            record.setZuihousongshijian(new Date());
            
            if(record.getShibaicishu() >= record.getMaxshibaicishu()) {
                record.setBeizhu(record.getBeizhu() + " [已达最大重试次数]");
            }
            
            try {
                tongzhisongjiluService.updateById(record);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        }
    }
}