import React from "react";
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import Navbar from "./components/Navbar";
import Home from "./pages/Home";
import TeacherDashboard from "./pages/TeacherDashboard";
import StudentDashboard from "./pages/StudentDashboard";
import TakeQuiz from "./pages/TakeQuiz";
import LoginOtp from "./pages/LoginOtp";
import StudentHistory from "./pages/StudentHistory";
import ProtectedRoute from "./components/ProtectedRoute";
import ToastContainer from "./components/ToastContainer";

export default function App() {
  return (
    <BrowserRouter>
      <Navbar />
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/login" element={<LoginOtp />} />

        <Route path="/teacher" element={
          <ProtectedRoute role="TEACHER"><TeacherDashboard /></ProtectedRoute>
        } />

        <Route path="/student" element={
          <ProtectedRoute role="STUDENT"><StudentDashboard /></ProtectedRoute>
        } />

        <Route path="/quiz/:id" element={
          <ProtectedRoute role="STUDENT"><TakeQuiz /></ProtectedRoute>
        } />

        <Route path="/history" element={
          <ProtectedRoute role="STUDENT"><StudentHistory /></ProtectedRoute>
        } />

        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>

      <ToastContainer />
    </BrowserRouter>
  );
}
