-- ============================================
-- 会议室预约管理系统 - 完整数据库脚本
-- 包含基础功能和扩展功能（分类标签、使用心得、评论）
-- ============================================

-- 删除并重新创建数据库（确保干净的环境）
DROP DATABASE IF EXISTS meeting_book;
CREATE DATABASE meeting_book;
USE meeting_book;

-- ============================================
-- 基础表结构
-- ============================================

-- 1. 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `username` VARCHAR(20) NOT NULL UNIQUE COMMENT '用户名',
  `user_role` VARCHAR(5) DEFAULT 'USER' COMMENT '用户角色(ADMIN:管理员，USER:普通用户)',
  `phone` VARCHAR(11) COMMENT '手机号',
  `department` VARCHAR(20) COMMENT '部门',
  `position` VARCHAR(20) COMMENT '职位',
  `password` VARCHAR(32) COMMENT '密码',
  `nickname` VARCHAR(10) DEFAULT '' COMMENT '昵称',
  `email` VARCHAR(128) DEFAULT '' COMMENT '邮箱',
  `user_pic` VARCHAR(128) DEFAULT '' COMMENT '头像',
  `create_time` DATETIME NOT NULL COMMENT '创建时间',
  `update_time` DATETIME NOT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) COMMENT '用户表';

-- 插入用户数据（密码均为123456的MD5值）
INSERT INTO `user` VALUES 
(1, 'admin', 'ADMIN', '13800138001', '技术部', '项目经理', 'e10adc3949ba59abbe56e057f20f883e', '张三', 'zhangsan@company.com', '', '2024-01-01 09:00:00', '2024-01-01 09:00:00'),
(2, 'lisi', 'USER', '13800138002', '技术部', '前端开发', 'e10adc3949ba59abbe56e057f20f883e', '李四', 'lisi@company.com', '', '2024-01-02 10:00:00', '2024-01-02 10:00:00'),
(3, 'wangwu', 'USER', '13800138003', '市场部', '市场专员', 'e10adc3949ba59abbe56e057f20f883e', '王五', 'wangwu@company.com', '', '2024-01-03 11:00:00', '2024-01-03 11:00:00'),
(4, 'zhaoliu', 'USER', '13800138004', '人事部', 'HR专员', 'e10adc3949ba59abbe56e057f20f883e', '赵六', 'zhaoliu@company.com', '', '2024-01-04 14:00:00', '2024-01-04 14:00:00'),
(5, 'sunqi', 'USER', '13800138005', '财务部', '财务主管', 'e10adc3949ba59abbe56e057f20f883e', '孙七', 'sunqi@company.com', '', '2024-01-05 15:00:00', '2024-01-05 15:00:00'),
(6, 'zhouba', 'USER', '13800138006', '技术部', '后端开发', 'e10adc3949ba59abbe56e057f20f883e', '周八', 'zhouba@company.com', '', '2024-01-06 16:00:00', '2024-01-06 16:00:00');

-- 2. 会议室表
DROP TABLE IF EXISTS `room`;
CREATE TABLE `room` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `roomname` VARCHAR(255) NOT NULL COMMENT '会议室名称',
  `capacity` INT COMMENT '容纳人数',
  `location` VARCHAR(255) NOT NULL COMMENT '地点',
  `username` VARCHAR(20) COMMENT '负责人',
  `userid` INT COMMENT '负责人id',
  `phone` VARCHAR(11) NOT NULL COMMENT '负责人电话',
  `creater` VARCHAR(20) COMMENT '创建人',
  `createrid` INT COMMENT '创建人id',
  `create_time` DATETIME NOT NULL COMMENT '创建时间',
  `update_time` DATETIME NOT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  CONSTRAINT `fk_room_user` FOREIGN KEY (`createrid`) REFERENCES `user`(`id`)
) COMMENT '会议室';

-- 插入会议室数据
INSERT INTO `room` (`id`, `roomname`, `capacity`, `location`, `username`, `userid`, `phone`, `creater`, `createrid`, `create_time`, `update_time`) VALUES  
(1, '第一会议室', 50, '办公大楼3楼', '张三', 1, '13800138001', '张三', 1, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),  
(2, '第二会议室', 30, '办公大楼2楼', '李四', 2, '13800138002', '张三', 1, '2024-01-01 09:00:00', '2024-01-01 09:00:00'),  
(3, '第三会议室', 20, '科研楼A区', '王五', 3, '13800138003', '张三', 1, '2024-01-01 10:00:00', '2024-01-01 10:00:00'),  
(4, '第四会议室', 10, '办公大楼1楼', '赵六', 4, '13800138004', '张三', 1, '2024-01-01 11:00:00', '2024-01-01 11:00:00'),  
(5, '多功能厅', 100, '会议中心', '孙七', 5, '13800138005', '张三', 1, '2024-01-01 12:00:00', '2024-01-01 12:00:00'),
(6, '培训室', 40, '培训楼2楼', '周八', 6, '13800138006', '张三', 1, '2024-01-01 13:00:00', '2024-01-01 13:00:00');

-- 3. 会议室预约表
DROP TABLE IF EXISTS `book`;
CREATE TABLE `book` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  `roomid` INT COMMENT '会议室id',
  `bookstate` VARCHAR(5) DEFAULT '已预约' COMMENT '预约状态(已预约、已取消)',
  `state` VARCHAR(5) DEFAULT '待审批' COMMENT '审核状态(待审批、已批准、不批准)',
  `bookerid` INT COMMENT '预约人id',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME NOT NULL COMMENT '结束时间',
  `create_time` DATETIME NOT NULL COMMENT '创建时间',
  `update_time` DATETIME NOT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  CONSTRAINT `fk_book_user` FOREIGN KEY (`bookerid`) REFERENCES `user`(`id`),
  CONSTRAINT `fk_book_room` FOREIGN KEY (`roomid`) REFERENCES `room`(`id`)
) COMMENT '会议室预约表';

-- 插入预约数据（包含各种状态和时间）
INSERT INTO `book` (`roomid`, `bookstate`, `state`, `bookerid`, `start_time`, `end_time`, `create_time`, `update_time`) VALUES  
(1, '已预约', '已批准', 2, '2024-03-01 09:00:00', '2024-03-01 11:00:00', '2024-02-28 14:00:00', '2024-02-28 16:00:00'),  
(2, '已预约', '已批准', 3, '2024-03-02 14:00:00', '2024-03-02 16:00:00', '2024-02-28 15:00:00', '2024-02-28 17:00:00'),  
(3, '已预约', '已批准', 4, '2024-03-03 10:00:00', '2024-03-03 12:00:00', '2024-02-28 16:00:00', '2024-02-28 18:00:00'),  
(4, '已预约', '待审批', 5, '2024-03-04 15:00:00', '2024-03-04 17:00:00', '2024-03-01 09:00:00', '2024-03-01 09:00:00'),  
(5, '已预约', '待审批', 6, '2024-03-05 09:00:00', '2024-03-05 12:00:00', '2024-03-01 10:00:00', '2024-03-01 10:00:00'),
(1, '已预约', '已批准', 3, '2024-03-06 14:00:00', '2024-03-06 16:00:00', '2024-03-02 11:00:00', '2024-03-02 14:00:00'),
(2, '已取消', '不批准', 4, '2024-03-07 10:00:00', '2024-03-07 12:00:00', '2024-03-02 12:00:00', '2024-03-02 15:00:00'),
(3, '已预约', '已批准', 2, '2024-03-08 09:00:00', '2024-03-08 11:00:00', '2024-03-03 08:00:00', '2024-03-03 10:00:00'),
(6, '已预约', '已批准', 5, '2024-03-09 13:00:00', '2024-03-09 17:00:00', '2024-03-03 09:00:00', '2024-03-03 11:00:00'),
(5, '已预约', '待审批', 6, '2024-03-10 09:00:00', '2024-03-10 12:00:00', '2024-03-04 08:00:00', '2024-03-04 08:00:00');

-- ============================================
-- 扩展功能表结构
-- ============================================

-- 4. 分类标签表
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '标签ID',
  `category_name` VARCHAR(50) NOT NULL COMMENT '标签名称（如：教学、会议、研讨）',
  `category_alias` VARCHAR(50) NOT NULL COMMENT '标签别名',
  `create_user` INT COMMENT '创建人ID',
  `create_time` DATETIME NOT NULL COMMENT '创建时间',
  `update_time` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  CONSTRAINT `fk_category_user` FOREIGN KEY (`create_user`) REFERENCES `user`(`id`)
) COMMENT '分类标签表';

-- 插入分类标签数据
INSERT INTO `category` (`id`, `category_name`, `category_alias`, `create_user`, `create_time`, `update_time`) VALUES
(1, '会议', 'meeting', 1, '2024-01-01 09:00:00', '2024-01-01 09:00:00'),
(2, '培训', 'training', 1, '2024-01-01 10:00:00', '2024-01-01 10:00:00'),
(3, '研讨', 'seminar', 1, '2024-01-01 11:00:00', '2024-01-01 11:00:00'),
(4, '面试', 'interview', 1, '2024-01-01 12:00:00', '2024-01-01 12:00:00'),
(5, '项目讨论', 'project', 1, '2024-01-01 13:00:00', '2024-01-01 13:00:00');

-- 5. 会议室标签关联表
DROP TABLE IF EXISTS `room_category`;
CREATE TABLE `room_category` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `room_id` INT NOT NULL COMMENT '会议室ID',
  `category_id` INT NOT NULL COMMENT '分类标签ID',
  `create_time` DATETIME NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  CONSTRAINT `fk_room_category_room` FOREIGN KEY (`room_id`) REFERENCES `room`(`id`),
  CONSTRAINT `fk_room_category_category` FOREIGN KEY (`category_id`) REFERENCES `category`(`id`),
  UNIQUE KEY `uk_room_category` (`room_id`, `category_id`)
) COMMENT '会议室标签关联表';

-- 插入会议室标签关联数据
INSERT INTO `room_category` (`room_id`, `category_id`, `create_time`) VALUES
(1, 1, '2024-01-01 09:00:00'),  -- 第一会议室：会议
(1, 5, '2024-01-01 09:00:00'),  -- 第一会议室：项目讨论
(2, 1, '2024-01-01 10:00:00'),  -- 第二会议室：会议
(2, 5, '2024-01-01 10:00:00'),  -- 第二会议室：项目讨论
(3, 3, '2024-01-01 11:00:00'),  -- 第三会议室：研讨
(3, 5, '2024-01-01 11:00:00'),  -- 第三会议室：项目讨论
(4, 4, '2024-01-01 12:00:00'),  -- 第四会议室：面试
(5, 2, '2024-01-01 13:00:00'),  -- 多功能厅：培训
(5, 1, '2024-01-01 13:00:00'),  -- 多功能厅：会议
(6, 2, '2024-01-01 14:00:00'),  -- 培训室：培训
(6, 3, '2024-01-01 14:00:00'); -- 培训室：研讨

-- 6. 使用心得表
DROP TABLE IF EXISTS `article`;
CREATE TABLE `article` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '文章ID',
  `title` VARCHAR(50) NOT NULL COMMENT '文章标题',
  `content` TEXT NOT NULL COMMENT '文章内容',
  `cover_img` VARCHAR(255) DEFAULT '' COMMENT '封面图片URL',
  `room_id` INT NOT NULL COMMENT '关联的会议室ID',
  `rating` INT NOT NULL COMMENT '评分（1-5星）',
  `state` VARCHAR(10) DEFAULT '已发布' COMMENT '发布状态（已发布/草稿）',
  `category_id` INT COMMENT '文章分类id（可选）',
  `create_user` INT NOT NULL COMMENT '发布用户ID',
  `create_time` DATETIME NOT NULL COMMENT '发布时间',
  `update_time` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  CONSTRAINT `fk_article_room` FOREIGN KEY (`room_id`) REFERENCES `room`(`id`),
  CONSTRAINT `fk_article_user` FOREIGN KEY (`create_user`) REFERENCES `user`(`id`),
  CONSTRAINT `fk_article_category` FOREIGN KEY (`category_id`) REFERENCES `category`(`id`)
) COMMENT '使用心得表';

-- 插入使用心得数据（注意：category_id的值必须在category表中存在，范围是1-5）
INSERT INTO `article` (`id`, `title`, `content`, `cover_img`, `room_id`, `rating`, `state`, `category_id`, `create_user`, `create_time`, `update_time`) VALUES
(1, '第一会议室使用体验分享', '今天在第一会议室参加了一个重要的项目讨论会议，整体体验非常棒！会议室宽敞明亮，可容纳50人，投影设备清晰，音响效果也很好。空调系统运行稳定，整个会议期间温度适宜。唯一的小建议是希望增加一些白板，方便头脑风暴环节使用。总体来说，这是一个非常适合大型会议和项目讨论的会议室。', '', 1, 5, '已发布', 5, 2, '2024-03-01 18:00:00', '2024-03-01 18:00:00'),

(2, '多功能厅培训心得', '上周在多功能厅参加了为期一天的团队培训，体验超出预期。100人的容量完全满足我们的需求，场地布置灵活，可以根据培训形式调整座椅排列。音响系统和投影设备都很专业，培训师的声音清晰传达给每一位学员。茶歇区域也很宽敞，休息时间大家交流很方便。强烈推荐大型培训活动选择这里！', '', 5, 5, '已发布', 2, 3, '2024-03-02 19:00:00', '2024-03-02 19:00:00'),

(3, '第三会议室研讨体验', '在第三会议室组织了一次小型技术研讨，20人的容量刚刚好。会议室环境安静，适合深度讨论。投影设备清晰度很高，演示代码和架构图毫无压力。美中不足的是空调稍微有点冷，建议下次使用时提前调整温度。总体来说，这是一个非常适合技术研讨和小组讨论的会议室。', '', 3, 4, '已发布', 3, 3, '2024-03-03 20:00:00', '2024-03-03 20:00:00'),

(4, '第四会议室面试体验', '作为HR，经常需要在第四会议室进行面试。10人的小型会议室非常适合一对一或小组面试，环境私密安静。桌椅摆放合理，面试者和面试官都有充足的空间。唯一的问题是窗户有点小，自然光线不足，建议增加一些照明设备。总体来说，这是一个功能完善的面试专用会议室。', '', 4, 4, '已发布', 4, 4, '2024-03-04 21:00:00', '2024-03-04 21:00:00'),

(5, '培训室团建活动', '在培训室组织了一次部门团建活动，40人的容量完全满足需求。场地宽敞，可以灵活布置各种团建游戏。音响系统效果不错，播放背景音乐和团队口号都很清晰。空调系统运行稳定，整个活动期间都很舒适。唯一的小建议是希望增加一些储物空间，方便存放团建道具。总体来说，这是一个非常适合团队建设和培训活动的场地。', '', 6, 5, '已发布', 2, 2, '2024-03-05 22:00:00', '2024-03-05 22:00:00'),

(6, '第二会议室项目评审', '在第二会议室参加了项目评审会议，30人的容量刚刚好。会议室布局合理，投影设备清晰，评审PPT展示效果很好。音响系统也很棒，远程会议接入时对方声音清晰。空调系统运行稳定，整个会议期间都很舒适。建议增加一些电源插座，方便参会人员给笔记本电脑充电。总体来说，这是一个非常适合项目评审和中期汇报的会议室。', '', 2, 4, '已发布', 5, 5, '2024-03-06 23:00:00', '2024-03-06 23:00:00'),

(7, '第一会议室年度总结会', '在第一会议室参加了公司年度总结会议，50人的容量完全满足需求。会议室宽敞明亮，投影设备专业，年度报告PPT展示效果震撼。音响系统也很棒，领导讲话声音清晰传达给每一位员工。茶歇区域也很宽敞，休息时间大家交流很方便。唯一的小建议是希望增加一些指示牌，方便新员工找到会议室位置。总体来说，这是一个非常适合大型会议和重要活动的会议室。', '', 1, 5, '已发布', 5, 1, '2024-03-07 18:30:00', '2024-03-07 18:30:00'),

(8, '多功能厅客户演示', '在多功能厅向客户演示了我们的新产品，100人的容量完全满足需求。场地布置灵活，可以根据演示形式调整座椅排列。音响系统和投影设备都很专业，演示视频和PPT效果震撼。客户对我们的产品和服务都很满意，演示取得了圆满成功。强烈推荐重要客户演示选择这里！', '', 5, 5, '已发布', 2, 1, '2024-03-08 19:30:00', '2024-03-08 19:30:00');

-- 7. 评论表
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `article_id` INT NOT NULL COMMENT '关联的文章ID',
  `content` VARCHAR(500) NOT NULL COMMENT '评论内容',
  `create_user` INT NOT NULL COMMENT '评论用户ID',
  `create_time` DATETIME NOT NULL COMMENT '评论时间',
  `update_time` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  CONSTRAINT `fk_comment_article` FOREIGN KEY (`article_id`) REFERENCES `article`(`id`),
  CONSTRAINT `fk_comment_user` FOREIGN KEY (`create_user`) REFERENCES `user`(`id`)
) COMMENT '评论表';

-- 插入评论数据（注意：article_id的值必须在article表中存在，范围是1-8）
INSERT INTO `comment` (`article_id`, `content`, `create_user`, `create_time`, `update_time`) VALUES
(1, '确实，第一会议室的设备都很专业，我也经常在那里开会。关于白板的建议很中肯，希望能尽快改善。', 3, '2024-03-01 19:00:00', '2024-03-01 19:00:00'),
(1, '同意！第一会议室的环境和设备都很棒，唯一需要改进的就是增加一些白板和书写工具。', 4, '2024-03-01 20:00:00', '2024-03-01 20:00:00'),
(1, '我也觉得第一会议室很不错，上周在那里开了一个项目启动会，效果很好。', 5, '2024-03-01 21:00:00', '2024-03-01 21:00:00'),
(2, '多功能厅确实很大，上次我们部门也在那里培训过，体验非常好。茶歇区域的设计很贴心。', 2, '2024-03-02 20:00:00', '2024-03-02 20:00:00'),
(2, '同意！多功能厅的音响和投影设备都很专业，培训效果很好。', 4, '2024-03-02 21:00:00', '2024-03-02 21:00:00'),
(3, '第三会议室确实适合小型研讨，环境安静，投影设备也很清晰。关于空调的问题，建议下次提前联系管理员调整。', 2, '2024-03-03 21:00:00', '2024-03-03 21:00:00'),
(3, '我也经常在第三会议室开会，确实很适合技术讨论。空调问题确实存在，需要改善。', 5, '2024-03-03 22:00:00', '2024-03-03 22:00:00'),
(4, '作为面试官，我也觉得第四会议室很适合面试，环境私密安静。关于照明的问题，建议增加一些台灯。', 2, '2024-03-04 22:00:00', '2024-03-04 22:00:00'),
(4, '同意！第四会议室的布局很合理，面试者和面试官都有充足的空间。', 3, '2024-03-04 23:00:00', '2024-03-04 23:00:00'),
(5, '培训室确实很适合团建活动，40人的容量刚刚好。关于储物空间的建议很中肯，希望能尽快改善。', 3, '2024-03-05 23:00:00', '2024-03-05 23:00:00'),
(5, '我也在培训室参加过团建活动，体验非常好。场地宽敞，音响系统也不错。', 4, '2024-03-05 23:30:00', '2024-03-05 23:30:00'),
(6, '第二会议室确实很适合项目评审，投影设备清晰，音响系统也很棒。关于电源插座的问题，建议增加一些移动插座。', 2, '2024-03-06 23:30:00', '2024-03-06 23:30:00'),
(6, '同意！第二会议室的布局合理，评审会议效果很好。', 3, '2024-03-07 00:00:00', '2024-03-07 00:00:00'),
(7, '第一会议室确实很适合大型会议，年度总结会效果很好。关于指示牌的建议很中肯，希望能尽快改善。', 2, '2024-03-07 19:00:00', '2024-03-07 19:00:00'),
(7, '我也参加了年度总结会，第一会议室的环境和设备都很棒，唯一需要改进的就是增加一些指示牌。', 3, '2024-03-07 20:00:00', '2024-03-07 20:00:00'),
(8, '多功能厅确实很适合客户演示，100人的容量完全满足需求。客户对我们的演示效果很满意。', 3, '2024-03-08 20:00:00', '2024-03-08 20:00:00'),
(8, '同意！多功能厅的音响和投影设备都很专业，客户演示效果震撼。', 4, '2024-03-08 21:00:00', '2024-03-08 21:00:00');

-- ============================================
-- 索引优化（提升查询性能）
-- ============================================

-- 为会议室ID创建索引（用于查询某会议室的所有心得）
CREATE INDEX `idx_article_room_id` ON `article`(`room_id`);

-- 为文章ID创建索引（用于查询某文章的所有评论）
CREATE INDEX `idx_comment_article_id` ON `comment`(`article_id`);

-- 为用户ID创建索引（用于查询某用户发布的心得）
CREATE INDEX `idx_article_create_user` ON `article`(`create_user`);

-- 为评论用户ID创建索引（用于查询某用户的评论）
CREATE INDEX `idx_comment_create_user` ON `comment`(`create_user`);

-- ============================================
-- 脚本执行完成
-- ============================================
