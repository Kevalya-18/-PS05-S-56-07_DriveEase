import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../services/api";

function AdminBookings() {
  const navigate = useNavigate();

  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadBookings = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await api.get("/management/bookings");

      setBookings(response.data || []);
    } catch (err) {
      console.error("Admin bookings error:", err);

      setError(
        "Unable to load bookings."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadBookings();
  }, []);

  const handleLogout = () => {
    localStorage.clear();
    navigate("/login");
  };

  return (
    <div className="admin-page">

      <nav className="dashboard-navbar">

        <div
          className="dashboard-logo"
          onClick={() => navigate("/admin")}
        >
          DriveEase
        </div>

        <div className="dashboard-nav-right">

          <button
            className="dashboard-secondary-button"
            onClick={() => navigate("/admin")}
          >
            Dashboard
          </button>

          <button
            className="dashboard-logout"
            onClick={handleLogout}
          >
            Logout
          </button>

        </div>

      </nav>

      <main className="admin-page-content">

        <section className="admin-page-header">

          <p className="dashboard-label">
            ADMINISTRATION
          </p>

          <h1>
            Bookings
          </h1>

          <p>
            All rental bookings on the DriveEase platform.
          </p>

        </section>

        {error && (
          <div className="admin-error">

            <span>
              {error}
            </span>

            <button
              onClick={loadBookings}
            >
              Retry
            </button>

          </div>
        )}

        {loading ? (

          <div className="admin-loading">

            <h2>
              Loading bookings...
            </h2>

            <p>
              Please wait while the booking data is loaded.
            </p>

          </div>

        ) : (

          <section className="admin-data-section">

            <div className="admin-data-header">

              <div>

                <p className="dashboard-label">
                  RENTALS
                </p>

                <h2>
                  All Bookings
                </h2>

              </div>

              <span className="admin-count">
                {bookings.length}
              </span>

            </div>

            {bookings.length === 0 ? (

              <div className="owner-message">

                <h2>
                  No bookings found
                </h2>

                <p>
                  There are currently no rental bookings.
                </p>

              </div>

            ) : (

              <div className="admin-table-wrapper">

                <table className="admin-table">

                  <thead>

                    <tr>

                      <th>
                        ID
                      </th>

                      <th>
                        Customer
                      </th>

                      <th>
                        Vehicle
                      </th>

                      <th>
                        Start Date
                      </th>

                      <th>
                        End Date
                      </th>

                      <th>
                        Amount
                      </th>

                      <th>
                        Status
                      </th>

                    </tr>

                  </thead>

                  <tbody>

                    {bookings.map(
                      (booking) => (

                        <tr key={booking.id}>

                          <td>
                            {booking.id}
                          </td>

                          <td>
                            User #{booking.userId}
                          </td>

                          <td>
                            Vehicle #{booking.vehicleId}
                          </td>

                          <td>
                            {booking.startDate}
                          </td>

                          <td>
                            {booking.endDate}
                          </td>

                          <td>
                            ₹
                            {Number(
                              booking.totalAmount || 0
                            ).toLocaleString("en-IN")}
                          </td>

                          <td>

                            <span
                              className={`status status-${String(
                                booking.status || ""
                              ).toLowerCase()}`}
                            >
                              {booking.status}
                            </span>

                          </td>

                        </tr>

                      )
                    )}

                  </tbody>

                </table>

              </div>

            )}

          </section>

        )}

      </main>

    </div>
  );
}

export default AdminBookings;