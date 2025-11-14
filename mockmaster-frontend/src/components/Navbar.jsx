import { Link, useNavigate } from "react-router-dom";

export default function Navbar() {
  const navigate = useNavigate();
  const user = JSON.parse(localStorage.getItem("mockmaster_user") || "null");

  function logout() {
    localStorage.removeItem("mockmaster_user");
    navigate("/");
  }

  return (
    <div className="navbar">
      <div style={{display:"flex", alignItems:"center"}}>
        <div style={{fontWeight:700, marginRight:12}}>MockMaster</div>
        <Link to="/">Home</Link>
        <Link to="/teacher" style={{marginLeft:8}}>Teacher</Link>
        <Link to="/student" style={{marginLeft:8}}>Student</Link>
        <Link to="/history" style={{marginLeft:8}}>My Attempts</Link>
      </div>

      <div style={{display:"flex", alignItems:"center"}}>
        {user ? (
          <>
            <div style={{marginRight:12}} className="small">Hi, {user.name}</div>
            <button className="btn" onClick={logout}>Logout</button>
          </>
        ) : (
          <Link to="/login"><button className="btn">Login</button></Link>
        )}
      </div>
    </div>
  );
}
