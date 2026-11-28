import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../services/api";

function OwnerDashboard() {
  const navigate = useNavigate();
  const name = localStorage.getItem("driveease_name") || "Owner";
  const userId = localStorage.getItem("driveease_user_id");
  const [vehicles, setVehicles] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const load = async () => {
    try {
      setLoading(true);
      const [v, b] = await Promise.all([
        api.get(`/vehicles/user/${userId}`),
        api.get("/bookings/owner")
      ]);
      setVehicles(v.data || []);
      setBookings(b.data || []);
    } catch (err) {
      setError(typeof err.response?.data === "string" ? err.response.data : "Unable to load owner dashboard.");
    } finally { setLoading(false); }
  };

  useEffect(() => { if (userId) load(); }, [userId]);

  const updateBooking = async (id, action) => {
    try {
      await api.put(`/bookings/${id}/${action}`);
      load();
    } catch (err) {
      setError(typeof err.response?.data === "string" ? err.response.data : `Unable to ${action} booking.`);
    }
  };

  const logout = () => { localStorage.clear(); navigate("/login"); };

  return (
    <div className="dashboard-page">
      <nav className="dashboard-navbar"><div className="dashboard-logo" onClick={() => navigate("/")}>DriveEase</div><div className="dashboard-nav-right"><span className="dashboard-user">{name} · Owner</span><button className="dashboard-logout" onClick={logout}>Logout</button></div></nav>
      <main className="dashboard-content">
        <section className="dashboard-welcome"><p className="dashboard-label">OWNER DASHBOARD</p><h1>Welcome, {name}</h1><p>Manage your vehicles and rental requests.</p></section>
        {error && <div className="form-error">{error}</div>}
        <section className="stats-grid"><div className="stat-card"><span>My Vehicles</span><strong>{vehicles.length}</strong></div><div className="stat-card"><span>Booking Requests</span><strong>{bookings.filter(b => b.status === "PENDING").length}</strong></div><div className="stat-card"><span>Total Bookings</span><strong>{bookings.length}</strong></div></section>
        <div className="section-title-row"><div><p className="dashboard-label">VEHICLES</p><h2>My Vehicles</h2></div><button className="dashboard-primary-button" onClick={() => navigate("/owner/add-vehicle")}>+ Add Vehicle</button></div>
        {loading ? <div className="owner-message"><h2>Loading...</h2></div> : vehicles.length === 0 ? <div className="owner-message"><h2>No vehicles yet</h2><p>Add your first vehicle to start receiving rental requests.</p></div> :
          <div className="vehicle-grid">{vehicles.map(v => <article className="vehicle-card" key={v.id}><div className="vehicle-image">🚘</div><div className="vehicle-card-body"><div className="vehicle-top"><span className="vehicle-type">{v.type}</span><span className={v.available ? "status available" : "status unavailable"}>{v.available ? "Available" : "Unavailable"}</span></div><h2>{v.brand} {v.model}</h2><p className="muted">{v.vehicleNumber}</p><div className="vehicle-price">₹{Number(v.pricePerDay).toLocaleString("en-IN")} <span>/ day</span></div><button className="dashboard-secondary-button full-button" onClick={() => navigate(`/owner/edit-vehicle/${v.id}`, { state: { vehicle: v } })}>Edit Vehicle</button></div></article>)}</div>
        }
        <section className="admin-data-section owner-bookings-section"><div className="section-title-row"><div><p className="dashboard-label">REQUESTS</p><h2>Booking Requests</h2></div></div>
          {bookings.length === 0 ? <p className="muted">No booking requests.</p> : <div className="booking-list">{bookings.map(b => <article className="booking-card" key={b.id}><div><span className="booking-id">BOOKING #{b.id}</span><h3>Vehicle #{b.vehicleId}</h3><p>Customer #{b.userId} · {b.startDate} → {b.endDate}</p></div><div className="booking-right"><span className={`status status-${String(b.status).toLowerCase()}`}>{b.status}</span><strong>₹{Number(b.totalAmount || 0).toLocaleString("en-IN")}</strong>{b.status === "PENDING" && <div className="inline-actions"><button className="small-button" onClick={() => updateBooking(b.id, "confirm")}>Confirm</button><button className="small-button danger" onClick={() => updateBooking(b.id, "reject")}>Reject</button></div>}</div></article>)}</div>}
        </section>
      </main>
    </div>
  );
}

export default OwnerDashboard;