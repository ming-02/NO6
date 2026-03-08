-- ----------------------------
-- Table structure for tongzhisongjilu
-- ----------------------------
DROP TABLE IF EXISTS `tongzhisongjilu`;
CREATE TABLE `tongzhisongjilu`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `tongzhibianhao` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '通知编号',
  `tongzhiid` bigint(20) NULL DEFAULT NULL COMMENT '通知id',
  `zhanghao` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '账号',
  `shouji` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '手机',
  `tongzhileixing` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '通知类型(1:预约成功, 2:就诊前一天, 3:就诊前一小时)',
  `songzhuangtai` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '发送状态(0:待发送, 1:发送成功, 2:发送失败)',
  `shibaicishu` int(11) NULL DEFAULT 0 COMMENT '失败次数',
  `maxshibaicishu` int(11) NULL DEFAULT 3 COMMENT '最大重试次数',
  `zuihousongshijian` datetime(0) NULL DEFAULT NULL COMMENT '最后发送时间',
  `shibaiyuanyin` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '失败原因',
  `beizhu` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '通知发送记录' ROW_FORMAT = Dynamic;