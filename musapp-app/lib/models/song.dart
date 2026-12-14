import 'package:json_annotation/json_annotation.dart';

part 'song.g.dart';

@JsonSerializable()
class Song {
  final int id;
  final String title;
  final String artistName;
  final int artistId;
  final String? albumTitle;
  final int? albumId;
  final int duration;
  final String? coverUrl;
  final String? lyrics;
  final int playCount;
  final String? createdAt;

  const Song({
    required this.id,
    required this.title,
    required this.artistName,
    required this.artistId,
    this.albumTitle,
    this.albumId,
    required this.duration,
    this.coverUrl,
    this.lyrics,
    this.playCount = 0,
    this.createdAt,
  });

  factory Song.fromJson(Map<String, dynamic> json) => _$SongFromJson(json);
  Map<String, dynamic> toJson() => _$SongToJson(this);

  String get durationText {
    final min = duration ~/ 60;
    final sec = duration % 60;
    return '${min.toString().padLeft(2, '0')}:${sec.toString().padLeft(2, '0')}';
  }

  String get playCountText {
    if (playCount >= 10000) {
      return '${(playCount / 10000).toStringAsFixed(1)}万';
    }
    return playCount.toString();
  }
}
