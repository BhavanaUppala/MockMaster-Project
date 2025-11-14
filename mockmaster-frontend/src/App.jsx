import { BrowserRouter, Routes, Route } from "react-router-dom";
import Navbar from "./components/Navbar";
import Home from "./pages/Home";
import TeacherDashboard from "./pages/TeacherDashboard";
import StudentDashboard from "./pages/StudentDashboard";
import TakeQuiz from "./pages/TakeQuiz";
import Login from "./pages/Login";
import StudentHistory from "./pages/StudentHistory";
import ToastContainer from "./components/ToastContainer";

export default function App() {
  return (
    <BrowserRouter>
      <Navbar />
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/login" element={<Login />} />
        <Route path="/teacher" element={<TeacherDashboard />} />
        <Route path="/student" element={<StudentDashboard />} />
        <Route path="/quiz/:id" element={<TakeQuiz />} />
        <Route path="/history" element={<StudentHistory />} />
      </Routes>
      <ToastContainer />
    </BrowserRouter>
  );
}
