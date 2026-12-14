import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:musapp_app/core/theme/app_theme.dart';
import 'package:musapp_app/core/network/api_client.dart';
import 'package:musapp_app/models/song.dart';
import 'package:musapp_app/services/audio_service.dart';
import 'package:musapp_app/widgets/song_list_tile.dart';

final searchResultsProvider = StateNotifierProvider<SearchNotifier, AsyncValue<List<Song>>>((ref) {
  return SearchNotifier(ref.read(apiClientProvider));
});

class SearchNotifier extends StateNotifier<AsyncValue<List<Song>>> {
  final ApiClient _apiClient;

  SearchNotifier(this._apiClient) : super(const AsyncValue.data([]));

  Future<void> search(String keyword) async {
    if (keyword.isEmpty) {
      state = const AsyncValue.data([]);
      return;
    }

    state = const AsyncValue.loading();
    try {
      final data = await _apiClient.searchSongs(keyword);
      final content = data['content'] as List;
      final songs = content.map((json) => Song.fromJson(json as Map<String, dynamic>)).toList();
      state = AsyncValue.data(songs);
    } catch (e, stack) {
      state = AsyncValue.error(e, stack);
    }
  }
}

class SearchScreen extends ConsumerStatefulWidget {
  const SearchScreen({super.key});

  @override
  ConsumerState<SearchScreen> createState() => _SearchScreenState();
}

class _SearchScreenState extends ConsumerState<SearchScreen> {
  final _searchController = TextEditingController();

  @override
  void dispose() {
    _searchController.dispose();
    super.dispose();
  }

  void _onSearch(String keyword) {
    ref.read(searchResultsProvider.notifier).search(keyword);
  }

  @override
  Widget build(BuildContext context) {
    final searchResults = ref.watch(searchResultsProvider);

    return Scaffold(
      appBar: AppBar(
        title: TextField(
          controller: _searchController,
          decoration: InputDecoration(
            hintText: '搜索歌曲、歌手...',
            border: InputBorder.none,
            hintStyle: TextStyle(color: AppTheme.textSecondary),
            suffixIcon: IconButton(
              icon: const Icon(Icons.clear, color: AppTheme.textSecondary),
              onPressed: () {
                _searchController.clear();
                ref.read(searchResultsProvider.notifier).search('');
              },
            ),
          ),
          style: const TextStyle(color: AppTheme.textPrimary),
          autofocus: true,
          onSubmitted: _onSearch,
          textInputAction: TextInputAction.search,
        ),
      ),
      body: searchResults.when(
        data: (songs) {
          if (songs.isEmpty) {
            return _buildEmptyState();
          }
          return _buildResults(songs);
        },
        loading: () => const Center(child: CircularProgressIndicator()),
        error: (e, _) => Center(child: Text('搜索失败: $e')),
      ),
    );
  }

  Widget _buildEmptyState() {
    return Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(
            Icons.search,
            size: 80,
            color: AppTheme.textSecondary.withOpacity(0.3),
          ),
          const SizedBox(height: 16),
          const Text(
            '搜索你喜欢的音乐',
            style: TextStyle(
              color: AppTheme.textSecondary,
              fontSize: 16,
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildResults(List<Song> songs) {
    return ListView.builder(
      padding: const EdgeInsets.symmetric(vertical: 8),
      itemCount: songs.length,
      itemBuilder: (context, index) {
        final song = songs[index];
        return SongListTile(
          song: song,
          onTap: () {
            ref.read(audioPlayerProvider.notifier).playQueue(songs, startIndex: index);
          },
        );
      },
    );
  }
}
