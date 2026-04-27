-- =============================================
-- 婚纱摄影平台数据库初始化脚本
-- 数据库: wedding_photography
-- 创建日期: 2026-04-27
-- =============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS wedding_photography DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE wedding_photography;

-- =============================================
-- 1. 用户表
-- =============================================
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码(加密)',
    `real_name` VARCHAR(50) COMMENT '真实姓名',
    `phone` VARCHAR(20) NOT NULL COMMENT '手机号码',
    `email` VARCHAR(100) COMMENT '电子邮箱',
    `avatar` VARCHAR(500) COMMENT '头像URL',
    `gender` TINYINT DEFAULT 0 COMMENT '性别: 0-未知, 1-男, 2-女',
    `birthday` DATE COMMENT '出生日期',
    `address` VARCHAR(255) COMMENT '地址',
    `user_type` TINYINT NOT NULL DEFAULT 1 COMMENT '用户类型: 1-普通客户, 2-摄影师, 3-客服人员, 4-管理员',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
    `last_login_time` DATETIME COMMENT '最后登录时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX `idx_username` (`username`),
    INDEX `idx_phone` (`phone`),
    INDEX `idx_user_type` (`user_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- =============================================
-- 2. 摄影师表
-- =============================================
CREATE TABLE IF NOT EXISTS `photographer` (
    `id` BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '摄影师ID',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '关联用户ID',
    `studio_name` VARCHAR(100) COMMENT '影楼/工作室名称',
    `introduction` TEXT COMMENT '摄影师简介',
    `style_tags` VARCHAR(500) COMMENT '擅长风格标签,逗号分隔',
    `price_range_min` DECIMAL(10,2) COMMENT '最低价格',
    `price_range_max` DECIMAL(10,2) COMMENT '最高价格',
    `location` VARCHAR(255) COMMENT '所在城市/地区',
    `experience_years` INT DEFAULT 0 COMMENT '从业年限',
    `rating` DECIMAL(3,2) DEFAULT 5.00 COMMENT '评分(1-5)',
    `order_count` INT DEFAULT 0 COMMENT '订单数量',
    `cover_image` VARCHAR(500) COMMENT '封面图片',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-下架, 1-上架',
    `is_recommend` TINYINT DEFAULT 0 COMMENT '是否推荐: 0-否, 1-是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_location` (`location`),
    INDEX `idx_rating` (`rating`),
    INDEX `idx_is_recommend` (`is_recommend`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='摄影师表';

-- =============================================
-- 3. 摄影套餐表
-- =============================================
CREATE TABLE IF NOT EXISTS `package` (
    `id` BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '套餐ID',
    `photographer_id` BIGINT UNSIGNED NOT NULL COMMENT '摄影师ID',
    `name` VARCHAR(100) NOT NULL COMMENT '套餐名称',
    `description` TEXT COMMENT '套餐描述',
    `price` DECIMAL(10,2) NOT NULL COMMENT '套餐价格',
    `original_price` DECIMAL(10,2) COMMENT '原价',
    `style` VARCHAR(255) COMMENT '风格: 如森系、韩式、欧式、复古、中式等',
    `location` VARCHAR(255) COMMENT '拍摄地点',
    `shooting_days` INT DEFAULT 1 COMMENT '拍摄天数',
    `photo_count` INT COMMENT '拍摄张数',
    `retouch_count` INT COMMENT '精修张数',
    `album_count` INT COMMENT '相册数量',
    `frame_count` INT COMMENT '相框数量',
    `other_included` TEXT COMMENT '其他包含内容',
    `cover_image` VARCHAR(500) COMMENT '封面图片',
    `image_urls` TEXT COMMENT '图片列表,JSON格式',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-下架, 1-上架',
    `is_recommend` TINYINT DEFAULT 0 COMMENT '是否推荐: 0-否, 1-是',
    `view_count` INT DEFAULT 0 COMMENT '浏览量',
    `order_count` INT DEFAULT 0 COMMENT '订单数量',
    `rating` DECIMAL(3,2) DEFAULT 5.00 COMMENT '评分',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX `idx_photographer_id` (`photographer_id`),
    INDEX `idx_style` (`style`),
    INDEX `idx_location` (`location`),
    INDEX `idx_price` (`price`),
    INDEX `idx_is_recommend` (`is_recommend`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='摄影套餐表';

-- =============================================
-- 4. 客片样片表
-- =============================================
CREATE TABLE IF NOT EXISTS `sample_photo` (
    `id` BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '样片ID',
    `photographer_id` BIGINT UNSIGNED NOT NULL COMMENT '摄影师ID',
    `package_id` BIGINT UNSIGNED COMMENT '关联套餐ID(可为空)',
    `title` VARCHAR(200) NOT NULL COMMENT '样片标题',
    `description` TEXT COMMENT '样片描述',
    `style` VARCHAR(255) COMMENT '风格标签',
    `location` VARCHAR(255) COMMENT '拍摄地点',
    `cover_image` VARCHAR(500) COMMENT '封面图片',
    `image_urls` TEXT NOT NULL COMMENT '图片列表,JSON格式',
    `view_count` INT DEFAULT 0 COMMENT '浏览量',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-隐藏, 1-显示',
    `is_recommend` TINYINT DEFAULT 0 COMMENT '是否推荐',
    `shooting_date` DATE COMMENT '拍摄日期',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX `idx_photographer_id` (`photographer_id`),
    INDEX `idx_package_id` (`package_id`),
    INDEX `idx_style` (`style`),
    INDEX `idx_location` (`location`),
    INDEX `idx_is_recommend` (`is_recommend`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客片样片表';

-- =============================================
-- 5. 档期表
-- =============================================
CREATE TABLE IF NOT EXISTS `schedule` (
    `id` BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '档期ID',
    `photographer_id` BIGINT UNSIGNED NOT NULL COMMENT '摄影师ID',
    `schedule_date` DATE NOT NULL COMMENT '档期日期',
    `time_slot` VARCHAR(50) NOT NULL COMMENT '时间段: 如上午(9:00-12:00),下午(14:00-17:00),全天',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-可用, 1-已预约, 2-已锁定, 3-不可用',
    `order_id` BIGINT UNSIGNED COMMENT '关联订单ID(已预约时)',
    `price_adjustment` DECIMAL(10,2) DEFAULT 0.00 COMMENT '价格调整(加价/减价)',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY `uk_photographer_date_slot` (`photographer_id`, `schedule_date`, `time_slot`),
    INDEX `idx_photographer_id` (`photographer_id`),
    INDEX `idx_schedule_date` (`schedule_date`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='档期表';

-- =============================================
-- 6. 订单表
-- =============================================
CREATE TABLE IF NOT EXISTS `order` (
    `id` BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID',
    `order_no` VARCHAR(50) NOT NULL UNIQUE COMMENT '订单编号',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '客户ID',
    `photographer_id` BIGINT UNSIGNED NOT NULL COMMENT '摄影师ID',
    `package_id` BIGINT UNSIGNED COMMENT '套餐ID',
    `schedule_id` BIGINT UNSIGNED COMMENT '档期ID',
    `package_name` VARCHAR(100) COMMENT '套餐名称(冗余)',
    `package_price` DECIMAL(10,2) COMMENT '套餐价格',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    `paid_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '已支付金额',
    `discount_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
    `payment_method` VARCHAR(50) COMMENT '支付方式: 微信、支付宝、银行卡等',
    `payment_time` DATETIME COMMENT '支付时间',
    `status` TINYINT DEFAULT 0 COMMENT '订单状态: 0-待确认, 1-已确认, 2-拍摄中, 3-拍摄完成, 4-制作中, 5-已完成, 6-已取消, 7-已退款',
    `shooting_date` DATE COMMENT '拍摄日期',
    `shooting_location` VARCHAR(255) COMMENT '拍摄地点',
    `customer_name` VARCHAR(50) COMMENT '客户姓名',
    `customer_phone` VARCHAR(20) COMMENT '客户电话',
    `customer_remark` TEXT COMMENT '客户备注/特殊需求',
    `admin_remark` TEXT COMMENT '客服备注',
    `confirm_time` DATETIME COMMENT '确认时间',
    `complete_time` DATETIME COMMENT '完成时间',
    `cancel_time` DATETIME COMMENT '取消时间',
    `cancel_reason` VARCHAR(500) COMMENT '取消原因',
    `rating` TINYINT COMMENT '客户评分(1-5)',
    `comment` TEXT COMMENT '客户评价',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_photographer_id` (`photographer_id`),
    INDEX `idx_package_id` (`package_id`),
    INDEX `idx_order_no` (`order_no`),
    INDEX `idx_status` (`status`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- =============================================
-- 7. 预约表
-- =============================================
CREATE TABLE IF NOT EXISTS `appointment` (
    `id` BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '预约ID',
    `appointment_no` VARCHAR(50) NOT NULL UNIQUE COMMENT '预约编号',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '客户ID',
    `photographer_id` BIGINT UNSIGNED NOT NULL COMMENT '摄影师ID',
    `package_id` BIGINT UNSIGNED COMMENT '意向套餐ID',
    `schedule_id` BIGINT UNSIGNED COMMENT '意向档期ID',
    `contact_name` VARCHAR(50) NOT NULL COMMENT '联系人姓名',
    `contact_phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
    `preferred_date` DATE COMMENT '期望拍摄日期',
    `preferred_style` VARCHAR(255) COMMENT '期望风格',
    `budget_min` DECIMAL(10,2) COMMENT '预算最低',
    `budget_max` DECIMAL(10,2) COMMENT '预算最高',
    `requirements` TEXT COMMENT '具体需求描述',
    `status` TINYINT DEFAULT 0 COMMENT '预约状态: 0-待处理, 1-已联系, 2-洽谈中, 3-已转化, 4-已放弃',
    `assigned_to` BIGINT UNSIGNED COMMENT '分配给客服人员ID',
    `last_contact_time` DATETIME COMMENT '最后联系时间',
    `next_contact_time` DATETIME COMMENT '下次联系时间',
    `order_id` BIGINT UNSIGNED COMMENT '转化订单ID',
    `remark` TEXT COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_photographer_id` (`photographer_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_assigned_to` (`assigned_to`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- =============================================
-- 8. 协作消息表
-- =============================================
CREATE TABLE IF NOT EXISTS `collaboration_message` (
    `id` BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '消息ID',
    `order_id` BIGINT UNSIGNED NOT NULL COMMENT '关联订单ID',
    `appointment_id` BIGINT UNSIGNED COMMENT '关联预约ID',
    `sender_id` BIGINT UNSIGNED NOT NULL COMMENT '发送者ID',
    `sender_type` TINYINT NOT NULL COMMENT '发送者类型: 1-客户, 2-摄影师, 3-客服',
    `message_type` TINYINT DEFAULT 1 COMMENT '消息类型: 1-文本, 2-图片, 3-文件, 4-系统通知',
    `content` TEXT COMMENT '消息内容',
    `attachment_url` VARCHAR(500) COMMENT '附件URL',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读: 0-未读, 1-已读',
    `read_time` DATETIME COMMENT '阅读时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_order_id` (`order_id`),
    INDEX `idx_appointment_id` (`appointment_id`),
    INDEX `idx_sender_id` (`sender_id`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='协作消息表';

-- =============================================
-- 9. 收藏表
-- =============================================
CREATE TABLE IF NOT EXISTS `favorite` (
    `id` BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '收藏ID',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `target_type` TINYINT NOT NULL COMMENT '收藏类型: 1-套餐, 2-样片, 3-摄影师',
    `target_id` BIGINT UNSIGNED NOT NULL COMMENT '目标ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY `uk_user_target` (`user_id`, `target_type`, `target_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- =============================================
-- 10. 浏览记录表
-- =============================================
CREATE TABLE IF NOT EXISTS `view_history` (
    `id` BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    `user_id` BIGINT UNSIGNED COMMENT '用户ID(未登录可为空)',
    `session_id` VARCHAR(100) COMMENT '会话ID',
    `target_type` TINYINT NOT NULL COMMENT '浏览类型: 1-套餐, 2-样片, 3-摄影师',
    `target_id` BIGINT UNSIGNED NOT NULL COMMENT '目标ID',
    `view_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '浏览时间',
    `ip_address` VARCHAR(50) COMMENT 'IP地址',
    `user_agent` VARCHAR(500) COMMENT '用户代理',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_session_id` (`session_id`),
    INDEX `idx_target` (`target_type`, `target_id`),
    INDEX `idx_view_time` (`view_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='浏览记录表';

-- =============================================
-- 11. 字典表(可选)
-- =============================================
CREATE TABLE IF NOT EXISTS `dictionary` (
    `id` BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '字典ID',
    `dict_type` VARCHAR(50) NOT NULL COMMENT '字典类型',
    `dict_key` VARCHAR(100) NOT NULL COMMENT '字典键',
    `dict_value` VARCHAR(255) NOT NULL COMMENT '字典值',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `uk_type_key` (`dict_type`, `dict_key`),
    INDEX `idx_dict_type` (`dict_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典表';

-- =============================================
-- 初始化数据
-- =============================================

-- 插入管理员用户 (密码: admin123, 使用BCrypt加密)
INSERT INTO `user` (`username`, `password`, `real_name`, `phone`, `user_type`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '系统管理员', '13800138000', 4, 1);

-- 插入测试客服
INSERT INTO `user` (`username`, `password`, `real_name`, `phone`, `user_type`, `status`) VALUES
('service01', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '张客服', '13800138001', 3, 1),
('service02', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '李客服', '13800138002', 3, 1);

-- 插入测试摄影师用户
INSERT INTO `user` (`username`, `password`, `real_name`, `phone`, `user_type`, `status`) VALUES
('photographer01', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '王摄影师', '13800138003', 2, 1),
('photographer02', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '刘摄影师', '13800138004', 2, 1),
('photographer03', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '陈摄影师', '13800138005', 2, 1);

-- 插入测试客户
INSERT INTO `user` (`username`, `password`, `real_name`, `phone`, `user_type`, `status`) VALUES
('customer01', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '小明', '13900139001', 1, 1),
('customer02', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '小红', '13900139002', 1, 1);

-- 插入摄影师信息
INSERT INTO `photographer` (`user_id`, `studio_name`, `introduction`, `style_tags`, `price_range_min`, `price_range_max`, `location`, `experience_years`, `rating`, `is_recommend`, `status`) VALUES
(4, '光影婚纱摄影工作室', '专注婚纱摄影10年，擅长韩式、森系风格，作品多次获得行业奖项。', '韩式,森系,小清新', 3999.00, 19999.00, '北京', 10, 4.85, 1, 1),
(5, '流年影像工作室', '新生代摄影团队，追求自然、真实的拍摄风格，擅长捕捉情感瞬间。', '纪实,复古,文艺', 4999.00, 25999.00, '上海', 6, 4.92, 1, 1),
(6, '东方新娘摄影', '传承东方美学，专注中式、古典风格婚纱摄影，打造典雅婚礼记忆。', '中式,古典,宫廷', 5999.00, 29999.00, '杭州', 8, 4.78, 1, 1);

-- 插入摄影套餐
INSERT INTO `package` (`photographer_id`, `name`, `description`, `price`, `original_price`, `style`, `location`, `shooting_days`, `photo_count`, `retouch_count`, `album_count`, `frame_count`, `cover_image`, `status`, `is_recommend`, `view_count`) VALUES
(1, '韩式经典套餐', '包含2套服装，室内+室外拍摄，精修30张，1本相册，1个相框。', 3999.00, 4999.00, '韩式,经典', '北京', 1, 150, 30, 1, 1, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=beautiful%20korean%20style%20wedding%20photography%20couple%20in%20white%20dress%20elegant%20studio&image_size=square_hd', 1, 1, 1256),
(1, '森系浪漫套餐', '3套服装，森林公园+花海拍摄，精修50张，2本相册，2个相框，包含化妆造型。', 6999.00, 8999.00, '森系,浪漫', '北京', 1, 200, 50, 2, 2, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=romantic%20forest%20wedding%20photography%20couple%20in%20nature%20sunlight%20trees&image_size=square_hd', 1, 1, 2341),
(2, '纪实风全日套餐', '全程跟拍，纪实风格，4套服装，精修80张，3本豪华相册，包含婚礼策划咨询。', 9999.00, 12999.00, '纪实,自然', '上海', 2, 300, 80, 3, 3, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=documentary%20style%20wedding%20photography%20candid%20moments%20emotional%20natural&image_size=square_hd', 1, 1, 1876),
(3, '中式古典套餐', '传统中式礼服，古典园林拍摄，精修40张，2本中式风格相册，包含传统妆造。', 5999.00, 7999.00, '中式,古典', '杭州', 1, 180, 40, 2, 2, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=chinese%20classical%20wedding%20photography%20traditional%20dress%20red%20elegant%20garden&image_size=square_hd', 1, 1, 1543),
(3, '宫廷奢华套餐', '宫廷风格，5套服装，宫殿+园林双场景，精修100张，4本豪华相册，包含视频花絮。', 15999.00, 19999.00, '宫廷,奢华', '杭州', 2, 400, 100, 4, 5, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=luxury%20palace%20wedding%20photography%20royal%20style%20elegant%20bride%20groom&image_size=square_hd', 1, 0, 987);

-- 插入样片
INSERT INTO `sample_photo` (`photographer_id`, `package_id`, `title`, `description`, `style`, `location`, `cover_image`, `image_urls`, `view_count`, `like_count`, `is_recommend`, `status`) VALUES
(1, 1, '韩式唯美婚纱照', '韩式风格婚纱照，清新自然，唯美浪漫。', '韩式,唯美', '北京', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=korean%20style%20wedding%20photo%20beautiful%20bride%20groom%20romantic%20soft%20light&image_size=square_hd', '["https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=korean%20wedding%20photo%201%20bride%20close%20up&image_size=square_hd","https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=korean%20wedding%20photo%202%20couple%20pose&image_size=square_hd","https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=korean%20wedding%20photo%203%20full%20body&image_size=square_hd"]', 3456, 234, 1, 1),
(1, 2, '森系浪漫婚礼', '森林公园拍摄，自然光线，浪漫氛围。', '森系,浪漫', '北京', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=forest%20wedding%20photography%20romantic%20couple%20in%20trees%20sunlight&image_size=square_hd', '["https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=forest%20wedding%201%20bride%20among%20flowers&image_size=square_hd","https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=forest%20wedding%202%20couple%20kissing&image_size=square_hd"]', 5678, 456, 1, 1),
(2, 3, '纪实风婚礼瞬间', '真实记录婚礼当天的感动瞬间，自然不做作。', '纪实,自然', '上海', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=documentary%20wedding%20photography%20candid%20moment%20emotional%20bride%20groom&image_size=square_hd', '["https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=documentary%20wedding%201%20ceremony%20moment&image_size=square_hd","https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=documentary%20wedding%202%20guests%20reaction&image_size=square_hd"]', 4321, 321, 1, 1),
(3, 4, '中式古典婚礼', '传统中式婚礼，凤冠霞帔，古典优雅。', '中式,古典', '杭州', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=chinese%20traditional%20wedding%20photography%20bride%20in%20red%20dress%20classical&image_size=square_hd', '["https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=chinese%20wedding%201%20tea%20ceremony&image_size=square_hd","https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=chinese%20wedding%202%20traditional%20pose&image_size=square_hd"]', 3210, 210, 1, 1);

-- 插入档期数据 (未来30天的档期)
INSERT INTO `schedule` (`photographer_id`, `schedule_date`, `time_slot`, `status`) VALUES
-- 摄影师1的档期
(1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '上午(9:00-12:00)', 0),
(1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '下午(14:00-17:00)', 0),
(1, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '上午(9:00-12:00)', 0),
(1, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '下午(14:00-17:00)', 1),
(1, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '上午(9:00-12:00)', 0),
(1, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '下午(14:00-17:00)', 0),
(1, DATE_ADD(CURDATE(), INTERVAL 4 DAY), '全天', 0),
(1, DATE_ADD(CURDATE(), INTERVAL 5 DAY), '上午(9:00-12:00)', 2),
-- 摄影师2的档期
(2, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '上午(9:00-12:00)', 0),
(2, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '下午(14:00-17:00)', 1),
(2, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '全天', 0),
(2, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '上午(9:00-12:00)', 0),
(2, DATE_ADD(CURDATE(), INTERVAL 4 DAY), '下午(14:00-17:00)', 0),
(2, DATE_ADD(CURDATE(), INTERVAL 5 DAY), '全天', 0),
-- 摄影师3的档期
(3, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '上午(9:00-12:00)', 0),
(3, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '下午(14:00-17:00)', 0),
(3, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '上午(9:00-12:00)', 1),
(3, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '下午(14:00-17:00)', 0),
(3, DATE_ADD(CURDATE(), INTERVAL 4 DAY), '全天', 0);

-- 插入字典数据
INSERT INTO `dictionary` (`dict_type`, `dict_key`, `dict_value`, `sort_order`, `status`, `remark`) VALUES
('style', 'korean', '韩式', 1, 1, '摄影风格'),
('style', 'forest', '森系', 2, 1, '摄影风格'),
('style', 'chinese', '中式', 3, 1, '摄影风格'),
('style', 'documentary', '纪实', 4, 1, '摄影风格'),
('style', 'retro', '复古', 5, 1, '摄影风格'),
('style', 'palace', '宫廷', 6, 1, '摄影风格'),
('style', 'minimalist', '极简', 7, 1, '摄影风格'),
('location', 'beijing', '北京', 1, 1, '城市'),
('location', 'shanghai', '上海', 2, 1, '城市'),
('location', 'hangzhou', '杭州', 3, 1, '城市'),
('location', 'shenzhen', '深圳', 4, 1, '城市'),
('location', 'chengdu', '成都', 5, 1, '城市'),
('location', 'xiamen', '厦门', 6, 1, '城市'),
('order_status', '0', '待确认', 0, 1, '订单状态'),
('order_status', '1', '已确认', 1, 1, '订单状态'),
('order_status', '2', '拍摄中', 2, 1, '订单状态'),
('order_status', '3', '拍摄完成', 3, 1, '订单状态'),
('order_status', '4', '制作中', 4, 1, '订单状态'),
('order_status', '5', '已完成', 5, 1, '订单状态'),
('order_status', '6', '已取消', 6, 1, '订单状态'),
('order_status', '7', '已退款', 7, 1, '订单状态'),
('appointment_status', '0', '待处理', 0, 1, '预约状态'),
('appointment_status', '1', '已联系', 1, 1, '预约状态'),
('appointment_status', '2', '洽谈中', 2, 1, '预约状态'),
('appointment_status', '3', '已转化', 3, 1, '预约状态'),
('appointment_status', '4', '已放弃', 4, 1, '预约状态');

