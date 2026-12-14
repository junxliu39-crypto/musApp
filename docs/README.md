# MusApp - 音乐播放器系统

一个完整的音乐播放器系统，包含后端服务、PC管理端和移动端APP。

## 项目结构

```
musApp/
├── musapp-server/          # Java Spring Boot 后端服务
├── musapp-admin/           # Vue 3 PC管理后台
├── musapp-app/             # Flutter 移动端APP
└── docs/                   # 项目文档
```

## 技术栈

| 模块 | 技术 |
|------|------|
| 后端 | Java 17, Spring Boot 3.2, Spring Security, JWT |
| 数据库 | MySQL 8.0 |
| 文件存储 | MinIO |
| 管理后台 | Vue 3, TypeScript, Vite, Element Plus, Pinia |
| 移动端 | Flutter 3.x, Riverpod, GoRouter, just_audio |

## 快速开始

### 1. 环境准备

- JDK 17+
- MySQL 8.0
- MinIO
- Node.js 18+
- Flutter 3.x

### 2. 启动后端服务

```bash
cd musapp-server

# 配置数据库连接
# 编辑 src/main/resources/application.yml

# 运行
./mvnw spring-boot:run
```

后端将在 http://localhost:8080 启动

### 3. 启动管理后台

```bash
cd musapp-admin

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

管理后台将在 http://localhost:5173 启动

### 4. 启动移动端APP

```bash
cd musapp-app

# 获取依赖
flutter pub get

# 运行
flutter run
```

## API文档

启动后端后，访问 http://localhost:8080/swagger-ui.html 查看API文档。

## 默认账号

- 管理员: admin / admin123

## 功能特性

### 后端服务
- 用户认证（JWT）
- 音乐管理（CRUD）
- 歌手管理
- 歌单管理
- 音乐流媒体播放
- 文件上传（MinIO）

### 管理后台
- 仪表盘统计
- 音乐上传和管理
- 歌手管理
- 用户管理
- 歌单管理

### 移动端APP
- 音乐播放器
- 歌曲搜索
- 歌单管理
- 收藏功能
- 播放历史
- 个人中心

## 设计风格

模仿汽水音乐风格：
- 主色调：紫色渐变（#6C63FF → #FF6B9D）
- 深色背景：#1A1A2E
- 圆角卡片设计
- 渐变按钮和图标
