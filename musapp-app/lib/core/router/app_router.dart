import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:musapp_app/features/auth/presentation/login_screen.dart';
import 'package:musapp_app/features/home/presentation/home_screen.dart';
import 'package:musapp_app/features/player/presentation/player_screen.dart';
import 'package:musapp_app/features/search/presentation/search_screen.dart';
import 'package:musapp_app/features/playlist/presentation/playlist_screen.dart';
import 'package:musapp_app/features/profile/presentation/profile_screen.dart';
import 'package:musapp_app/widgets/main_scaffold.dart';

final appRouterProvider = Provider<GoRouter>((ref) {
  return GoRouter(
    initialLocation: '/home',
    routes: [
      // Login
      GoRoute(
        path: '/login',
        builder: (context, state) => const LoginScreen(),
      ),
      // Main scaffold with bottom navigation
      ShellRoute(
        builder: (context, state, child) => MainScaffold(child: child),
        routes: [
          GoRoute(
            path: '/home',
            builder: (context, state) => const HomeScreen(),
          ),
          GoRoute(
            path: '/search',
            builder: (context, state) => const SearchScreen(),
          ),
          GoRoute(
            path: '/playlist',
            builder: (context, state) => const PlaylistScreen(),
          ),
          GoRoute(
            path: '/profile',
            builder: (context, state) => const ProfileScreen(),
          ),
        ],
      ),
      // Player (full screen)
      GoRoute(
        path: '/player/:songId',
        builder: (context, state) {
          final songId = int.parse(state.pathParameters['songId']!);
          return PlayerScreen(songId: songId);
        },
      ),
    ],
  );
});
