import { useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import api from "../services/api";

function Login() {
  const navigate = useNavigate();
  const location = useLocation();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const redirectByRole = (role) => {
    if (location.state?.from) {
      navigate(location.state.from, { replace: true });
      return;
    }
    if (role === "ADMIN") navigate("/admin");
    else if (role === "OWNER") navigate("/owner");
    else if (role === "STAFF") navigate("/staff");
    else navigate("/dashboard");
  };

  const handleLogin = async (event) => {
    event.preventDefault();
    setError("");
    setLoading(true);

    try {
      const { data } = await api.post("/api/auth/login", { email, password });

      localStorage.setItem("driveease_token", data.token);
      localStorage.setItem("driveease_user_id", data.userId);
      localStorage.setItem("driveease_name", data.name || "");
      localStorage.setItem("driveease_email", data.email || email);
      localStorage.setItem("driveease_role", data.role || "CUSTOMER");

      redirectByRole(data.role);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        (err.response?.status === 401 ? "Invalid email or password." : "Unable to connect to DriveEase.")
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <p className="login-label">WELCOME BACK</p>
        <h1>Login to DriveEase</h1>
        <p className="auth-subtitle">Sign in to manage your vehicle rentals.</p>

        <form onSubmit={handleLogin}>
          <div className="form-group"><label>Email</label><input type="email" value={email} onChange={e => setEmail(e.target.value)} placeholder="Enter your email" required /></div>
          <div className="form-group"><label>Password</label><input type="password" value={password} onChange={e => setPassword(e.target.value)} placeholder="Enter your password" required /></div>
          {error && <div className="form-error">{error}</div>}
          <button className="login-button" disabled={loading}>{loading ? "Signing in..." : "Login"}</button>
        </form>

        <div className="auth-footer"><span>Don't have an account?</span><button onClick={() => navigate("/register")}>Create account</button></div>
      </div>
    </div>
  );
}

export default Login;