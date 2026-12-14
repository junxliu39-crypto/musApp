# MusApp 部署指南

## 环境要求

### 基础环境
- JDK 17+
- MySQL 8.0+
- MinIO (最新版)
- Node.js 18+
- Flutter 3.x+

## 1. 数据库配置

### 创建数据库
```sql
CREATE DATABASE musapp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 配置连接
编辑 `musapp-server/src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/musapp
    username: your_username
    password: your_password
```

## 2. MinIO配置

### 启动MinIO
```bash
# Docker方式
docker run -d \
  -p 9000:9000 \
  -p 9001:9001 \
  -e "MINIO_ROOT_USER=minioadmin" \
  -e "MINIO_ROOT_PASSWORD=minioadmin" \
  minio/minio server /data --console-address ":9001"
```

### 配置连接
编辑 `musapp-server/src/main/resources/application.yml`:
```yaml
minio:
  endpoint: http://localhost:9000
  access-key: minioadmin
  secret-key: minioadmin
  bucket-name: musapp-music
```

## 3. 启动后端服务

```bash
cd musapp-server

# Maven方式
./mvnw spring-boot:run

# 或IDE直接运行 MusappApplication.java
```

访问 http://localhost:8080/swagger-ui.html 验证服务启动成功。

## 4. 启动管理后台

```bash
cd musapp-admin

# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build
```

访问 http://localhost:5173

## 5. 启动移动端APP

```bash
cd musapp-app

# 获取依赖
flutter pub get

# 运行（需要模拟器或真机）
flutter run
```

## 6. 初始数据

### 默认管理员
- 用户名: admin
- 密码: admin123

### 添加测试数据
通过管理后台或API添加:
1. 添加歌手
2. 上传音乐
3. 创建歌单

## 常见问题

### 数据库连接失败
- 检查MySQL服务是否启动
- 检查用户名密码是否正确
- 检查数据库是否创建

### MinIO连接失败
- 检查MinIO服务是否启动
- 检查access-key和secret-key
- 检查bucket是否创建

### Flutter连接后端失败
- Android模拟器使用 `10.0.2.2` 代替 `localhost`
- iOS模拟器可直接使用 `localhost`
- 确保后端CORS配置正确
