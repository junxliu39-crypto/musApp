import request from './request'

// Auth
export const login = (data: { username: string; password: string }) =>
  request.post('/auth/login', data)

export const register = (data: { username: string; email: string; password: string; nickname?: string }) =>
  request.post('/auth/register', data)

// Songs
export const getSongs = (page = 0, size = 20) =>
  request.get('/songs', { params: { page, size } })

export const searchSongs = (keyword: string, page = 0, size = 20) =>
  request.get('/songs/search', { params: { keyword, page, size } })

export const getSong = (id: number) =>
  request.get(`/songs/${id}`)

export const getStreamUrl = (id: number) =>
  request.get(`/songs/${id}/stream`)

export const getTopSongs = () =>
  request.get('/songs/top')

export const getNewSongs = (page = 0, size = 20) =>
  request.get('/songs/new', { params: { page, size } })

// Artists
export const getArtists = (page = 0, size = 20) =>
  request.get('/artists', { params: { page, size } })

export const getTopArtists = () =>
  request.get('/artists/top')

// Playlists
export const getMyPlaylists = (page = 0, size = 20) =>
  request.get('/playlists', { params: { page, size } })

export const getPublicPlaylists = (page = 0, size = 20) =>
  request.get('/playlists/public', { params: { page, size } })

export const getPlaylist = (id: number) =>
  request.get(`/playlists/${id}`)

export const createPlaylist = (data: { title: string; description?: string }) =>
  request.post('/playlists', data)

export const addSongToPlaylist = (playlistId: number, songId: number) =>
  request.post(`/playlists/${playlistId}/songs/${songId}`)

export const removeSongFromPlaylist = (playlistId: number, songId: number) =>
  request.delete(`/playlists/${playlistId}/songs/${songId}`)

// User
export const getProfile = () =>
  request.get('/user/profile')

export const getFavorites = (page = 0, size = 20) =>
  request.get('/user/favorites', { params: { page, size } })

export const toggleFavorite = (songId: number) =>
  request.post(`/user/favorites/${songId}`)

export const getPlayHistory = (page = 0, size = 20) =>
  request.get('/user/history', { params: { page, size } })

export const recordPlay = (songId: number) =>
  request.post(`/user/history/${songId}`)
