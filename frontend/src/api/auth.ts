import { get, post } from './http'

export interface LoginResponse {
  token: string
  userId: number
  username: string
  displayName: string
  role: string
}

export function login(username: string, password: string) {
  return post<LoginResponse>('/api/auth/login', { username, password })
}

export function getProfile() {
  return get<LoginResponse>('/api/auth/me')
}
