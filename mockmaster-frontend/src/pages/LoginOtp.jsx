import React, { useState } from "react";
import { apiPost } from "../api";
import Spinner from "../components/Spinner";
import { showToast } from "../components/ToastContainer";

export default function LoginOtp() {
  const [identifier, setIdentifier] = useState("");
  const [role, setRole] = useState("STUDENT");
  const [otp, setOtp] = useState("");
  const [step, setStep] = useState(1);
  const [loading, setLoading] = useState(false);

  async function requestOtp() {
    if (!identifier.trim()) {
      showToast("Enter email or username");
      return;
    }

    setLoading(true);
    try {
      await apiPost("/auth/request-otp", { identifier, role });
      showToast("OTP sent!");
      setStep(2);
    } catch (err) {
      console.error(err);
      showToast("Failed to send OTP");
    }
    setLoading(false);
  }

  async function verifyOtp() {
    if (!otp.trim()) {
      showToast("Enter OTP");
      return;
    }

    setLoading(true);
    try {
      const res = await apiPost("/auth/verify-otp", { identifier, role, otp });
      showToast("Login successful!");

      localStorage.setItem(
        "mockmaster_user",
        JSON.stringify({ role, user: { identifier } })
      );

      window.location.href = role === "TEACHER" ? "/teacher" : "/student";
    } catch (err) {
      console.error(err);
      showToast("Invalid OTP");
    }
    setLoading(false);
  }

  return (
    <div className="container">
      <h2>Login with OTP</h2>

      {step === 1 && (
        <div className="card">
          <label>Email or Username</label><br />
          <input
            value={identifier}
            onChange={(e) => setIdentifier(e.target.value)}
            placeholder="Enter email"
          />

          <label style={{ marginTop: 12 }}>Role</label><br />
          <select value={role} onChange={(e) => setRole(e.target.value)}>
            <option value="STUDENT">Student</option>
            <option value="TEACHER">Teacher</option>
          </select>

          <button className="btn" onClick={requestOtp} disabled={loading}>
            {loading ? <Spinner small /> : "Send OTP"}
          </button>
        </div>
      )}

      {step === 2 && (
        <div className="card">
          <label>Enter OTP</label><br />
          <input
            value={otp}
            onChange={(e) => setOtp(e.target.value)}
            placeholder="6-digit OTP"
          />

          <button className="btn" onClick={verifyOtp} disabled={loading}>
            {loading ? <Spinner small /> : "Verify OTP"}
          </button>
        </div>
      )}
    </div>
  );
}
