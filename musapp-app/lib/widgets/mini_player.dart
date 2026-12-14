import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:cached_network_image/cached_network_image.dart';
import 'package:go_router/go_router.dart';
import 'package:musapp_app/core/theme/app_theme.dart';
import 'package:musapp_app/services/audio_service.dart';

class MiniPlayer extends ConsumerWidget {
  const MiniPlayer({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final audioState = ref.watch(audioPlayerProvider);
    final audioNotifier = ref.read(audioPlayerProvider.notifier);

    if (audioState.currentSong == null) {
      return const SizedBox.shrink();
    }

    final song = audioState.currentSong!;

    return GestureDetector(
      onTap: () => context.push('/player/${song.id}'),
      child: Container(
        height: 64,
        decoration: BoxDecoration(
          color: AppTheme.bgSurface,
          boxShadow: [
            BoxShadow(
              color: Colors.black.withOpacity(0.3),
              blurRadius: 10,
              offset: const Offset(0, -2),
            ),
          ],
        ),
        child: Column(
          children: [
            // Progress bar
            LinearProgressIndicator(
              value: audioState.duration.inMilliseconds > 0
                  ? audioState.position.inMilliseconds / audioState.duration.inMilliseconds
                  : 0,
              backgroundColor: Colors.transparent,
              valueColor: const AlwaysStoppedAnimation<Color>(AppTheme.primaryPurple),
              minHeight: 2,
            ),
            // Content
            Expanded(
              child: Padding(
                padding: const EdgeInsets.symmetric(horizontal: 12),
                child: Row(
                  children: [
                    // Cover
                    ClipRRect(
                      borderRadius: BorderRadius.circular(6),
                      child: SizedBox(
                        width: 44,
                        height: 44,
                        child: song.coverUrl != null
                            ? CachedNetworkImage(
                                imageUrl: song.coverUrl!,
                                fit: BoxFit.cover,
                                errorWidget: (_, __, ___) => Container(
                                  color: AppTheme.bgCard,
                                  child: const Icon(Icons.music_note, color: AppTheme.textSecondary, size: 20),
                                ),
                              )
                            : Container(
                                color: AppTheme.bgCard,
                                child: const Icon(Icons.music_note, color: AppTheme.textSecondary, size: 20),
                              ),
                      ),
                    ),
                    const SizedBox(width: 12),
                    // Song info
                    Expanded(
                      child: Column(
                        mainAxisAlignment: MainAxisAlignment.center,
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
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
                    // Controls
                    IconButton(
                      icon: const Icon(Icons.skip_previous, color: AppTheme.textPrimary),
                      onPressed: audioNotifier.playPrevious,
                      iconSize: 28,
                    ),
                    IconButton(
                      icon: Icon(
                        audioState.isPlaying ? Icons.pause_circle_filled : Icons.play_circle_filled,
                        color: AppTheme.primaryPurple,
                      ),
                      onPressed: audioNotifier.togglePlay,
                      iconSize: 40,
                    ),
                    IconButton(
                      icon: const Icon(Icons.skip_next, color: AppTheme.textPrimary),
                      onPressed: audioNotifier.playNext,
                      iconSize: 28,
                    ),
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
