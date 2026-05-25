
import axios from '@/utils/axios'

export interface User {
  id: number
  username: string
  nickname: string
  email: string
  phone: string
  status: number
  createdAt: string
  updatedAt: string
}

export interface UserCreateRequest {
  username: string
  password: string
  nickname?: string
  email?: string
  phone?: string
}

export interface UserUpdateRequest {
  nickname?: string
  email?: string
  phone?: string
  status?: number
}

export async function getUserById(id: number): Promise<User> {
  const response = await axios.get(`/api/users/${id}`)
  return response.data
}

export async function createUser(data: UserCreateRequest): Promise<User> {
  const response = await axios.post('/api/users', data)
  return response.data
}

export async function updateUser(id: number, data: UserUpdateRequest): Promise<User> {
  const response = await axios.put(`/api/users/${id}`, data)
  return response.data
}

export async function deleteUser(id: number): Promise<void> {
  await axios.delete(`/api/users/${id}`)
}
