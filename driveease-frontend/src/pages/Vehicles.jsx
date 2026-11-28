import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../services/api";

function Vehicles() {
  const navigate = useNavigate();
  const role = localStorage.getItem("driveease_role");
  const [vehicles, setVehicles] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const load = async () => {
    try {
      setLoading(true);
      const { data } = await api.get("/vehicles");
      setVehicles(Array.isArray(data) ? data : []);
    } catch {
      setError("Unable to load vehicles.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const back = () => {
    if (role === "OWNER") navigate("/owner");
    else if (role === "STAFF") navigate("/staff");
    else if (role === "ADMIN") navigate("/admin");
    else navigate("/dashboard");
  };

  return (
    <div className="listing-page">
      <nav className="dashboard-navbar">
        <div className="dashboard-logo" onClick={() => navigate("/")}>DriveEase</div>
        <div className="dashboard-nav-right"><button className="dashboard-secondary-button" onClick={back}>Dashboard</button><button className="dashboard-logout" onClick={() => { localStorage.clear(); navigate("/login"); }}>Logout</button></div>
      </nav>

      <main className="listing-content">
        <section className="listing-header"><p className="dashboard-label">VEHICLES</p><h1>Available Vehicles</h1><p>Browse vehicles registered on DriveEase.</p></section>

        {error && <div className="form-error">{error}<button onClick={load}>Retry</button></div>}
        {loading ? <div className="owner-message"><h2>Loading vehicles...</h2></div> :
          vehicles.length === 0 ? <div className="owner-message"><h2>No vehicles found</h2><p>There are no vehicles registered yet.</p></div> :
          <div className="vehicle-grid">
            {vehicles.map(v => (
              <article className="vehicle-card" key={v.id}>
                <div className="vehicle-image">🚘</div>
                <div className="vehicle-card-body">
                  <div className="vehicle-top"><span className="vehicle-type">{v.type || "VEHICLE"}</span><span className={v.available ? "status available" : "status unavailable"}>{v.available ? "Available" : "Unavailable"}</span></div>
                  <h2>{v.brand} {v.model}</h2>
                  <p className="muted">{v.vehicleNumber}</p>
                  <div className="vehicle-price">₹{Number(v.pricePerDay || 0).toLocaleString("en-IN")} <span>/ day</span></div>
                  {role === "CUSTOMER" && v.available && <button className="dashboard-primary-button full-button" onClick={() => navigate("/booking", { state: { vehicle: v } })}>Book Vehicle</button>}
                </div>
              </article>
            ))}
          </div>
        }
      </main>
    </div>
  );
}

export default Vehicles;