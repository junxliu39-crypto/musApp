import 'package:dio/dio.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';

final apiClientProvider = Provider<ApiClient>((ref) {
  return ApiClient();
});

class ApiClient {
  static const String baseUrl = 'http://10.0.2.2:8080/api'; // Android emulator
  // static const String baseUrl = 'http://localhost:8080/api'; // iOS simulator

  late final Dio _dio;
  final _storage = const FlutterSecureStorage();

  ApiClient() {
    _dio = Dio(BaseOptions(
      baseUrl: baseUrl,
      connectTimeout: const Duration(seconds: 30),
      receiveTimeout: const Duration(seconds: 30),
    ));

    _dio.interceptors.add(InterceptorsWrapper(
      onRequest: (options, handler) async {
        final token = await _storage.read(key: 'access_token');
        if (token != null) {
          options.headers['Authorization'] = 'Bearer $token';
        }
        return handler.next(options);
      },
      onError: (error, handler) {
        if (error.response?.statusCode == 401) {
          // Handle token expiration
          _storage.delete(key: 'access_token');
          _storage.delete(key: 'refresh_token');
        }
        return handler.next(error);
      },
    ));
  }

  Dio get dio => _dio;

  // Auth
  Future<Map<String, dynamic>> login(String username, String password) async {
    final response = await _dio.post('/auth/login', data: {
      'username': username,
      'password': password,
    });
    return response.data['data'];
  }

  Future<Map<String, dynamic>> register(String username, String email, String password, String? nickname) async {
    final response = await _dio.post('/auth/register', data: {
      'username': username,
      'email': email,
      'password': password,
      'nickname': nickname,
    });
    return response.data['data'];
  }

  // Songs
  Future<Map<String, dynamic>> getSongs({int page = 0, int size = 20}) async {
    final response = await _dio.get('/songs', queryParameters: {'page': page, 'size': size});
    return response.data['data'];
  }

  Future<Map<String, dynamic>> searchSongs(String keyword, {int page = 0, int size = 20}) async {
    final response = await _dio.get('/songs/search', queryParameters: {
      'keyword': keyword,
      'page': page,
      'size': size,
    });
    return response.data['data'];
  }

  Future<Map<String, dynamic>> getSong(int id) async {
    final response = await _dio.get('/songs/$id');
    return response.data['data'];
  }

  Future<String> getStreamUrl(int id) async {
    final response = await _dio.get('/songs/$id/stream');
    return response.data['data'];
  }

  Future<List<dynamic>> getTopSongs() async {
    final response = await _dio.get('/songs/top');
    return response.data['data'];
  }

  Future<Map<String, dynamic>> getNewSongs({int page = 0, int size = 20}) async {
    final response = await _dio.get('/songs/new', queryParameters: {'page': page, 'size': size});
    return response.data['data'];
  }

  // Artists
  Future<Map<String, dynamic>> getArtists({int page = 0, int size = 20}) async {
    final response = await _dio.get('/artists', queryParameters: {'page': page, 'size': size});
    return response.data['data'];
  }

  Future<List<dynamic>> getTopArtists() async {
    final response = await _dio.get('/artists/top');
    return response.data['data'];
  }

  // Playlists
  Future<Map<String, dynamic>> getMyPlaylists({int page = 0, int size = 20}) async {
    final response = await _dio.get('/playlists', queryParameters: {'page': page, 'size': size});
    return response.data['data'];
  }

  Future<Map<String, dynamic>> getPublicPlaylists({int page = 0, int size = 20}) async {
    final response = await _dio.get('/playlists/public', queryParameters: {'page': page, 'size': size});
    return response.data['data'];
  }

  Future<Map<String, dynamic>> createPlaylist(String title, String? description) async {
    final response = await _dio.post('/playlists', data: {
      'title': title,
      'description': description,
    });
    return response.data['data'];
  }

  Future<void> addSongToPlaylist(int playlistId, int songId) async {
    await _dio.post('/playlists/$playlistId/songs/$songId');
  }

  Future<void> removeSongFromPlaylist(int playlistId, int songId) async {
    await _dio.delete('/playlists/$playlistId/songs/$songId');
  }

  // User
  Future<Map<String, dynamic>> getProfile() async {
    final response = await _dio.get('/user/profile');
    return response.data['data'];
  }

  Future<Map<String, dynamic>> getFavorites({int page = 0, int size = 20}) async {
    final response = await _dio.get('/user/favorites', queryParameters: {'page': page, 'size': size});
    return response.data['data'];
  }

  Future<bool> toggleFavorite(int songId) async {
    final response = await _dio.post('/user/favorites/$songId');
    return response.data['data'];
  }

  Future<void> recordPlayHistory(int songId) async {
    await _dio.post('/user/history/$songId');
  }

  Future<Map<String, dynamic>> getPlayHistory({int page = 0, int size = 20}) async {
    final response = await _dio.get('/user/history', queryParameters: {'page': page, 'size': size});
    return response.data['data'];
  }
}
