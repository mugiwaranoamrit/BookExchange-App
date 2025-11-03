// src/auth/AuthProvider.tsx
import { createContext, useContext, useEffect, useMemo, useState } from "react";
import keycloak from "./keycloak";
import { setAuthToken } from "../api/http";

type AuthCtx = {
  ready: boolean;
  authenticated: boolean;
  token?: string;
  username?: string;
  userId?: string;     // <-- use this in UI (equals token `sub`)
  email?: string;
  sub?: string;
  roles: string[];
  login: () => void;
  logout: () => void;
  hasRole: (r: string) => boolean;
  register: () => void;
};

const Ctx = createContext<AuthCtx | null>(null);

// Cache init so we don’t double-initialize KC
let _kcInitPromise: Promise<boolean> | null = null;
function initKeycloakOnce() {
  if (!_kcInitPromise) {
    _kcInitPromise = keycloak.init({
      onLoad: "check-sso",
      checkLoginIframe: false,
      pkceMethod: "S256",
      silentCheckSsoRedirectUri: window.location.origin + "/silent-check-sso.html",
    });
  }
  return _kcInitPromise;
}

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [ready, setReady] = useState(false);
  const [authenticated, setAuthenticated] = useState(false);
  const [token, setToken] = useState<string>();
  const [username, setUsername] = useState<string>();
  const [email, setEmail] = useState<string>();
  const [sub, setSub] = useState<string>();
  const [userId, setUserId] = useState<string>();   // <-- derived from `sub`
  const [roles, setRoles] = useState<string[]>([]);

  useEffect(() => {
    let cancelled = false;

    (async () => {
      try {
        const auth = await initKeycloakOnce();
        if (cancelled) return;

        setAuthenticated(!!auth);
        if (auth) {
          setToken(keycloak.token ?? undefined);
          setAuthToken(keycloak.token ?? undefined);

          const p: any = keycloak.tokenParsed || {};
          const idp: any = keycloak.idTokenParsed || {};

          const subject = p.sub ?? idp.sub ?? undefined; // subject is the stable user id
          setSub(subject);
          setUserId(subject);

          setUsername(p.preferred_username ?? idp.preferred_username ?? undefined);
          setEmail(p.email ?? idp.email ?? undefined);

          const realmRoles: string[] = (p.realm_access && p.realm_access.roles) || [];
          setRoles(realmRoles);
        } else {
          setAuthToken(undefined);
        }
      } catch (e) {
        console.warn("Keycloak init failed; continuing unauthenticated.", e);
        setAuthenticated(false);
        setAuthToken(undefined);
      } finally {
        if (!cancelled) setReady(true);
      }
    })();

    // keep token fresh
    const refresh = setInterval(() => {
      if (!keycloak.authenticated) return;
      keycloak
        .updateToken(30)
        .then((refreshed) => {
          if (refreshed) {
            setToken(keycloak.token ?? undefined);
            setAuthToken(keycloak.token ?? undefined);

            const p: any = keycloak.tokenParsed || {};
            const idp: any = keycloak.idTokenParsed || {};
            const subject = p.sub ?? idp.sub ?? undefined;
            setSub(subject);
            setUserId(subject);
            setUsername(p.preferred_username ?? idp.preferred_username ?? undefined);
            setEmail(p.email ?? idp.email ?? undefined);
            const realmRoles: string[] = (p.realm_access && p.realm_access.roles) || [];
            setRoles(realmRoles);
          }
        })
        .catch(() => {
          setAuthenticated(false);
          setAuthToken(undefined);
        });
    }, 10000);

    return () => {
      cancelled = true;
      clearInterval(refresh);
    };
  }, []);

  const login = () => keycloak.login();
  const logout = () => keycloak.logout({ redirectUri: window.location.origin });
  const register = () => keycloak.register({ redirectUri: window.location.origin + "/" });
  const hasRole = (r: string) => roles.includes(r);

  const value = useMemo<AuthCtx>(
    () => ({
      ready,
      authenticated,
      token,
      username,
      userId,   // <-- expose userId
      email,
      sub,
      roles,
      login,
      logout,
      register,
      hasRole,
    }),
    [ready, authenticated, token, username, userId, email, sub, roles]
  );

  return <Ctx.Provider value={value}>{children}</Ctx.Provider>;
}

export function useAuthCtx() {
  const ctx = useContext(Ctx);
  if (!ctx) throw new Error("AuthProvider missing");
  return ctx;
}

// Optional alias many files import:
export const useAuth = useAuthCtx;
