import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";

import Home from "./pages/Home";
import Login from "./pages/Login";
import Register from "./pages/Register";

import CustomerDashboard from "./pages/CustomerDashboard";
import Vehicles from "./pages/Vehicles";
import Booking from "./pages/Booking";
import MyBookings from "./pages/MyBookings";
import Profile from "./pages/Profile";

import OwnerDashboard from "./pages/OwnerDashboard";
import AddVehicle from "./pages/AddVehicle";
import EditVehicle from "./pages/EditVehicle";

import StaffDashboard from "./pages/StaffDashboard";
import StaffVehicles from "./pages/StaffVehicles";
import StaffBookings from "./pages/StaffBookings";

import AdminDashboard from "./pages/AdminDashboard";
import AdminUsers from "./pages/AdminUsers";
import AdminVehicles from "./pages/AdminVehicles";
import AdminBookings from "./pages/AdminBookings";
import AdminActions from "./pages/AdminActions";
import CustomerSupport from "./pages/CustomerSupport";
import StaffSupport from "./pages/StaffSupport";
import ProtectedRoute from "./components/ProtectedRoute";

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />

        <Route path="/dashboard" element={
          <ProtectedRoute allowedRoles={["CUSTOMER"]}>
            <CustomerDashboard />
          </ProtectedRoute>
        } />

        <Route path="/vehicles" element={
          <ProtectedRoute allowedRoles={["CUSTOMER", "OWNER", "STAFF", "ADMIN"]}>
            <Vehicles />
          </ProtectedRoute>
        } />

        <Route path="/booking" element={
          <ProtectedRoute allowedRoles={["CUSTOMER"]}>
            <Booking />
          </ProtectedRoute>
        } />

        <Route path="/bookings" element={
          <ProtectedRoute allowedRoles={["CUSTOMER"]}>
            <MyBookings />
          </ProtectedRoute>
        } />

        <Route path="/profile" element={
          <ProtectedRoute allowedRoles={["CUSTOMER"]}>
            <Profile />
          </ProtectedRoute>
        } />

        <Route path="/owner" element={
          <ProtectedRoute allowedRoles={["OWNER"]}>
            <OwnerDashboard />
          </ProtectedRoute>
        } />

        <Route path="/owner/add-vehicle" element={
          <ProtectedRoute allowedRoles={["OWNER"]}>
            <AddVehicle />
          </ProtectedRoute>
        } />

        <Route path="/owner/edit-vehicle/:id" element={
          <ProtectedRoute allowedRoles={["OWNER"]}>
            <EditVehicle />
          </ProtectedRoute>
        } />

        <Route path="/staff" element={
          <ProtectedRoute allowedRoles={["STAFF"]}>
            <StaffDashboard />
          </ProtectedRoute>
        } />

        <Route path="/staff/vehicles" element={
          <ProtectedRoute allowedRoles={["STAFF"]}>
            <StaffVehicles />
          </ProtectedRoute>
        } />

        <Route path="/staff/bookings" element={
          <ProtectedRoute allowedRoles={["STAFF"]}>
            <StaffBookings />
          </ProtectedRoute>
        } />

        <Route path="/admin" element={
          <ProtectedRoute allowedRoles={["ADMIN"]}>
            <AdminDashboard />
          </ProtectedRoute>
        } />

        <Route path="/admin/users" element={
          <ProtectedRoute allowedRoles={["ADMIN"]}>
            <AdminUsers />
          </ProtectedRoute>
        } />

        <Route path="/admin/vehicles" element={
          <ProtectedRoute allowedRoles={["ADMIN"]}>
            <AdminVehicles />
          </ProtectedRoute>
        } />

        <Route path="/admin/bookings" element={
          <ProtectedRoute allowedRoles={["ADMIN"]}>
            <AdminBookings />
          </ProtectedRoute>
        } />

        <Route path="/admin/actions" element={
          <ProtectedRoute allowedRoles={["ADMIN"]}>
            <AdminActions />
          </ProtectedRoute>
        } />

        <Route path="*" element={<Navigate to="/" replace />} />
        <Route
  path="/customer/support"
  element={
    <ProtectedRoute allowedRoles={["CUSTOMER"]}>
      <CustomerSupport />
    </ProtectedRoute>
  }
/>

<Route
  path="/staff/support"
  element={
    <ProtectedRoute allowedRoles={["STAFF", "ADMIN"]}>
      <StaffSupport />
    </ProtectedRoute>
  }
/>
      </Routes>
    </BrowserRouter>
  );
}

export default App;