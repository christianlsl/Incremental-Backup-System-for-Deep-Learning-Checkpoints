-- MySQL dump 10.13  Distrib 8.0.35, for Win64 (x86_64)
--
-- Host: 47.96.125.121    Database: backup
-- ------------------------------------------------------
-- Server version	9.1.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `backup_file`
--

DROP TABLE IF EXISTS `backup_file`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `backup_file` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `file_name` varchar(300) DEFAULT NULL COMMENT '文件名称',
  `backup_source_id` bigint DEFAULT NULL COMMENT '数据源id',
  `backup_target_id` bigint DEFAULT NULL COMMENT '备份目标目录id',
  `source_file_path` varchar(1024) DEFAULT NULL COMMENT '数据源根目录',
  `target_file_path` varchar(1024) DEFAULT NULL COMMENT '备份目标目录根目录',
  `file_suffix` varchar(30) DEFAULT NULL COMMENT '文件后缀',
  `file_length` bigint DEFAULT NULL COMMENT '文件大小 byte',
  `file_length_after_compress` bigint DEFAULT NULL COMMENT '压缩后文件大小 byte',
  `is_compress` tinyint DEFAULT NULL COMMENT '是否压缩',
  `father_id` bigint DEFAULT NULL COMMENT '父文件夹id',
  `backup_num` int DEFAULT NULL COMMENT '备份次数',
  `file_type` tinyint DEFAULT NULL COMMENT '文件类型 0：目录 1：文件',
  `is_contain_file` tinyint DEFAULT NULL COMMENT '是否包含子文件 0：不包含 1：包含',
  `last_backup_time` datetime DEFAULT NULL COMMENT '最后一次备份时间',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `source_server_id` bigint DEFAULT NULL COMMENT '备份数据源服务器id',
  `target_server_id` bigint DEFAULT NULL COMMENT '备份目标服务器id',
  PRIMARY KEY (`id`),
  KEY `idx_file_bf` (`backup_source_id`,`father_id`),
  KEY `backup_file_backup_target_id_fk` (`backup_target_id`),
  CONSTRAINT `backup_file_backup_source_id_fk` FOREIGN KEY (`backup_source_id`) REFERENCES `backup_source` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `backup_file_backup_target_id_fk` FOREIGN KEY (`backup_target_id`) REFERENCES `backup_target` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=7394834285837942785 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `backup_file_0`
--

DROP TABLE IF EXISTS `backup_file_0`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `backup_file_0` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `file_name` varchar(300) DEFAULT NULL COMMENT '文件名称',
  `backup_source_id` bigint DEFAULT NULL COMMENT '数据源id',
  `backup_target_id` bigint DEFAULT NULL COMMENT '备份目标目录id',
  `source_file_path` varchar(1024) DEFAULT NULL COMMENT '数据源根目录',
  `target_file_path` varchar(1024) DEFAULT NULL COMMENT '备份目标目录根目录',
  `file_suffix` varchar(30) DEFAULT NULL COMMENT '文件后缀',
  `file_length` bigint DEFAULT NULL COMMENT '文件大小 byte',
  `file_length_after_compress` bigint DEFAULT NULL COMMENT '压缩后文件大小 byte',
  `is_compress` tinyint DEFAULT NULL COMMENT '是否压缩',
  `father_id` bigint DEFAULT NULL COMMENT '父文件夹id',
  `backup_num` int DEFAULT NULL COMMENT '备份次数',
  `file_type` tinyint DEFAULT NULL COMMENT '文件类型 0：目录 1：文件',
  `is_contain_file` tinyint DEFAULT NULL COMMENT '是否包含子文件 0：不包含 1：包含',
  `last_backup_time` datetime DEFAULT NULL COMMENT '最后一次备份时间',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `source_server_id` bigint DEFAULT NULL COMMENT '备份数据源服务器id',
  `target_server_id` bigint DEFAULT NULL COMMENT '备份目标服务器id',
  PRIMARY KEY (`id`),
  KEY `idx_file_bf` (`backup_source_id`,`father_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `backup_file_1`
--

DROP TABLE IF EXISTS `backup_file_1`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `backup_file_1` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `file_name` varchar(300) DEFAULT NULL COMMENT '文件名称',
  `backup_source_id` bigint DEFAULT NULL COMMENT '数据源id',
  `backup_target_id` bigint DEFAULT NULL COMMENT '备份目标目录id',
  `source_file_path` varchar(1024) DEFAULT NULL COMMENT '数据源根目录',
  `target_file_path` varchar(1024) DEFAULT NULL COMMENT '备份目标目录根目录',
  `file_suffix` varchar(30) DEFAULT NULL COMMENT '文件后缀',
  `file_length` bigint DEFAULT NULL COMMENT '文件大小 byte',
  `file_length_after_compress` bigint DEFAULT NULL COMMENT '压缩后文件大小 byte',
  `is_compress` tinyint DEFAULT NULL COMMENT '是否压缩',
  `father_id` bigint DEFAULT NULL COMMENT '父文件夹id',
  `backup_num` int DEFAULT NULL COMMENT '备份次数',
  `file_type` tinyint DEFAULT NULL COMMENT '文件类型 0：目录 1：文件',
  `is_contain_file` tinyint DEFAULT NULL COMMENT '是否包含子文件 0：不包含 1：包含',
  `last_backup_time` datetime DEFAULT NULL COMMENT '最后一次备份时间',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `source_server_id` bigint DEFAULT NULL COMMENT '备份数据源服务器id',
  `target_server_id` bigint DEFAULT NULL COMMENT '备份目标服务器id',
  PRIMARY KEY (`id`),
  KEY `idx_file_bf` (`backup_source_id`,`father_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `backup_file_2`
--

DROP TABLE IF EXISTS `backup_file_2`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `backup_file_2` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `file_name` varchar(300) DEFAULT NULL COMMENT '文件名称',
  `backup_source_id` bigint DEFAULT NULL COMMENT '数据源id',
  `backup_target_id` bigint DEFAULT NULL COMMENT '备份目标目录id',
  `source_file_path` varchar(1024) DEFAULT NULL COMMENT '数据源根目录',
  `target_file_path` varchar(1024) DEFAULT NULL COMMENT '备份目标目录根目录',
  `file_suffix` varchar(30) DEFAULT NULL COMMENT '文件后缀',
  `file_length` bigint DEFAULT NULL COMMENT '文件大小 byte',
  `file_length_after_compress` bigint DEFAULT NULL COMMENT '压缩后文件大小 byte',
  `is_compress` tinyint DEFAULT NULL COMMENT '是否压缩',
  `father_id` bigint DEFAULT NULL COMMENT '父文件夹id',
  `backup_num` int DEFAULT NULL COMMENT '备份次数',
  `file_type` tinyint DEFAULT NULL COMMENT '文件类型 0：目录 1：文件',
  `is_contain_file` tinyint DEFAULT NULL COMMENT '是否包含子文件 0：不包含 1：包含',
  `last_backup_time` datetime DEFAULT NULL COMMENT '最后一次备份时间',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `source_server_id` bigint DEFAULT NULL COMMENT '备份数据源服务器id',
  `target_server_id` bigint DEFAULT NULL COMMENT '备份目标服务器id',
  PRIMARY KEY (`id`),
  KEY `idx_file_bf` (`backup_source_id`,`father_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7357683524236738571 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `backup_file_3`
--

DROP TABLE IF EXISTS `backup_file_3`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `backup_file_3` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `file_name` varchar(300) DEFAULT NULL COMMENT '文件名称',
  `backup_source_id` bigint DEFAULT NULL COMMENT '数据源id',
  `backup_target_id` bigint DEFAULT NULL COMMENT '备份目标目录id',
  `source_file_path` varchar(1024) DEFAULT NULL COMMENT '数据源根目录',
  `target_file_path` varchar(1024) DEFAULT NULL COMMENT '备份目标目录根目录',
  `file_suffix` varchar(30) DEFAULT NULL COMMENT '文件后缀',
  `file_length` bigint DEFAULT NULL COMMENT '文件大小 byte',
  `file_length_after_compress` bigint DEFAULT NULL COMMENT '压缩后文件大小 byte',
  `is_compress` tinyint DEFAULT NULL COMMENT '是否压缩',
  `father_id` bigint DEFAULT NULL COMMENT '父文件夹id',
  `backup_num` int DEFAULT NULL COMMENT '备份次数',
  `file_type` tinyint DEFAULT NULL COMMENT '文件类型 0：目录 1：文件',
  `is_contain_file` tinyint DEFAULT NULL COMMENT '是否包含子文件 0：不包含 1：包含',
  `last_backup_time` datetime DEFAULT NULL COMMENT '最后一次备份时间',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `source_server_id` bigint DEFAULT NULL COMMENT '备份数据源服务器id',
  `target_server_id` bigint DEFAULT NULL COMMENT '备份目标服务器id',
  PRIMARY KEY (`id`),
  KEY `idx_file_bf` (`backup_source_id`,`father_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `backup_file_4`
--

DROP TABLE IF EXISTS `backup_file_4`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `backup_file_4` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `file_name` varchar(300) DEFAULT NULL COMMENT '文件名称',
  `backup_source_id` bigint DEFAULT NULL COMMENT '数据源id',
  `backup_target_id` bigint DEFAULT NULL COMMENT '备份目标目录id',
  `source_file_path` varchar(1024) DEFAULT NULL COMMENT '数据源根目录',
  `target_file_path` varchar(1024) DEFAULT NULL COMMENT '备份目标目录根目录',
  `file_suffix` varchar(30) DEFAULT NULL COMMENT '文件后缀',
  `file_length` bigint DEFAULT NULL COMMENT '文件大小 byte',
  `file_length_after_compress` bigint DEFAULT NULL COMMENT '压缩后文件大小 byte',
  `is_compress` tinyint DEFAULT NULL COMMENT '是否压缩',
  `father_id` bigint DEFAULT NULL COMMENT '父文件夹id',
  `backup_num` int DEFAULT NULL COMMENT '备份次数',
  `file_type` tinyint DEFAULT NULL COMMENT '文件类型 0：目录 1：文件',
  `is_contain_file` tinyint DEFAULT NULL COMMENT '是否包含子文件 0：不包含 1：包含',
  `last_backup_time` datetime DEFAULT NULL COMMENT '最后一次备份时间',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `source_server_id` bigint DEFAULT NULL COMMENT '备份数据源服务器id',
  `target_server_id` bigint DEFAULT NULL COMMENT '备份目标服务器id',
  PRIMARY KEY (`id`),
  KEY `idx_file_bf` (`backup_source_id`,`father_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `backup_file_history`
--

DROP TABLE IF EXISTS `backup_file_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `backup_file_history` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `backup_file_id` bigint DEFAULT NULL COMMENT '备份文件id',
  `backup_source_id` bigint DEFAULT NULL COMMENT '数据源id',
  `backup_source_file_path` varchar(4096) DEFAULT NULL COMMENT '源文件路径',
  `modify_time` bigint DEFAULT NULL COMMENT '文件修改时间',
  `file_size` bigint DEFAULT NULL COMMENT '文件大小 byte',
  `backup_start_time` datetime DEFAULT NULL COMMENT '备份开始时间',
  `backup_end_time` datetime DEFAULT NULL COMMENT '备份结束时间',
  `backup_target_file_path` varchar(4096) DEFAULT NULL COMMENT '文件备份后所在路径',
  `backup_target_root_id` bigint DEFAULT NULL COMMENT '备份目标目录id',
  `md5` char(64) DEFAULT NULL COMMENT '文件输入流对应的MD5，用来判断文件是否修改',
  `backup_task_id` bigint DEFAULT NULL COMMENT '所属备份任务id',
  PRIMARY KEY (`id`),
  KEY `idx_history_b` (`backup_file_id`),
  KEY `backup_file_history_backup_source_id_fk` (`backup_source_id`),
  CONSTRAINT `backup_file_history_backup_source_id_fk` FOREIGN KEY (`backup_source_id`) REFERENCES `backup_source` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7394834286124204037 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `backup_file_history_0`
--

DROP TABLE IF EXISTS `backup_file_history_0`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `backup_file_history_0` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `backup_file_id` bigint DEFAULT NULL COMMENT '备份文件id',
  `backup_source_id` bigint DEFAULT NULL COMMENT '数据源id',
  `backup_source_file_path` varchar(4096) DEFAULT NULL COMMENT '源文件路径',
  `modify_time` bigint DEFAULT NULL COMMENT '文件修改时间',
  `file_size` bigint DEFAULT NULL COMMENT '文件大小 byte',
  `backup_start_time` datetime DEFAULT NULL COMMENT '备份开始时间',
  `backup_end_time` datetime DEFAULT NULL COMMENT '备份结束时间',
  `backup_target_file_path` varchar(4096) DEFAULT NULL COMMENT '文件备份后所在路径',
  `backup_target_root_id` bigint DEFAULT NULL COMMENT '备份目标目录id',
  `md5` char(64) DEFAULT NULL COMMENT '文件输入流对应的MD5，用来判断文件是否修改',
  `backup_task_id` bigint DEFAULT NULL COMMENT '所属备份任务id',
  PRIMARY KEY (`id`),
  KEY `idx_history_b` (`backup_file_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `backup_file_history_1`
--

DROP TABLE IF EXISTS `backup_file_history_1`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `backup_file_history_1` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `backup_file_id` bigint DEFAULT NULL COMMENT '备份文件id',
  `backup_source_id` bigint DEFAULT NULL COMMENT '数据源id',
  `backup_source_file_path` varchar(4096) DEFAULT NULL COMMENT '源文件路径',
  `modify_time` bigint DEFAULT NULL COMMENT '文件修改时间',
  `file_size` bigint DEFAULT NULL COMMENT '文件大小 byte',
  `backup_start_time` datetime DEFAULT NULL COMMENT '备份开始时间',
  `backup_end_time` datetime DEFAULT NULL COMMENT '备份结束时间',
  `backup_target_file_path` varchar(4096) DEFAULT NULL COMMENT '文件备份后所在路径',
  `backup_target_root_id` bigint DEFAULT NULL COMMENT '备份目标目录id',
  `md5` char(64) DEFAULT NULL COMMENT '文件输入流对应的MD5，用来判断文件是否修改',
  `backup_task_id` bigint DEFAULT NULL COMMENT '所属备份任务id',
  PRIMARY KEY (`id`),
  KEY `idx_history_b` (`backup_file_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `backup_file_history_2`
--

DROP TABLE IF EXISTS `backup_file_history_2`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `backup_file_history_2` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `backup_file_id` bigint DEFAULT NULL COMMENT '备份文件id',
  `backup_source_id` bigint DEFAULT NULL COMMENT '数据源id',
  `backup_source_file_path` varchar(4096) DEFAULT NULL COMMENT '源文件路径',
  `modify_time` bigint DEFAULT NULL COMMENT '文件修改时间',
  `file_size` bigint DEFAULT NULL COMMENT '文件大小 byte',
  `backup_start_time` datetime DEFAULT NULL COMMENT '备份开始时间',
  `backup_end_time` datetime DEFAULT NULL COMMENT '备份结束时间',
  `backup_target_file_path` varchar(4096) DEFAULT NULL COMMENT '文件备份后所在路径',
  `backup_target_root_id` bigint DEFAULT NULL COMMENT '备份目标目录id',
  `md5` char(64) DEFAULT NULL COMMENT '文件输入流对应的MD5，用来判断文件是否修改',
  `backup_task_id` bigint DEFAULT NULL COMMENT '所属备份任务id',
  PRIMARY KEY (`id`),
  KEY `idx_history_b` (`backup_file_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7357683524267147276 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `backup_file_history_3`
--

DROP TABLE IF EXISTS `backup_file_history_3`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `backup_file_history_3` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `backup_file_id` bigint DEFAULT NULL COMMENT '备份文件id',
  `backup_source_id` bigint DEFAULT NULL COMMENT '数据源id',
  `backup_source_file_path` varchar(4096) DEFAULT NULL COMMENT '源文件路径',
  `modify_time` bigint DEFAULT NULL COMMENT '文件修改时间',
  `file_size` bigint DEFAULT NULL COMMENT '文件大小 byte',
  `backup_start_time` datetime DEFAULT NULL COMMENT '备份开始时间',
  `backup_end_time` datetime DEFAULT NULL COMMENT '备份结束时间',
  `backup_target_file_path` varchar(4096) DEFAULT NULL COMMENT '文件备份后所在路径',
  `backup_target_root_id` bigint DEFAULT NULL COMMENT '备份目标目录id',
  `md5` char(64) DEFAULT NULL COMMENT '文件输入流对应的MD5，用来判断文件是否修改',
  `backup_task_id` bigint DEFAULT NULL COMMENT '所属备份任务id',
  PRIMARY KEY (`id`),
  KEY `idx_history_b` (`backup_file_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `backup_file_history_4`
--

DROP TABLE IF EXISTS `backup_file_history_4`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `backup_file_history_4` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `backup_file_id` bigint DEFAULT NULL COMMENT '备份文件id',
  `backup_source_id` bigint DEFAULT NULL COMMENT '数据源id',
  `backup_source_file_path` varchar(4096) DEFAULT NULL COMMENT '源文件路径',
  `modify_time` bigint DEFAULT NULL COMMENT '文件修改时间',
  `file_size` bigint DEFAULT NULL COMMENT '文件大小 byte',
  `backup_start_time` datetime DEFAULT NULL COMMENT '备份开始时间',
  `backup_end_time` datetime DEFAULT NULL COMMENT '备份结束时间',
  `backup_target_file_path` varchar(4096) DEFAULT NULL COMMENT '文件备份后所在路径',
  `backup_target_root_id` bigint DEFAULT NULL COMMENT '备份目标目录id',
  `md5` char(64) DEFAULT NULL COMMENT '文件输入流对应的MD5，用来判断文件是否修改',
  `backup_task_id` bigint DEFAULT NULL COMMENT '所属备份任务id',
  PRIMARY KEY (`id`),
  KEY `idx_history_b` (`backup_file_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `backup_source`
--

DROP TABLE IF EXISTS `backup_source`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `backup_source` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `root_path` varchar(4096) NOT NULL COMMENT '数据源根目录',
  `backup_name` varchar(200) DEFAULT NULL COMMENT '备份名称，可以写一些简介来标识',
  `backup_type` tinyint DEFAULT NULL COMMENT '备份类型 0：数据源的数据全部备份到多个目标目录中 1：数据源的数据分散备份到多个目标目录中',
  `backup_num` int DEFAULT NULL COMMENT '备份次数',
  `is_compress` tinyint DEFAULT NULL COMMENT '是否压缩',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `is_remote` tinyint(1) NOT NULL DEFAULT '0' COMMENT '0：不在服务器 1：在服务器 ',
  `remote_server_id` bigint DEFAULT NULL COMMENT '服务器id',
  PRIMARY KEY (`id`),
  KEY `backup_source_remote_server_id_fk` (`remote_server_id`),
  CONSTRAINT `backup_source_remote_server_id_fk` FOREIGN KEY (`remote_server_id`) REFERENCES `remote_server` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7394738297091653633 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `backup_target`
--

DROP TABLE IF EXISTS `backup_target`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `backup_target` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `backup_source_id` bigint DEFAULT NULL COMMENT '数据源id',
  `target_root_path` varchar(4096) DEFAULT NULL COMMENT '备份目标目录根目录',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `is_remote` tinyint(1) NOT NULL DEFAULT '0' COMMENT 'false：不在服务器 true：在服务器',
  `remote_server_id` bigint DEFAULT NULL COMMENT '服务器id',
  PRIMARY KEY (`id`),
  KEY `backup_target_remote_server_id_fk` (`remote_server_id`),
  CONSTRAINT `backup_target_remote_server_id_fk` FOREIGN KEY (`remote_server_id`) REFERENCES `remote_server` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7394818278762217473 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `backup_task`
--

DROP TABLE IF EXISTS `backup_task`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `backup_task` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `backup_source_root` varchar(4096) DEFAULT NULL COMMENT '数据源根目录',
  `backup_target_root` varchar(4096) DEFAULT NULL COMMENT '备份目标目录根目录(如果isRemote，则为remoteServerId@rootPath\n......)',
  `backup_status` int DEFAULT NULL COMMENT '状态 0：刚创建 1：正在执行备份 2：备份完成 3：备份失败',
  `total_file_num` int DEFAULT NULL COMMENT '总文件数量',
  `finish_file_num` int DEFAULT NULL COMMENT '已备份文件数量',
  `total_byte_num` bigint DEFAULT NULL COMMENT '总文件大小',
  `finish_byte_num` bigint DEFAULT NULL COMMENT '已备份文件大小',
  `end_time` datetime DEFAULT NULL COMMENT '备份结束时间',
  `create_time` datetime DEFAULT NULL COMMENT '备份开始时间',
  `update_time` datetime DEFAULT NULL,
  `backup_time` bigint DEFAULT NULL COMMENT '备份时间(ms)',
  `source_server_id` bigint DEFAULT NULL COMMENT '备份数据源服务器id',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7394898865528242177 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `remote_server`
--

DROP TABLE IF EXISTS `remote_server`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `remote_server` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `host` varchar(255) NOT NULL COMMENT '服务器地址',
  `port` int NOT NULL DEFAULT '22',
  `username` varchar(100) NOT NULL,
  `password_hash` varchar(255) DEFAULT NULL COMMENT 'bcrypt加密后的密码',
  `connection_name` varchar(100) DEFAULT NULL COMMENT '连接名称',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `connection_name` (`connection_name`),
  CONSTRAINT `remote_server_chk_1` CHECK ((`port` between 1 and 65535))
) ENGINE=InnoDB AUTO_INCREMENT=7394160952105500673 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `sys_param`
--

DROP TABLE IF EXISTS `sys_param`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_param` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(128) NOT NULL COMMENT '参数名称',
  `value` varchar(2000) DEFAULT NULL COMMENT '参数值',
  `description` varchar(1024) DEFAULT NULL COMMENT '参数描述',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=7391113767352795137 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-04-11  9:51:38
