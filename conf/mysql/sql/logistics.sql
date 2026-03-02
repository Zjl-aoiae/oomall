-- MySQL dump 10.13  Distrib 8.0.43, for Win64 (x86_64)
--
-- Host: mysql    Database: logistics
-- ------------------------------------------------------
-- Server version	9.2.0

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
-- Table structure for table `logistics_contract`
--

DROP TABLE IF EXISTS `logistics_contract`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `logistics_contract` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `logistics_id` int unsigned NOT NULL,
  `secret` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `creator` varchar(128) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `modifier` varchar(128) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `gmt_create` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `gmt_modified` timestamp NULL DEFAULT NULL,
  `invalid` tinyint NOT NULL DEFAULT '0',
  `priority` int NOT NULL DEFAULT '1000',
  `account` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `begin_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `end_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `quota` int DEFAULT NULL,
  `shop_id` int unsigned NOT NULL,
  `contract_region_id` int unsigned DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=102 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `logistics_contract`
--

LOCK TABLES `logistics_contract` WRITE;
/*!40000 ALTER TABLE `logistics_contract` DISABLE KEYS */;
INSERT INTO `logistics_contract` VALUES (31,1,'secret1','admin',NULL,'2022-12-02 11:32:34',NULL,0,3,'1111','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,16,NULL),(32,1,'secret1','admin',NULL,'2022-12-02 11:32:34',NULL,0,3,'1111','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,15,NULL),(33,1,'secret1','admin',NULL,'2022-12-02 11:32:34',NULL,0,3,'1111','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,13,NULL),(34,1,'secret1','admin',NULL,'2022-12-02 11:32:34',NULL,0,3,'1111','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,12,NULL),(35,1,'secret1','admin',NULL,'2022-12-02 11:32:34',NULL,0,3,'1111','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,11,NULL),(36,1,'secret1','admin',NULL,'2022-12-02 11:32:34',NULL,0,3,'1111','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,29,NULL),(37,1,'secret1','admin',NULL,'2022-12-02 11:32:34',NULL,0,3,'1111','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,27,NULL),(38,1,'secret1','admin',NULL,'2022-12-02 11:32:34',NULL,0,3,'1111','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,5,NULL),(39,1,'secret1','admin',NULL,'2022-12-02 11:32:34',NULL,0,3,'1111','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,24,NULL),(40,1,'secret1','admin',NULL,'2022-12-02 11:32:34',NULL,0,3,'1111','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,21,NULL),(41,1,'secret1','admin',NULL,'2022-12-02 11:32:34',NULL,0,3,'1111','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,1,NULL),(42,2,'secret2','admin',NULL,'2022-12-02 11:32:34',NULL,0,113,'2222','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,16,NULL),(43,2,'secret2','admin',NULL,'2022-12-02 11:32:34',NULL,0,113,'2222','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,15,NULL),(44,2,'secret2','admin',NULL,'2022-12-02 11:32:34',NULL,0,113,'2222','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,13,NULL),(45,2,'secret2','admin',NULL,'2022-12-02 11:32:34',NULL,0,113,'2222','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,12,NULL),(46,2,'secret2','admin',NULL,'2022-12-02 11:32:34',NULL,0,113,'2222','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,11,NULL),(47,2,'secret2','admin',NULL,'2022-12-02 11:32:34',NULL,0,113,'2222','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,29,NULL),(48,2,'secret2','admin',NULL,'2022-12-02 11:32:34',NULL,0,113,'2222','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,27,NULL),(49,2,'secret2','admin',NULL,'2022-12-02 11:32:34',NULL,0,113,'2222','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,5,NULL),(50,2,'secret2','admin',NULL,'2022-12-02 11:32:34',NULL,0,113,'2222','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,24,NULL),(51,2,'secret2','admin',NULL,'2022-12-02 11:32:34',NULL,0,113,'2222','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,21,NULL),(52,2,'secret2','admin',NULL,'2022-12-02 11:32:34',NULL,0,113,'2222','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,1,NULL),(53,3,'secret3','admin',NULL,'2022-12-02 11:32:34',NULL,1,2,'33333','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,16,NULL),(54,3,'secret3','admin',NULL,'2022-12-02 11:32:34',NULL,1,2,'33333','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,15,NULL),(55,3,'secret3','admin',NULL,'2022-12-02 11:32:34',NULL,1,2,'33333','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,13,NULL),(56,3,'secret3','admin',NULL,'2022-12-02 11:32:34',NULL,1,2,'33333','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,12,NULL),(57,3,'secret3','admin',NULL,'2022-12-02 11:32:34',NULL,1,2,'33333','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,11,NULL),(58,3,'secret3','admin',NULL,'2022-12-02 11:32:34',NULL,1,2,'33333','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,29,NULL),(59,3,'secret3','admin',NULL,'2022-12-02 11:32:34',NULL,1,2,'33333','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,27,NULL),(60,3,'secret3','admin',NULL,'2022-12-02 11:32:34',NULL,1,2,'33333','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,5,NULL),(61,3,'secret3','admin',NULL,'2022-12-02 11:32:34',NULL,1,2,'33333','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,24,NULL),(62,3,'secret3','admin',NULL,'2022-12-02 11:32:34',NULL,1,2,'33333','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,21,NULL),(63,3,'secret3','admin',NULL,'2022-12-02 11:32:34',NULL,1,2,'33333','2022-12-02 13:57:43','2034-12-02 10:34:03',NULL,1,NULL),(64,1,'secret1','admin',NULL,'2022-12-02 11:33:09',NULL,0,3,'444444','2022-12-02 13:57:58','2034-12-02 10:34:03',NULL,28,NULL),(65,1,'secret1','admin',NULL,'2022-12-02 11:33:09',NULL,0,3,'444444','2022-12-02 13:57:58','2034-12-02 10:34:03',NULL,26,NULL),(66,1,'secret1','admin',NULL,'2022-12-02 11:33:09',NULL,0,3,'444444','2022-12-02 13:57:58','2034-12-02 10:34:03',NULL,22,NULL),(67,1,'secret1','admin',NULL,'2022-12-02 11:33:09',NULL,0,3,'444444','2022-12-02 13:57:58','2034-12-02 10:34:03',NULL,2,NULL),(68,3,'secret3','admin',NULL,'2022-12-02 11:33:09',NULL,0,5,'555555','2022-12-02 13:57:58','2034-12-02 10:34:03',NULL,28,NULL),(69,3,'secret3','admin',NULL,'2022-12-02 11:33:09',NULL,0,5,'555555','2022-12-02 13:57:58','2034-12-02 10:34:03',NULL,26,NULL),(70,3,'secret3','admin',NULL,'2022-12-02 11:33:09',NULL,0,5,'555555','2022-12-02 13:57:58','2034-12-02 10:34:03',NULL,22,NULL),(71,3,'secret3','admin',NULL,'2022-12-02 11:33:09',NULL,0,5,'555555','2022-12-02 13:57:58','2034-12-02 10:34:03',NULL,2,NULL),(72,1,'secret1','admin',NULL,'2022-12-02 11:33:16',NULL,0,3,'666666','2022-12-02 13:58:09','2034-12-02 10:34:03',NULL,14,NULL),(73,1,'secret1','admin',NULL,'2022-12-02 11:33:16',NULL,0,3,'666666','2022-12-02 13:58:09','2034-12-02 10:34:03',NULL,23,NULL),(74,1,'secret1','admin',NULL,'2022-12-02 11:33:16',NULL,0,3,'666666','2022-12-02 13:58:09','2034-12-02 10:34:03',NULL,3,NULL),(75,2,'secret2','admin',NULL,'2022-12-02 11:33:16',NULL,0,4,'77777','2022-12-02 13:58:09','2034-12-02 10:34:03',NULL,14,NULL),(76,2,'secret2','admin',NULL,'2022-12-02 11:33:16',NULL,0,4,'77777','2022-12-02 13:58:09','2034-12-02 10:34:03',NULL,23,NULL),(77,2,'secret2','admin',NULL,'2022-12-02 11:33:16',NULL,0,4,'77777','2022-12-02 13:58:09','2034-12-02 10:34:03',NULL,3,NULL),(78,3,'secret3','admin',NULL,'2022-12-02 11:33:16',NULL,0,5,'88888','2022-12-02 13:58:09','2034-12-02 10:34:03',NULL,14,NULL),(79,3,'secret3','admin',NULL,'2022-12-02 11:33:16',NULL,0,5,'88888','2022-12-02 13:58:09','2034-12-02 10:34:03',NULL,23,NULL),(80,3,'secret3','admin',NULL,'2022-12-02 11:33:16',NULL,0,5,'88888','2022-12-02 13:58:09','2034-12-02 10:34:03',NULL,3,NULL),(81,1,'secret1','admin',NULL,'2022-12-02 11:33:22',NULL,0,3,'99999','2022-12-02 13:58:16','2034-12-02 10:34:03',NULL,4,NULL),(82,2,'secret2','admin',NULL,'2022-12-02 11:33:22',NULL,0,4,'00000','2022-12-02 13:58:16','2034-12-02 10:34:03',NULL,4,NULL),(83,3,'secret3','admin',NULL,'2022-12-02 11:33:22',NULL,0,5,'122222','2022-12-02 13:58:16','2034-12-02 10:34:03',NULL,4,NULL),(84,1,'secret1','admin',NULL,'2022-12-02 11:33:28',NULL,0,3,'33333','2022-12-02 13:58:22','2034-12-02 10:34:03',NULL,25,NULL),(85,2,'secret2','admin',NULL,'2022-12-02 11:33:28',NULL,0,4,'44','2022-12-02 13:58:22','2034-12-02 10:34:03',NULL,25,NULL),(86,3,'secret3','admin',NULL,'2022-12-02 11:33:28',NULL,0,123,'erwerw','2022-12-02 13:58:22','2034-12-02 10:34:03',NULL,25,NULL),(87,1,'secret1','admin',NULL,'2022-12-02 11:33:34',NULL,1,3,'2222','2022-12-02 13:58:29','2034-12-02 10:34:03',NULL,6,NULL),(88,2,'secret2','admin',NULL,'2022-12-02 11:33:34',NULL,0,4,'fdsdfsdf','2022-12-02 13:58:29','2034-12-02 10:34:03',NULL,6,NULL),(89,3,'secret3','admin',NULL,'2022-12-02 11:33:34',NULL,0,3,'dsgadfgsdfg','2022-12-02 13:58:29','2034-12-02 10:34:03',NULL,6,NULL),(90,1,'secret1','admin',NULL,'2022-12-02 11:33:40',NULL,0,35,'qweqweSFsad','2022-12-02 13:58:37','2034-12-02 10:34:03',NULL,7,NULL),(91,2,'secret2','admin',NULL,'2022-12-02 11:33:40',NULL,0,44,'dfgdsfnghgfh','2022-12-02 13:58:37','2034-12-02 10:34:03',NULL,7,NULL),(92,3,'secret3','admin',NULL,'2022-12-02 11:33:40',NULL,0,5,'dsfgsgdg','2022-12-02 13:58:37','2034-12-02 10:34:03',NULL,7,NULL),(93,1,'secret1','admin',NULL,'2022-12-02 11:33:46',NULL,0,23,'etrwertfgsfdb','2022-12-02 13:58:43','2034-12-02 10:34:03',NULL,8,NULL),(94,2,'secret2','admin',NULL,'2022-12-02 11:33:46',NULL,0,4,'zcxbgreert','2022-12-02 13:58:43','2034-12-02 10:34:03',NULL,8,NULL),(95,3,'secret3','admin',NULL,'2022-12-02 11:33:46',NULL,1,10,'23wq5rwefsw','2022-12-02 13:58:43','2034-12-02 10:34:03',NULL,8,NULL),(96,1,'secret1','admin',NULL,'2022-12-02 11:33:52',NULL,0,3,'sdfwetwret','2022-12-02 13:58:50','2034-12-02 10:34:03',NULL,9,NULL),(97,2,'secret2','admin',NULL,'2022-12-02 11:33:52',NULL,0,4,'shyery','2022-12-02 13:58:50','2034-12-02 10:34:03',NULL,9,NULL),(98,3,'secret3','admin',NULL,'2022-12-02 11:33:52',NULL,0,5,'afhddfsh','2022-12-02 13:58:50','2034-12-02 10:34:03',NULL,9,NULL),(99,1,'secret1','admin',NULL,'2022-12-02 11:33:57',NULL,0,5,'werWEGFDS','2022-12-02 13:58:56','2034-12-02 10:34:03',NULL,10,NULL),(100,2,'secret2','admin',NULL,'2022-12-02 11:33:57',NULL,0,4,'DFAHAET','2022-12-02 13:58:56','2034-12-02 10:34:03',NULL,10,NULL),(101,3,'secret3','admin',NULL,'2022-12-02 11:33:57',NULL,0,22,'AWERWAERAR','2022-12-02 13:58:56','2034-12-02 10:34:03',NULL,10,NULL);
/*!40000 ALTER TABLE `logistics_contract` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `logistics_contract_region`
--

DROP TABLE IF EXISTS `logistics_contract_region`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `logistics_contract_region` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `region_id` bigint NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=33 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `logistics_contract_region`
--

LOCK TABLES `logistics_contract_region` WRITE;
/*!40000 ALTER TABLE `logistics_contract_region` DISABLE KEYS */;
INSERT INTO `logistics_contract_region` VALUES (1,1),(2,1),(3,1),(4,1),(5,1),(6,1),(7,7362),(8,1),(9,99537),(10,420824),(11,13267),(12,483250),(13,191019),(14,191019),(15,285860),(16,367395),(17,99537),(18,99537),(19,115224),(20,133208),(21,420824),(22,13267),(23,13267),(24,244377),(25,285860),(32,483250);
/*!40000 ALTER TABLE `logistics_contract_region` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `logistics_logistics`
--

DROP TABLE IF EXISTS `logistics_logistics`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `logistics_logistics` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `app_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `creator` varchar(128) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `modifier` varchar(128) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `gmt_create` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `gmt_modified` timestamp NULL DEFAULT NULL,
  `sn_pattern` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `secret` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `logistics_class` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `app_account` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `logistics_logistics`
--

LOCK TABLES `logistics_logistics` WRITE;
/*!40000 ALTER TABLE `logistics_logistics` DISABLE KEYS */;
INSERT INTO `logistics_logistics` VALUES (1,'顺丰快递','SF1001','admin',NULL,'2022-12-02 18:59:35',NULL,'^SF[A-Za-z0-9-]{4,35}$','sadfsdf','sFAdaptor','sadfsfsdf'),(2,'中通快递','ZTO0002','admin',NULL,'2022-12-02 19:07:09',NULL,'^ZTO[0-9]{12}$','asfwERWER','zTOAdaptor','fdagdfgsafgafsdf'),(3,'极兔速递','JT11122','admin',NULL,'2022-12-02 19:09:32',NULL,'^JT[0-9]{13}$','SDAGSDGWER','jTAdaptor','sadtwetrwrewer');
/*!40000 ALTER TABLE `logistics_logistics` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `logistics_undeliverable`
--

DROP TABLE IF EXISTS `logistics_undeliverable`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `logistics_undeliverable` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `region_id` int unsigned NOT NULL,
  `begin_time` timestamp NOT NULL,
  `end_time` timestamp NOT NULL,
  `creator` varchar(128) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `modifier` varchar(128) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `gmt_create` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `gmt_modified` timestamp NULL DEFAULT NULL,
  `logistics_id` int unsigned DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `logistics_undeliverable`
--

LOCK TABLES `logistics_undeliverable` WRITE;
/*!40000 ALTER TABLE `logistics_undeliverable` DISABLE KEYS */;
INSERT INTO `logistics_undeliverable` VALUES (1,483250,'2022-12-02 22:28:43','2023-12-02 22:28:49','admin',NULL,'2022-12-02 14:29:21',NULL,1);
/*!40000 ALTER TABLE `logistics_undeliverable` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-02-05  9:35:32
