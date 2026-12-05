import { useCallback, useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { registrationApi, workshopApi, errorMessage } from "../api/client.js";
import { useAuth } from "../context/AuthContext.jsx";
import Alert from "../components/Alert.jsx";

export default function WorkshopDetails() {
  const { id } = useParams();
  const { user, isAdmin } = useAuth();

  const [workshop, setWorkshop] = useState(null);
  const [registered, setRegistered] = useState(false);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const load = useCallback(async () => {
    try {
      const { data } = await workshopApi.get(`/api/workshops/${id}`);
      setWorkshop(data);
      if (!isAdmin) {
        const check = await registrationApi.get("/api/registrations/check", {
          params: { studentId: user.id, workshopId: id },
        });
        setRegistered(check.data.registered);
      }
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [id, isAdmin, user.id]);

  useEffect(() => {
    load();
  }, [load]);

  const handleRegister = async () => {
    setError("");
    setSuccess("");
    setBusy(true);
    try {
      await registrationApi.post("/api/registrations", { workshopId: Number(id) });
      setSuccess("You are registered for this workshop.");
      await load();
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  if (loading) return <p className="muted">Loading workshop...</p>;
  if (!workshop) {
    return (
      <section>
        <Alert type="error" message={error || "Workshop not found."} />
        <Link to="/">Back to workshops</Link>
      </section>
    );
  }

  const full = workshop.seats <= 0;

  return (
    <section className="details">
      <Link to="/" className="back">
        &larr; Back to workshops
      </Link>
      <span className="tag">{workshop.category}</span>
      <h1>{workshop.title}</h1>
      <p className="lead">{workshop.description || "No description provided."}</p>

      <dl className="facts">
        <div>
          <dt>Trainer</dt>
          <dd>{workshop.trainer}</dd>
        </div>
        <div>
          <dt>Duration</dt>
          <dd>{workshop.duration}</dd>
        </div>
        <div>
          <dt>Fee</dt>
          <dd>{Number(workshop.fee) === 0 ? "Free" : `\u20B9${workshop.fee}`}</dd>
        </div>
        <div>
          <dt>Seats left</dt>
          <dd>{workshop.seats}</dd>
        </div>
      </dl>

      <Alert type="success" message={success} />
      <Alert type="error" message={error} />

      {!isAdmin && (
        <div className="actions">
          {registered ? (
            <>
              <button className="btn btn-primary" disabled>
                Already registered
              </button>
              <Link to="/my-registrations">View my registrations</Link>
            </>
          ) : (
            <button className="btn btn-primary" onClick={handleRegister} disabled={busy || full}>
              {busy ? "Registering..." : full ? "No seats left" : "Register for this workshop"}
            </button>
          )}
        </div>
      )}
      {isAdmin && <p className="muted">Admins manage workshops from the Manage Workshops page.</p>}
    </section>
  );
}
