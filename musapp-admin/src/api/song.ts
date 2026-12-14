import request from './request'

export interface Song {
  id: number
  title: string
  artistName: string
  artistId: number
  albumTitle: string | null
  albumId: number | null
  duration: number
  coverUrl: string | null
  lyrics: string | null
  playCount: number
  createdAt: string
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  last: boolean
}

export const songApi = {
  list(page = 0, size = 20) {
    return request.get<any, { data: PageResponse<Song> }>('/songs', { params: { page, size } })
  },

  search(keyword: string, page = 0, size = 20) {
    return request.get<any, { data: PageResponse<Song> }>('/songs/search', { params: { keyword, page, size } })
  },

  getById(id: number) {
    return request.get<any, { data: Song }>(`/songs/${id}`)
  },

  getStreamUrl(id: number) {
    return request.get<any, { data: string }>(`/songs/${id}/stream`)
  },

  getTop() {
    return request.get<any, { data: Song[] }>('/songs/top')
  },

  getNew(page = 0, size = 20) {
    return request.get<any, { data: PageResponse<Song> }>('/songs/new', { params: { page, size } })
  },

  // Admin endpoints
  upload(formData: FormData) {
    return request.post<any, { data: Song }>('/admin/songs', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })
  },

  update(id: number, data: any) {
    return request.put<any, { data: Song }>(`/admin/songs/${id}`, data)
  },

  delete(id: number) {
    return request.delete(`/admin/songs/${id}`)
  },
}
