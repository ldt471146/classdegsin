-- MySQL dump 10.13  Distrib 8.0.27, for Win64 (x86_64)
--
-- Host: localhost    Database: fitness_test
-- ------------------------------------------------------
-- Server version	8.0.27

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
-- Current Database: `fitness_test`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `fitness_test` /*!40100 DEFAULT CHARACTER SET utf8 */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `fitness_test`;

--
-- Table structure for table `audit_log`
--

DROP TABLE IF EXISTS `audit_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `audit_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `action` varchar(255) DEFAULT NULL,
  `details` varchar(255) DEFAULT NULL,
  `resource` varchar(255) DEFAULT NULL,
  `timestamp` datetime(6) DEFAULT NULL,
  `username` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `audit_log`
--

LOCK TABLES `audit_log` WRITE;
/*!40000 ALTER TABLE `audit_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `audit_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `collect_templates`
--

DROP TABLE IF EXISTS `collect_templates`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `collect_templates` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `class_id` varchar(255) DEFAULT NULL,
  `note` varchar(255) DEFAULT NULL,
  `owner_username` varchar(255) DEFAULT NULL,
  `template_name` varchar(255) DEFAULT NULL,
  `test_item` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `collect_templates`
--

LOCK TABLES `collect_templates` WRITE;
/*!40000 ALTER TABLE `collect_templates` DISABLE KEYS */;
INSERT INTO `collect_templates` VALUES (1,'计算机1班','周四联调模板','admin','计算机1班 肺活量',''),(2,'计算机科学与技术','','teacher','计算机1版 50米','50米跑');
/*!40000 ALTER TABLE `collect_templates` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `fitness_data`
--

DROP TABLE IF EXISTS `fitness_data`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `fitness_data` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `class_id` varchar(255) DEFAULT NULL,
  `data_source` varchar(255) DEFAULT NULL,
  `height` double DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `score` double DEFAULT NULL,
  `student_id` varchar(255) DEFAULT NULL,
  `test_date` datetime(6) DEFAULT NULL,
  `test_item` varchar(255) DEFAULT NULL,
  `weight` double DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `fitness_data`
--

LOCK TABLES `fitness_data` WRITE;
/*!40000 ALTER TABLE `fitness_data` DISABLE KEYS */;
INSERT INTO `fitness_data` VALUES (1,'计算机1班','manual',182.59578520219085,'李明',94.23007733379876,'2021001','2026-02-26 10:54:26.555113','50米跑',64.42956542130966),(2,'计算机1班','manual',180.91352554763822,'李明',90.39164465400697,'2021001','2026-03-18 10:54:26.584120','立定跳远',74.81192107744371),(3,'计算机1班','manual',166.04372641345122,'李明',94.0075902572609,'2021001','2026-02-28 10:54:26.610663','仰卧起坐',62.02948016438791),(4,'计算机1班','manual',183.73409453728013,'李明',76.93672938560893,'2021001','2026-03-20 10:54:26.618574','引体向上',68.68600469431622),(5,'计算机1班','manual',181.86868074230108,'王芳',83.49618640684193,'2021002','2026-03-07 10:54:26.636481','50米跑',68.67060283799383),(6,'计算机1班','manual',183.04095963014228,'王芳',83.77427411461325,'2021002','2026-03-18 10:54:26.655185','立定跳远',58.167686517910674),(7,'计算机1班','manual',172.46094553956505,'王芳',85.89846988772511,'2021002','2026-03-10 10:54:26.672186','仰卧起坐',71.86744660291144),(8,'计算机1班','manual',184.6539801560026,'王芳',88.34796784490806,'2021002','2026-03-14 10:54:26.701617','引体向上',58.99171590176895),(9,'计算机1班','manual',182.89712469734604,'张伟',94.35731163428582,'2021003','2026-03-23 10:54:26.717861','50米跑',65.01962018689919),(10,'计算机1班','manual',166.45234837069523,'张伟',77.03965458644043,'2021003','2026-03-03 10:54:26.730094','立定跳远',71.8919457715935),(11,'计算机1班','manual',172.39400823966469,'张伟',76.06521270145643,'2021003','2026-03-10 10:54:26.742427','仰卧起坐',71.99268825149143),(12,'计算机1班','manual',181.19138240191018,'张伟',84.56251246073617,'2021003','2026-03-24 10:54:26.750405','引体向上',69.35077272411861),(13,'计算机1班','device',175,'李明',88.8,'2021001','2026-03-25 14:00:00.000000','50米跑',65),(14,'计算机1班',NULL,177,'管理员复测',89.3,'20268888','2026-03-25 00:00:00.000000','肺活量测试',67.6),(15,'计算机1班',NULL,177,'管理员复测',89.3,'20268888','2026-03-25 00:00:00.000000','肺活量测试',67.6),(16,'云计算与大数据',NULL,179,'李小龙',10.3,'2022124099','2026-03-27 00:00:00.000000','50米跑',60);
/*!40000 ALTER TABLE `fitness_data` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `test_items`
--

DROP TABLE IF EXISTS `test_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `test_items` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `category` varchar(255) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `enabled` bit(1) DEFAULT NULL,
  `name` varchar(255) NOT NULL,
  `sort_order` int DEFAULT NULL,
  `unit` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_g7fl4bkiebev176mkgmi71j2p` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `test_items`
--

LOCK TABLES `test_items` WRITE;
/*!40000 ALTER TABLE `test_items` DISABLE KEYS */;
INSERT INTO `test_items` VALUES (1,'速度','短跑爆发力测试',_binary '','50米跑',1,'秒'),(2,'爆发力','下肢爆发力测试',_binary '','立定跳远',2,'厘米'),(3,'力量','核心力量测试',_binary '','仰卧起坐',3,'次'),(4,'力量','上肢力量测试',_binary '','引体向上',4,'次'),(5,'耐力','管理员联调创建的测试项目',_binary '','肺活量测试',99,'毫升'),(6,'速度','看谁跳的远',_binary '','三连跳',12,'米');
/*!40000 ALTER TABLE `test_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `class_id` varchar(255) DEFAULT NULL,
  `password` varchar(255) DEFAULT NULL,
  `real_name` varchar(255) DEFAULT NULL,
  `role` enum('STUDENT','TEACHER','ADMIN') DEFAULT NULL,
  `student_id` varchar(255) DEFAULT NULL,
  `username` varchar(255) DEFAULT NULL,
  `college` varchar(255) DEFAULT NULL,
  `avatar_url` varchar(255) DEFAULT NULL,
  `gender` varchar(255) DEFAULT NULL,
  `approval_status` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_users_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,NULL,'$2a$10$a8kZsIpmglgBE7inAoN12OX0achKQF6WiUZQhueatITA4/AySLa.e','管理员','ADMIN',NULL,'admin',NULL,NULL,NULL,'APPROVED'),(3,'','$2a$10$hCieEJXkSoiLQ0XjNxpuo.hCMFnHn3SbAqFMbOyVBl3Sxqq.XAYua','李明','STUDENT','2021001','student','admin','/uploads/avatars/student-5d9a7284-f068-4759-aef8-9e1bd5813e95.PNG','男','APPROVED'),(4,NULL,'$2a$10$.AMHZwYJrt0XM8ozAHc2l.3WXumkfe40ssnvYlgaKsdk8OZI4AHii','jom','STUDENT','2022124021','小明',NULL,NULL,NULL,'APPROVED'),(6,'嵌入式开发','$2a$10$o/yE1Za1T2lConcAPVBhvOLO1lXKFFKocruxtUWYO0a5FVe8gv5R.','小红花','STUDENT','2022124021','student3','计算机学院','/uploads/avatars/student3-cacf8437-0a81-4887-964c-2e950349f0cc.png','男','APPROVED'),(7,'嵌入式开发','$2a$10$tahSvsw6uBjVoplALfGoLOpOQoWAa05Uoe/pXEUl5wwZWRBdXvwCa','驴得水','TEACHER','','teacher_legacy_7','计算机学院',NULL,NULL,'APPROVED'),(8,'','$2a$10$q9jxrzBNcKLQalZEkt6z2.msGtKUfwuTQ8AESm7sdzcpgDljCNHOK','调试老师','TEACHER','','teacher_debug','计算机学院',NULL,'男','APPROVED'),(9,'','$2a$10$JpT0S.kYjRlb0Ze19DQ9O.6MPocrJHdz5PJO2i85lYmh4/cO6HTBO','张老师','TEACHER','','teacher','体育教研室',NULL,'男','APPROVED'),(10,NULL,'$2a$10$AOk/yCR2yQOgXDe5lTZfX.ZRA69.eMUPuWbx/dh4dZjkkn29jyMNm','待审核老师','TEACHER',NULL,'teacher_pending_20260325','体育教研室',NULL,'男','APPROVED'),(12,'云计算与大数据','$2a$10$z6VXsQrKk34yPs6oxbjEY.IP8UBTVhwVOJ5cA/7CA4n6TtRXvEkcm','11','STUDENT','123','student1','计算机学院','/uploads/avatars/student1-901c3dd6-af40-41e5-82f1-85645dc10eac.png','男','APPROVED'),(13,'云计算与大数据','$2a$10$/V.s8oDEUeWFdIFxI4oSyuzDayDZHDK2mjwel7eDBC6NmMYQBAEZe','李小龙','STUDENT','2022124099','user11','计算机学院','/uploads/avatars/user11-d934cd2b-f04c-483a-8111-4fba352c7af0.png','男','APPROVED');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'fitness_test'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-03-30  9:47:34
