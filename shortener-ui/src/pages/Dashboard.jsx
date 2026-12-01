import { useEffect, useState, useCallback } from "react";
import { Link } from "react-router-dom";
import api from "../api";

export default function Dashboard() {
  const [links, setLinks] = useState([]);
  const [summary, setSummary] = useState({ totalLinks: 0, totalClicks: 0 });
  const [form, setForm] = useState({ originalUrl: "", expiresAt: "", customAlias: "" });
  const [error, setError] = useState("");

  const load = useCallback(async () => {
    const [l, s] = await Promise.all([api.get("/api/urls"), api.get("/api/analytics/summary")]);
    setLinks(l.data);
    setSummary(s.data);
  }, []);

  useEffect(() => {
    load();
    const t = setInterval(load, 5000);   // "real-time" via polling
    return () => clearInterval(t);
  }, [load]);

  const create = async (e) => {
    e.preventDefault();
    setError("");
    try {
      await api.post("/api/urls", {
        originalUrl: form.originalUrl,
        expiresAt: form.expiresAt || null,
        customAlias: form.customAlias || null,
      });
      setForm({ originalUrl: "", expiresAt: "", customAlias: "" });
      load();
    } catch (err) {
      setError(err.response?.data?.message || "Could not create link");
    }
  };

 const remove = async (id) => {
  if (!confirm("Delete this link?")) return;
  try {
    await api.delete(`/api/urls/${id}`);
    load();
  } catch (err) {
    setError(err.response?.data?.message || "Could not delete link");
  }
};

  const copy = (text) => navigator.clipboard.writeText(text);

  return (
    <>
      <div className="cards">
        <div className="card"><span>Total links</span><b>{summary.totalLinks}</b></div>
        <div className="card"><span>Total clicks</span><b>{summary.totalClicks}</b></div>
      </div>

      <form className="create" onSubmit={create}>
        <input placeholder="https://your-long-url.com/..." value={form.originalUrl}
               onChange={(e) => setForm({ ...form, originalUrl: e.target.value })} required />
        <input placeholder="Custom alias (optional)" value={form.customAlias}
               onChange={(e) => setForm({ ...form, customAlias: e.target.value })} />
        <input type="datetime-local" value={form.expiresAt}
               onChange={(e) => setForm({ ...form, expiresAt: e.target.value })} />
        <button type="submit">Shorten</button>
      </form>
      {error && <p className="error">{error}</p>}

      <table>
        <thead>
          <tr><th>Short link</th><th>Original</th><th>Clicks</th><th>Expires</th><th>Status</th><th></th></tr>
        </thead>
        <tbody>
          {links.map((l) => (
            <tr key={l.id}>
              <td><a href={l.shortUrl} target="_blank" rel="noreferrer">{l.shortCode}</a>{" "}
                  <button className="ghost" onClick={() => copy(l.shortUrl)}>Copy</button></td>
              <td className="truncate" title={l.originalUrl}>{l.originalUrl}</td>
              <td>{l.clickCount}</td>
              <td>{l.expiresAt ? new Date(l.expiresAt).toLocaleString() : "Never"}</td>
              <td><span className={l.expired ? "badge red" : "badge green"}>{l.expired ? "Expired" : "Active"}</span></td>
              <td>
                <Link to={`/analytics/${l.id}`}>Analytics</Link>{" "}
                <button className="ghost" onClick={() => remove(l.id)}>Delete</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </>
  );
}