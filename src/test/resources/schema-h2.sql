--
-- XXL-JOB
-- Copyright (c) 2015-present, xuxueli.


-- ================== job group and registry ==================

CREATE TABLE `xxl_job_group`
(
    `id`                    INT                 NOT NULL AUTO_INCREMENT,
    `app_name`              VARCHAR(64)         NOT NULL,
    `title`                 VARCHAR(64)         NOT NULL,
    `address_type`          TINYINT             NOT NULL DEFAULT 0,
    `address_list`          TEXT                DEFAULT NULL,
    `access_token`          VARCHAR(255)        DEFAULT NULL,
    `update_time`           DATETIME            DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `i_app_name` (`app_name`) USING BTREE
);

CREATE TABLE `xxl_job_registry`
(
    `id`                    BIGINT              NOT NULL AUTO_INCREMENT,
    `registry_group`        VARCHAR(50)         NOT NULL,
    `registry_key`          VARCHAR(255)        NOT NULL,
    `registry_value`        VARCHAR(255)        NOT NULL,
    `update_time`           DATETIME            DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `i_g_k_v` (`registry_group`, `registry_key`, `registry_value`) USING BTREE
);

-- ================== job info ==================

CREATE TABLE `xxl_job_info`
(
    `id`                        INT                 NOT NULL AUTO_INCREMENT,
    `job_group`                 INT                 NOT NULL,
    `job_desc`                  VARCHAR(255)        NOT NULL,
    `author`                    VARCHAR(64)         DEFAULT NULL,
    `alarm_email`               VARCHAR(255)        DEFAULT NULL,
    `schedule_type`             VARCHAR(50)         NOT NULL DEFAULT 'NONE',
    `schedule_conf`             VARCHAR(128)        DEFAULT NULL,
    `misfire_strategy`          VARCHAR(50)         NOT NULL DEFAULT 'DO_NOTHING',
    `executor_route_strategy`   VARCHAR(50)         DEFAULT NULL,
    `executor_handler`          VARCHAR(255)        DEFAULT NULL,
    `executor_param`            TEXT                DEFAULT NULL,
    `executor_block_strategy`   VARCHAR(50)         DEFAULT NULL,
    `executor_timeout`          INT                 NOT NULL DEFAULT 0,
    `executor_fail_retry_count` INT                 NOT NULL DEFAULT 0,
    `glue_type`                 VARCHAR(50)         NOT NULL,
    `glue_source`               MEDIUMTEXT          DEFAULT NULL,
    `glue_remark`               VARCHAR(128)        DEFAULT NULL,
    `glue_updatetime`           DATETIME            DEFAULT NULL,
    `child_jobid`               VARCHAR(255)        DEFAULT NULL,
    `trigger_status`            TINYINT             NOT NULL DEFAULT 0,
    `trigger_last_time`         BIGINT              NOT NULL DEFAULT 0,
    `trigger_next_time`         BIGINT              NOT NULL DEFAULT 0,
    `add_time`                  DATETIME            DEFAULT NULL,
    `update_time`               DATETIME            DEFAULT NULL,
    PRIMARY KEY (`id`)
);

CREATE TABLE `xxl_job_logglue`
(
    `id`                        INT                 NOT NULL AUTO_INCREMENT,
    `job_id`                    INT                 NOT NULL,
    `glue_type`                 VARCHAR(50)         DEFAULT NULL,
    `glue_source`               MEDIUMTEXT          DEFAULT NULL,
    `glue_remark`               VARCHAR(128)        NOT NULL,
    `add_time`                  DATETIME            DEFAULT NULL,
    `update_time`               DATETIME            DEFAULT NULL,
    PRIMARY KEY (`id`)
);

-- ================== job log and report ==================

CREATE TABLE `xxl_job_log`
(
    `id`                        BIGINT              NOT NULL AUTO_INCREMENT,
    `job_group`                 INT                 NOT NULL,
    `job_id`                    INT                 NOT NULL,
    `executor_address`          VARCHAR(255)        DEFAULT NULL,
    `executor_handler`          VARCHAR(255)        DEFAULT NULL,
    `executor_param`            TEXT                DEFAULT NULL,
    `executor_sharding_param`   VARCHAR(20)         DEFAULT NULL,
    `executor_fail_retry_count` INT                 NOT NULL DEFAULT 0,
    `trigger_time`              DATETIME            DEFAULT NULL,
    `trigger_code`              INT                 NOT NULL,
    `trigger_msg`               TEXT                DEFAULT NULL,
    `handle_time`               DATETIME            DEFAULT NULL,
    `handle_code`               INT                 NOT NULL,
    `handle_msg`                TEXT                DEFAULT NULL,
    `alarm_status`              TINYINT             NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `i_trigger_time` (`trigger_time`),
    KEY `i_handle_code` (`handle_code`),
    KEY `i_job_group` (`job_group`),
    KEY `i_job_id` (`job_id`),
    KEY `i_alarm_status` (`alarm_status`)
);

CREATE TABLE `xxl_job_log_report`
(
    `id`                    INT             NOT NULL AUTO_INCREMENT,
    `trigger_day`           DATETIME        DEFAULT NULL,
    `running_count`         INT             NOT NULL DEFAULT 0,
    `suc_count`             INT             NOT NULL DEFAULT 0,
    `fail_count`            INT             NOT NULL DEFAULT 0,
    `update_time`           DATETIME        DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `i_trigger_day` (`trigger_day`) USING BTREE
);

-- ================== lock ==================

CREATE TABLE `xxl_job_lock`
(
    `lock_name` VARCHAR(50) NOT NULL,
    PRIMARY KEY (`lock_name`)
);

-- ================== user ==================

CREATE TABLE `xxl_job_user`
(
    `id`                INT                 NOT NULL AUTO_INCREMENT,
    `username`          VARCHAR(50)         NOT NULL,
    `password`          VARCHAR(100)        NOT NULL,
    `token`             VARCHAR(100)        DEFAULT NULL,
    `role`              TINYINT             NOT NULL,
    `permission`        VARCHAR(255)        DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `i_username` (`username`) USING BTREE
);


-- ================== for default data ==================


INSERT INTO `xxl_job_group`(`id`, `app_name`, `title`, `address_type`, `address_list`, `access_token`, `update_time`)
    VALUES (1, 'xxl-job-executor-sample', '通用执行器Sample', 0,  NULL, 'default_token', now()),
           (2, 'xxl-job-executor-sample-ai', 'AI执行器Sample', 0, NULL, 'default_token', now());

INSERT INTO `xxl_job_info`(`id`, `job_group`, `job_desc`, `add_time`, `update_time`, `author`, `alarm_email`,
                           `schedule_type`, `schedule_conf`, `misfire_strategy`, `executor_route_strategy`,
                           `executor_handler`, `executor_param`, `executor_block_strategy`, `executor_timeout`,
                           `executor_fail_retry_count`, `glue_type`, `glue_source`, `glue_remark`, `glue_updatetime`,
                           `child_jobid`)
VALUES (1, 1, '示例任务01', now(), now(), 'XXL', '', 'CRON', '0 0 0 * * ?',
        'DO_NOTHING', 'FIRST', 'demoJobHandler', '', 'SERIAL_EXECUTION', 0, 0, 'BEAN', '', 'GLUE代码初始化',
        now(), '');

INSERT INTO `xxl_job_user`(`id`, `username`, `password`, `role`, `permission`)
VALUES (1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', 1, NULL);

INSERT INTO `xxl_job_lock` (`lock_name`)
VALUES ('schedule_lock');

commit;
