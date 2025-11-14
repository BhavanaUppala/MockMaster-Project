import React, { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import { apiGet, apiPost } from "../api";
import { useAuth } from "../context/AuthContext";
import Spinner from "../components/Spinner";
import { showToast } from "../components/ToastContainer";

/**
 * TakeQuiz.jsx
 * - Expects backend endpoints:
 *   GET  /api/quizzes/:id
 *   POST /api/quizzes/:id/attempt
 *
 * - Payload shape sent to backend:
 *   {
 *     quizId: <number>,
 *     studentName: "Alice",
 *     answers: [
 *       { questionId: 4, answer: "option text" },
 *       ...
 *     ]
 *   }
 */

function parseOptions(optionsStr) {
  if (!optionsStr) return [];
  // Try parse JSON if options stored as JSON array
  try {
    const parsed = JSON.parse(optionsStr);
    if (Array.isArray(parsed)) return parsed;
  } catch (e) {
    // ignore
  }
  // Fallback: lines like "A) opt1\nB) opt2\n..." or comma-separated
  if (optionsStr.includes("\n")) {
    return optionsStr
      .split("\n")
      .map(s => s.replace(/^[A-Da-d]\)\s*/, "").trim())
      .filter(Boolean);
  }
  if (optionsStr.includes(",")) {
    return optionsStr.split(",").map(s => s.trim()).filter(Boolean);
  }
  return [optionsStr];
}

export default function TakeQuiz() {
  const { id } = useParams();
  const quizId = Number(id);
  const { user } = useAuth();

  const [quiz, setQuiz] = useState(null);
  const [answersMap, setAnswersMap] = useState({}); // { [questionId]: "option text" }
  const [studentName, setStudentName] = useState(user?.identifier || user?.name || "");
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [result, setResult] = useState(null);

  useEffect(() => {
    loadQuiz();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [quizId]);

  async function loadQuiz() {
    setLoading(true);
    try {
      const q = await apiGet(`/quizzes/${quizId}`);
      // ensure questions array exists
      q.questions = q.questions || [];
      setQuiz(q);
    } catch (e) {
      console.error("Failed to load quiz", e);
      showToast("Failed to load quiz: " + (e.message || e));
    } finally {
      setLoading(false);
    }
  }

  function selectOption(questionId, optionText) {
    setAnswersMap(prev => ({ ...prev, [questionId]: optionText }));
  }

  function allAnswered() {
    if (!quiz || !quiz.questions) return false;
    return quiz.questions.every(q => {
      const val = answersMap[q.id];
      return val !== undefined && val !== null && String(val).trim().length > 0;
    });
  }

  async function handleSubmit() {
    // Frontend validation
    if (!studentName || !studentName.trim()) {
      showToast("Please enter your name before submitting.");
      return;
    }
    if (!quiz || !quiz.questions || quiz.questions.length === 0) {
      showToast("No questions to submit.");
      return;
    }
    if (!allAnswered()) {
      showToast("Please answer every question.");
      return;
    }

    // Build payload
    const payload = {
      quizId: quizId,
      studentName: studentName.trim(),
      answers: quiz.questions.map(q => ({
        questionId: Number(q.id),
        answer: answersMap[q.id]
      }))
    };

    // Debug: log payload so you can verify in Network tab
    console.log("Submitting attempt payload:", payload);

    setSubmitting(true);
    try {
      const res = await apiPost(`/quizzes/${quizId}/attempt`, payload);
      console.log("Attempt response:", res);
      setResult(res);
      showToast("Attempt submitted. Score: " + (res.score ?? "—"));
    } catch (err) {
      console.error("Submit failed:", err);
      const msg = err?.message || "Server error";
      showToast("Submit failed: " + msg);
    } finally {
      setSubmitting(false);
    }
  }

  if (loading) {
    return (
      <div className="container">
        <Spinner />
        <div>Loading quiz...</div>
      </div>
    );
  }

  if (!quiz) {
    return <div className="container">Quiz not found.</div>;
  }

  return (
    <div className="container">
      <h2>{quiz.title}</h2>
      <p className="small">{quiz.description}</p>

      <div className="card" style={{ marginBottom: 12 }}>
        <label style={{ fontWeight: 600 }}>Your name</label><br />
        <input
          value={studentName}
          onChange={e => setStudentName(e.target.value)}
          placeholder="Enter your name"
        />
      </div>

      {quiz.questions.length === 0 && (
        <div className="card">No questions available for this quiz.</div>
      )}

      {quiz.questions.map((q, index) => {
        const opts = parseOptions(q.options);
        return (
          <div key={q.id} className="card" style={{ marginBottom: 12 }}>
            <div style={{ fontWeight: 700 }}>Q{index + 1}. {q.text}</div>

            <div style={{ marginTop: 8 }}>
              {opts.map((opt, i) => {
                const optText = String(opt);
                return (
                  <label key={i} style={{ display: "block", marginTop: 6, cursor: "pointer" }}>
                    <input
                      type="radio"
                      name={`q-${q.id}`}
                      checked={answersMap[q.id] === optText}
                      onChange={() => selectOption(q.id, optText)}
                    />
                    <span style={{ marginLeft: 8 }}>{String.fromCharCode(65 + i)}. {optText}</span>
                  </label>
                );
              })}
            </div>
          </div>
        );
      })}

      <div style={{ marginTop: 14 }}>
        <button className="btn" onClick={handleSubmit} disabled={submitting || !allAnswered()}>
          {submitting ? (<><Spinner small /> Submitting...</>) : "Submit"}
        </button>
      </div>

      {result && (
        <div className="card" style={{ marginTop: 16 }}>
          <h3>Result</h3>
          <div><strong>Score:</strong> {result.score ?? "—"} / {result.total ?? "—"}</div>
          {result.details && result.details.length > 0 && (
            <>
              <hr />
              {result.details.map(d => (
                <div key={d.questionId} style={{ marginTop: 8 }}>
                  <div><strong>Q:</strong> {d.questionText}</div>
                  <div><strong>Your answer:</strong> {d.selectedOptionText ?? d.answer}</div>
                  <div style={{ color: d.correct ? "lightgreen" : "salmon" }}>
                    {d.correct ? "Correct" : `Wrong — correct: ${d.correctAnswer ?? "—"}`}
                  </div>
                </div>
              ))}
            </>
          )}
        </div>
      )}
    </div>
  );
}
