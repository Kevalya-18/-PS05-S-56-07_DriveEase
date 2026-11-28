import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../services/api";

function StaffBookings() {
  const navigate=useNavigate(); const [bookings,setBookings]=useState([]); const [loading,setLoading]=useState(true); const [error,setError]=useState("");
  const load=()=>{setLoading(true);api.get("/bookings").then(({data})=>setBookings(data||[])).catch(()=>setError("Unable to load bookings.")).finally(()=>setLoading(false))};
  useEffect(()=>{load()},[]);
  return <div className="admin-page"><nav className="dashboard-navbar"><div className="dashboard-logo" onClick={()=>navigate("/staff")}>DriveEase</div><div className="dashboard-nav-right"><button className="dashboard-secondary-button" onClick={()=>navigate("/staff")}>Dashboard</button><button className="dashboard-logout" onClick={()=>{localStorage.clear();navigate("/login")}}>Logout</button></div></nav>
  <main className="admin-page-content"><section className="admin-page-header"><p className="dashboard-label">STAFF OPERATIONS</p><h1>Bookings</h1><p>Review rental activity across the platform.</p></section>
  {error&&<div className="admin-error">{error}</div>}{loading?<div className="admin-loading"><h2>Loading...</h2></div>:<section className="admin-data-section"><div className="admin-data-header"><div><p className="dashboard-label">RENTALS</p><h2>All Bookings</h2></div><span className="admin-count">{bookings.length}</span></div><div className="admin-table-wrapper"><table className="admin-table"><thead><tr><th>ID</th><th>Customer</th><th>Vehicle</th><th>Dates</th><th>Amount</th><th>Status</th></tr></thead><tbody>{bookings.map(b=><tr key={b.id}><td>{b.id}</td><td>{b.userId}</td><td>{b.vehicleId}</td><td>{b.startDate} → {b.endDate}</td><td>₹{Number(b.totalAmount||0).toLocaleString("en-IN")}</td><td><span className={`status status-${String(b.status).toLowerCase()}`}>{b.status}</span></td></tr>)}</tbody></table></div></section>}</main></div>;
}
export default StaffBookings;