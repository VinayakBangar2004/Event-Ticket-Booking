import { describe, expect, it } from 'vitest'
import { loginSchema, registerSchema } from './auth'

describe('authentication form validation', () => {
  it('requires a valid email and password for login', () => {
    expect(loginSchema.safeParse({ email: 'not-an-email', password: '' }).success).toBe(false)
    expect(loginSchema.safeParse({ email: 'rae@example.com', password: 'anything' }).success).toBe(true)
  })
  it('enforces the registration password policy', () => {
    expect(registerSchema.safeParse({ fullName: 'Rae User', email: 'rae@example.com', password: 'password' }).success).toBe(false)
    expect(registerSchema.safeParse({ fullName: 'Rae User', email: 'rae@example.com', password: 'GoodPass9!', confirmPassword: 'GoodPass9!' }).success).toBe(true)
  })
  it('requires a confirmation that matches the password', () => {
    const base = { fullName: 'Rae User', email: 'rae@example.com', password: 'GoodPass9!' }
    expect(registerSchema.safeParse({ ...base, confirmPassword: '' }).success).toBe(false)
    expect(registerSchema.safeParse({ ...base, confirmPassword: 'Different9!' }).success).toBe(false)
  })
  it('rejects blank names and malformed emails', () => {
    expect(registerSchema.safeParse({ fullName: ' ', email: 'bad', password: 'GoodPass9!' }).success).toBe(false)
  })
})
