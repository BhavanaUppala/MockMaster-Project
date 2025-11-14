import { useNavigate } from "react-router-dom";

export default function Home() {
  const nav = useNavigate();

  return (
    <div className="container">
      <h1>Welcome to MockMaster</h1>
      <p>Practice quizzes — teachers create quizzes, students take them.</p>

      <div style={{ display: "flex", gap: 20, marginTop: 20 }}>
        <button className="btn" onClick={() => nav("/login?role=TEACHER")}>
          Login as Teacher
        </button>

        <button className="btn" onClick={() => nav("/login?role=STUDENT")}>
          Login as Student
        </button>
      </div>
    </div>
  );
}
