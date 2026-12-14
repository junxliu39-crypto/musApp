import 'package:json_annotation/json_annotation.dart';

part 'artist.g.dart';

@JsonSerializable()
class Artist {
  final int id;
  final String name;
  final String? avatarUrl;
  final String? bio;
  final int songCount;
  final int albumCount;

  const Artist({
    required this.id,
    required this.name,
    this.avatarUrl,
    this.bio,
    this.songCount = 0,
    this.albumCount = 0,
  });

  factory Artist.fromJson(Map<String, dynamic> json) => _$ArtistFromJson(json);
  Map<String, dynamic> toJson() => _$ArtistToJson(this);
}
