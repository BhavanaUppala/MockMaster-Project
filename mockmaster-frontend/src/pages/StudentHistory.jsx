import { useEffect, useState } from "react";
import { apiGet } from "../api";

export default function StudentHistory() {
  const [name, setName] = useState(localStorage.getItem("mockmaster_student") || "");
  const [attempts, setAttempts] = useState([]);
  const [loading, setLoading] = useState(false);

  async function load() {
    if (!name) return;
    setLoading(true);
    try {
      const res = await apiGet(`/attempts?student=${encodeURIComponent(name)}`);
      setAttempts(res || []);
    } catch (e) {
      console.error(e);
    } finally { setLoading(false); }
  }

  useEffect(() => { load(); }, []);

  function saveNameAndReload() {
    localStorage.setItem("mockmaster_student", name);
    load();
  }

  return (
    <div className="container">
      <h2>My Attempts</h2>
      <div className="card">
        <label>Your name (used to record attempts)</label><br />
        <input value={name} onChange={e=>setName(e.target.value)} />
        <button style={{marginLeft:8}} className="btn" onClick={saveNameAndReload}>Save & Load</button>
      </div>

      {loading && <div className="card">Loading...</div>}

      {attempts.length === 0 && !loading && <div className="card small">No attempts found.</div>}

      {attempts.map(a => (
        <div key={a.id} className="card">
          <div><strong>Quiz:</strong> {a.quizTitle || a.quizId}</div>
          <div><strong>Date:</strong> {new Date(a.createdAt).toLocaleString()}</div>
          <div><strong>Score:</strong> {a.score}/{a.total}</div>
          {a.details && a.details.map(d => (
            <div key={d.questionId} className="small">Q: {d.questionText} — {d.selectedOptionText} — {d.correct ? "Correct" : "Wrong"}</div>
          ))}
        </div>
      ))}
    </div>
  );
}
