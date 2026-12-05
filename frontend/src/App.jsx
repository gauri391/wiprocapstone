import { Navigate, Route, Routes } from "react-router-dom";
import Navbar from "./components/Navbar.jsx";
import ProtectedRoute from "./components/ProtectedRoute.jsx";
import Login from "./pages/Login.jsx";
import Register from "./pages/Register.jsx";
import Workshops from "./pages/Workshops.jsx";
import WorkshopDetails from "./pages/WorkshopDetails.jsx";
import MyRegistrations from "./pages/MyRegistrations.jsx";
import AdminWorkshops from "./pages/AdminWorkshops.jsx";

export default function App() {
  return (
    <>
      <Navbar />
      <main className="container">
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/" element={<ProtectedRoute><Workshops /></ProtectedRoute>} />
          <Route path="/workshops/:id" element={<ProtectedRoute><WorkshopDetails /></ProtectedRoute>} />
          <Route
            path="/my-registrations"
            element={<ProtectedRoute role="STUDENT"><MyRegistrations /></ProtectedRoute>}
          />
          <Route path="/admin" element={<ProtectedRoute role="ADMIN"><AdminWorkshops /></ProtectedRoute>} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </>
  );
}
