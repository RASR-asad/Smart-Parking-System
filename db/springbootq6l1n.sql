/*
Navicat MySQL Data Transfer

Source Server         : Flowers
Source Server Version : 50605
Source Host           : localhost:3306
Source Database       : springbootq6l1n

Target Server Type    : MYSQL
Target Server Version : 50605
File Encoding         : 65001

Date: 2026-05-04 13:53:53
*/

SET FOREIGN_KEY_CHECKS=0;

-- ----------------------------
-- Table structure for cheweiyuyue
-- ----------------------------
DROP TABLE IF EXISTS `cheweiyuyue`;
CREATE TABLE `cheweiyuyue` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `yuyuebianhao` varchar(200) DEFAULT NULL COMMENT '预约编号',
  `chechangbianhao` varchar(200) DEFAULT NULL COMMENT '车场编号',
  `chechangmingcheng` varchar(200) DEFAULT NULL COMMENT '车场名称',
  `tupian` longtext COMMENT '图片',
  `weizhi` varchar(200) DEFAULT NULL COMMENT '位置',
  `xiaoshijiage` int(11) DEFAULT NULL COMMENT '小时价格',
  `yuyueshijian` datetime NOT NULL COMMENT '预约时间',
  `yuyueshizhang` float DEFAULT NULL COMMENT '预约时长',
  `zongfeiyong` float DEFAULT NULL COMMENT '总费用',
  `zhanghao` varchar(200) DEFAULT NULL COMMENT '账号',
  `nicheng` varchar(200) DEFAULT NULL COMMENT '昵称',
  `chepaihao` varchar(200) NOT NULL COMMENT '车牌号',
  `lianxidianhua` varchar(200) DEFAULT NULL COMMENT '????',
  `ispay` varchar(200) DEFAULT '未支付' COMMENT '是否支付',
  `jiluleixing` varchar(200) DEFAULT '??' COMMENT '???????/?????',
  `yuyuezhuangtai` varchar(200) DEFAULT '??' COMMENT '???????/????',
  PRIMARY KEY (`id`),
  UNIQUE KEY `yuyuebianhao` (`yuyuebianhao`)
) ENGINE=InnoDB AUTO_INCREMENT=1776990047808 DEFAULT CHARSET=utf8 COMMENT='车位预约';

-- ----------------------------
-- Records of cheweiyuyue
-- ----------------------------
INSERT INTO `cheweiyuyue` VALUES ('1776988283719', '2026-04-24 07:51:22', null, '28', '车场名称8', null, '位置8', '8', '2026-04-24 07:51:00', '4', '32', '11', '张三', '豫B12134', null, '未支付', '??', '正常');
INSERT INTO `cheweiyuyue` VALUES ('1776989885351', '2026-04-24 08:18:04', null, '28', '车场名称8', null, '位置8', '8', '2026-04-24 08:17:00', '2', '16', '123456', '六子', '豫A12314', null, '未支付', '??', '正常');
INSERT INTO `cheweiyuyue` VALUES ('1776990047807', '2026-04-24 08:20:47', '1776990047157', '21', '车场名称1', 'upload/tingchechang_tupian1.jpg,upload/tingchechang_tupian2.jpg,upload/tingchechang_tupian3.jpg', '位置1', '1', '2026-04-24 08:20:47', '5.3', '5.3', 'admin_sim', '临时用户', '豫A11111', null, '已支付', '??', '已出场');

-- ----------------------------
-- Table structure for pingjia
-- ----------------------------
DROP TABLE IF EXISTS `pingjia`;
CREATE TABLE `pingjia` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `chechangid` bigint(20) NOT NULL COMMENT '停车场ID',
  `zhanghao` varchar(200) NOT NULL COMMENT '用户账号',
  `nicheng` varchar(200) DEFAULT NULL COMMENT '用户昵称',
  `pingfen` int(11) NOT NULL COMMENT '评分',
  `neirong` longtext COMMENT '评价内容',
  `pingjiashijian` datetime DEFAULT NULL COMMENT '评价时间',
  PRIMARY KEY (`id`),
  KEY `chechangid` (`chechangid`),
  KEY `zhanghao` (`zhanghao`)
) ENGINE=InnoDB AUTO_INCREMENT=1776988255354 DEFAULT CHARSET=utf8 COMMENT='停车场评价';

-- ----------------------------
-- Records of pingjia
-- ----------------------------
INSERT INTO `pingjia` VALUES ('1776988190422', '2026-04-24 07:49:49', '28', '11', '张三', '5', '位置很好 很推荐 需要停车的朋友可以前来', '2026-04-24 07:49:50');
INSERT INTO `pingjia` VALUES ('1776988222852', '2026-04-24 07:50:22', '21', '11', '张三', '5', '这里还行 需要停车的朋友也可以考虑一下', '2026-04-24 07:50:23');
INSERT INTO `pingjia` VALUES ('1776988255353', '2026-04-24 07:50:54', '1676635700737', '11', '张三', '5', '位置一般 如果附近还有其他停车位 可以不优先考虑这个', '2026-04-24 07:50:55');

-- ----------------------------
-- Table structure for tingchechang
-- ----------------------------
DROP TABLE IF EXISTS `tingchechang`;
CREATE TABLE `tingchechang` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `chechangbianhao` varchar(200) DEFAULT NULL COMMENT '车场编号',
  `chechangmingcheng` varchar(200) NOT NULL COMMENT '车场名称',
  `chechangleixing` varchar(200) NOT NULL COMMENT '车场类型',
  `tupian` longtext COMMENT '图片',
  `cheweixiangqing` longtext COMMENT '车位详情',
  `cheweishuliang` int(11) NOT NULL COMMENT '车位数量',
  `cheweizhuangtai` varchar(200) DEFAULT NULL COMMENT '车位状态',
  `xiaoshijiage` int(11) DEFAULT NULL COMMENT '小时价格',
  `baoyuejiage` int(11) DEFAULT NULL COMMENT '包月价格',
  `weizhi` varchar(200) DEFAULT NULL COMMENT '位置',
  `zixundianhua` varchar(200) DEFAULT NULL COMMENT '咨询电话',
  `beizhu` longtext COMMENT '备注',
  `kongcheweishu` int(11) DEFAULT NULL COMMENT '????',
  `is_hot` int(11) DEFAULT '0' COMMENT '????',
  PRIMARY KEY (`id`),
  UNIQUE KEY `chechangbianhao` (`chechangbianhao`)
) ENGINE=InnoDB AUTO_INCREMENT=1776950965462 DEFAULT CHARSET=utf8 COMMENT='停车场';

-- ----------------------------
-- Records of tingchechang
-- ----------------------------
INSERT INTO `tingchechang` VALUES ('21', '2024-03-27 17:06:59', '1111111111', '车场名称1', '地上', 'upload/tingchechang_tupian1.jpg,upload/tingchechang_tupian2.jpg,upload/tingchechang_tupian3.jpg', '车位详情1', '50', '可用', '1', '1', '位置1', '13823888881', '备注1', '50', '0');
INSERT INTO `tingchechang` VALUES ('22', '2024-03-27 17:06:59', '2222222222', '车场名称2', '地上', 'upload/tingchechang_tupian2.jpg,upload/tingchechang_tupian3.jpg,upload/tingchechang_tupian4.jpg', '车位详情2', '50', '可用', '2', '2', '位置2', '13823888882', '备注2', '50', '0');
INSERT INTO `tingchechang` VALUES ('23', '2024-03-27 17:06:59', '3333333333', '车场名称3', '地上', 'upload/tingchechang_tupian3.jpg,upload/tingchechang_tupian4.jpg,upload/tingchechang_tupian5.jpg', '车位详情3', '50', '可用', '3', '3', '位置3', '13823888883', '备注3', '50', '0');
INSERT INTO `tingchechang` VALUES ('24', '2024-03-27 17:06:59', '4444444444', '车场名称4', '地上', 'upload/tingchechang_tupian4.jpg,upload/tingchechang_tupian5.jpg,upload/tingchechang_tupian6.jpg', '车位详情4', '50', '可用', '4', '4', '位置4', '13823888884', '备注4', '50', '0');
INSERT INTO `tingchechang` VALUES ('25', '2024-03-27 17:06:59', '5555555555', '车场名称5', '地上', 'upload/tingchechang_tupian5.jpg,upload/tingchechang_tupian6.jpg,upload/tingchechang_tupian7.jpg', '车位详情5', '50', '可用', '5', '5', '位置5', '13823888885', '备注5', '50', '0');
INSERT INTO `tingchechang` VALUES ('26', '2024-03-27 17:06:59', '6666666666', '车场名称6', '地上', 'upload/tingchechang_tupian6.jpg,upload/tingchechang_tupian7.jpg,upload/tingchechang_tupian8.jpg', '车位详情6', '50', '可用', '6', '6', '位置6', '13823888886', '备注6', '50', '0');
INSERT INTO `tingchechang` VALUES ('27', '2024-03-27 17:06:59', '7777777777', '车场名称7', '地上', 'upload/tingchechang_tupian7.jpg,upload/tingchechang_tupian8.jpg,upload/tingchechang_tupian9.jpg', '车位详情7', '50', '可用', '7', '7', '位置7', '13823888887', '备注7', '50', '1');
INSERT INTO `tingchechang` VALUES ('28', '2024-03-27 17:06:59', '8888888888', '车场名称8', '地上', 'upload/tingchechang_tupian8.jpg,upload/tingchechang_tupian9.jpg,upload/tingchechang_tupian10.jpg', '车位详情8', '50', '可用', '8', '8', '位置8', '13823888888', '备注8', '48', '1');
INSERT INTO `tingchechang` VALUES ('1676635700737', '2024-03-27 20:08:19', '1676635630597', '大明', '地上', 'upload/1676635649013.webp', '<p>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span>输入<span style=\"color: rgb(102, 102, 102);\">车位详情</span></p>', '50', '可用', '5', '300', '输入位置', '13823822222', '', '50', '1');
INSERT INTO `tingchechang` VALUES ('1776950965461', '2026-04-23 21:29:24', '1776950843715', '车场名称9', '地下', 'upload/1776950962654.jpg', '', '50', '可用', '5', '3', '位置10', '19876454677', '', '50', '0');

-- ----------------------------
-- Table structure for tingchegonggao
-- ----------------------------
DROP TABLE IF EXISTS `tingchegonggao`;
CREATE TABLE `tingchegonggao` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `biaoti` varchar(200) NOT NULL COMMENT '标题',
  `gonggaoneirong` longtext COMMENT '公告内容',
  `fengmian` longtext COMMENT '封面',
  `faburen` varchar(200) DEFAULT NULL COMMENT '发布人',
  `fabushijian` datetime DEFAULT NULL COMMENT '发布时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1776990019181 DEFAULT CHARSET=utf8 COMMENT='停车公告';

-- ----------------------------
-- Records of tingchegonggao
-- ----------------------------
INSERT INTO `tingchegonggao` VALUES ('31', '2024-03-27 17:06:59', '停车场维护保养通知', '尊敬的车主：\n\n本停车场将于2026年3月4日-8日进行维护保养，维护期间部分车位将暂时关闭。\n\n维护内容：地面划线、照明检修、排水清理、监控升级。\n\n请提前做好停车安排，给您带来不便敬请谅解！\n\n停车场管理处', 'upload/tingchegonggao_fengmian1.jpg,upload/tingchegonggao_fengmian2.jpg,upload/tingchegonggao_fengmian3.jpg', 'admin', '2026-03-02 17:06:59');
INSERT INTO `tingchegonggao` VALUES ('32', '2024-03-27 17:06:59', '新能源汽车充电桩投入使用', '尊敬的车主：\n\n本停车场已正式投入使用新能源汽车充电桩，共计30个充电桩。\n\n快充桩：1.5元/度，慢充桩：1.0元/度，充电期间免收停车费（最长2小时）。\n\n支持微信、支付宝扫码支付，24小时提供服务。\n\n停车场管理处', 'upload/tingchegonggao_fengmian2.jpg,upload/tingchegonggao_fengmian3.jpg,upload/tingchegonggao_fengmian4.jpg', 'admin', '2026-03-02 18:47:48');
INSERT INTO `tingchegonggao` VALUES ('33', '2024-03-27 17:06:59', '停车场安全须知', '尊敬的车主：\n\n为了确保您的财产安全，请遵守以下规定：\n\n1. 请按标线有序停车，不得占用消防通道\n2. 离车前请锁好门窗，勿放贵重物品\n3. 请勿在停车场内吸烟、使用明火\n4. 紧急联系电话：400-123-4567\n停车场管理处', 'upload/tingchegonggao_fengmian3.jpg,upload/tingchegonggao_fengmian4.jpg,upload/tingchegonggao_fengmian5.jpg', 'admin', '2026-03-02 17:48:37');
INSERT INTO `tingchegonggao` VALUES ('34', '2024-03-27 17:06:59', '节假日停车优惠活动', '尊敬的车主：\n\n劳动节、端午节、中秋节、国庆节期间推出停车优惠活动：\n\n小型车全天统一收费5元/次，大型车全天统一收费8元/次。\n\n月卡用户假期期间额外赠送2天使用期。欢迎提前预约！\n\n停车场管理处', 'upload/tingchegonggao_fengmian4.jpg,upload/tingchegonggao_fengmian5.jpg,upload/tingchegonggao_fengmian6.jpg', 'admin', '2026-03-03 17:06:59');
INSERT INTO `tingchegonggao` VALUES ('35', '2024-03-27 17:06:59', '车位预约服务上线', '尊敬的车主：\n\n本停车场正式推出车位预约服务，可提前1-7天预约车位。\n\n预约费用2元/次，可抵扣停车费。预约成功后保留30分钟。\n\n预约方式：微信公众号、APP或电话400-123-4567\n\n停车场管理处', 'upload/tingchegonggao_fengmian5.jpg,upload/tingchegonggao_fengmian6.jpg,upload/tingchegonggao_fengmian7.jpg', 'admin', '2026-03-03 17:06:59');
INSERT INTO `tingchegonggao` VALUES ('36', '2024-03-27 17:06:59', '失物招领通知', '尊敬的车主：\n\n近期在停车场发现以下遗失物品：车钥匙（丰田）、手机（iPhone）、钱包（黑色）、儿童玩具等。\n\n请失主携带身份证件到管理处认领。认领时间：工作日8:00-18:00，周末9:00-17:00。\n\n联系电话：400-123-4567\n\n停车场管理处', 'upload/tingchegonggao_fengmian6.jpg,upload/tingchegonggao_fengmian7.jpg,upload/tingchegonggao_fengmian8.jpg', 'admin', '2026-03-08 18:51:26');
INSERT INTO `tingchegonggao` VALUES ('1676635761001', '2024-03-27 20:09:20', '停车场收费标准调整通知', '<p>尊敬的车主：\n\n本停车场将于2024年4月1日起调整收费标准：\n\n小型车：首小时5元，之后每小时3元，24小时封顶30元\n大型车：首小时8元，之后每小时5元，24小时封顶50元\n\n月卡用户享受8折优惠。如有疑问请致电：400-123-4567\n\n停车场管理处</p>', 'upload/1676635718037.webp', 'admin', '2026-03-01 18:45:16');
INSERT INTO `tingchegonggao` VALUES ('1773235848824', '2026-03-11 21:30:48', '1111', '11111111111', 'upload/1773235845516.jpg', 'admin', '2026-03-11 21:30:38');
INSERT INTO `tingchegonggao` VALUES ('1776959215916', '2026-04-23 23:46:55', '测试', '1111111111111', '', 'admin', '2026-04-23 23:46:48');
INSERT INTO `tingchegonggao` VALUES ('1776961912633', '2026-04-24 00:31:52', '测试', '1111111111111', '', 'admin', '2026-04-24 00:31:42');
INSERT INTO `tingchegonggao` VALUES ('1776990019180', '2026-04-24 08:20:18', '测试', '1111111111111111111111', 'upload/1776990018030.jpg', 'admin', '2026-04-24 08:20:05');

-- ----------------------------
-- Table structure for token
-- ----------------------------
DROP TABLE IF EXISTS `token`;
CREATE TABLE `token` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `userid` bigint(20) NOT NULL COMMENT '用户id',
  `username` varchar(100) NOT NULL COMMENT '用户名',
  `tablename` varchar(100) DEFAULT NULL COMMENT '表名',
  `role` varchar(100) DEFAULT NULL COMMENT '角色',
  `token` varchar(200) NOT NULL COMMENT '密码',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '新增时间',
  `expiratedtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '过期时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8 COMMENT='token表';

-- ----------------------------
-- Records of token
-- ----------------------------
INSERT INTO `token` VALUES ('1', '11', '账号1', 'yonghu', '用户', '14vhfw3hibnzvpzbjhspajldd0rz3e43', '2024-03-27 17:26:01', '2024-03-27 18:26:01');
INSERT INTO `token` VALUES ('2', '1676635556099', '11', 'yonghu', '用户', '62dlpxp3xgd5rygt3h9qkwge8x63lf9a', '2024-03-27 20:06:04', '2026-04-23 23:24:04');
INSERT INTO `token` VALUES ('3', '1', 'admin', 'users', '管理员', 'z9rbgscicgk565iwualidnjo5vl4zlmz', '2024-03-27 20:06:57', '2026-04-24 09:19:12');
INSERT INTO `token` VALUES ('4', '2', '李四', 'users', '管理员', 'xypyt4hdtemphnzk37p4u43n1elgrvk9', '2024-03-27 20:11:43', '2026-03-09 19:50:01');
INSERT INTO `token` VALUES ('5', '1772965531082', '1234', 'yonghu', '用户', 'j62y4j2ynrop38y1kucme16eeimwxvpq', '2026-03-08 18:25:37', '2026-03-08 20:43:59');
INSERT INTO `token` VALUES ('6', '1773034072478', '1234', 'yonghu', '用户', '2z4e66y1crjworxx69rjvlarwtuy2xl0', '2026-03-09 13:28:01', '2026-03-24 22:16:44');
INSERT INTO `token` VALUES ('7', '1773216985176', '111', 'yonghu', '用户', 'dg7mm6fuz4xuz7n9aj1t49swsri3lszo', '2026-03-11 16:16:33', '2026-03-11 17:17:28');
INSERT INTO `token` VALUES ('8', '1773226624076', '123456', 'yonghu', '用户', 's3kylk4ui7hviqxuy4129hklmni4s4b4', '2026-03-11 18:57:11', '2026-03-11 20:02:23');
INSERT INTO `token` VALUES ('9', '1773234304830', '123456', 'yonghu', '用户', 'lwhuvc61s2k73i12z17p55qkuy4briz5', '2026-03-11 21:05:44', '2026-03-11 22:05:44');
INSERT INTO `token` VALUES ('10', '1773234420956', '123456', 'yonghu', '用户', 'q6iyj5c8giqbbx0427yebwdiqaiqmn0u', '2026-03-11 21:07:08', '2026-03-11 22:13:30');
INSERT INTO `token` VALUES ('11', '1773235689148', '123456', 'yonghu', '用户', '908ksfyux2wxtff1icazdeiolt2vg2gr', '2026-03-11 21:28:16', '2026-03-11 22:28:16');
INSERT INTO `token` VALUES ('12', '1773236089623', '123456', 'yonghu', '用户', '1qfd6s0d2r56ux9zpugorx0yd1ad210i', '2026-03-11 21:34:58', '2026-03-11 22:34:58');
INSERT INTO `token` VALUES ('13', '1776950075210', '123456', 'yonghu', '用户', 'xemc2x4tcst2o1pdhkjzymlymzw9cani', '2026-04-23 21:14:53', '2026-04-23 22:14:54');
INSERT INTO `token` VALUES ('14', '1776951182736', '123456', 'yonghu', '用户', 'vh4dkrgbfuj7ewsikqnk4ohx9djkywa2', '2026-04-23 21:33:14', '2026-04-23 22:33:15');
INSERT INTO `token` VALUES ('15', '1776951778451', '123456', 'yonghu', '用户', '6gafyzf59bdhc1ezft2bb6wh9i59hefn', '2026-04-23 21:43:06', '2026-04-23 22:43:06');
INSERT INTO `token` VALUES ('16', '1776954165576', '123456', 'yonghu', '用户', 'e6k3wasaitwsy48liar1nlay65dxar0b', '2026-04-23 23:05:43', '2026-04-24 01:28:31');
INSERT INTO `token` VALUES ('17', '1776961996794', '123456', 'yonghu', '用户', 'bbyg37ajavw2v5uge335yaxff137e6v9', '2026-04-24 00:33:25', '2026-04-24 09:16:03');
INSERT INTO `token` VALUES ('18', '1776988160096', '11', 'yonghu', '用户', 'fkk6ryx77xgmwzp8e1459lupi4a0xbvo', '2026-04-24 07:49:25', '2026-04-24 08:49:25');

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(100) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `role` varchar(100) DEFAULT '管理员' COMMENT '角色',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '新增时间',
  `touxiang` longtext COMMENT '??',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8 COMMENT='用户表';

-- ----------------------------
-- Records of users
-- ----------------------------
INSERT INTO `users` VALUES ('1', 'admin', 'admin', '管理员', '2024-03-27 17:06:59', 'https://randomuser.me/api/portraits/men/3.jpg');
INSERT INTO `users` VALUES ('2', '李四', '123456', '管理员', '2024-03-27 20:09:41', null);

-- ----------------------------
-- Table structure for yonghu
-- ----------------------------
DROP TABLE IF EXISTS `yonghu`;
CREATE TABLE `yonghu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `zhanghao` varchar(200) NOT NULL COMMENT '账号',
  `mima` varchar(200) NOT NULL COMMENT '密码',
  `nicheng` varchar(200) DEFAULT NULL COMMENT '昵称',
  `xingbie` varchar(200) DEFAULT NULL COMMENT '性别',
  `touxiang` longtext COMMENT '头像',
  `lianxidianhua` varchar(200) DEFAULT NULL COMMENT '联系电话',
  `chepaihao` varchar(200) DEFAULT NULL COMMENT '车牌号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `zhanghao` (`zhanghao`)
) ENGINE=InnoDB AUTO_INCREMENT=1776988160097 DEFAULT CHARSET=utf8 COMMENT='用户';

-- ----------------------------
-- Records of yonghu
-- ----------------------------
INSERT INTO `yonghu` VALUES ('11', '2024-03-27 17:06:59', '账号1', '123456', '昵称1', '男', 'upload/yonghu_touxiang1.jpg', '13823888881', '车牌号1');
INSERT INTO `yonghu` VALUES ('12', '2024-03-27 17:06:59', '账号2', '123456', '昵称2', '男', 'upload/yonghu_touxiang2.jpg', '13823888882', '车牌号2');
INSERT INTO `yonghu` VALUES ('13', '2024-03-27 17:06:59', '账号3', '123456', '昵称3', '男', 'upload/yonghu_touxiang3.jpg', '13823888883', '车牌号3');
INSERT INTO `yonghu` VALUES ('14', '2024-03-27 17:06:59', '账号4', '123456', '昵称4', '男', 'upload/yonghu_touxiang4.jpg', '13823888884', '车牌号4');
INSERT INTO `yonghu` VALUES ('15', '2024-03-27 17:06:59', '账号5', '123456', '昵称5', '男', 'upload/yonghu_touxiang5.jpg', '13823888885', '车牌号5');
INSERT INTO `yonghu` VALUES ('16', '2024-03-27 17:06:59', '账号6', '123456', '昵称6', '男', 'upload/yonghu_touxiang6.jpg', '13823888886', '车牌号6');
INSERT INTO `yonghu` VALUES ('17', '2024-03-27 17:06:59', '账号7', '123456', '昵称7', '男', 'upload/yonghu_touxiang7.jpg', '13823888887', '车牌号7');
INSERT INTO `yonghu` VALUES ('18', '2024-03-27 17:06:59', '账号8', '123456', '昵称8', '男', 'upload/yonghu_touxiang8.jpg', '13823888888', '车牌号8');
INSERT INTO `yonghu` VALUES ('1776961996794', '2026-04-24 00:33:16', '123456', '123456', '六子11111', '男', 'http://localhost:8085/springbootq6l1n/upload/1776961995325.jpg', '18437012088', '豫A12314');
INSERT INTO `yonghu` VALUES ('1776988160096', '2026-04-24 07:49:20', '11', '11', '张三', '男', 'https://randomuser.me/api/portraits/men/1.jpg', '19784653244', '豫B12134');
