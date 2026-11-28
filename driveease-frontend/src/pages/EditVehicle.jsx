import { useEffect, useState } from "react";
import { useLocation, useNavigate, useParams } from "react-router-dom";
import api from "../services/api";

function EditVehicle() {
  const navigate=useNavigate(); const location=useLocation(); const {id}=useParams();
  const [vehicle,setVehicle]=useState(location.state?.vehicle||null);
  const [form,setForm]=useState({
    vehicleNumber:location.state?.vehicle?.vehicleNumber||"",
    brand:location.state?.vehicle?.brand||"",
    model:location.state?.vehicle?.model||"",
    type:location.state?.vehicle?.type||"SEDAN",
    pricePerDay:location.state?.vehicle?.pricePerDay||"",
    available:location.state?.vehicle?.available??true
  });
  const [loading,setLoading]=useState(!vehicle); const [saving,setSaving]=useState(false); const [deleting,setDeleting]=useState(false); const [error,setError]=useState(""); const [success,setSuccess]=useState("");

  useEffect(()=>{ if(vehicle)return; api.get(`/vehicles/${id}`).then(({data})=>{setVehicle(data);setForm({vehicleNumber:data.vehicleNumber||"",brand:data.brand||"",model:data.model||"",type:data.type||"SEDAN",pricePerDay:data.pricePerDay||"",available:data.available??true})}).catch(()=>setError("Unable to load vehicle.")).finally(()=>setLoading(false)); },[id,vehicle]);
  const change=e=>setForm(p=>({...p,[e.target.name]:e.target.value}));
  const save=async e=>{e.preventDefault();setError("");setSuccess("");try{setSaving(true);await api.put(`/vehicles/${id}`,{...form,pricePerDay:Number(form.pricePerDay),userId:vehicle.userId});setSuccess("Vehicle updated successfully!");setTimeout(()=>navigate("/owner"),800)}catch(err){setError(typeof err.response?.data==="string"?err.response.data:"Unable to update vehicle.")}finally{setSaving(false)}};
  const remove=async()=>{if(!window.confirm("Delete this vehicle?"))return;try{setDeleting(true);await api.delete(`/vehicles/${id}`);navigate("/owner")}catch(err){setError(typeof err.response?.data==="string"?err.response.data:"Unable to delete vehicle.")}finally{setDeleting(false)}};

  if(loading)return <div className="owner-message"><h2>Loading vehicle...</h2></div>;
  if(!vehicle)return <div className="owner-message"><h2>Vehicle not found</h2><button className="dashboard-primary-button" onClick={()=>navigate("/owner")}>Back</button></div>;

  return <div className="owner-form-page"><nav className="dashboard-navbar"><div className="dashboard-logo" onClick={()=>navigate("/owner")}>DriveEase</div><div className="dashboard-nav-right"><button className="dashboard-secondary-button" onClick={()=>navigate("/owner")}>Dashboard</button><button className="dashboard-logout" onClick={()=>{localStorage.clear();navigate("/login")}}>Logout</button></div></nav>
  <main className="owner-form-content"><section className="owner-form-header"><p className="dashboard-label">OWNER DASHBOARD</p><h1>Edit Vehicle</h1><p>Update vehicle information and availability.</p></section><section className="owner-form-card"><form onSubmit={save}><div className="owner-form-grid">
    <div className="form-group"><label>Vehicle Number</label><input name="vehicleNumber" value={form.vehicleNumber} onChange={change} required/></div>
    <div className="form-group"><label>Brand</label><input name="brand" value={form.brand} onChange={change} required/></div>
    <div className="form-group"><label>Model</label><input name="model" value={form.model} onChange={change} required/></div>
    <div className="form-group"><label>Type</label><select name="type" value={form.type} onChange={change}><option>SEDAN</option><option>SUV</option><option>HATCHBACK</option><option>MUV</option><option>LUXURY</option><option>BIKE</option></select></div>
    <div className="form-group"><label>Price Per Day</label><input name="pricePerDay" type="number" min="1" value={form.pricePerDay} onChange={change} required/></div>
    <div className="form-group"><label>Availability</label><select value={form.available?"true":"false"} onChange={e=>setForm(p=>({...p,available:e.target.value==="true"}))}><option value="true">Available</option><option value="false">Unavailable</option></select></div>
  </div>{error&&<div className="owner-form-error">{error}</div>}{success&&<div className="owner-form-success">{success}</div>}<div className="owner-form-actions"><button className="dashboard-primary-button" disabled={saving||deleting}>{saving?"Saving...":"Save Changes"}</button><button type="button" className="dashboard-secondary-button" onClick={()=>navigate("/owner")}>Cancel</button><button type="button" className="owner-delete-button" onClick={remove} disabled={saving||deleting}>{deleting?"Deleting...":"Delete Vehicle"}</button></div></form></section></main></div>;
}
export default EditVehicle;