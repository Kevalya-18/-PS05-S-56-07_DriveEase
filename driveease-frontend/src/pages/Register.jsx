import { useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../services/api";

function Register() {
  const navigate = useNavigate();
  const [formData, setFormData] = useState({ name: "", email: "", password: "", phone: "" });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const change = e => setFormData(p => ({ ...p, [e.target.name]: e.target.value }));

  const submit = async e => {
    e.preventDefault();
    setError("");
    setSuccess("");
    setLoading(true);
    try {
      await api.post("/api/auth/register", formData);
      setSuccess("Account created successfully. Redirecting to login...");
      setTimeout(() => navigate("/login"), 1000);
    } catch (err) {
      setError(err.response?.data?.message || "Unable to create your account.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <p className="login-label">JOIN DRIVE EASE</p>
        <h1>Create your account</h1>
        <p className="auth-subtitle">Create an account and start your journey with DriveEase.</p>
        <form onSubmit={submit}>
          <div className="form-group"><label>Full Name</label><input name="name" value={formData.name} onChange={change} placeholder="Enter your full name" required /></div>
          <div className="form-group"><label>Email</label><input name="email" type="email" value={formData.email} onChange={change} placeholder="Enter your email" required /></div>
          <div className="form-group"><label>Phone</label><input name="phone" value={formData.phone} onChange={change} placeholder="Enter your phone number" required /></div>
          <div className="form-group"><label>Password</label><input name="password" type="password" minLength="6" value={formData.password} onChange={change} placeholder="Minimum 6 characters" required /></div>
          {error && <div className="form-error">{error}</div>}
          {success && <div className="form-success">{success}</div>}
          <button className="login-button" disabled={loading}>{loading ? "Creating..." : "Create Account"}</button>
        </form>
        <div className="auth-footer"><span>Already have an account?</span><button onClick={() => navigate("/login")}>Login</button></div>
      </div>
    </div>
  );
}

export default Register;