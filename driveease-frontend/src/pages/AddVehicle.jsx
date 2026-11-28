import { useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../services/api";

function AddVehicle() {
  const navigate = useNavigate();
  const [form, setForm] = useState({ vehicleNumber:"", brand:"", model:"", type:"SEDAN", pricePerDay:"" });
  const [error,setError]=useState(""); const [loading,setLoading]=useState(false); const [success,setSuccess]=useState("");

  const submit = async e => {
    e.preventDefault(); setError(""); setSuccess("");
    if (Number(form.pricePerDay) <= 0) return setError("Price per day must be greater than 0.");
    try {
      setLoading(true);
      await api.post("/vehicles", {...form, vehicleNumber:form.vehicleNumber.trim(), brand:form.brand.trim(), model:form.model.trim(), pricePerDay:Number(form.pricePerDay), available:true});
      setSuccess("Vehicle added successfully!");
      setTimeout(()=>navigate("/owner"),800);
    } catch(err) { setError(typeof err.response?.data==="string" ? err.response.data : "Unable to add vehicle."); }
    finally { setLoading(false); }
  };
  const change=e=>setForm(p=>({...p,[e.target.name]:e.target.value}));

  return <div className="owner-form-page">
    <nav className="dashboard-navbar"><div className="dashboard-logo" onClick={()=>navigate("/owner")}>DriveEase</div><div className="dashboard-nav-right"><button className="dashboard-secondary-button" onClick={()=>navigate("/owner")}>Dashboard</button><button className="dashboard-logout" onClick={()=>{localStorage.clear();navigate("/login")}}>Logout</button></div></nav>
    <main className="owner-form-content"><section className="owner-form-header"><p className="dashboard-label">OWNER DASHBOARD</p><h1>Add a Vehicle</h1><p>Register your vehicle and make it available to rent.</p></section>
    <section className="owner-form-card"><form onSubmit={submit}><div className="owner-form-grid">
      <div className="form-group"><label>Vehicle Number</label><input name="vehicleNumber" value={form.vehicleNumber} onChange={change} placeholder="AP37AB1234" required/></div>
      <div className="form-group"><label>Brand</label><input name="brand" value={form.brand} onChange={change} placeholder="Honda" required/></div>
      <div className="form-group"><label>Model</label><input name="model" value={form.model} onChange={change} placeholder="City" required/></div>
      <div className="form-group"><label>Type</label><select name="type" value={form.type} onChange={change}><option>SEDAN</option><option>SUV</option><option>HATCHBACK</option><option>MUV</option><option>LUXURY</option><option>BIKE</option></select></div>
      <div className="form-group"><label>Price Per Day</label><input name="pricePerDay" type="number" min="1" step="0.01" value={form.pricePerDay} onChange={change} required/></div>
    </div>{error&&<div className="owner-form-error">{error}</div>}{success&&<div className="owner-form-success">{success}</div>}
    <div className="owner-form-actions"><button className="dashboard-primary-button" disabled={loading}>{loading?"Adding...":"Add Vehicle"}</button><button type="button" className="dashboard-secondary-button" onClick={()=>navigate("/owner")}>Cancel</button></div></form></section></main>
  </div>;
}
export default AddVehicle;