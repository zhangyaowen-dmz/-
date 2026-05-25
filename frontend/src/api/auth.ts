
import axios from '@/utils/axios'

export interface LoginRequest {
  username: string
  password: string
}

export interface LoginResponse {
  accessToken: string
  refreshToken: string
  expiresIn: number
  user: {
    id: number
    username: string
    nickname: string
    email: string
    phone: string
  }
}

export async function login(data: LoginRequest): Promise<LoginResponse> {
  const response = await axios.post('/api/auth/login', data)
  return response.data
}

export async function logout(): Promise<void> {
  await axios.post('/api/auth/logout')
}
