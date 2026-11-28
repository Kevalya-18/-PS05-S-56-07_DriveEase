import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../services/api";

function StaffVehicles() {
  const navigate=useNavigate(); const [vehicles,setVehicles]=useState([]); const [loading,setLoading]=useState(true); const [error,setError]=useState("");
  const load=()=>{setLoading(true);api.get("/vehicles").then(({data})=>setVehicles(data||[])).catch(()=>setError("Unable to load vehicles.")).finally(()=>setLoading(false))};
  useEffect(()=>{load()},[]);
  return <div className="admin-page"><nav className="dashboard-navbar"><div className="dashboard-logo" onClick={()=>navigate("/staff")}>DriveEase</div><div className="dashboard-nav-right"><button className="dashboard-secondary-button" onClick={()=>navigate("/staff")}>Dashboard</button><button className="dashboard-logout" onClick={()=>{localStorage.clear();navigate("/login")}}>Logout</button></div></nav>
  <main className="admin-page-content"><section className="admin-page-header"><p className="dashboard-label">STAFF OPERATIONS</p><h1>Vehicles</h1><p>Platform vehicle inventory and availability.</p></section>
  {error&&<div className="admin-error">{error}<button onClick={load}>Retry</button></div>}{loading?<div className="admin-loading"><h2>Loading...</h2></div>:<section className="admin-data-section"><div className="admin-data-header"><div><p className="dashboard-label">INVENTORY</p><h2>All Vehicles</h2></div><span className="admin-count">{vehicles.length}</span></div><div className="admin-table-wrapper"><table className="admin-table"><thead><tr><th>ID</th><th>Vehicle</th><th>Number</th><th>Type</th><th>Owner</th><th>Price</th><th>Status</th></tr></thead><tbody>{vehicles.map(v=><tr key={v.id}><td>{v.id}</td><td>{v.brand} {v.model}</td><td>{v.vehicleNumber}</td><td>{v.type}</td><td>{v.userId}</td><td>₹{Number(v.pricePerDay||0).toLocaleString("en-IN")}</td><td><span className={v.available?"status available":"status unavailable"}>{v.available?"Available":"Unavailable"}</span></td></tr>)}</tbody></table></div></section>}</main></div>;
}
export default StaffVehicles;