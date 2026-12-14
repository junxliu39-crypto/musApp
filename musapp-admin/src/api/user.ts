import request from './request'

export interface UserProfile {
  id: number
  username: string
  email: string
  nickname: string
  avatarUrl: string | null
  role: string
}

export const userApi = {
  getProfile() {
    return request.get<any, { data: UserProfile }>('/user/profile')
  },

  updateProfile(data: { nickname?: string; avatarUrl?: string }) {
    return request.put<any, { data: UserProfile }>('/user/profile', data)
  },
}
