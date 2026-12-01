import { BrowserRouter, Routes, Route, Navigate, Link } from "react-router-dom";
import { AuthProvider, useAuth } from "./AuthContext";
import Login from "./pages/Login";
import Dashboard from "./pages/Dashboard";
import Analytics from "./pages/Analytics";

function Protected({ children }) {
  const { user } = useAuth();
  return user ? children : <Navigate to="/login" />;
}

function Layout({ children }) {
  const { user, logout } = useAuth();
  return (
    <div className="app">
      <header>
        <Link to="/"><b>url-shortener</b></Link>
        {user && <span>{user.name} <button className="ghost" onClick={logout}>Logout</button></span>}
      </header>
      <main>{children}</main>
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Layout>
          <Routes>
            <Route path="/login" element={<Login />} />
            <Route path="/" element={<Protected><Dashboard /></Protected>} />
            <Route path="/analytics/:id" element={<Protected><Analytics /></Protected>} />
          </Routes>
        </Layout>
      </BrowserRouter>
    </AuthProvider>
  );
}
