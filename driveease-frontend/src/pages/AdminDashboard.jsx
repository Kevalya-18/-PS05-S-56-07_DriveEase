import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../services/api";

function AdminDashboard() {
  const navigate=useNavigate(); const name=localStorage.getItem("driveease_name")||"Admin";
  const [data,setData]=useState({users:[],vehicles:[],bookings:[],dashboard:null}); const [loading,setLoading]=useState(true); const [error,setError]=useState("");
  useEffect(()=>{Promise.all([api.get("/management/users"),api.get("/management/vehicles"),api.get("/management/bookings"),api.get("/management/dashboard")]).then(([u,v,b,d])=>setData({users:u.data||[],vehicles:v.data||[],bookings:b.data||[],dashboard:d.data})).catch(()=>setError("Unable to load admin dashboard.")).finally(()=>setLoading(false))},[]);
  const logout=()=>{localStorage.clear();navigate("/login")};
  return <div className="dashboard-page"><nav className="dashboard-navbar"><div className="dashboard-logo" onClick={()=>navigate("/")}>DriveEase</div><div className="dashboard-nav-right"><span className="dashboard-user">{name} · Admin</span><button className="dashboard-logout" onClick={logout}>Logout</button></div></nav>
  <main className="dashboard-content"><section className="dashboard-welcome"><p className="dashboard-label">ADMIN DASHBOARD</p><h1>Welcome, {name}</h1><p>Manage DriveEase platform operations.</p></section>
  {error&&<div className="form-error">{error}</div>}{loading?<div className="owner-message"><h2>Loading dashboard...</h2></div>:<section className="stats-grid"><div className="stat-card"><span>Users</span><strong>{data.users.length}</strong></div><div className="stat-card"><span>Vehicles</span><strong>{data.vehicles.length}</strong></div><div className="stat-card"><span>Bookings</span><strong>{data.bookings.length}</strong></div></section>}
  <section className="dashboard-cards"><div className="dashboard-card"><div className="dashboard-card-icon">👥</div><h2>Users</h2><p>View registered DriveEase users.</p><button className="dashboard-primary-button" onClick={()=>navigate("/admin/users")}>Manage Users</button></div><div className="dashboard-card"><div className="dashboard-card-icon">🚗</div><h2>Vehicles</h2><p>View the vehicle inventory.</p><button className="dashboard-primary-button" onClick={()=>navigate("/admin/vehicles")}>View Vehicles</button></div><div className="dashboard-card"><div className="dashboard-card-icon">📋</div><h2>Bookings</h2><p>View all rental bookings.</p><button className="dashboard-primary-button" onClick={()=>navigate("/admin/bookings")}>View Bookings</button></div><div className="dashboard-card"><div className="dashboard-card-icon">⚙️</div><h2>Actions</h2><p>Review management activity.</p><button className="dashboard-secondary-button" onClick={()=>navigate("/admin/actions")}>View Actions</button></div></section>
  </main></div>;
}
export default AdminDashboard;