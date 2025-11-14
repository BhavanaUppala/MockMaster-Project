import { useState } from "react";
import { apiPost } from "../api";
import { showToast } from "../components/ToastContainer";
import { useNavigate } from "react-router-dom";
import Spinner from "../components/Spinner";

export default function Login() {
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [loading, setLoading] = useState(false);
  const nav = useNavigate();

  async function handleLogin(e) {
    e.preventDefault();
    setLoading(true);
    try {
      // create user (backend returns created user)
      const body = { name, email, role: "TEACHER", passwordHash: "temp" };
      const user = await apiPost("/users", body);
      localStorage.setItem("mockmaster_user", JSON.stringify(user));
      showToast("Logged in as " + user.name);
      nav("/teacher");
    } catch (err) {
      console.error(err);
      showToast("Login failed: " + (err.message || err));
    } finally { setLoading(false); }
  }

  return (
    <div className="container">
      <h2>Teacher Login / Signup</h2>
      <form onSubmit={handleLogin}>
        <div style={{marginBottom:8}}>
          <label>Name</label><br />
          <input value={name} onChange={e=>setName(e.target.value)} required />
        </div>
        <div style={{marginBottom:8}}>
          <label>Email</label><br />
          <input type="email" value={email} onChange={e=>setEmail(e.target.value)} required />
        </div>
        <button className="btn" type="submit" disabled={loading}>
          {loading ? (<><Spinner small/> Logging in...</>) : "Login / Signup"}
        </button>
      </form>
    </div>
  );
}
