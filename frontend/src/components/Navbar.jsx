import { NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";

export default function Navbar() {
  const { user, logout, isAdmin } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <NavLink to="/" className="brand">
          CampusWorkshop Hub
        </NavLink>
        <nav className="nav-links">
          {user && (
            <NavLink to="/" end>
              Workshops
            </NavLink>
          )}
          {user && !isAdmin && <NavLink to="/my-registrations">My Registrations</NavLink>}
          {isAdmin && <NavLink to="/admin">Manage Workshops</NavLink>}
          {!user && <NavLink to="/login">Login</NavLink>}
          {!user && <NavLink to="/register">Register</NavLink>}
        </nav>
        {user && (
          <div className="nav-user">
            <span>
              {user.name} <small>({user.role.toLowerCase()})</small>
            </span>
            <button className="btn btn-ghost" onClick={handleLogout}>
              Log out
            </button>
          </div>
        )}
      </div>
    </header>
  );
}
