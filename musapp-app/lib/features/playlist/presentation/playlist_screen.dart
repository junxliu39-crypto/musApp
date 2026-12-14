import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:cached_network_image/cached_network_image.dart';
import 'package:musapp_app/core/theme/app_theme.dart';
import 'package:musapp_app/core/network/api_client.dart';
import 'package:musapp_app/models/playlist.dart';
import 'package:musapp_app/services/audio_service.dart';

final myPlaylistsProvider = FutureProvider<List<Playlist>>((ref) async {
  final api = ref.read(apiClientProvider);
  final data = await api.getMyPlaylists();
  final content = data['content'] as List;
  return content.map((json) => Playlist.fromJson(json as Map<String, dynamic>)).toList();
});

final publicPlaylistsProvider = FutureProvider<List<Playlist>>((ref) async {
  final api = ref.read(apiClientProvider);
  final data = await api.getPublicPlaylists();
  final content = data['content'] as List;
  return content.map((json) => Playlist.fromJson(json as Map<String, dynamic>)).toList();
});

class PlaylistScreen extends ConsumerWidget {
  const PlaylistScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final myPlaylists = ref.watch(myPlaylistsProvider);
    final publicPlaylists = ref.watch(publicPlaylistsProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('歌单'),
        actions: [
          IconButton(
            icon: const Icon(Icons.add),
            onPressed: () => _showCreateDialog(context, ref),
          ),
        ],
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.symmetric(vertical: 16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // My Playlists
            _buildSection(
              title: '我的歌单',
              child: myPlaylists.when(
                data: (playlists) => _buildPlaylistGrid(context, ref, playlists),
                loading: () => const Center(child: CircularProgressIndicator()),
                error: (e, _) => Center(child: Text('加载失败: $e')),
              ),
            ),
            const SizedBox(height: 24),

            // Public Playlists
            _buildSection(
              title: '推荐歌单',
              child: publicPlaylists.when(
                data: (playlists) => _buildPlaylistList(context, ref, playlists),
                loading: () => const Center(child: CircularProgressIndicator()),
                error: (e, _) => Center(child: Text('加载失败: $e')),
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildSection({required String title, required Widget child}) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 16),
          child: Text(
            title,
            style: const TextStyle(
              color: AppTheme.textPrimary,
              fontSize: 20,
              fontWeight: FontWeight.bold,
            ),
          ),
        ),
        const SizedBox(height: 12),
        child,
      ],
    );
  }

  Widget _buildPlaylistGrid(BuildContext context, WidgetRef ref, List<Playlist> playlists) {
    if (playlists.isEmpty) {
      return const Padding(
        padding: EdgeInsets.all(32),
        child: Center(
          child: Text(
            '还没有歌单，快去创建吧',
            style: TextStyle(color: AppTheme.textSecondary),
          ),
        ),
      );
    }

    return GridView.builder(
      shrinkWrap: true,
      physics: const NeverScrollableScrollPhysics(),
      padding: const EdgeInsets.symmetric(horizontal: 16),
      gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
        crossAxisCount: 2,
        crossAxisSpacing: 12,
        mainAxisSpacing: 12,
        childAspectRatio: 1.2,
      ),
      itemCount: playlists.length,
      itemBuilder: (context, index) {
        final playlist = playlists[index];
        return _buildPlaylistCard(playlist);
      },
    );
  }

  Widget _buildPlaylistCard(Playlist playlist) {
    return Container(
      decoration: BoxDecoration(
        color: AppTheme.bgSurface,
        borderRadius: BorderRadius.circular(12),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Cover
          Expanded(
            child: ClipRRect(
              borderRadius: const BorderRadius.vertical(top: Radius.circular(12)),
              child: Container(
                width: double.infinity,
                color: AppTheme.bgCard,
                child: playlist.coverUrl != null
                    ? CachedNetworkImage(
                        imageUrl: playlist.coverUrl!,
                        fit: BoxFit.cover,
                        errorWidget: (_, __, ___) => const Icon(
                          Icons.playlist_play,
                          color: AppTheme.textSecondary,
                          size: 48,
                        ),
                      )
                    : const Icon(
                        Icons.playlist_play,
                        color: AppTheme.textSecondary,
                        size: 48,
                      ),
              ),
            ),
          ),
          // Info
          Padding(
            padding: const EdgeInsets.all(12),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  playlist.title,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: const TextStyle(
                    color: AppTheme.textPrimary,
                    fontSize: 14,
                    fontWeight: FontWeight.w500,
                  ),
                ),
                Text(
                  '${playlist.songCount}首',
                  style: const TextStyle(
                    color: AppTheme.textSecondary,
                    fontSize: 12,
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildPlaylistList(BuildContext context, WidgetRef ref, List<Playlist> playlists) {
    return ListView.builder(
      shrinkWrap: true,
      physics: const NeverScrollableScrollPhysics(),
      itemCount: playlists.length,
      itemBuilder: (context, index) {
        final playlist = playlists[index];
        return ListTile(
          leading: ClipRRect(
            borderRadius: BorderRadius.circular(8),
            child: SizedBox(
              width: 48,
              height: 48,
              child: playlist.coverUrl != null
                  ? CachedNetworkImage(
                      imageUrl: playlist.coverUrl!,
                      fit: BoxFit.cover,
                      errorWidget: (_, __, ___) => Container(
                        color: AppTheme.bgSurface,
                        child: const Icon(Icons.playlist_play, color: AppTheme.textSecondary),
                      ),
                    )
                  : Container(
                      color: AppTheme.bgSurface,
                      child: const Icon(Icons.playlist_play, color: AppTheme.textSecondary),
                    ),
            ),
          ),
          title: Text(
            playlist.title,
            style: const TextStyle(color: AppTheme.textPrimary),
          ),
          subtitle: Text(
            '${playlist.songCount}首 · ${playlist.description ?? ''}',
            style: const TextStyle(color: AppTheme.textSecondary, fontSize: 12),
          ),
          onTap: () {},
        );
      },
    );
  }

  void _showCreateDialog(BuildContext context, WidgetRef ref) {
    final titleController = TextEditingController();
    final descController = TextEditingController();

    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        backgroundColor: AppTheme.bgSurface,
        title: const Text('创建歌单', style: TextStyle(color: AppTheme.textPrimary)),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(
              controller: titleController,
              decoration: const InputDecoration(hintText: '歌单名称'),
              style: const TextStyle(color: AppTheme.textPrimary),
            ),
            const SizedBox(height: 12),
            TextField(
              controller: descController,
              decoration: const InputDecoration(hintText: '歌单描述（可选）'),
              style: const TextStyle(color: AppTheme.textPrimary),
            ),
          ],
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('取消'),
          ),
          ElevatedButton(
            onPressed: () async {
              if (titleController.text.isNotEmpty) {
                final api = ref.read(apiClientProvider);
                await api.createPlaylist(titleController.text, descController.text);
                ref.invalidate(myPlaylistsProvider);
                if (context.mounted) Navigator.pop(context);
              }
            },
            child: const Text('创建'),
          ),
        ],
      ),
    );
  }
}
