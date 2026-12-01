import { useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../api";
import { useAuth } from "../AuthContext";

export default function Login() {
  const [mode, setMode] = useState("login");
  const [form, setForm] = useState({ name: "", email: "", password: "" });
  const [error, setError] = useState("");
  const { saveSession } = useAuth();
  const navigate = useNavigate();

  const submit = async (e) => {
    e.preventDefault();
    setError("");
    try {
      const url = mode === "login" ? "/api/auth/login" : "/api/auth/register";
      const { data } = await api.post(url, form);
      saveSession(data);
      navigate("/");
    } catch (err) {
      setError(err.response?.data?.message || err.response?.data?.error || "Something went wrong");
    }
  };

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  return (
    <div className="auth-card">
      <h2>{mode === "login" ? "Welcome back" : "Create account"}</h2>
      <form onSubmit={submit}>
        {mode === "register" && <input placeholder="Name" value={form.name} onChange={set("name")} required />}
        <input type="email" placeholder="Email" value={form.email} onChange={set("email")} required />
        <input type="password" placeholder="Password (min 6)" value={form.password} onChange={set("password")} required />
        {error && <p className="error">{error}</p>}
        <button type="submit">{mode === "login" ? "Log in" : "Sign up"}</button>
      </form>
      <p className="muted" onClick={() => setMode(mode === "login" ? "register" : "login")} style={{ cursor: "pointer" }}>
        {mode === "login" ? "No account? Sign up" : "Have an account? Log in"}
      </p>
    </div>
  );
}