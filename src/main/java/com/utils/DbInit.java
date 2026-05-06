package com.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DbInit {
    public static void main(String[] args) {
        String url = "jdbc:mysql://127.0.0.1:3306/springbootq6l1n?useUnicode=true&characterEncoding=utf-8&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=GMT%2B8";
        String username = "root";
        String password = "123456";
        
        try {
            // 先创建数据库
            Connection conn = DriverManager.getConnection("jdbc:mysql://127.0.0.1:3306/?useUnicode=true&characterEncoding=utf-8&serverTimezone=GMT%2B8", username, password);
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS springbootq6l1n DEFAULT CHARACTER SET utf8");
            stmt.close();
            conn.close();
            
            // 连接到新创建的数据库
            conn = DriverManager.getConnection(url, username, password);
            stmt = conn.createStatement();
            
            // 创建表
            String[] createTables = {
                "CREATE TABLE IF NOT EXISTS `users` (" +
                "  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键'," +
                "  `username` varchar(100) NOT NULL COMMENT '用户名'," +
                "  `password` varchar(100) NOT NULL COMMENT '密码'," +
                "  `role` varchar(100) DEFAULT '管理员' COMMENT '角色'," +
                "  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '新增时间'," +
                "  PRIMARY KEY (`id`)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='用户表'",
                
                "CREATE TABLE IF NOT EXISTS `yonghu` (" +
                "  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键'," +
                "  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                "  `zhanghao` varchar(200) NOT NULL COMMENT '账号'," +
                "  `mima` varchar(200) NOT NULL COMMENT '密码'," +
                "  `nicheng` varchar(200) DEFAULT NULL COMMENT '昵称'," +
                "  `xingbie` varchar(200) DEFAULT NULL COMMENT '性别'," +
                "  `shouji` varchar(200) DEFAULT NULL COMMENT '手机'," +
                "  `touxiang` longtext COMMENT '头像'," +
                "  PRIMARY KEY (`id`)," +
                "  UNIQUE KEY `zhanghao` (`zhanghao`)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='用户'",
                
                "CREATE TABLE IF NOT EXISTS `tingchechang` (" +
                "  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键'," +
                "  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                "  `chechangbianhao` varchar(200) DEFAULT NULL COMMENT '车场编号'," +
                "  `chechangmingcheng` varchar(200) NOT NULL COMMENT '车场名称'," +
                "  `chechangleixing` varchar(200) NOT NULL COMMENT '车场类型'," +
                "  `tupian` longtext COMMENT '图片'," +
                "  `cheweixiangqing` longtext COMMENT '车位详情'," +
                "  `cheweishuliang` int(11) NOT NULL COMMENT '车位数量'," +
                "  `cheweizhuangtai` varchar(200) DEFAULT NULL COMMENT '车位状态'," +
                "  `xiaoshijiage` int(11) DEFAULT NULL COMMENT '小时价格'," +
                "  `baoyuejiage` int(11) DEFAULT NULL COMMENT '包月价格'," +
                "  `weizhi` varchar(200) DEFAULT NULL COMMENT '位置'," +
                "  `zixundianhua` varchar(200) DEFAULT NULL COMMENT '咨询电话'," +
                "  `beizhu` longtext COMMENT '备注'," +
                "  PRIMARY KEY (`id`)," +
                "  UNIQUE KEY `chechangbianhao` (`chechangbianhao`)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='停车场'",
                
                "CREATE TABLE IF NOT EXISTS `cheweiyuyue` (" +
                "  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键'," +
                "  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                "  `yuyuebianhao` varchar(200) DEFAULT NULL COMMENT '预约编号'," +
                "  `chechangbianhao` varchar(200) DEFAULT NULL COMMENT '车场编号'," +
                "  `chechangmingcheng` varchar(200) DEFAULT NULL COMMENT '车场名称'," +
                "  `tupian` longtext COMMENT '图片'," +
                "  `weizhi` varchar(200) DEFAULT NULL COMMENT '位置'," +
                "  `xiaoshijiage` int(11) DEFAULT NULL COMMENT '小时价格'," +
                "  `yuyueshijian` datetime NOT NULL COMMENT '预约时间'," +
                "  `yuyueshizhang` float DEFAULT NULL COMMENT '预约时长'," +
                "  `zongfeiyong` float DEFAULT NULL COMMENT '总费用'," +
                "  `zhanghao` varchar(200) DEFAULT NULL COMMENT '账号'," +
                "  `nicheng` varchar(200) DEFAULT NULL COMMENT '昵称'," +
                "  `chepaihao` varchar(200) NOT NULL COMMENT '车牌号'," +
                "  `ispay` varchar(200) DEFAULT '未支付' COMMENT '是否支付'," +
                "  PRIMARY KEY (`id`)," +
                "  UNIQUE KEY `yuyuebianhao` (`yuyuebianhao`)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='车位预约'",
                
                "CREATE TABLE IF NOT EXISTS `tingchegonggao` (" +
                "  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键'," +
                "  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                "  `biaoti` varchar(200) NOT NULL COMMENT '标题'," +
                "  `gonggaoneirong` longtext COMMENT '公告内容'," +
                "  `fengmian` longtext COMMENT '封面'," +
                "  `faburen` varchar(200) DEFAULT NULL COMMENT '发布人'," +
                "  `fabushijian` datetime DEFAULT NULL COMMENT '发布时间'," +
                "  PRIMARY KEY (`id`)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='停车公告'",
                
                "CREATE TABLE IF NOT EXISTS `pingjia` (" +
                "  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键'," +
                "  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                "  `chechangbianhao` varchar(200) DEFAULT NULL COMMENT '车场编号'," +
                "  `chechangmingcheng` varchar(200) DEFAULT NULL COMMENT '车场名称'," +
                "  `zhanghao` varchar(200) DEFAULT NULL COMMENT '账号'," +
                "  `pingfen` int(11) DEFAULT NULL COMMENT '评分'," +
                "  `pingjianeirong` longtext COMMENT '评价内容'," +
                "  `pingjiashijian` datetime DEFAULT NULL COMMENT '评价时间'," +
                "  PRIMARY KEY (`id`)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='评价'",
                
                "CREATE TABLE IF NOT EXISTS `token` (" +
                "  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键'," +
                "  `userid` bigint(20) NOT NULL COMMENT '用户id'," +
                "  `username` varchar(100) NOT NULL COMMENT '用户名'," +
                "  `tablename` varchar(100) DEFAULT NULL COMMENT '表名'," +
                "  `role` varchar(100) DEFAULT NULL COMMENT '角色'," +
                "  `token` varchar(200) NOT NULL COMMENT '密码'," +
                "  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '新增时间'," +
                "  `expiratedtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '过期时间'," +
                "  PRIMARY KEY (`id`)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='token表'"
            };
            
            for (String sql : createTables) {
                try {
                    stmt.executeUpdate(sql);
                } catch (SQLException e) {
                    // 表可能已存在，忽略错误
                }
            }
            
            // 插入默认管理员
            try {
                stmt.executeUpdate("INSERT IGNORE INTO `users` VALUES (1,'admin','admin','管理员','2024-03-27 09:06:59')");
            } catch (SQLException e) {
                // 管理员可能已存在，忽略错误
            }
            
            stmt.close();
            conn.close();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
