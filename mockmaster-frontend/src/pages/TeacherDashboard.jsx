import React, { useEffect, useState } from "react";
import { apiGet, apiPost } from "../api";
import Spinner from "../components/Spinner";
import { useAuth } from "../context/AuthContext";
import { showToast } from "../components/ToastContainer";

/**
 * TeacherDashboard with Create Quiz form + generate question buttons.
 * Paste this file as src/pages/TeacherDashboard.jsx
 */

export default function TeacherDashboard() {
  const { role, user } = useAuth();

  // Access control (simple)
  if (role !== "TEACHER") {
    return <p style={{ padding: "20px", color: "red" }}>Access denied — Teacher only.</p>;
  }

  const [quizzes, setQuizzes] = useState([]);
  const [loadingQuizzes, setLoadingQuizzes] = useState(true);

  // Create quiz form state
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  // If your AuthContext includes an id for the teacher, use it; otherwise default to 1
  const [teacherId, setTeacherId] = useState(user?.id ?? "1");
  const [creating, setCreating] = useState(false);
  const [generatingFor, setGeneratingFor] = useState(null);
  const [refreshFlag, setRefreshFlag] = useState(0);

  useEffect(() => {
    async function load() {
      setLoadingQuizzes(true);
      try {
        const data = await apiGet("/quizzes");
        setQuizzes(Array.isArray(data) ? data : []);
      } catch (err) {
        console.error("Failed to load quizzes", err);
        showToast("Failed to load quizzes");
      } finally {
        setLoadingQuizzes(false);
      }
    }
    load();
  }, [refreshFlag]);

  async function createQuiz() {
    if (!title.trim()) {
      showToast("Please enter quiz title");
      return;
    }
    if (!teacherId) {
      showToast("Please enter teacher id");
      return;
    }

    setCreating(true);
    try {
      const payload = {
        teacherId: Number(teacherId),
        title: title.trim(),
        description: description.trim()
      };
      const created = await apiPost("/quizzes", payload);
      showToast("Quiz created: " + (created.title ?? created.id));
      // clear form
      setTitle("");
      setDescription("");
      // refresh list
      setRefreshFlag(f => f + 1);
    } catch (err) {
      console.error("Create quiz failed", err);
      showToast("Create quiz failed");
    } finally {
      setCreating(false);
    }
  }

  async function generateQuestions(quizId, count = 3) {
    setGeneratingFor(quizId);
    try {
      // request body matches your backend DTO
      const body = { count, topic: "" };
      const resp = await apiPost(`/quizzes/${quizId}/generate-questions`, body);
      showToast(`Generated ${Array.isArray(resp) ? resp.length : 0} questions`);
      setRefreshFlag(f => f + 1);
    } catch (err) {
      console.error("Generate failed", err);
      showToast("Generate questions failed");
    } finally {
      setGeneratingFor(null);
    }
  }

  return (
    <div className="container">
      <h2>Teacher Dashboard</h2>
      <p>Logged in as: {user?.identifier ?? user?.name ?? "Teacher"}</p>

      <div className="card" style={{ marginBottom: 16 }}>
        <h3>Create Quiz</h3>

        <label>Teacher ID (numeric)</label><br />
        <input
          value={teacherId}
          onChange={e => setTeacherId(e.target.value)}
          placeholder="1"
        />

        <br /><br />
        <label>Title</label><br />
        <input
          value={title}
          onChange={e => setTitle(e.target.value)}
          placeholder="Quiz title (e.g., Basic Java Quiz)"
        />

        <br /><br />
        <label>Description</label><br />
        <textarea
          value={description}
          onChange={e => setDescription(e.target.value)}
          placeholder="Short description (optional)"
        />

        <br /><br />
        <button className="btn" onClick={createQuiz} disabled={creating}>
          {creating ? (<><Spinner small /> Creating...</>) : "Create Quiz"}
        </button>

        <div style={{ marginTop: 8 }} className="small">
          Tip: Use the teacher id returned from <code>POST /api/users</code> when you created the teacher.
        </div>
      </div>

      <h3>Your Quizzes</h3>

      {loadingQuizzes ? (
        <div className="card"><Spinner /> Loading quizzes...</div>
      ) : quizzes.length === 0 ? (
        <div className="card">No quizzes yet.</div>
      ) : (
        quizzes.map(q => (
          <div className="card" key={q.id} style={{ marginBottom: 12 }}>
            <div style={{ display: "flex", justifyContent: "space-between", gap: 12 }}>
              <div style={{ flex: 1 }}>
                <h4 style={{ margin: 0 }}>{q.title}</h4>
                <div className="small" style={{ marginTop: 6 }}>{q.description}</div>
                <div className="small" style={{ marginTop: 6 }}>
                  Questions: {q.questionCount ?? (q.questions?.length ?? 0)}
                </div>
                <div className="small" style={{ marginTop: 6 }}>
                  Created: {q.createdAt ? new Date(q.createdAt).toLocaleString() : "—"}
                </div>
              </div>

              <div style={{ display: "flex", flexDirection: "column", gap: 8 }}>
                <button
                  className="btn"
                  disabled={generatingFor === q.id}
                  onClick={() => generateQuestions(q.id, 3)}
                >
                  {generatingFor === q.id ? (<><Spinner small/> Generating...</>) : "Generate 3"}
                </button>

                <button
                  className="btn"
                  disabled={generatingFor === q.id}
                  onClick={() => generateQuestions(q.id, 5)}
                >
                  Generate 5
                </button>
              </div>
            </div>

            {/* Optional: preview questions if present */}
            {q.questions && q.questions.length > 0 && (
              <div style={{ marginTop: 12 }}>
                <strong>Preview:</strong>
                {q.questions.map(qq => (
                  <div key={qq.id} style={{ marginTop: 8, padding: 8, background: "rgba(255,255,255,0.02)" }}>
                    <div style={{ fontWeight: 600 }}>{qq.text}</div>
                    <div className="small">{qq.options}</div>
                  </div>
                ))}
              </div>
            )}
          </div>
        ))
      )}
    </div>
  );
}
