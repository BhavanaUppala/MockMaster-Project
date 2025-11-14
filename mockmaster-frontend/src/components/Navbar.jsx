import { Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function Navbar() {
  const { role, user, logout } = useAuth();
{role === "STUDENT" && (
  <>
    <Link to="/student">Student</Link>
    <Link to="/history">My Attempts</Link>
  </>
)}
{role === "TEACHER" && (<Link to="/teacher">Teacher</Link>)}

  return (
    <nav style={{ background: "#0d6efd", padding: 10, color: "#fff" }}>
      <div style={{ display: "flex", alignItems: "center", gap: 16 }}>
        <Link to="/" style={{ color: "#fff", fontWeight: 700, marginRight: 12 }}>MockMaster</Link>

        {role === "TEACHER" && (
          <>
            <Link to="/teacher" style={{ color: "#fff" }}>Teacher</Link>
          </>
        )}

        {role === "STUDENT" && (
          <>
            <Link to="/student" style={{ color: "#fff" }}>Student</Link>
            <Link to="/history" style={{ color: "#fff" }}>My Attempts</Link>
          </>
        )}

        <div style={{ marginLeft: "auto" }}>
          {role ? (
            <>
              <span style={{ marginRight: 12 }}>Hi, {user?.identifier ?? user?.name ?? "User"}</span>
              <button className="btn" onClick={() => { logout(); window.location = "/"; }}>Logout</button>
            </>
          ) : (
            <Link to="/login?role=STUDENT" style={{ color: "#fff', marginRight: 12" }}>Login</Link>
          )}
        </div>
      </div>
    </nav>
  );
}
