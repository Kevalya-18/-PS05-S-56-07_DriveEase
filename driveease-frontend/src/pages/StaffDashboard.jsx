import { useNavigate } from "react-router-dom";

function StaffDashboard() {
  const navigate = useNavigate();

  const name =
    localStorage.getItem("driveease_name") || "Staff";

  const logout = () => {
    localStorage.clear();
    navigate("/login");
  };

  return (
    <div className="dashboard-page">

      {/* ================= NAVBAR ================= */}

      <nav className="dashboard-navbar">

        <div
          className="dashboard-logo"
          onClick={() => navigate("/")}
        >
          DriveEase
        </div>

        <div className="dashboard-nav-right">

          <span className="dashboard-user">
            {name} · Staff
          </span>

          <button
            className="dashboard-logout"
            onClick={logout}
          >
            Logout
          </button>

        </div>

      </nav>

      {/* ================= CONTENT ================= */}

      <main className="dashboard-content">

        {/* Welcome */}

        <section className="dashboard-welcome">

          <p className="dashboard-label">
            STAFF DASHBOARD
          </p>

          <h1>
            Welcome, {name}
          </h1>

          <p>
            Handle customer support and assist
            customers with their rental issues.
          </p>

        </section>

        {/* ================= STAFF FUNCTIONS ================= */}

        <section className="dashboard-cards">

          {/* Customer Support */}

          <div className="dashboard-card">

            <div className="dashboard-card-icon">
              🎧
            </div>

            <h2>
              Customer Care
            </h2>

            <p>
              View customer support requests,
              respond to issues, and resolve problems.
            </p>

            <button
              className="dashboard-primary-button"
              onClick={() =>
                navigate("/staff/support")
              }
            >
              Manage Support
            </button>

          </div>

          {/* Bookings */}

          <div className="dashboard-card">

            <div className="dashboard-card-icon">
              📋
            </div>

            <h2>
              Customer Bookings
            </h2>

            <p>
              View customer bookings and assist
              with booking-related issues.
            </p>

            <button
              className="dashboard-primary-button"
              onClick={() =>
                navigate("/staff/bookings")
              }
            >
              View Bookings
            </button>

          </div>

          {/* Vehicles */}

          <div className="dashboard-card">

            <div className="dashboard-card-icon">
              🚗
            </div>

            <h2>
              Vehicles
            </h2>

            <p>
              View vehicle information and help
              customers with vehicle-related issues.
            </p>

            <button
              className="dashboard-primary-button"
              onClick={() =>
                navigate("/staff/vehicles")
              }
            >
              View Vehicles
            </button>

          </div>

          {/* Support Guidelines */}

          <div className="dashboard-card">

            <div className="dashboard-card-icon">
              ℹ️
            </div>

            <h2>
              Staff Responsibilities
            </h2>

            <p>
              Assist customers with bookings,
              cancellations, vehicle issues,
              and support requests.
            </p>

            <button
              className="dashboard-secondary-button"
              onClick={() =>
                navigate("/staff/support")
              }
            >
              Customer Care
            </button>

          </div>

        </section>

        {/* ================= STAFF RESPONSIBILITIES ================= */}

        <section className="dashboard-account">

          <p className="dashboard-label">
            CUSTOMER CARE
          </p>

          <h2>
            Staff Responsibilities
          </h2>

          <div className="account-details">

            <div className="account-item">

              <span>
                Support
              </span>

              <strong>
                Handle customer requests
              </strong>

            </div>

            <div className="account-item">

              <span>
                Bookings
              </span>

              <strong>
                Assist with booking issues
              </strong>

            </div>

            <div className="account-item">

              <span>
                Vehicle Issues
              </span>

              <strong>
                Help resolve vehicle-related problems
              </strong>

            </div>

            <div className="account-item">

              <span>
                Role
              </span>

              <strong>
                Staff · Customer Care
              </strong>

            </div>

          </div>

        </section>

      </main>

    </div>
  );
}

export default StaffDashboard;