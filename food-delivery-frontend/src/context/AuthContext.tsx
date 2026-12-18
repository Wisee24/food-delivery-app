import { AuthContext } from './useAuth';
import {
  useCallback,
  useEffect,
  useState,
  type ReactNode,
} from 'react';
import {
  getStoredToken,
  setStoredToken,
  setUnauthorizedHandler,
} from '../api/client';
import {
  fetchCurrentUser,
  loginUser,
  registerUser,
} from '../api/endpoints';
import type {
  LoginUserRequestDto,
  RegisterUserRequestDto,
  RegisterUserResponseDto,
} from '../types/api';

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(() => getStoredToken());
  const [user, setUser] = useState<RegisterUserResponseDto | null>(null);
  const isLoading = Boolean(token && !user);
  const [authNotice, setAuthNotice] = useState<string | null>(null);

  const logout = useCallback((notice?: string) => {
    setStoredToken(null);
    setToken(null);
    setUser(null);
    setAuthNotice(notice ?? null);
  }, []);

  useEffect(() => {
    setUnauthorizedHandler(() => {
      logout('Your session expired or is invalid. Please sign in again.');
    });
    return () => {
      setUnauthorizedHandler(null);
    };
  }, [logout]);

  useEffect(() => {
    let cancelled = false;
    if (!token || user) return;

    fetchCurrentUser(token)
      .then((profile) => {
        if (!cancelled) {
          setUser(profile);
        }
      })
      .catch(() => {
        if (!cancelled) {
          setStoredToken(null);
          setToken(null);
          setUser(null);
        }
      });

    return () => {
      cancelled = true;
    };
  }, [token, user]);

  const login = useCallback(
    async (credentials: LoginUserRequestDto): Promise<RegisterUserResponseDto> => {
      const response = await loginUser(credentials);
      const profile = await fetchCurrentUser(response.token);
      setStoredToken(response.token);
      setUser(profile);
      setToken(response.token);
      setAuthNotice(null);
      return profile;
    },
    [],
  );

  const register = useCallback(
    async (payload: RegisterUserRequestDto): Promise<RegisterUserResponseDto> => {
      const created = await registerUser(payload);
      return created;
    },
    [],
  );

  const clearAuthNotice = useCallback(() => {
    setAuthNotice(null);
  }, []);

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        isLoading,
        authNotice,
        login,
        register,
        logout,
        clearAuthNotice,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}
