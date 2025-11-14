import React, { useEffect, useState } from "react";
import { apiGet, apiPost } from "../api";
import Spinner from "../components/Spinner";
import { showToast } from "../components/ToastContainer";

/**
 * Teacher Dashboard
 * - lists quizzes
 * - create quiz (simple)
 * - generate questions for a quiz (calls backend Gemini flow)
 * - preview generated questions and publish them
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

export default function TeacherDashboard() {
  const [quizzes, setQuizzes] = useState([]);
  const [title, setTitle] = useState("");
  const [desc, setDesc] = useState("");
  const [loadingCreate, setLoadingCreate] = useState(false);
  const [generatingFor, setGeneratingFor] = useState(null); // quizId when generating
  const [refreshFlag, setRefreshFlag] = useState(0);

  useEffect(() => {
    loadQuizzes();
  }, [refreshFlag]);

  async function loadQuizzes() {
    try {
      const data = await apiGet("/quizzes");
      setQuizzes(data || []);
    } catch (e) {
      console.error(e);
      showToast("Failed to load quizzes: " + (e.message || e));
    }
  }

  async function createQuiz() {
    if (!title.trim()) { showToast("Title required"); return; }
    setLoadingCreate(true);
    try {
      const body = { teacherId: 1, title: title.trim(), description: desc.trim() };
      await apiPost("/quizzes", body);
      showToast("Quiz created");
      setTitle(""); setDesc("");
      setRefreshFlag(f => f + 1);
    } catch (e) {
      console.error(e);
      showToast("Create quiz failed: " + (e.message || e));
    } finally {
      setLoadingCreate(false);
    }
  }

  async function generateQuestions(quizId, count = 3, topic = "") {
    setGeneratingFor(quizId);
    try {
      const generated = await apiPost(`/quizzes/${quizId}/generate-questions`, { count, topic });
      const n = (generated && generated.length) || 0;
      showToast(`Generated ${n} questions`);
      // refresh quizzes to see updated counts / questions (controller returns quiz.questions when expanded)
      setRefreshFlag(f => f + 1);
    } catch (e) {
      console.error(e);
      showToast("Generation failed: " + (e.message || e));
    } finally {
      setGeneratingFor(null);
    }
  }

  async function publishQuestion(questionId) {
    try {
      await apiPost(`/questions/${questionId}/publish`, {}); // backend uses POST /questions/{id}/publish
      showToast("Published");
      setRefreshFlag(f => f + 1);
    } catch (e) {
      console.error(e);
      showToast("Publish failed: " + (e.message || e));
    }
  }

  async function regenerateSingle(quizId, questionId, topic = "") {
    try {
      const res = await apiPost(`/quizzes/${quizId}/generate-questions`, { count: 1, topic });
      if (res && res.length > 0) {
        showToast("Regenerated question");
      } else {
        showToast("Regenerate returned no question");
      }
      setRefreshFlag(f => f + 1);
    } catch (e) {
      console.error(e);
      showToast("Regenerate failed: " + (e.message || e));
    }
  }

  // Local-only edit (UI only). If you want persistence, add PUT /api/questions/{id}
  function saveLocalEdit(quizId, updatedQuestion) {
    // update quizzes state so UI reflects edit immediately
    setQuizzes(prev => prev.map(qz => {
      if (qz.id !== quizId) return qz;
      return {
        ...qz,
        questions: (qz.questions || []).map(q => q.id === updatedQuestion.id ? updatedQuestion : q)
      };
    }));
    showToast("Saved locally (in UI). To persist, add PUT endpoint.");
  }

  return (
    <div className="container">
      <h2>Teacher Dashboard</h2>

      <div className="card">
        <h3>Create Quiz</h3>
        <input placeholder="Title" value={title} onChange={e=>setTitle(e.target.value)} /><br/><br/>
        <textarea placeholder="Description" value={desc} onChange={e=>setDesc(e.target.value)} /><br/><br/>
        <button className="btn" onClick={createQuiz} disabled={loadingCreate}>
          {loadingCreate ? <><Spinner small/> Creating...</> : "Create Quiz"}
        </button>
      </div>

      <h3>Your Quizzes</h3>
      {quizzes.length === 0 && <div className="card small">No quizzes yet.</div>}

      {quizzes.map(quiz => (
        <div className="card" key={quiz.id}>
          <div style={{display:"flex", justifyContent:"space-between", alignItems:"center"}}>
            <div>
              <h4>{quiz.title}</h4>
              <p className="small">{quiz.description}</p>
              <div className="small">Questions: {quiz.questionCount ?? (quiz.questions?.length ?? 0)}</div>
            </div>

            <div style={{textAlign:"right"}}>
              <button
                className="btn"
                onClick={()=>generateQuestions(quiz.id, 3, quiz.title)}
                disabled={generatingFor === quiz.id}
              >
                {generatingFor === quiz.id ? <><Spinner small/> Generating</> : "Generate 3"}
              </button>
              <button className="btn" style={{marginLeft:8}} onClick={()=>generateQuestions(quiz.id, 5, quiz.title)}>
                Generate 5
              </button>
            </div>
          </div>

          {/* Questions preview (if included by backend) */}
          {quiz.questions && quiz.questions.length > 0 && (
            <div style={{marginTop:12}}>
              <strong>Preview questions:</strong>
              {quiz.questions.map(q => (
                <div key={q.id} className="card" style={{marginTop:8}}>
                  <div style={{display:"flex", justifyContent:"space-between"}}>
                    <div>
                      <div style={{fontWeight:600}}>{q.text}</div>
                      <div className="small">{parseOptions(q.options).join(" | ")}</div>
                      <div className="small">Published: {q.published ? "Yes" : "No"}</div>
                    </div>
                    <div style={{display:"flex", flexDirection:"column", gap:8}}>
                      {!q.published && <button className="btn" onClick={()=>publishQuestion(q.id)}>Publish</button>}
                      <button className="btn" onClick={()=>regenerateSingle(quiz.id, q.id, quiz.title)}>Regenerate</button>
                      <button className="btn" onClick={()=>saveLocalEdit(quiz.id, {...q, text: q.text + " (edited)"})}>Quick Edit</button>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      ))}
    </div>
  );
}
