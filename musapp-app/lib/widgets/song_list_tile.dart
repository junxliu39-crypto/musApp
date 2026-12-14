import 'package:flutter/material.dart';
import 'package:cached_network_image/cached_network_image.dart';
import 'package:musapp_app/core/theme/app_theme.dart';
import 'package:musapp_app/models/song.dart';

class SongListTile extends StatelessWidget {
  final Song song;
  final VoidCallback? onTap;
  final Widget? trailing;
  final bool showIndex;
  final int? index;

  const SongListTile({
    super.key,
    required this.song,
    this.onTap,
    this.trailing,
    this.showIndex = false,
    this.index,
  });

  @override
  Widget build(BuildContext context) {
    return ListTile(
      leading: showIndex && index != null
          ? SizedBox(
              width: 32,
              child: Text(
                '${index! + 1}',
                textAlign: TextAlign.center,
                style: TextStyle(
                  color: index! < 3 ? AppTheme.primaryPurple : AppTheme.textSecondary,
                  fontWeight: index! < 3 ? FontWeight.bold : FontWeight.normal,
                  fontSize: 16,
                ),
              ),
            )
          : _buildCover(),
      title: Text(
        song.title,
        maxLines: 1,
        overflow: TextOverflow.ellipsis,
        style: const TextStyle(
          color: AppTheme.textPrimary,
          fontWeight: FontWeight.w500,
        ),
      ),
      subtitle: Text(
        '${song.artistName}${song.albumTitle != null ? ' · ${song.albumTitle}' : ''}',
        maxLines: 1,
        overflow: TextOverflow.ellipsis,
        style: const TextStyle(
          color: AppTheme.textSecondary,
          fontSize: 12,
        ),
      ),
      trailing: trailing ?? Text(
        song.durationText,
        style: const TextStyle(
          color: AppTheme.textSecondary,
          fontSize: 12,
        ),
      ),
      onTap: onTap,
      contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 4),
    );
  }

  Widget _buildCover() {
    return ClipRRect(
      borderRadius: BorderRadius.circular(8),
      child: SizedBox(
        width: 48,
        height: 48,
        child: song.coverUrl != null
            ? CachedNetworkImage(
                imageUrl: song.coverUrl!,
                fit: BoxFit.cover,
                placeholder: (context, url) => Container(
                  color: AppTheme.bgSurface,
                  child: const Icon(Icons.music_note, color: AppTheme.textSecondary),
                ),
                errorWidget: (context, url, error) => Container(
                  color: AppTheme.bgSurface,
                  child: const Icon(Icons.music_note, color: AppTheme.textSecondary),
                ),
              )
            : Container(
                color: AppTheme.bgSurface,
                child: const Icon(Icons.music_note, color: AppTheme.textSecondary),
              ),
      ),
    );
  }
}
