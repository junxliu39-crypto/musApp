# MusApp 数据库设计

## 数据库配置

- 数据库类型: MySQL 8.0
- 数据库名: musapp
- 字符集: utf8mb4
- 排序规则: utf8mb4_unicode_ci

## 表结构

### users - 用户表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| username | VARCHAR(50) | 用户名，唯一 |
| email | VARCHAR(100) | 邮箱，唯一 |
| password_hash | VARCHAR(255) | 密码哈希 |
| nickname | VARCHAR(50) | 昵称 |
| avatar_url | VARCHAR(500) | 头像URL |
| role | ENUM | 角色: USER, ADMIN |
| status | TINYINT | 状态: 1=正常, 0=禁用 |
| created_at | TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | 更新时间 |

### artists - 歌手表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| name | VARCHAR(100) | 歌手名称 |
| avatar_url | VARCHAR(500) | 头像URL |
| bio | TEXT | 简介 |
| created_at | TIMESTAMP | 创建时间 |

### albums - 专辑表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| title | VARCHAR(200) | 专辑名称 |
| artist_id | BIGINT | 歌手ID |
| cover_url | VARCHAR(500) | 封面URL |
| release_date | DATE | 发行日期 |
| created_at | TIMESTAMP | 创建时间 |

### songs - 歌曲表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| title | VARCHAR(200) | 歌曲名称 |
| artist_id | BIGINT | 歌手ID |
| album_id | BIGINT | 专辑ID |
| duration | INT | 时长(秒) |
| file_key | VARCHAR(500) | MinIO文件Key |
| cover_url | VARCHAR(500) | 封面URL |
| lyrics | TEXT | 歌词 |
| play_count | BIGINT | 播放次数 |
| status | TINYINT | 状态: 1=正常, 0=禁用 |
| created_at | TIMESTAMP | 创建时间 |

### playlists - 歌单表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| user_id | BIGINT | 用户ID |
| title | VARCHAR(200) | 歌单名称 |
| description | TEXT | 描述 |
| cover_url | VARCHAR(500) | 封面URL |
| is_public | BOOLEAN | 是否公开 |
| created_at | TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | 更新时间 |

### playlist_songs - 歌单歌曲关联表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| playlist_id | BIGINT | 歌单ID |
| song_id | BIGINT | 歌曲ID |
| sort_order | INT | 排序顺序 |
| added_at | TIMESTAMP | 添加时间 |

### user_favorites - 用户收藏表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| user_id | BIGINT | 用户ID |
| song_id | BIGINT | 歌曲ID |
| created_at | TIMESTAMP | 收藏时间 |

### play_history - 播放历史表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| user_id | BIGINT | 用户ID |
| song_id | BIGINT | 歌曲ID |
| played_at | TIMESTAMP | 播放时间 |

## ER关系

- users 1:N playlists
- users 1:N user_favorites
- users 1:N play_history
- artists 1:N songs
- artists 1:N albums
- albums 1:N songs
- playlists N:N songs (通过playlist_songs)

## 索引

- songs: artist_id, album_id, status, play_count
- playlists: user_id
- playlist_songs: playlist_id
- user_favorites: user_id
- play_history: user_id, played_at
