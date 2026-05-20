-- ============================================
-- 分表 DDL - t_order 表 (16张分表)
-- ============================================
-- 需要在数据库中预先创建 16 张分表
-- 主库: 192.168.1.116:3307
-- 从库: 192.168.1.116:3308
-- ============================================

-- 创建订单分表 t_order_0 ~ t_order_15
DROP TABLE IF EXISTS t_order_0;
CREATE TABLE t_order_0 (
    order_id   BIGINT       NOT NULL PRIMARY KEY,
    order_no   VARCHAR(64)  NOT NULL COMMENT '订单号',
    user_id    BIGINT       NOT NULL COMMENT '用户ID',
    amount     DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '订单金额',
    status     TINYINT      NOT NULL DEFAULT 0 COMMENT '状态: 0-待支付, 1-已支付, 2-已取消',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单分表_0';

-- 其余分表结构相同，仅需修改表名
-- 可以使用以下存储过程批量创建

DELIMITER $$
CREATE PROCEDURE create_order_sharding_tables()
BEGIN
    DECLARE i INT DEFAULT 0;
    WHILE i < 16 DO
        SET @sql = CONCAT(
            'CREATE TABLE IF NOT EXISTS t_order_', i, ' (',
            '    order_id   BIGINT       NOT NULL PRIMARY KEY,',
            '    order_no   VARCHAR(64)  NOT NULL COMMENT \'订单号\',',
            '    user_id    BIGINT       NOT NULL COMMENT \'用户ID\',',
            '    amount     DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT \'订单金额\',',
            '    status     TINYINT      NOT NULL DEFAULT 0 COMMENT \'状态: 0-待支付, 1-已支付, 2-已取消\',',
            '    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT \'创建时间\',',
            '    update_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT \'更新时间\',',
            '    INDEX idx_user_id (user_id),',
            '    INDEX idx_order_no (order_no)',
            ') ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT=\'订单分表_', i, '\''
        );
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
        SET i = i + 1;
    END WHILE;
END$$
DELIMITER ;

CALL create_order_sharding_tables();
DROP PROCEDURE IF EXISTS create_order_sharding_tables;

-- ============================================
-- 分表 DDL - t_order_item 表 (16张分表)
-- ============================================

DELIMITER $$
CREATE PROCEDURE create_order_item_sharding_tables()
BEGIN
    DECLARE i INT DEFAULT 0;
    WHILE i < 16 DO
        SET @sql = CONCAT(
            'CREATE TABLE IF NOT EXISTS t_order_item_', i, ' (',
            '    item_id     BIGINT       NOT NULL PRIMARY KEY,',
            '    order_id    BIGINT       NOT NULL COMMENT \'订单ID\',',
            '    product_name VARCHAR(128) NOT NULL COMMENT \'商品名称\',',
            '    quantity    INT          NOT NULL DEFAULT 1 COMMENT \'数量\',',
            '    price       DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT \'单价\',',
            '    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT \'创建时间\',',
            '    INDEX idx_order_id (order_id)',
            ') ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT=\'订单项分表_', i, '\''
        );
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
        SET i = i + 1;
    END WHILE;
END$$
DELIMITER ;

CALL create_order_item_sharding_tables();
DROP PROCEDURE IF EXISTS create_order_item_sharding_tables;