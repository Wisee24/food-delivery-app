import { createContext, useContext } from 'react';
import type { LoginUserRequestDto, RegisterUserRequestDto, RegisterUserResponseDto } from '../types/api';

interface AuthContextValue {
  user: RegisterUserResponseDto | null;
  token: string | null;
  isLoading: boolean;
  authNotice: string | null;
  login: (credentials: LoginUserRequestDto) => Promise<RegisterUserResponseDto>;
  register: (payload: RegisterUserRequestDto) => Promise<RegisterUserResponseDto>;
  logout: (notice?: string) => void;
  clearAuthNotice: () => void;
}

export const AuthContext = createContext<AuthContextValue | null>(null);

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return ctx;
}
