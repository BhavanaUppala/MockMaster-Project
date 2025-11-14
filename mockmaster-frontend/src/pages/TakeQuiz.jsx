import React, { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import { apiGet, apiPost } from "../api";
import Spinner from "../components/Spinner";
import { showToast } from "../components/ToastContainer";

/**
 * TakeQuiz.jsx
 * - ensures payload uses answers[].answer (backend-expected)
 * - prevents submit if any question unanswered
 * - logs payload right before sending (check Network tab)
 */

function parseOptions(optionsStr) {
  if (!optionsStr) return [];
  try {
    const parsed = JSON.parse(optionsStr);
    if (Array.isArray(parsed)) return parsed;
  } catch (e) {
    return optionsStr.split("\n").map(s => s.replace(/^[A-Da-d]\)\s*/, "").trim()).filter(Boolean);
  }
  return [];
}

export default function TakeQuiz() {
  const { id } = useParams();
  const [quiz, setQuiz] = useState(null);
  const [answers, setAnswers] = useState({}); // { [questionId]: "option text" }
  const [submitting, setSubmitting] = useState(false);
  const [result, setResult] = useState(null);
  const [studentName, setStudentName] = useState(localStorage.getItem("mockmaster_student") || "");

  useEffect(() => {
    loadQuiz();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  async function loadQuiz() {
    try {
      const q = await apiGet(`/quizzes/${id}`);
      let questions = q.questions || [];
      // only published (if backend sets published), else keep all
      questions = questions.filter(qi => qi.published === true || qi.published == null);
      q.questions = questions;
      setQuiz(q);
    } catch (e) {
      console.error("loadQuiz error:", e);
      showToast("Failed to load quiz: " + (e.message || e));
    }
  }

  function setAnswer(questionId, optionText) {
    setAnswers(prev => {
      const out = { ...prev, [questionId]: optionText };
      return out;
    });
  }

  // Are all questions answered?
  function allAnswered() {
    if (!quiz || !quiz.questions) return false;
    return quiz.questions.every(q => {
      const val = answers[q.id];
      return val !== undefined && val !== null && String(val).trim().length > 0;
    });
  }

  async function submit() {
    if (!studentName || !studentName.trim()) {
      showToast("Please enter your name before submitting.");
      return;
    }

    if (!quiz || !quiz.questions) {
      showToast("No quiz loaded.");
      return;
    }

    if (!allAnswered()) {
      showToast("Please answer every question before submitting.");
      return;
    }

    // Build payload exactly as backend expects:
    const payload = {
      quizId: Number(id),
      studentName: studentName.trim(),
      answers: quiz.questions.map(q => ({
        questionId: Number(q.id),
        // *** IMPORTANT: field name MUST be 'answer' to satisfy backend validation ***
        answer: answers[q.id]
      }))
    };

    // DEBUG: log payload so you can verify in browser console and network tab
    console.log("Attempt payload (about to send):", payload);

    setSubmitting(true);
    try {
      const res = await apiPost(`/quizzes/${id}/attempt`, payload);
      console.log("Attempt response:", res);
      setResult(res);
      localStorage.setItem("mockmaster_student", studentName.trim());
      showToast("Submitted. Score: " + (res.score ?? "—"));
    } catch (err) {
      console.error("Submit error:", err);
      // If server returned validation errors, they may be inside err.message or err.response text
      showToast("Submit failed: " + (err.message || "server error"));
    } finally {
      setSubmitting(false);
    }
  }

  if (!quiz) return <div className="container"><Spinner /> Loading quiz...</div>;

  return (
    <div className="container">
      <h2>{quiz.title}</h2>
      <p className="small">{quiz.description}</p>

      <div className="card">
        <label>Your name</label><br />
        <input value={studentName} onChange={e => setStudentName(e.target.value)} placeholder="Enter your name" />
      </div>

      {quiz.questions.length === 0 && <div className="card small">No questions available.</div>}

      {quiz.questions.map((q, idx) => {
        const opts = parseOptions(q.options);
        return (
          <div key={q.id} className="card">
            <div style={{ fontWeight: 600 }}>Q{idx + 1}. {q.text}</div>
            <div style={{ marginTop: 8 }}>
              {opts.map((opt, i) => (
                <label key={i} style={{ display: "block", marginTop: 6 }}>
                  <input
                    type="radio"
                    name={`q-${q.id}`}
                    checked={answers[q.id] === opt}
                    onChange={() => setAnswer(q.id, opt)}
                  />
                  <span style={{ marginLeft: 8 }}>{String.fromCharCode(65 + i)}. {opt}</span>
                </label>
              ))}
            </div>
          </div>
        );
      })}

      <div style={{ marginTop: 12 }}>
        <button className="btn" onClick={submit} disabled={submitting || !allAnswered()}>
          {submitting ? (<><Spinner small /> Submitting...</>) : "Submit"}
        </button>
      </div>

      {result && (
        <div className="card" style={{ marginTop: 16 }}>
          <h3>Result</h3>
          <div>Score: {result.score ?? "—"} / {result.total ?? "—"}</div>
          {result.details && result.details.map(d => (
            <div key={d.questionId} className="small" style={{ marginTop: 8 }}>
              <div><strong>Q:</strong> {d.questionText}</div>
              <div><strong>Your answer:</strong> {d.selectedOptionText ?? d.answer ?? d.selected}</div>
              <div><strong>{d.correct ? "Correct" : "Wrong"}</strong></div>
            </div>
          ))}
        </div>
      )}

    </div>
  );
}
