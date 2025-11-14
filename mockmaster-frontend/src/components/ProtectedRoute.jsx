import { Navigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function ProtectedRoute({ role: requiredRole, children }) {
  const { role, loading } = useAuth();

  // while auth state loading, avoid redirect flicker
  if (loading) return null;

  if (!role) {
    // no user: redirect to the login page for the required role
    return <Navigate to={`/login?role=${requiredRole || "STUDENT"}`} replace />;
  }

  if (requiredRole && role !== requiredRole) {
    // wrong role: redirect to the role-specific login
    return <Navigate to={`/login?role=${requiredRole}`} replace />;
  }

  return children;
}
