import { useEffect, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import api from "../services/api";

function Booking() {
  const navigate = useNavigate();
  const location = useLocation();
  const [vehicles, setVehicles] = useState([]);
  const [vehicleId, setVehicleId] = useState(location.state?.vehicle?.id || "");
  const [startDate, setStartDate] = useState("");
  const [endDate, setEndDate] = useState("");
  const [loading, setLoading] = useState(false);
  const [loadingVehicles, setLoadingVehicles] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  useEffect(() => {
    api.get("/vehicles")
      .then(({ data }) => setVehicles((data || []).filter(v => v.available)))
      .catch(() => setError("Unable to load available vehicles."))
      .finally(() => setLoadingVehicles(false));
  }, []);

  const submit = async e => {
    e.preventDefault();
    setError("");
    setSuccess("");

    if (!vehicleId || !startDate || !endDate) {
      setError("Please select a vehicle and both dates.");
      return;
    }
    if (new Date(endDate) < new Date(startDate)) {
      setError("End date cannot be before start date.");
      return;
    }

    try {
      setLoading(true);
      const { data } = await api.post("/bookings", {
        vehicleId: Number(vehicleId),
        startDate,
        endDate
      });
      setSuccess(`Booking #${data.id} created successfully. Status: ${data.status}.`);
      setTimeout(() => navigate("/bookings"), 1000);
    } catch (err) {
      setError(typeof err.response?.data === "string" ? err.response.data : err.response?.data?.message || "Unable to create booking.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="owner-form-page">
      <nav className="dashboard-navbar"><div className="dashboard-logo" onClick={() => navigate("/dashboard")}>DriveEase</div><div className="dashboard-nav-right"><button className="dashboard-secondary-button" onClick={() => navigate("/bookings")}>My Bookings</button><button className="dashboard-logout" onClick={() => { localStorage.clear(); navigate("/login"); }}>Logout</button></div></nav>
      <main className="owner-form-content">
        <section className="owner-form-header"><p className="dashboard-label">CUSTOMER</p><h1>Book a Vehicle</h1><p>Select your vehicle and rental dates.</p></section>
        <section className="owner-form-card">
          <form onSubmit={submit}>
            <div className="owner-form-grid">
              <div className="form-group"><label>Vehicle</label><select value={vehicleId} onChange={e => setVehicleId(e.target.value)} required disabled={loadingVehicles}><option value="">Select a vehicle</option>{vehicles.map(v => <option key={v.id} value={v.id}>{v.brand} {v.model} — ₹{v.pricePerDay}/day</option>)}</select></div>
              <div className="form-group"><label>Start Date</label><input type="date" value={startDate} onChange={e => setStartDate(e.target.value)} required /></div>
              <div className="form-group"><label>End Date</label><input type="date" value={endDate} onChange={e => setEndDate(e.target.value)} required /></div>
            </div>
            {error && <div className="owner-form-error">{error}</div>}
            {success && <div className="owner-form-success">{success}</div>}
            <div className="owner-form-actions"><button className="dashboard-primary-button" disabled={loading}>{loading ? "Booking..." : "Confirm Booking"}</button><button type="button" className="dashboard-secondary-button" onClick={() => navigate("/vehicles")}>Cancel</button></div>
          </form>
        </section>
      </main>
    </div>
  );
}

export default Booking;