import { Link } from "react-router-dom";
export default function Home() {
  return (
    <div className="container">
      <h1>Welcome to MockMaster</h1>
      <p className="small">Create quizzes, auto-generate questions with Gemini, and let students take them with instant scoring.</p>

      <div style={{display:"flex",gap:12, marginTop:18}}>
        <Link to="/teacher"><button className="btn">Go to Teacher</button></Link>
        <Link to="/student"><button className="btn">Go to Student</button></Link>
      </div>

      <div style={{marginTop:20}}>
        <h3>How it works</h3>
        <ul>
          <li>Create a quiz (teacher)</li>
          <li>Generate questions using AI</li>
          <li>Approve (publish) questions</li>
          <li>Students take quiz and see scores</li>
        </ul>
      </div>
    </div>
  );
}
