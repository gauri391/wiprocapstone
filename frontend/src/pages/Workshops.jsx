import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { workshopApi, errorMessage } from "../api/client.js";
import Alert from "../components/Alert.jsx";

export default function Workshops() {
  const [workshops, setWorkshops] = useState([]);
  const [keyword, setKeyword] = useState("");
  const [searched, setSearched] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const load = async (kw = "") => {
    setLoading(true);
    setError("");
    try {
      const term = kw.trim();
      const { data } = term
        ? await workshopApi.get("/api/workshops/search", { params: { keyword: term } })
        : await workshopApi.get("/api/workshops");
      setWorkshops(data);
      setSearched(term);
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleSearch = (e) => {
    e.preventDefault();
    load(keyword);
  };

  const clearSearch = () => {
    setKeyword("");
    load("");
  };

  return (
    <section>
      <div className="page-head">
        <h1>Workshops</h1>
        <p className="muted">Find a workshop by name or category, then register for it.</p>
      </div>

      <form className="search-bar" onSubmit={handleSearch}>
        <input
          type="search"
          placeholder="Search by name or category, e.g. React or Career"
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
          aria-label="Search workshops"
        />
        <button className="btn btn-primary" type="submit">
          Search
        </button>
        {searched && (
          <button className="btn btn-ghost" type="button" onClick={clearSearch}>
            Clear
          </button>
        )}
      </form>

      <Alert type="error" message={error} />
      {loading && <p className="muted">Loading workshops...</p>}

      {!loading && !error && workshops.length === 0 && (
        <p className="empty">
          {searched ? `No workshops match "${searched}". Try another name or category.` : "No workshops have been added yet."}
        </p>
      )}

      <div className="grid">
        {workshops.map((w) => (
          <article className="card" key={w.id}>
            <span className="tag">{w.category}</span>
            <h2>{w.title}</h2>
            <p className="muted">
              {w.trainer} &middot; {w.duration}
            </p>
            <div className="card-foot">
              <span className="fee">{Number(w.fee) === 0 ? "Free" : `\u20B9${w.fee}`}</span>
              <span className={w.seats > 0 ? "seats" : "seats seats-full"}>
                {w.seats > 0 ? `${w.seats} seats left` : "Full"}
              </span>
            </div>
            <Link className="btn btn-primary btn-block" to={`/workshops/${w.id}`}>
              View details
            </Link>
          </article>
        ))}
      </div>
    </section>
  );
}
