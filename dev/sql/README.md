# mysql docker部署

### 1. 运行容器

```shell
docker run -itd --name mysql -p 3306:3306 --restart=always -e MYSQL_ROOT_PASSWORD=2001@Lsl mysql
```

### 2. 导入sql

```shell
# 1.拷贝SQL文件到mysql容器中
docker cp increment-backup.sql mysql:/increment-backup.sql

# 2. 创建数据库
docker exec -it mysql bash
# 查看文件
ls 
# 输入密码2001@Lsl
mysql -u root -p 

mysql> create database backup;
mysql> use backup;

# 3.登陆控制台执行source 命令
mysql> source increment-backup.sql
mysql> show tables;

```

