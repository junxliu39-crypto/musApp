import request from './request'

export interface Artist {
  id: number
  name: string
  avatarUrl: string | null
  bio: string | null
  songCount: number
  albumCount: number
}

export const artistApi = {
  list(page = 0, size = 20) {
    return request.get<any, { data: { content: Artist[] } }>('/artists', { params: { page, size } })
  },

  search(keyword: string, page = 0, size = 20) {
    return request.get<any, { data: { content: Artist[] } }>('/artists/search', { params: { keyword, page, size } })
  },

  getById(id: number) {
    return request.get<any, { data: Artist }>(`/artists/${id}`)
  },

  getTop() {
    return request.get<any, { data: Artist[] }>('/artists/top')
  },

  // Admin endpoints
  create(data: { name: string; bio?: string }) {
    return request.post<any, { data: Artist }>('/admin/artists', data)
  },

  update(id: number, data: { name?: string; bio?: string; avatarUrl?: string }) {
    return request.put<any, { data: Artist }>(`/admin/artists/${id}`, data)
  },

  delete(id: number) {
    return request.delete(`/admin/artists/${id}`)
  },
}
