import { api } from './client'
import type { AuthResponse } from '../types'
export async function registerUser(values: { fullName: string; email: string; password: string }) { const { data } = await api.post<AuthResponse>('/auth/register', values); return data }
export async function loginUser(values: { email: string; password: string }) { const { data } = await api.post<AuthResponse>('/auth/login', values); return data }
