import React, { useEffect, useState } from "react";
import { apiGet } from "../api";
import { useAuth } from "../context/AuthContext";
import Spinner from "../components/Spinner";

export default function StudentHistory() {
  const { user, role } = useAuth();
  const [attempts, setAttempts] = useState(null);

  useEffect(() => {
    if (!user) return;
    const identifier = user.identifier || user.name;
    apiGet(`/attempts?student=${encodeURIComponent(identifier)}`)
      .then(setAttempts)
      .catch(err => {
        console.error(err);
        setAttempts([]);
      });
  }, [user]);

  if (!user) return <div>Please login</div>;
  if (!attempts) return <Spinner />;

  return (
    <div className="container">
      <h2>My Attempts</h2>
      {attempts.length === 0 && <div>No attempts found</div>}
      {attempts.map(a => (
        <div key={a.id} className="card">
          <div>Quiz: {a.quizTitle}</div>
          <div>Score: {a.score} / {a.total}</div>
          <div>Date: {a.createdAt}</div>
        </div>
      ))}
    </div>
  );
}
