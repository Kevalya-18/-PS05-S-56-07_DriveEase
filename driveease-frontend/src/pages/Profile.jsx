import { useNavigate } from "react-router-dom";

function Profile() {
  const navigate = useNavigate();
  const name = localStorage.getItem("driveease_name") || "Customer";
  const email = localStorage.getItem("driveease_email") || "";
  const id = localStorage.getItem("driveease_user_id") || "";

  return (
    <div className="profile-page">
      <nav className="dashboard-navbar"><div className="dashboard-logo" onClick={() => navigate("/dashboard")}>DriveEase</div><div className="dashboard-nav-right"><button className="dashboard-secondary-button" onClick={() => navigate("/dashboard")}>Dashboard</button><button className="dashboard-logout" onClick={() => { localStorage.clear(); navigate("/login"); }}>Logout</button></div></nav>
      <main className="profile-content">
        <section className="profile-header"><p className="dashboard-label">MY PROFILE</p><h1>Account Profile</h1><p>Your DriveEase account information.</p></section>
        <section className="profile-card">
          <div className="profile-avatar">{name.charAt(0).toUpperCase()}</div>
          <div className="profile-info">
            <div className="profile-item"><span>Name</span><strong>{name}</strong></div>
            <div className="profile-item"><span>Email</span><strong>{email}</strong></div>
            <div className="profile-item"><span>User ID</span><strong>{id}</strong></div>
            <div className="profile-item"><span>Role</span><strong>Customer</strong></div>
          </div>
        </section>
      </main>
    </div>
  );
}

export default Profile;