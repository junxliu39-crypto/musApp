import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:just_audio/just_audio.dart';
import 'package:musapp_app/core/network/api_client.dart';
import 'package:musapp_app/models/song.dart';

final audioServiceProvider = Provider<AudioService>((ref) {
  return AudioService(ref.read(apiClientProvider));
});

final audioPlayerProvider = StateNotifierProvider<AudioPlayerNotifier, AudioPlayerState>((ref) {
  return AudioPlayerNotifier(ref.read(audioServiceProvider));
});

class AudioPlayerState {
  final Song? currentSong;
  final bool isPlaying;
  final Duration position;
  final Duration duration;
  final bool isLoading;
  final String? error;
  final List<Song> queue;
  final int currentIndex;

  const AudioPlayerState({
    this.currentSong,
    this.isPlaying = false,
    this.position = Duration.zero,
    this.duration = Duration.zero,
    this.isLoading = false,
    this.error,
    this.queue = const [],
    this.currentIndex = -1,
  });

  AudioPlayerState copyWith({
    Song? currentSong,
    bool? isPlaying,
    Duration? position,
    Duration? duration,
    bool? isLoading,
    String? error,
    List<Song>? queue,
    int? currentIndex,
  }) {
    return AudioPlayerState(
      currentSong: currentSong ?? this.currentSong,
      isPlaying: isPlaying ?? this.isPlaying,
      position: position ?? this.position,
      duration: duration ?? this.duration,
      isLoading: isLoading ?? this.isLoading,
      error: error,
      queue: queue ?? this.queue,
      currentIndex: currentIndex ?? this.currentIndex,
    );
  }
}

class AudioPlayerNotifier extends StateNotifier<AudioPlayerState> {
  final AudioService _audioService;
  final AudioPlayer _player = AudioPlayer();

  AudioPlayerNotifier(this._audioService) : super(const AudioPlayerState()) {
    _initListeners();
  }

  void _initListeners() {
    _player.positionStream.listen((position) {
      state = state.copyWith(position: position);
    });

    _player.durationStream.listen((duration) {
      if (duration != null) {
        state = state.copyWith(duration: duration);
      }
    });

    _player.playerStateStream.listen((playerState) {
      state = state.copyWith(
        isPlaying: playerState.playing,
        isLoading: playerState.processingState == ProcessingState.loading ||
            playerState.processingState == ProcessingState.buffering,
      );

      if (playerState.processingState == ProcessingState.completed) {
        playNext();
      }
    });
  }

  Future<void> playSong(Song song) async {
    state = state.copyWith(isLoading: true, currentSong: song);
    try {
      final streamUrl = await _audioService.getStreamUrl(song.id);
      await _player.setUrl(streamUrl);
      await _player.play();

      // Record play history
      _audioService.recordPlayHistory(song.id);
    } catch (e) {
      state = state.copyWith(error: e.toString(), isLoading: false);
    }
  }

  Future<void> playQueue(List<Song> songs, {int startIndex = 0}) async {
    state = state.copyWith(queue: songs, currentIndex: startIndex);
    if (songs.isNotEmpty && startIndex < songs.length) {
      await playSong(songs[startIndex]);
    }
  }

  Future<void> togglePlay() async {
    if (_player.playing) {
      await _player.pause();
    } else {
      await _player.play();
    }
  }

  Future<void> pause() async {
    await _player.pause();
  }

  Future<void> resume() async {
    await _player.play();
  }

  Future<void> seekTo(Duration position) async {
    await _player.seek(position);
  }

  Future<void> playNext() async {
    if (state.queue.isEmpty) return;
    final nextIndex = (state.currentIndex + 1) % state.queue.length;
    state = state.copyWith(currentIndex: nextIndex);
    await playSong(state.queue[nextIndex]);
  }

  Future<void> playPrevious() async {
    if (state.queue.isEmpty) return;
    final prevIndex = state.currentIndex > 0
        ? state.currentIndex - 1
        : state.queue.length - 1;
    state = state.copyWith(currentIndex: prevIndex);
    await playSong(state.queue[prevIndex]);
  }

  @override
  void dispose() {
    _player.dispose();
    super.dispose();
  }
}

class AudioService {
  final ApiClient _apiClient;

  AudioService(this._apiClient);

  Future<String> getStreamUrl(int songId) async {
    return await _apiClient.getStreamUrl(songId);
  }

  Future<void> recordPlayHistory(int songId) async {
    try {
      await _apiClient.recordPlayHistory(songId);
    } catch (e) {
      // Silently fail - don't interrupt playback
    }
  }
}
