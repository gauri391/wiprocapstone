import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { registrationApi, errorMessage } from "../api/client.js";
import { useAuth } from "../context/AuthContext.jsx";
import Alert from "../components/Alert.jsx";

export default function MyRegistrations() {
  const { user } = useAuth();
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const load = async () => {
      try {
        const { data } = await registrationApi.get(`/api/registrations/student/${user.id}`);
        setItems(data);
      } catch (err) {
        setError(errorMessage(err));
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [user.id]);

  return (
    <section>
      <div className="page-head">
        <h1>My registrations</h1>
        <p className="muted">Workshops you have registered for.</p>
      </div>
      <Alert type="error" message={error} />
      {loading && <p className="muted">Loading your registrations...</p>}

      {!loading && !error && items.length === 0 && (
        <p className="empty">
          You have not registered for any workshop yet. <Link to="/">Browse workshops</Link>
        </p>
      )}

      {items.length > 0 && (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Workshop</th>
                <th>Registered on</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {items.map((r) => (
                <tr key={r.id}>
                  <td>
                    <Link to={`/workshops/${r.workshopId}`}>{r.workshopTitle}</Link>
                  </td>
                  <td>{new Date(r.registrationDate).toLocaleDateString()}</td>
                  <td>
                    <span className="badge">{r.status}</span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
