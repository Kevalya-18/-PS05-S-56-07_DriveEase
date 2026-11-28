import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../services/api";

function MyBookings() {
  const navigate = useNavigate();
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const load = async () => {
    try {
      setLoading(true);
      const { data } = await api.get("/bookings/my");
      setBookings(Array.isArray(data) ? data : []);
    } catch {
      setError("Unable to load your bookings.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const cancel = async id => {
    if (!window.confirm("Cancel this booking?")) return;
    try {
      await api.put(`/bookings/${id}/cancel`);
      load();
    } catch (err) {
      setError(typeof err.response?.data === "string" ? err.response.data : "Unable to cancel booking.");
    }
  };

  return (
    <div className="listing-page">
      <nav className="dashboard-navbar"><div className="dashboard-logo" onClick={() => navigate("/dashboard")}>DriveEase</div><div className="dashboard-nav-right"><button className="dashboard-secondary-button" onClick={() => navigate("/dashboard")}>Dashboard</button><button className="dashboard-logout" onClick={() => { localStorage.clear(); navigate("/login"); }}>Logout</button></div></nav>
      <main className="listing-content">
        <section className="listing-header"><p className="dashboard-label">CUSTOMER</p><h1>My Bookings</h1><p>Track your vehicle rental requests.</p></section>
        {error && <div className="form-error">{error}</div>}
        {loading ? <div className="owner-message"><h2>Loading bookings...</h2></div> :
          bookings.length === 0 ? <div className="owner-message"><h2>No bookings yet</h2><button className="dashboard-primary-button" onClick={() => navigate("/vehicles")}>Browse Vehicles</button></div> :
          <div className="booking-list">
            {bookings.map(b => (
              <article className="booking-card" key={b.id}>
                <div><span className="booking-id">BOOKING #{b.id}</span><h2>Vehicle #{b.vehicleId}</h2><p>{b.startDate} → {b.endDate}</p></div>
                <div className="booking-right"><span className={`status status-${String(b.status || "").toLowerCase()}`}>{b.status}</span><strong>₹{Number(b.totalAmount || 0).toLocaleString("en-IN")}</strong>{["PENDING","CONFIRMED"].includes(b.status) && <button className="owner-delete-button" onClick={() => cancel(b.id)}>Cancel</button>}</div>
              </article>
            ))}
          </div>
        }
      </main>
    </div>
  );
}

export default MyBookings;