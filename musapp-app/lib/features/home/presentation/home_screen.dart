import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:cached_network_image/cached_network_image.dart';
import 'package:musapp_app/core/theme/app_theme.dart';
import 'package:musapp_app/core/network/api_client.dart';
import 'package:musapp_app/models/song.dart';
import 'package:musapp_app/services/audio_service.dart';
import 'package:musapp_app/widgets/song_list_tile.dart';

final topSongsProvider = FutureProvider<List<Song>>((ref) async {
  final api = ref.read(apiClientProvider);
  final data = await api.getTopSongs();
  return data.map((json) => Song.fromJson(json as Map<String, dynamic>)).toList();
});

final newSongsProvider = FutureProvider<List<Song>>((ref) async {
  final api = ref.read(apiClientProvider);
  final data = await api.getNewSongs(page: 0, size: 10);
  final content = data['content'] as List;
  return content.map((json) => Song.fromJson(json as Map<String, dynamic>)).toList();
});

class HomeScreen extends ConsumerWidget {
  const HomeScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final topSongs = ref.watch(topSongsProvider);
    final newSongs = ref.watch(newSongsProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('发现音乐'),
        actions: [
          IconButton(
            icon: const Icon(Icons.notifications_outlined),
            onPressed: () {},
          ),
        ],
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.symmetric(vertical: 16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // Banner / Featured
            _buildBanner(context),
            const SizedBox(height: 24),

            // Quick Actions
            _buildQuickActions(context),
            const SizedBox(height: 24),

            // Hot Songs
            _buildSection(
              title: '热门歌曲',
              onSeeAll: () {},
              child: topSongs.when(
                data: (songs) => _buildHotSongs(context, ref, songs),
                loading: () => const Center(child: CircularProgressIndicator()),
                error: (e, _) => Center(child: Text('加载失败: $e')),
              ),
            ),
            const SizedBox(height: 24),

            // New Songs
            _buildSection(
              title: '新歌推荐',
              onSeeAll: () {},
              child: newSongs.when(
                data: (songs) => _buildNewSongs(context, ref, songs),
                loading: () => const Center(child: CircularProgressIndicator()),
                error: (e, _) => Center(child: Text('加载失败: $e')),
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildBanner(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 16),
      child: Container(
        height: 160,
        decoration: BoxDecoration(
          gradient: AppTheme.primaryGradient,
          borderRadius: BorderRadius.circular(16),
          boxShadow: [
            BoxShadow(
              color: AppTheme.primaryPurple.withOpacity(0.3),
              blurRadius: 15,
              offset: const Offset(0, 8),
            ),
          ],
        ),
        child: Stack(
          children: [
            Positioned(
              right: -20,
              bottom: -20,
              child: Icon(
                Icons.music_note,
                size: 150,
                color: Colors.white.withOpacity(0.1),
              ),
            ),
            const Padding(
              padding: EdgeInsets.all(24),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  Text(
                    '每日推荐',
                    style: TextStyle(
                      color: Colors.white,
                      fontSize: 24,
                      fontWeight: FontWeight.bold,
                    ),
                  ),
                  SizedBox(height: 8),
                  Text(
                    '根据你的喜好，为你精心推荐',
                    style: TextStyle(
                      color: Colors.white70,
                      fontSize: 14,
                    ),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildQuickActions(BuildContext context) {
    final actions = [
      {'icon': Icons.local_fire_department, 'label': '热歌榜', 'color': Colors.red},
      {'icon': Icons.new_releases, 'label': '新歌榜', 'color': Colors.blue},
      {'icon': Icons.top_chart, 'label': '飙升榜', 'color': Colors.orange},
      {'icon': Icons.favorite, 'label': '我的收藏', 'color': Colors.pink},
    ];

    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 16),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceAround,
        children: actions.map((action) {
          return GestureDetector(
            onTap: () {},
            child: Column(
              children: [
                Container(
                  width: 56,
                  height: 56,
                  decoration: BoxDecoration(
                    color: (action['color'] as Color).withOpacity(0.1),
                    borderRadius: BorderRadius.circular(16),
                  ),
                  child: Icon(
                    action['icon'] as IconData,
                    color: action['color'] as Color,
                    size: 28,
                  ),
                ),
                const SizedBox(height: 8),
                Text(
                  action['label'] as String,
                  style: const TextStyle(
                    color: AppTheme.textSecondary,
                    fontSize: 12,
                  ),
                ),
              ],
            ),
          );
        }).toList(),
      ),
    );
  }

  Widget _buildSection({
    required String title,
    required VoidCallback? onSeeAll,
    required Widget child,
  }) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 16),
          child: Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Text(
                title,
                style: const TextStyle(
                  color: AppTheme.textPrimary,
                  fontSize: 20,
                  fontWeight: FontWeight.bold,
                ),
              ),
              if (onSeeAll != null)
                TextButton(
                  onPressed: onSeeAll,
                  child: const Text('查看更多'),
                ),
            ],
          ),
        ),
        const SizedBox(height: 12),
        child,
      ],
    );
  }

  Widget _buildHotSongs(BuildContext context, WidgetRef ref, List<Song> songs) {
    return SizedBox(
      height: 200,
      child: ListView.builder(
        scrollDirection: Axis.horizontal,
        padding: const EdgeInsets.symmetric(horizontal: 16),
        itemCount: songs.length,
        itemBuilder: (context, index) {
          final song = songs[index];
          return GestureDetector(
            onTap: () {
              ref.read(audioPlayerProvider.notifier).playQueue(songs, startIndex: index);
            },
            child: Container(
              width: 140,
              margin: const EdgeInsets.only(right: 12),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  // Cover
                  ClipRRect(
                    borderRadius: BorderRadius.circular(12),
                    child: Container(
                      width: 140,
                      height: 140,
                      color: AppTheme.bgSurface,
                      child: song.coverUrl != null
                          ? CachedNetworkImage(
                              imageUrl: song.coverUrl!,
                              fit: BoxFit.cover,
                              errorWidget: (_, __, ___) => const Icon(
                                Icons.music_note,
                                color: AppTheme.textSecondary,
                                size: 48,
                              ),
                            )
                          : const Icon(
                              Icons.music_note,
                              color: AppTheme.textSecondary,
                              size: 48,
                            ),
                    ),
                  ),
                  const SizedBox(height: 8),
                  // Title
                  Text(
                    song.title,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    style: const TextStyle(
                      color: AppTheme.textPrimary,
                      fontSize: 14,
                      fontWeight: FontWeight.w500,
                    ),
                  ),
                  // Artist
                  Text(
                    song.artistName,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    style: const TextStyle(
                      color: AppTheme.textSecondary,
                      fontSize: 12,
                    ),
                  ),
                ],
              ),
            ),
          );
        },
      ),
    );
  }

  Widget _buildNewSongs(BuildContext context, WidgetRef ref, List<Song> songs) {
    return ListView.builder(
      shrinkWrap: true,
      physics: const NeverScrollableScrollPhysics(),
      itemCount: songs.length,
      itemBuilder: (context, index) {
        final song = songs[index];
        return SongListTile(
          song: song,
          showIndex: true,
          index: index,
          onTap: () {
            ref.read(audioPlayerProvider.notifier).playQueue(songs, startIndex: index);
          },
        );
      },
    );
  }
}
