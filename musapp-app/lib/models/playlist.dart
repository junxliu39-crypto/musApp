import 'package:json_annotation/json_annotation.dart';
import 'package:musapp_app/models/song.dart';

part 'playlist.g.dart';

@JsonSerializable()
class Playlist {
  final int id;
  final String title;
  final String? description;
  final String? coverUrl;
  final bool isPublic;
  final int songCount;
  final String? createdAt;
  final String? updatedAt;
  final List<Song>? songs;

  const Playlist({
    required this.id,
    required this.title,
    this.description,
    this.coverUrl,
    this.isPublic = true,
    this.songCount = 0,
    this.createdAt,
    this.updatedAt,
    this.songs,
  });

  factory Playlist.fromJson(Map<String, dynamic> json) => _$PlaylistFromJson(json);
  Map<String, dynamic> toJson() => _$PlaylistToJson(this);
}
