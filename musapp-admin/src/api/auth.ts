import request from './request'

export interface LoginParams {
  username: string
  password: string
}

export interface LoginResult {
  accessToken: string
  refreshToken: string
  tokenType: string
  expiresIn: number
  user: {
    id: number
    username: string
    email: string
    nickname: string
    avatarUrl: string
    role: string
  }
}

export const authApi = {
  login(params: LoginParams) {
    return request.post<any, { data: LoginResult }>('/auth/login', params)
  },

  refreshToken(refreshToken: string) {
    return request.post<any, { data: LoginResult }>('/auth/refresh', refreshToken)
  },
}
