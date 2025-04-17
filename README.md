# 项目概述

技术架构：SpringBoot、MySQL、SQLite、MybatisPlus、SharingSphere、Vue、Echarts(有时间再加)

项目描述：在信息化时代，个人重要数据日渐丰富，计算机硬盘有损坏风险，传统的拷贝粘贴备份方式效率较低，本系统通过识别文件是否修改来实现数据的增量备份，减少无效拷贝，保护硬盘寿命。

 - 为了满足用户的便利性或高性能需求，使用 MybatisPlus 整合 SQLite 和 MySQL 两种数据源供用户进行选择。
 - 结合文件大小、修改日期、MD5 码识别文件是否修改，使用缓冲区对备份数据进行批量存储，提高备份性能；使用 Gzip 压缩算法实现对文件的压缩，节约存储空间。
 - 对于单数据源、多备份目录任务，使用贪心方法寻找剩余空间最大的目录，追求备份盘的数据量负载均衡。
 - 使用 MySQL 流式查询替代分批查询方式来查询百万级数据，清理无效数据，将清理性能提高25倍。
 - 使用 WebSocket 来建立前后端双向通讯，后台每间隔一秒给前端发送备份或清理的进度信息。
 - 使用 SharingSphere-JDBC 完成文件、备份记录数据的分库分表，提高数据新增、查询效率。使用**缓存和子查询**优化三百万数据量的分页查询效率，浅分页查询性能从5秒降至毫秒级，深分页查询性能提升3.6 倍。

# 系统介绍
随着时代的发展，计算机相关技术日渐成熟，如今人们大部分数据存储在计算机中，许多数据非常珍贵，比如说学习编程的学生无法记住所有的技术如何使用，只能记得一个大概，因此大部分学生都会将自己学习的知识构建成一个知识网络存储在计算机中，倘若有一天电脑的固态坏了，里面的数据就很难再找回来，这样很多技术相当于白学。

为了避免这个悲剧的发生，我们需要经常对自己的重要数据进行备份。常见的备份方式是直接将计算机的数据备份到另一个固态硬盘中，因为两个固态硬盘同时损坏的概率是非常低的。但是如果直接将计算机的文件全部拷贝粘贴到硬盘中，这个效率会非常底下，因为很多文件距离上次备份可能是没有任何修改的，对这些没有修改过的文件进行备份，不止浪费时间，还会损伤硬盘的寿命。

为了解决这个问题，我开发了一个增量备份系统来辅助数据的备份，即将过往的备份信息存储到数据库中，在对文件执行备份之前，首先判断文件距上次备份是否有变动，如果有变动才进行备份，这样可以大大提高备份的效率。



# 功能说明
## 数据源增删改查
![输入图片说明](ReadmePicture/image.png)


增加数据源时，有两种备份类型可以选择：一是将数据源中的数据全部备份到每个备份目标目录中（简称`全备份`）；二是将数据源中的数据分散备份到多个不同的备份目标目录中（简称`分散备份`）。此外，还可以选择是否对文件进行压缩，通过在备份时对文件进行压缩可以减少文件所占用的空间

![输入图片说明](ReadmePicture/image1.png)
## 数据备份目标目录增删改查
在增加备份目标目录之前，需要先勾选数据源，这样才可以建立两者的关联关系

![输入图片说明](ReadmePicture/image2.png)
## 备份
在勾选数据源之后，可以将数据源中的数据备份到备份目标目录中

![输入图片说明](ReadmePicture/image3.png)


## 查看任务的备份进度

为了方便用户查看任务的备份进度，系统开发了任务备份进度查看功能。如果备份类型为全备份，则数据源和每个备份目标目录形成一个备份任务，这些备份任务会异步多线程同时执行；如果备份类型为分散备份，则一个数据源只对应一个备份任务

![输入图片说明](ReadmePicture/image4.png)
同时任务备份结束之后，会给用户发送备份成功通知

![输入图片说明](ReadmePicture/image5.png)
## 备份任务管理
可以查看过往创建的备份任务的备份情况，如备份文件数量、备份文件大小、备份时间和备份状态

![输入图片说明](ReadmePicture/image6.png)
## 备份文件管理
存储备份文件的目的是为了让用户知道每个文件的源路径和目标路径，此外，还可以查看文件的备份次数、上次备份的时间

![输入图片说明](ReadmePicture/image7.png)
## 文件备份记录管理
记录文件每次备份的备份信息，如文件修改时间、文件备份时间，MD5码用来判断相同大小的文件内容距离上次备份时是否被修改，因为同样的输入，生成的MD5码是不变的，通过将文件输入流作为输入生成MD5码再和数据库中的MD5码进行比对，即可判断文件是否被修改

![输入图片说明](ReadmePicture/image8.png)

## 文件结构
因为有时候用户会选择分散备份，这样文件会被分散备份到多个备份目标目录中

![输入图片说明](ReadmePicture/image9.png)



为了让用户可以查看数据源原本的文件结构，系统会在备份的时候记录数据源的文件结构

![输入图片说明](ReadmePicture/image10.png)
通过复制文件的备份目标路径，即可快速找到文件被备份到何处
![输入图片说明](ReadmePicture/image11.png)
## 压缩
压缩后的文件后缀为`.easyBackupZip`

![输入图片说明](ReadmePicture/image12.png)
![输入图片说明](ReadmePicture/image13.png)
点击解压按钮，可以将压缩文件解压到压缩文件所在目录

![输入图片说明](ReadmePicture/image14.png)
除此之外，也可以将压缩文件下载为解压后的文件

![输入图片说明](ReadmePicture/image15.png)

## 清理
该功能是用来清理不必要的数据，例如本来数据源中有一个文件，这个文件被备份到目标目录中了，也在数据库中留下了备份的过程数据。但是后续从数据源中删除了该文件，认为该文件不再有用。使用清理功能可以从备份目标目录中将该文件删除，同时删除文件在数据库中留存的备份数据，减少数据库中的垃圾数据

![输入图片说明](ReadmePicture/image16.png)

## 忽略文件或目录
在备份时，可能有的文件并不需要进行备份，如Java项目的`.idea`，Vue项目的`node_modules`，通过设置忽略文件或目录，系统在备份的时候会跳过相应的文件或目录
![输入图片说明](ReadmePicture/image17.png)


# 测试
## 备份测试
### 备份
执行备份之后，备份目标目录的文件结构和数据源中的完全一致

![输入图片说明](ReadmePicture/image18.png)
### 创建新文件夹、新文件
在数据源中创建新的文件夹和文件，此时，数据源的文件结构和备份目标目录的文件结构不再一致

![输入图片说明](ReadmePicture/image19.png)

执行备份之后，备份目标目录的文件结构重新和数据源的一致

![输入图片说明](ReadmePicture/image20.png)
### 修改数据源中的数据
首先修改数据源中的文本数据

![输入图片说明](ReadmePicture/image21.png)

此时，备份目标目录中的文本数据如下

![输入图片说明](ReadmePicture/image22.png)

执行备份，备份目标目录中的文本数据被修改

![输入图片说明](ReadmePicture/image23.png)
## 文件结构同步测试
当前文件结构
![输入图片说明](ReadmePicture/image24.png)
从数据源中删除该文件
![输入图片说明](ReadmePicture/image25.png)
文件结构也同步更新
![输入图片说明](ReadmePicture/image26.png)

## 忽略文件或目录测试
![输入图片说明](ReadmePicture/image27.png)

通过设置忽略目录`idea`和文件`idea.txt`之后，再进行备份，得到的备份结果如下

![输入图片说明](ReadmePicture/image28.png)

# 系统技术栈
## 后端项目
- SpringBoot
- MybatisPlus
- MySQL
- Java
- Websocket
- GZip
- PyTorch

### 前后端数据交互

#### Websocket同步备份/清理状态

WebsocketNoticeEnum.java

+ 状态编码

```java
//// 备份专用
BACKUP_START(0, "开始备份"),
BACKUP_ERROR(1, "备份失败"),
BACKUP_SUCCESS(2, "完成备份"),
BACKUP_STOP(3, "暂停备份"),
BACKUP_PROCESS(4, "备份进度更新"),

//// 清理专用
CLEAR_START(10, "开始清理"),
CLEAR_ERROR(11, "清理失败"),
CLEAR_SUCCESS(12, "完成清理"),
CLEAR_STOP(13, "暂停清理"),
CLEAR_PROCESS(14, "清理进度更新");
```

### 备份功能模块 BackupController

#### /backup/backupBySourceId/{sourceId}

##### 流程

1. 检查备份源和目标`checkSourceAndTarget(sourceId)`

   + 检查备份源目录是否存在 和 准备好备份目标目录，返回taskList（如果备份类型为0集中备份，则返回[{BackupSource，BackupTarget},{},...]，如果为1分散备份，则返回[{BackupSource，List<BackupTarget>}]）

   + 如果创建目标目录失败，则删除BackupTarget

   + 如果taskList为空，则删除此次备份请求，返回failure

     

2. 建立异步线程`CompletableFuture.runAsync（backupService.backupBySourceId(sourceId, taskList)）`

   + 异步进行文件备份处理，防止对主进程产生影响

     

3. 备份处理`CompletableFuture.runAsync（backupService.backupBySourceId(sourceId, taskList)）`

   backupBySourceId
   ├── backUpByTask
   │   ├── getStatisticMessage  （文件统计）
   │   ├── backUpAllFilesOfFatherFile  （递归处理目录）
   │   │   ├── saveBackupFileDir  （保存目录信息）
   │   │   └── execSingleFileBackUp  （处理单个文件）
   │   │       ├── constructBackupFile  （构建文件记录）
   │   │       ├── buffer1Process  （新文件批量处理）
   │   │       └── buffer2Process  （已有文件更新处理）
   │   ├── buffer1Process  （批量插入新记录）
   │   └── buffer2Process  （批量更新记录）
   ├── checkSourceAndTarget  （验证备份源/目标）
   └── getBestBackupTarget  （选择最优备份目标（分散/集中备份））

   + 获取IgnoreDir和IgnoreFile，即忽略文件和忽略文件夹

   + 使用CompletableFuture实现异步并行处理任务：

     - 创建与任务数量taskList.size()相同的CompletableFuture数组

     - 每个任务通过runAsync方法异步执行备份操作backUpByTask(task, ignoreFileList, ignoreDirectoryList)

     - 使用系统自定义的线程池executor来管理线程资源
     - 任务同步：CompletableFuture.allOf(futureArr).join()阻塞操作，确保所有备份任务完成后才继续执行

   + 发生错误时，通过webSocketServer向前端同步发送数据

   + 备份完成，移除相应数据源ID

   

4. 处理单个备份任务`backUpByTask`

- 获取备份目标目录 getTargetRootPath：如果为集中备份，直接获取rootPath；如果为分散备份，把TargetList中所有rootPath全部拼接为一个字符串
- 创建BackupTask备份任务对象，同时存储至数据库
- 通过WebSocket通知前端开始备份
- 创建BackupStatistic对象，记录实时备份进度数据
- 查询出数据源和备份目标对应的备份文件信息，即查询出当前数据源中所有已经备份过的文件列表backupFileList
- 创建backupFileBuffer1和backupFileBuffer2，后期缓冲进行统一备份操作
- 在backUpAllFilesOfFatherFile函数中递归搜寻处理文件和文件夹
- 处理缓冲区：backupFileBuffer1：对所有未备份过的新文件进行处理；backupFileBuffer2：对数据库已存的文件进行处理
- 清理Set中所有被停止的备份任务，其中set使用*ConcurrentHashMap*<>().newKeySet()，保证线程安全
- 更新backupTask数据库，并通知前端进度
- 更新Cache缓存中备份的文件总数

​	

5. 递归处理父文件夹中所有文件`backUpAllFilesOfFatherFile`

+ 获取当前文件的sonFileArray，遍历此列表：
  + 如果任务被暂停，退出备份，存储当前备份任务的信息，并通知前端
  + 如果sonFile为文件夹：
    + 如果是分散备份，找出目标目录列表中，空间大于备份文件大小，且剩余空间最大的目录。如果有多个目录条件相同，则随机选取其中一个，将文件备份于此。
    + 查询备份文件数据表是否已经包含此文件记录，若没有，则存储此文件数据
    + 检查并创建备份目标文件夹
    + 列出当前sonFileDictionary下的所有子文件，继续递归操作
  + 如果sonFile为文件：
    + 检查是否为忽略文件/忽略文件夹
    + 如果文件没有备份过：
      + 检查备份方式和压缩方式（GZip），生成md5哈希编码，创建备份文件实体类对象和备份历史实体对象
      + 执行单文件备份
      + 加入buffer1文件缓冲队列和备份历史缓冲队列：缓冲队列的size大于BATCH_SIZE时，会把队列中的备份文件和备份历史批量存入数据库
    + 如果文件备份过：
      + 直接从数据库字典中获取对象实体
      + 加入buffer2文件缓冲队列。在size大于BATCH_SIZE时：
        + 获取队列中备份文件对应的备份历史记录
        + 遍历缓存队列：
          + 判断是否需要重新备份：
            + 如果文件的 修改时间 和 文件大小 都和数据库中的对应，认为文件没有被修改，无需备份
            + 如果修改时间不一样，文件大小一样，追加校验一次hash，如果md5哈希值一样，则更新修改时间，不执行备份；否则重新执行备份
            + 检查备份目标文件夹是否存在此文件，若不存在，仍需要重新备份(如果第一次备份没有压缩，第二次备份选择压缩，则会重新压缩备份)：
              + 重新备份：
                + 检查目标目录的文件对应的目录是否存在，不存在则创建
                + 执行单文件备份
                + 更新备份文件信息，保存备份历史记录
    + 通知前端备份进度



+ backUpByTask

作用：处理单个备份任务

关键操作：

创建备份任务记录

统计文件总数和大小

递归处理目录结构

+ backUpAllFilesOfFatherFile

作用：递归处理目录结构

特点：

支持暂停检测（STOP_TASK_ID_SET）

维护文件树结构（fatherId）

- execSingleFileBackUp

作用：处理单个文件备份

核心逻辑：

计算MD5校验文件变更

执行实际文件拷贝/压缩

更新备份历史记录

+ buffer1Process/buffer2Process

作用：批量数据库操作

优化点：

减少数据库IO次数

使用BATCH_SIZE控制批量大小

异常回滚机制

+ checkSourceAndTarget

作用：验证备份源和目标有效性

检查项：

备份源目录是否存在

目标目录可访问性

备份类型与目标配置匹配性



#### /backup/clearBySourceId/{sourceId}

clearBySourceId
├── clearBySourceIdV2 (主清理逻辑)
│   ├── loopResultSetProcessClear (流式处理结果集)
│   │   ├── clear (执行批量清理)
│   │   │   ├── removeByIds (删除备份文件记录)
│   │   │   ├── recursionDeleteFiles (递归删除物理文件)
│   │   │   └── removeByFileIds (删除历史记录)
│   │   └── setClearProgress (更新进度)
│   └── notify (WebSocket通知)
└── checkSourceExistence (验证数据源有效性)

### 备份源管理模块 SourceController

- /source/update 修改数据源
- /source/save 新增数据源
- /source/removeByIds 删除数据源list
- /source/list 分页查询数据源

### 备份目标管理模块 TargetController

- /target/removeByIds 批量删除备份目标信息
- /target/getById/{id} 根据id获取备份目标信息
- /target/update 修改备份目标信息
- /target/list 查询备份目标信息
- /target/save 增加备份目标信息

### 备份任务管理模块 TaskController

+ /task/list 查询备份任务
+ /task/removeByIds 批量删除备份任务

### 备份文件记录管理模块 FileHistoryController

+ /fileHistory/list 查询备份记录

+ /fileHistory/removeByIds 批量删除备份记录

### 文件管理模块 FileController 

- /file/listChildrenBySourceIdAndFatherId 根据数据源ID和父ID查询出所有file数据

+ /file/list 查询备份文件
+ /file/removeByIds 批量删除备份文件

### 忽略参数管理模块 sysPramController

+ /sysPram/updateIgnore 更新忽略文件/文件夹信息
+ /sysParam/getByParamName/{paramName} 根据参数名获取忽略文件数据

### 压缩管理模块 CompressController

+ /compress/unCompress/{fileMessageId} 解压文件
+ /compress/downloadUnCompressFile/{fileMessageId} 下载解压后的文件



### 模型结构分析模块

基于Netron，支持多种深度学习模型文件格式，包括但不限于：

- ONNX (.onnx)
- TensorFlow (.pb, .meta, .tflite)
- Keras (.h5, .keras)
- Caffe (.caffemodel, .prototxt)
- PyTorch (.pth, .pt, .pkl)
- Core ML (.mlmodel)
- Darknet (.cfg)
- PaddlePaddle (.pdmodel)
- TNN (.tnnproto)
- MXNet (.json, .params)
- Barracuda (.nn)

### JSchUtils——SSH工具包

+ jsch的sftp(ChannelSftp、Session)是不能在多线程下进行公用的。如果希望在多线程下操作sftp,那么需要对ChannelSftp、Session进行处理，有如下方案：

  1. 每次执行时重新建立session连接

  2. 变量加锁：

     + synchronized 关键字
     + ReentrantLock 可重入锁：通过lock() 和unlock()方法来手动控制对变量的锁定和释放

  3. ThreadLocal：每个Thread内有自己的实例副本，且该副本只能由当前 Thread 使用。使用ThreadLocal包装ChannelSftp、Session保证线程安全

     ```java
       ThreadLocal<ChannelSftp> channelThreadLocal = new ThreadLocal<>();
         ThreadLocal<Session> sessionThreadLocal = new ThreadLocal<>();
     ```

     

## 前端项目

- Vue
- Element Plus
- Axios
- Vite
- Websocket

### 数据源文件结构 FileMessageTree



## 数据库

1. BackupFileHistory - 备份文件历史表
2. BackupFile - 备份文件表
3. BackupSource - 备份源表
4. BackupTarget - 备份目标表
5. BackupTask - 备份任务表
6. SysParam - 忽略参数表

### 1. BaseEntity(数据库表抽象基类)

```
字段：
- id: 自动填充主键ID，使用雪花算法生成
- createTime: 自动添加创建时间
- updateTime: 自动添加更新时间
```

作用：

- 所有实体类自动获得基础字段
- 统一ID生成策略
- 统一时间处理逻辑
- 避免代码重复（所有继承此类的实体对应的数据库表都应该有id, create_time, update_time字段）

### 2. BackupSource（备份源表）

```
字段：
- rootPath：源数据根目录
- isRemote:是否在服务器
- remoteServerId：服务器地址
- backupName：备份源名称
- backupType：备份类型（0集中/1分散）
- isCompress：是否压缩文件（0否/1是）
```
作用：定义备份的数据来源，支持集中式或分散式备份策略

### 3. BackupTarget（备份目标表）
```
字段：
- backupSourceId：关联的备份源ID
- isRemote:是否在服务器
- remoteServerId：服务器地址
- targetRootPath：目标存储路径
```
作用：定义备份的目标位置，一个数据源可以有多个备份目标

### 4. BackupFile（备份文件记录表）
```
字段：
- backupSourceId：所属数据源ID
- backupTargetId：所属备份目标ID
- sourceFilePath：源文件路径
- targetFilePath：目标文件路径
- fileType：文件类型（0目录/1文件）
- fileName：文件名
- fileSuffix：文件后缀
- fileLength：文件大小
- fatherId：父目录ID（0表示根目录）
- isCompress：是否压缩（0否/1是）
- backupNum：备份次数
```
作用：记录已备份文件的详细信息，维护文件树结构

### 5. BackupFileHistory（备份历史表）
```
字段：
- backupFileId：关联备份文件ID
- backupSourceId：关联备份源ID
- modifyTime：文件修改时间
- fileSize：文件大小
- md5：文件内容哈希值
- backupTaskId：关联任务ID
```
作用：记录每次备份的详细历史，用于版本追踪和文件比对

### 6. BackupTask（备份任务表）
```
字段：
- backupSourceRoot：源目录路径
- backupTargetRoot：目标目录路径
- totalFileNum：总文件数量
- finishFileNum：已经完成备份的文件数量
- totalByteNum：总字节数
- finishByteNum：已完成备份的字节数量
- backupStatus：任务状态（0新建/1进行中/2完成/3失败/4暂停）
- backupTime：备份耗时
- endTime: 备份结束时间
```
backupTargetRoot：目标目录路径

+ 集中备份：backupTargetRoot = "rootPath"
+ 分散备份：backupTargetRoot = remoteServerId@rootPath\nremoteServerId2@rootPath2\n...\nrootPath9\n...

作用：跟踪备份任务执行状态和进度

### 7. SysParam
```
字段：
- name：参数名（ignore_file_name/ignore_directory_name）
- value：参数值（文件名）
- description：参数描述（忽略文件名称/忽略文件夹名称）
```
作用：存储系统配置参数（忽略文件规则）



# 启动方式

### exe安装包

#### 相关软件

+ electron
+ inno-setup
+ Sqlite

#### 打包文件夹结构

ClientBuild:
|-- increment-backup-serve-0.0.1-SNAPSHOT.jar ---- jar后端打包后的文件
|-- incrementBackup-win32-x64 ---- Electron打包出来的文件夹
|   |-- resources (Folder)
|   |   |-- app (Folder)
|   |   |   |-- stop.bat ---- 停止脚本
|-- jre1.8.0_351 (Folder) ---- java安装目录中的jre
|-- app.exe ---- netron服务接口
|-- stop.bat ---- 同 javaclient-win32-x64/resources/app 中的stop.bat脚本，主要是避免相对路径不生效变成读取根目录下的stop.bat了
|-- ClientRun.exe ---- C++打包出来的可执行文件

1. 为了降低用户的使用门槛，系统数据库选用SQLite，因此用户无需安装并配置数据库。

2. 将前端build之后的静态文件置于springboot项目的resources内，启动jar包即可启动整个系统，访问`localhost:35589`即可

3. 模型文件分析使用fastapi结合netron，通过pyinstaller打包为后端接口exe文件

   ```shell
   pyinstaller -F -w app.py --add-data="templates;templates" --add-data="static;static" --add-data="D:\Anaconda\envs\Netron\Lib\site-packages\netron;netron"
   ```

4. 使用[electron-quick-start](https://github.com/electron/electron-quick-start)作为骨架

   + 修改index.html和main.js后，执行package

     ```shell
     npm install electron-packager --save-dev
     npm run packager
     ```

   + 每次关闭时执行stop.bat
   
     ```shell
     @echo off
     setlocal
     
     set java_port=35589
     set netron_port=35592
     
     for /f "tokens=5" %%p in ('netstat -ano ^| findstr ":%java_port%"') do taskkill /pid %%p /f /t >nul 2>&1
     for /f "tokens=5" %%p in ('netstat -ano ^| findstr ":%netron_port%"') do taskkill /pid %%p /f /t >nul 2>&1
     
     exit
     ```

5. 主启动程序

   先通过jre启动jar包（前后端模块），并开启flask api（模型结构分析模块），通过cpp websocket每秒检测后端接口是否已经打开，检测到已打开则启动electron窗口，超时时间30秒。

   ```c++
   #include <iostream>
   #include <cstdlib>
   #include <string>
   #include <winsock2.h>
   #include <ws2tcpip.h>
   #include <iostream>
   #pragma comment(lib, "ws2_32.lib")
   #pragma comment(lib, "wsock32.lib")
   bool isPortOpen(int port) {
       WSADATA wsaData;
       WSAStartup(MAKEWORD(2, 2), &wsaData);
       
       SOCKET sock = socket(AF_INET, SOCK_STREAM, 0);
       sockaddr_in addr = {0};
       addr.sin_family = AF_INET;
       addr.sin_port = htons(port);
       addr.sin_addr.s_addr = inet_addr("127.0.0.1");
       
       bool open = (connect(sock, (sockaddr*)&addr, sizeof(addr)) == 0);
       closesocket(sock);
       WSACleanup();
       return open;
   }
   
   int main() {
       // 执行第一行脚本
       std::string script1 = "start /B ./app.exe> ./data/netron_log.log 2>&1 &";
       system(script1.c_str());
    
       // 执行第二行脚本
       std::string script2 = "start /b ./jre1.8.0_351/bin/javaw -jar ./increment-backup-serve-0.0.1-SNAPSHOT.jar> ./data/spring_log.log 2>&1 &";
       system(script2.c_str());
    
   
       std::string script3 = "start /b ./incrementBackup-win32-x64/incrementBackup.exe";
   
   
       // 等待JAR服务的端口就绪
       for (int i = 0; i < 30 && !isPortOpen(35589); ++i) {
           Sleep(1000);
       }
       
       // 执行第三行脚本
       system(script3.c_str());
       return 0;
   }
   ```

   

## MYSQL方式启动
首先创建数据库，然后运行如下 sql 来创建数据库的表结构

![输入图片说明](ReadmePicture/image31.png)
项目目前有三种使用数据库的方式：
1. 使用SQLite（优点：使用便捷；缺点：性能较差）

2. 单纯使用MYSQL数据库，不使用分表（优点：性能较好；缺点：需要用户安装MYSQL数据库并创建备份数据库和相应表结构）

3. 使用MYSQL数据库，并对数据量大的表进行分表（优点：将数据按照分片键分散到多个数据表中，可以提高单个数据源对应的查询效率）
  说明：使用不同的数据库连接方式，只保留相应的数据库连接信息即可，其他连接方式的代码要注释掉。如果需要自定义成其他数据库，自己修改配置文件的数据库配置即可

  

# 系统现有不足
- 文件压缩使用现成工具类GZIP进行，压缩较大的文件会出现失败，因此本系统只对`10MB`（目前本人没有太多压缩需求，因此不对文件极限压缩大小进行压缩，大家有需求可以自由发挥）以下的文件进行压缩，这个参数可以在代码中进行修改
- SQLite数据库在编译项目或者打包项目的时候，数据库会清空，目前还没有找到合适的解决方案，如果小伙伴们有解决方法，希望可以不吝赐教（为了弥补该缺陷，大家可以将数据库替换为MySQL，或者其他数据库，这样性能更好、备份信息也不会丢失）
- 功能设计也可能有不合理的地方，或者有所欠缺，后续可能会根据大家的建议进行完善和补充
- 系统已经经过本人测试，对于本人的100多G目录，备份无问题，但不敢保证bug完全不出现，因为不同用户的文件不同，可能有本人没有考虑到的地方
# 页面优化
随着项目的更新，上述的功能说明页面并非最新页面，更新后的页面会在本节显示

![输入图片说明](ReadmePicture/image34.png)
![输入图片说明](ReadmePicture/image35.png)


因本人目前学业繁忙，部分功能现在还不够完善，项目后面会根据大家的需求和建议逐步完善
# 演示视频
[我开发了一个数据增量备份系统](https://www.bilibili.com/video/BV1sJ4m1b7Mu/)