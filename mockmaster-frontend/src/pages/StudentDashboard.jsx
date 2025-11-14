import { useEffect, useState } from "react";
import { apiGet } from "../api";
import { Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function StudentDashboard() {
  const [quizzes, setQuizzes] = useState([]);
  const { role } = useAuth();
if (role !== "STUDENT") return <p>Access denied</p>;

  useEffect(() => {
    apiGet("/quizzes").then(setQuizzes);
  }, []);

  return (
    <div className="container">
      <h2>Available Quizzes</h2>

      {quizzes.map((q) => (
        <div className="card" key={q.id}>
          <h4>{q.title}</h4>
          <p>{q.description}</p>
          <Link to={`/quiz/${q.id}`}>
            <button className="button">Take Quiz</button>
          </Link>
        </div>
      ))}
    </div>
  );
}
