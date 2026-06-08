-- =============================================
-- 政务大厅排队叫号与预约中台 - 数据库初始化脚本
-- =============================================

CREATE DATABASE IF NOT EXISTS gov_queue DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gov_queue;

-- ============ 1. 大厅与配置模块 ============

CREATE TABLE IF NOT EXISTS gqp_service_hall (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '大厅ID',
    hall_code       VARCHAR(32)  NOT NULL COMMENT '大厅编码',
    hall_name       VARCHAR(128) NOT NULL COMMENT '大厅名称',
    address         VARCHAR(256) COMMENT '地址',
    region_code     VARCHAR(16)  COMMENT '行政区划编码',
    contact_phone   VARCHAR(32)  COMMENT '联系电话',
    status          TINYINT      DEFAULT 1 COMMENT '状态 1-启用 0-停用',
    created_at      DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_hall_code (hall_code)
) ENGINE=InnoDB COMMENT='政务服务大厅';

CREATE TABLE IF NOT EXISTS gqp_hall_floor (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '楼层ID',
    hall_id      BIGINT       NOT NULL COMMENT '大厅ID',
    floor_no     INT          NOT NULL COMMENT '楼层号',
    floor_name   VARCHAR(64)  NOT NULL COMMENT '楼层名称',
    description  VARCHAR(256) COMMENT '描述',
    created_at   DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_hall_floor (hall_id, floor_no)
) ENGINE=InnoDB COMMENT='大厅楼层';

CREATE TABLE IF NOT EXISTS gqp_business_type (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '业务类型ID',
    biz_code          VARCHAR(32)  NOT NULL COMMENT '业务编码（票号前缀）',
    biz_name          VARCHAR(128) NOT NULL COMMENT '业务名称',
    hall_id           BIGINT       NOT NULL COMMENT '所属大厅ID',
    category          VARCHAR(64)  COMMENT '业务分类',
    avg_handle_minutes INT         DEFAULT 10 COMMENT '平均办理时长(分钟)',
    description       VARCHAR(512) COMMENT '业务说明',
    status            TINYINT      DEFAULT 1 COMMENT '状态 1-启用 0-停用',
    created_at        DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_hall_biz (hall_id, biz_code)
) ENGINE=InnoDB COMMENT='业务类型';

CREATE TABLE IF NOT EXISTS gqp_staff (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '工作人员ID',
    hall_id     BIGINT       NOT NULL COMMENT '所属大厅ID',
    staff_no    VARCHAR(32)  NOT NULL COMMENT '工号',
    staff_name  VARCHAR(64)  NOT NULL COMMENT '姓名',
    phone       VARCHAR(32)  COMMENT '手机号',
    id_card_no  VARCHAR(32)  COMMENT '身份证号',
    position    VARCHAR(64)  COMMENT '职位',
    status      TINYINT      DEFAULT 1 COMMENT '状态 1-在职 0-离职',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_hall_staff (hall_id, staff_no)
) ENGINE=InnoDB COMMENT='工作人员';

CREATE TABLE IF NOT EXISTS gqp_service_window (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '窗口ID',
    hall_id       BIGINT       NOT NULL COMMENT '大厅ID',
    floor_id      BIGINT       COMMENT '楼层ID',
    window_code   VARCHAR(32)  NOT NULL COMMENT '窗口编码',
    window_name   VARCHAR(128) NOT NULL COMMENT '窗口名称',
    window_no     VARCHAR(16)  NOT NULL COMMENT '窗口号（A01等）',
    bind_biz_id   BIGINT       COMMENT '绑定的业务类型ID（主要）',
    staff_id      BIGINT       COMMENT '绑定工作人员ID',
    staff_name    VARCHAR(64)  COMMENT '绑定工作人员姓名',
    status        TINYINT      DEFAULT 0 COMMENT '状态 1-开放 2-暂停 0-关闭',
    remark        VARCHAR(256) COMMENT '备注',
    created_at    DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_hall_window (hall_id, window_code),
    KEY idx_hall_status (hall_id, status)
) ENGINE=InnoDB COMMENT='服务窗口';

CREATE TABLE IF NOT EXISTS gqp_window_biz_rlt (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    window_id  BIGINT   NOT NULL COMMENT '窗口ID',
    biz_id     BIGINT   NOT NULL COMMENT '业务类型ID',
    priority   INT      DEFAULT 0 COMMENT '优先级(从小到大)',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_window_biz (window_id, biz_id)
) ENGINE=InnoDB COMMENT='窗口-业务类型绑定关系';

-- ============ 2. 排队号与队列模块 ============

CREATE TABLE IF NOT EXISTS gqp_ticket (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '票号ID',
    ticket_no          VARCHAR(64)  NOT NULL COMMENT '完整票号',
    display_no         VARCHAR(32)  NOT NULL COMMENT '显示号码（如A012）',
    hall_id            BIGINT       NOT NULL COMMENT '大厅ID',
    biz_id             BIGINT       NOT NULL COMMENT '业务类型ID',
    biz_code           VARCHAR(32)  NOT NULL COMMENT '业务编码',
    biz_name           VARCHAR(128) COMMENT '业务名称',
    window_id          BIGINT       COMMENT '办理窗口ID',
    window_no          VARCHAR(16)  COMMENT '办理窗口号',
    appointment_id     BIGINT       COMMENT '关联预约ID',
    source             TINYINT      NOT NULL COMMENT '取号来源 1-现场 2-预约 3-VIP 4-绿色通道',
    priority           INT          DEFAULT 0 COMMENT '优先级分数（越大越优先）',
    priority_level     INT          DEFAULT 0 COMMENT '优先级等级',
    status             TINYINT      NOT NULL DEFAULT 10 COMMENT '状态 10-等候 20-叫号中 30-办理中 40-完成 50-过号 60-取消 70-转窗',
    sequence           INT          NOT NULL COMMENT '当日业务顺序号',
    customer_name      VARCHAR(64)  COMMENT '客户姓名',
    customer_phone     VARCHAR(32)  COMMENT '客户手机号',
    customer_id_card   VARCHAR(32)  COMMENT '客户身份证号',
    passed_count       INT          DEFAULT 0 COMMENT '过号次数',
    transfer_from_window_id BIGINT  COMMENT '转移来源窗口ID',
    fetch_time         DATETIME     COMMENT '取号时间',
    first_call_time    DATETIME     COMMENT '首次叫号时间',
    last_call_time     DATETIME     COMMENT '最后叫号时间',
    start_process_time DATETIME     COMMENT '开始办理时间',
    complete_time      DATETIME     COMMENT '办理完成时间',
    created_at         DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at         DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_ticket_no (ticket_no),
    KEY idx_hall_biz_status (hall_id, biz_id, status),
    KEY idx_customer (customer_phone),
    KEY idx_fetch_date (fetch_time)
) ENGINE=InnoDB COMMENT='排队号（取号记录）';

CREATE TABLE IF NOT EXISTS gqp_queue_snapshot (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    hall_id        BIGINT  NOT NULL,
    biz_id         BIGINT  NOT NULL,
    stat_date      DATE    NOT NULL COMMENT '统计日期',
    waiting_count  INT     DEFAULT 0,
    processing_count INT   DEFAULT 0,
    completed_count INT   DEFAULT 0,
    passed_count   INT     DEFAULT 0,
    avg_wait_minutes INT   DEFAULT 0,
    snapshot_time  DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_hall_date (hall_id, stat_date)
) ENGINE=InnoDB COMMENT='队列快照';

CREATE TABLE IF NOT EXISTS gqp_daily_sequence (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    hall_id        BIGINT  NOT NULL,
    biz_id         BIGINT  NOT NULL,
    stat_date      DATE    NOT NULL,
    current_seq    BIGINT  DEFAULT 0 COMMENT '当前总序号',
    onsite_seq     BIGINT  DEFAULT 0,
    appointment_seq BIGINT DEFAULT 0,
    vip_seq        BIGINT  DEFAULT 0,
    UNIQUE KEY uk_hall_biz_date (hall_id, biz_id, stat_date)
) ENGINE=InnoDB COMMENT='每日序号计数器';

-- ============ 3. 叫号流转模块 ============

CREATE TABLE IF NOT EXISTS gqp_call_record (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_id   BIGINT       NOT NULL COMMENT '票号ID',
    ticket_no   VARCHAR(64)  NOT NULL,
    display_no  VARCHAR(32)  NOT NULL,
    hall_id     BIGINT       NOT NULL,
    window_id   BIGINT       NOT NULL,
    window_no   VARCHAR(16)  NOT NULL,
    staff_id    BIGINT       COMMENT '叫号人ID',
    staff_name  VARCHAR(64)  COMMENT '叫号人姓名',
    call_type   TINYINT      DEFAULT 1 COMMENT '叫号类型 1-顺序 2-指定 3-重叫',
    call_count  INT          DEFAULT 1 COMMENT '该票号叫号次数',
    call_time   DATETIME     DEFAULT CURRENT_TIMESTAMP,
    KEY idx_ticket (ticket_id),
    KEY idx_window_time (window_id, call_time)
) ENGINE=InnoDB COMMENT='叫号记录';

-- ============ 4. 预约管理模块 ============

CREATE TABLE IF NOT EXISTS gqp_appointment (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    appointment_no    VARCHAR(64)  NOT NULL COMMENT '预约编号',
    hall_id           BIGINT       NOT NULL,
    biz_id            BIGINT       NOT NULL,
    biz_code          VARCHAR(32)  NOT NULL,
    biz_name          VARCHAR(128) NOT NULL,
    window_id         BIGINT       COMMENT '指定窗口ID',
    customer_id       BIGINT       COMMENT '客户ID',
    customer_name     VARCHAR(64)  NOT NULL,
    customer_phone    VARCHAR(32)  NOT NULL,
    customer_id_card  VARCHAR(32)  COMMENT '身份证号',
    appointment_date  DATE         NOT NULL COMMENT '预约日期',
    start_time        TIME         NOT NULL COMMENT '开始时间',
    end_time          TIME         NOT NULL COMMENT '结束时间',
    status            TINYINT      DEFAULT 10 COMMENT '状态 10-待核销 20-已核销 30-爽约 40-取消 50-过期',
    ticket_id         BIGINT       COMMENT '核销后生成的票号ID',
    check_in_time     DATETIME     COMMENT '核销时间',
    remark            VARCHAR(256) COMMENT '备注',
    created_at        DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_appointment_no (appointment_no),
    KEY idx_phone_date (customer_phone, appointment_date),
    KEY idx_hall_biz_date (hall_id, biz_id, appointment_date)
) ENGINE=InnoDB COMMENT='预约记录';

CREATE TABLE IF NOT EXISTS gqp_appointment_slot (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    hall_id          BIGINT  NOT NULL,
    biz_id           BIGINT  NOT NULL,
    window_id        BIGINT  COMMENT '指定窗口，NULL表示不限窗口',
    slot_date        DATE    NOT NULL,
    start_time       TIME    NOT NULL,
    end_time         TIME    NOT NULL,
    total_capacity   INT     DEFAULT 10 COMMENT '总容量',
    reserved_count   INT     DEFAULT 0 COMMENT '已预约数',
    onsite_reserved  INT     DEFAULT 0 COMMENT '现场预约占用',
    status           TINYINT DEFAULT 1 COMMENT '1-可预约 0-关闭',
    UNIQUE KEY uk_slot (hall_id, biz_id, window_id, slot_date, start_time, end_time),
    KEY idx_available (hall_id, biz_id, slot_date, status)
) ENGINE=InnoDB COMMENT='预约时段库存';

CREATE TABLE IF NOT EXISTS gqp_no_show_record (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id     BIGINT       COMMENT '客户ID',
    customer_phone  VARCHAR(32)  NOT NULL,
    appointment_id  BIGINT       NOT NULL,
    hall_id         BIGINT       NOT NULL,
    no_show_count   INT          DEFAULT 1 COMMENT '累计爽约次数',
    last_no_show_time DATETIME   COMMENT '最近爽约时间',
    created_at      DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_phone (customer_phone)
) ENGINE=InnoDB COMMENT='爽约记录';

-- ============ 5. 统计报表模块 ============

CREATE TABLE IF NOT EXISTS gqp_daily_statistics (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    hall_id            BIGINT  NOT NULL,
    biz_id             BIGINT,
    window_id          BIGINT,
    stat_date          DATE    NOT NULL,
    total_issued       INT     DEFAULT 0,
    onsite_issued      INT     DEFAULT 0,
    appointment_issued INT     DEFAULT 0,
    vip_issued         INT     DEFAULT 0,
    completed_count    INT     DEFAULT 0,
    passed_count       INT     DEFAULT 0,
    cancelled_count    INT     DEFAULT 0,
    avg_wait_minutes   INT     DEFAULT 0,
    avg_handle_minutes INT     DEFAULT 0,
    max_wait_minutes   INT     DEFAULT 0,
    peak_hour          TINYINT COMMENT '高峰时段(0-23)',
    KEY idx_hall_date (hall_id, stat_date),
    KEY idx_biz_date (biz_id, stat_date)
) ENGINE=InnoDB COMMENT='每日统计';

-- ============ 6. 设备对接模块 ============

CREATE TABLE IF NOT EXISTS gqp_device (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    hall_id        BIGINT       NOT NULL,
    floor_id       BIGINT,
    window_id      BIGINT       COMMENT '绑定窗口',
    device_code    VARCHAR(64)  NOT NULL COMMENT '设备编码',
    device_name    VARCHAR(128) NOT NULL COMMENT '设备名称',
    device_type    TINYINT      NOT NULL COMMENT '设备类型 1-取号机 2-评价器 3-LED屏 4-语音播报 5-叫号器',
    ip_address     VARCHAR(64)  COMMENT 'IP地址',
    mac_address    VARCHAR(64)  COMMENT 'MAC地址',
    manufacturer   VARCHAR(128) COMMENT '厂商',
    model          VARCHAR(128) COMMENT '型号',
    status         TINYINT      DEFAULT 1 COMMENT '1-在线 0-离线',
    last_heartbeat DATETIME     COMMENT '最后心跳时间',
    created_at     DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_device_code (device_code),
    KEY idx_hall_type (hall_id, device_type)
) ENGINE=InnoDB COMMENT='设备管理';

-- ============ 初始化示例数据 ============

INSERT INTO gqp_service_hall (hall_code, hall_name, address, status) VALUES
('HALL001', '市政务服务中心', '人民路100号', 1),
('HALL002', '区政务服务中心', '解放路200号', 1);

INSERT INTO gqp_hall_floor (hall_id, floor_no, floor_name) VALUES
(1, 1, '一楼综合服务大厅'),
(1, 2, '二楼不动产专区'),
(2, 1, '一楼服务大厅');

INSERT INTO gqp_business_type (biz_code, biz_name, hall_id, category, avg_handle_minutes, status) VALUES
('A', '综合业务', 1, '综合类', 10, 1),
('B', '社保业务', 1, '人社类', 15, 1),
('C', '不动产登记', 1, '不动产类', 25, 1),
('D', '税务办理', 1, '税务类', 20, 1),
('E', '市场监管', 1, '市监类', 12, 1);

INSERT INTO gqp_staff (hall_id, staff_no, staff_name, position, status) VALUES
(1, 'S001', '张三', '窗口办事员', 1),
(1, 'S002', '李四', '窗口办事员', 1),
(1, 'S003', '王五', '窗口办事员', 1),
(1, 'S004', '赵六', '窗口办事员', 1);

INSERT INTO gqp_service_window (hall_id, floor_id, window_code, window_name, window_no, bind_biz_id, staff_id, staff_name, status) VALUES
(1, 1, 'W-A01', '综合业务1号窗口', 'A01', 1, 1, '张三', 1),
(1, 1, 'W-A02', '综合业务2号窗口', 'A02', 1, 2, '李四', 1),
(1, 1, 'W-B01', '社保业务窗口', 'B01', 2, NULL, NULL, 1),
(1, 2, 'W-C01', '不动产1号窗口', 'C01', 3, 3, '王五', 1),
(1, 2, 'W-D01', '税务窗口', 'D01', 4, NULL, NULL, 0);

INSERT INTO gqp_window_biz_rlt (window_id, biz_id, priority) VALUES
(1, 1, 1),
(2, 1, 1),
(2, 2, 2),
(3, 2, 1),
(4, 3, 1),
(5, 4, 1);

INSERT INTO gqp_device (hall_id, floor_id, window_id, device_code, device_name, device_type, ip_address, manufacturer, status) VALUES
(1, 1, NULL, 'TM-001', '一楼取号机', 1, '192.168.1.11', '证通', 1),
(1, 2, NULL, 'TM-002', '二楼取号机', 1, '192.168.1.12', '证通', 1),
(1, 1, 1, 'EV-001', 'A01评价器', 2, '192.168.1.21', '证通', 1),
(1, 1, 2, 'EV-002', 'A02评价器', 2, '192.168.1.22', '证通', 1),
(1, 1, NULL, 'LED-001', '一楼LED大屏', 3, '192.168.1.31', '海康', 1),
(1, 2, NULL, 'LED-002', '二楼LED大屏', 3, '192.168.1.32', '海康', 1),
(1, 1, NULL, 'VOICE-001', '一楼语音播报', 4, '192.168.1.41', '讯飞', 1);
