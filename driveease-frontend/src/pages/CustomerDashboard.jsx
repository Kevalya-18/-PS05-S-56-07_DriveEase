import { useNavigate } from "react-router-dom";

function CustomerDashboard() {
  const navigate = useNavigate();

  const name =
    localStorage.getItem("driveease_name") || "Customer";

  const email =
    localStorage.getItem("driveease_email") || "";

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
            {name} · Customer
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
            CUSTOMER DASHBOARD
          </p>

          <h1>
            Welcome, {name}
          </h1>

          <p>
            Manage your vehicle rentals, bookings,
            and customer support from one place.
          </p>

        </section>

        {/* ================= DASHBOARD CARDS ================= */}

        <section className="dashboard-cards">

          {/* Browse Vehicles */}

          <div className="dashboard-card">

            <div className="dashboard-card-icon">
              🚗
            </div>

            <h2>
              Browse Vehicles
            </h2>

            <p>
              Explore available vehicles and find
              the right one for your journey.
            </p>

            <button
              className="dashboard-primary-button"
              onClick={() => navigate("/vehicles")}
            >
              View Vehicles
            </button>

          </div>

          {/* My Bookings */}

          <div className="dashboard-card">

            <div className="dashboard-card-icon">
              📋
            </div>

            <h2>
              My Bookings
            </h2>

            <p>
              View and manage your current and
              previous bookings.
            </p>

            <button
              className="dashboard-primary-button"
              onClick={() => navigate("/bookings")}
            >
              View Bookings
            </button>

          </div>

          {/* Customer Support */}

          <div className="dashboard-card">

            <div className="dashboard-card-icon">
              🎧
            </div>

            <h2>
              Customer Support
            </h2>

            <p>
              Raise a support request for booking
              or vehicle-related problems.
            </p>

            <button
              className="dashboard-primary-button"
              onClick={() =>
                navigate("/customer/support")
              }
            >
              Get Help
            </button>

          </div>

          {/* Profile */}

          <div className="dashboard-card">

            <div className="dashboard-card-icon">
              👤
            </div>

            <h2>
              My Profile
            </h2>

            <p>
              View your account information and
              personal details.
            </p>

            <button
              className="dashboard-secondary-button"
              onClick={() => navigate("/profile")}
            >
              View Profile
            </button>

          </div>

        </section>

        {/* ================= ACCOUNT ================= */}

        <section className="dashboard-account">

          <p className="dashboard-label">
            ACCOUNT
          </p>

          <h2>
            Account Information
          </h2>

          <div className="account-details">

            <div className="account-item">

              <span>
                Name
              </span>

              <strong>
                {name}
              </strong>

            </div>

            <div className="account-item">

              <span>
                Email
              </span>

              <strong>
                {email}
              </strong>

            </div>

            <div className="account-item">

              <span>
                Role
              </span>

              <strong>
                Customer
              </strong>

            </div>

          </div>

        </section>

      </main>

    </div>
  );
}

export default CustomerDashboard;