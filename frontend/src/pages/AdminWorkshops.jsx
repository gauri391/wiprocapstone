import { useEffect, useState } from "react";
import { workshopApi, errorMessage } from "../api/client.js";
import Alert from "../components/Alert.jsx";

const EMPTY = { title: "", category: "", description: "", duration: "", trainer: "", fee: "", seats: "" };

export default function AdminWorkshops() {
  const [workshops, setWorkshops] = useState([]);
  const [form, setForm] = useState(EMPTY);
  const [editingId, setEditingId] = useState(null);
  const [errors, setErrors] = useState({});
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const load = async () => {
    try {
      const { data } = await workshopApi.get("/api/workshops");
      setWorkshops(data);
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const validate = () => {
    const found = {};
    if (!form.title.trim()) found.title = "Title is required";
    if (!form.category.trim()) found.category = "Category is required";
    if (!form.duration.trim()) found.duration = "Duration is required";
    if (!form.trainer.trim()) found.trainer = "Trainer is required";
    if (form.fee === "" || Number.isNaN(Number(form.fee)) || Number(form.fee) < 0) {
      found.fee = "Enter a fee of 0 or more";
    }
    if (form.seats === "" || !Number.isInteger(Number(form.seats)) || Number(form.seats) < 0) {
      found.seats = "Enter a whole number of seats (0 or more)";
    }
    setErrors(found);
    return Object.keys(found).length === 0;
  };

  const resetForm = () => {
    setForm(EMPTY);
    setEditingId(null);
    setErrors({});
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    if (!validate()) return;

    const payload = { ...form, fee: Number(form.fee), seats: Number(form.seats) };
    setBusy(true);
    try {
      if (editingId) {
        await workshopApi.put(`/api/workshops/${editingId}`, payload);
        setSuccess("Workshop updated.");
      } else {
        await workshopApi.post("/api/workshops", payload);
        setSuccess("Workshop added.");
      }
      resetForm();
      await load();
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  const startEdit = (w) => {
    setEditingId(w.id);
    setForm({
      title: w.title,
      category: w.category,
      description: w.description || "",
      duration: w.duration,
      trainer: w.trainer,
      fee: String(w.fee),
      seats: String(w.seats),
    });
    setErrors({});
    setSuccess("");
    setError("");
    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  const handleDelete = async (w) => {
    if (!window.confirm(`Delete "${w.title}"? This cannot be undone.`)) return;
    setError("");
    setSuccess("");
    try {
      await workshopApi.delete(`/api/workshops/${w.id}`);
      setSuccess("Workshop deleted.");
      if (editingId === w.id) resetForm();
      await load();
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  const field = (name, label, type = "text") => (
    <div className="field">
      <label htmlFor={name}>{label}</label>
      <input id={name} name={name} type={type} value={form[name]} onChange={handleChange} min={type === "number" ? 0 : undefined} />
      {errors[name] && <span className="field-error">{errors[name]}</span>}
    </div>
  );

  return (
    <section>
      <div className="page-head">
        <h1>Manage workshops</h1>
        <p className="muted">Add, update or delete the workshops students can register for.</p>
      </div>

      <Alert type="success" message={success} />
      <Alert type="error" message={error} />

      <form className="panel" onSubmit={handleSubmit} noValidate>
        <h2>{editingId ? "Update workshop" : "Add a workshop"}</h2>
        <div className="form-grid">
          {field("title", "Title")}
          {field("category", "Category")}
          {field("trainer", "Trainer")}
          {field("duration", "Duration (e.g. 2 days)")}
          {field("fee", "Fee (\u20B9)", "number")}
          {field("seats", "Seats", "number")}
        </div>
        <div className="field">
          <label htmlFor="description">Description</label>
          <textarea id="description" name="description" rows="3" value={form.description} onChange={handleChange} />
        </div>
        <div className="actions">
          <button className="btn btn-primary" type="submit" disabled={busy}>
            {busy ? "Saving..." : editingId ? "Save changes" : "Add workshop"}
          </button>
          {editingId && (
            <button className="btn btn-ghost" type="button" onClick={resetForm}>
              Cancel
            </button>
          )}
        </div>
      </form>

      <h2 className="section-title">All workshops</h2>
      {loading && <p className="muted">Loading workshops...</p>}
      {!loading && workshops.length === 0 && <p className="empty">No workshops yet. Add the first one above.</p>}
      {workshops.length > 0 && (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Title</th>
                <th>Category</th>
                <th>Trainer</th>
                <th>Duration</th>
                <th>Fee</th>
                <th>Seats</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {workshops.map((w) => (
                <tr key={w.id}>
                  <td>{w.title}</td>
                  <td>{w.category}</td>
                  <td>{w.trainer}</td>
                  <td>{w.duration}</td>
                  <td>{Number(w.fee) === 0 ? "Free" : `\u20B9${w.fee}`}</td>
                  <td>{w.seats}</td>
                  <td className="row-actions">
                    <button className="btn btn-small" onClick={() => startEdit(w)}>
                      Edit
                    </button>
                    <button className="btn btn-small btn-danger" onClick={() => handleDelete(w)}>
                      Delete
                    </button>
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
