import { createContext, useContext, useEffect, useState } from "react";

const AuthContext = createContext();

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);       // stores full user object
  const [role, setRole] = useState(null);       // TEACHER or STUDENT
  const [loading, setLoading] = useState(true); // to avoid flicker

  // Load from localStorage on app start
  useEffect(() => {
    const savedUser = localStorage.getItem("mockmaster_user");
    if (savedUser) {
      const parsed = JSON.parse(savedUser);
      setUser(parsed.user);
      setRole(parsed.role);
    }
    setLoading(false);
  }, []);

  /** LOGIN FUNCTION **/
  const login = (role, userObj) => {
    const payload = { role, user: userObj };
    localStorage.setItem("mockmaster_user", JSON.stringify(payload));
    setUser(userObj);
    setRole(role);
  };

  /** LOGOUT FUNCTION **/
  const logout = () => {
    localStorage.removeItem("mockmaster_user");
    setUser(null);
    setRole(null);
  };

  return (
    <AuthContext.Provider value={{ user, role, login, logout, loading }}>
      {children}
    </AuthContext.Provider>
  );
}

// Hook for easy usage
export function useAuth() {
  return useContext(AuthContext);
}
