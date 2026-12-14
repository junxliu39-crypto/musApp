# MusApp API 文档

## 基础信息

- Base URL: `http://localhost:8080/api`
- 认证方式: Bearer Token (JWT)
- Content-Type: application/json

## 认证接口

### 登录
```
POST /auth/login
Request:
{
  "username": "string",
  "password": "string"
}
Response:
{
  "success": true,
  "data": {
    "accessToken": "string",
    "refreshToken": "string",
    "tokenType": "Bearer",
    "expiresIn": 86400000,
    "user": {
      "id": 1,
      "username": "string",
      "email": "string",
      "nickname": "string",
      "avatarUrl": "string",
      "role": "USER"
    }
  }
}
```

### 注册
```
POST /auth/register
Request:
{
  "username": "string",
  "email": "string",
  "password": "string",
  "nickname": "string"
}
```

### 刷新Token
```
POST /auth/refresh
Body: refreshToken (string)
```

## 音乐接口

### 获取歌曲列表
```
GET /songs?page=0&size=20
```

### 搜索歌曲
```
GET /songs/search?keyword=xxx&page=0&size=20
```

### 获取歌曲详情
```
GET /songs/{id}
```

### 获取播放链接
```
GET /songs/{id}/stream
Response:
{
  "success": true,
  "data": "https://minio..."
}
```

### 热门歌曲
```
GET /songs/top
```

### 新歌推荐
```
GET /songs/new?page=0&size=20
```

## 歌手接口

### 歌手列表
```
GET /artists?page=0&size=20
```

### 搜索歌手
```
GET /artists/search?keyword=xxx
```

### 歌手详情
```
GET /artists/{id}
```

### 热门歌手
```
GET /artists/top
```

## 歌单接口

### 我的歌单
```
GET /playlists?page=0&size=20
```

### 公开歌单
```
GET /playlists/public?page=0&size=20
```

### 歌单详情
```
GET /playlists/{id}
```

### 创建歌单
```
POST /playlists
Request:
{
  "title": "string",
  "description": "string",
  "isPublic": true
}
```

### 添加歌曲到歌单
```
POST /playlists/{id}/songs/{songId}
```

### 从歌单移除歌曲
```
DELETE /playlists/{id}/songs/{songId}
```

## 用户接口

### 获取个人信息
```
GET /user/profile
```

### 更新个人信息
```
PUT /user/profile
Request:
{
  "nickname": "string",
  "avatarUrl": "string"
}
```

### 获取收藏列表
```
GET /user/favorites?page=0&size=20
```

### 收藏/取消收藏
```
POST /user/favorites/{songId}
Response: true (收藏) / false (取消收藏)
```

### 检查是否收藏
```
GET /user/favorites/{songId}/check
```

### 播放历史
```
GET /user/history?page=0&size=20
```

### 记录播放
```
POST /user/history/{songId}
```

## 管理员接口

### 上传音乐
```
POST /admin/songs
Content-Type: multipart/form-data
Fields:
- title: string
- artistId: long
- albumId: long (optional)
- lyrics: string (optional)
- audioFile: file
- coverFile: file (optional)
```

### 更新音乐
```
PUT /admin/songs/{id}
```

### 删除音乐
```
DELETE /admin/songs/{id}
```

### 添加歌手
```
POST /admin/artists
Request:
{
  "name": "string",
  "bio": "string"
}
```

### 更新歌手
```
PUT /admin/artists/{id}
```

### 删除歌手
```
DELETE /admin/artists/{id}
```
