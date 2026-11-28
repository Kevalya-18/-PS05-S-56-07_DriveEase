import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../services/api";

function StaffSupport() {

  const navigate = useNavigate();

  const [requests, setRequests] = useState([]);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [responses, setResponses] = useState({});
  const [statuses, setStatuses] = useState({});

  const loadRequests = async () => {

    try {

      setLoading(true);
      setError("");

      const response =
        await api.get("/management/support");

      const data = response.data || [];

      setRequests(data);

      const responseMap = {};
      const statusMap = {};

      data.forEach((request) => {

        responseMap[request.id] =
          request.response || "";

        statusMap[request.id] =
          request.status || "OPEN";

      });

      setResponses(responseMap);
      setStatuses(statusMap);

    } catch (err) {

      setError(
        typeof err.response?.data === "string"
          ? err.response.data
          : "Unable to load support requests."
      );

    } finally {

      setLoading(false);
    }
  };

  useEffect(() => {
    loadRequests();
  }, []);

  const updateRequest = async (id) => {

    try {

      setError("");

      await api.put(
        `/management/support/${id}`,
        {
          response:
            responses[id] || "",

          status:
            statuses[id] || "OPEN",
        }
      );

      await loadRequests();

    } catch (err) {

      setError(
        typeof err.response?.data === "string"
          ? err.response.data
          : "Unable to update support request."
      );
    }
  };

  const logout = () => {
    localStorage.clear();
    navigate("/login");
  };

  return (
    <div className="dashboard-page">

      <nav className="dashboard-navbar">

        <div
          className="dashboard-logo"
          onClick={() => navigate("/staff")}
        >
          DriveEase
        </div>

        <div className="dashboard-nav-right">

          <span className="dashboard-user">
            Customer Care · Staff
          </span>

          <button
            className="dashboard-logout"
            onClick={logout}
          >
            Logout
          </button>

        </div>

      </nav>

      <main className="dashboard-content">

        <section className="dashboard-welcome">

          <p className="dashboard-label">
            CUSTOMER CARE
          </p>

          <h1>
            Support Requests
          </h1>

          <p>
            Help customers with booking and vehicle
            related issues.
          </p>

        </section>

        {error && (
          <div className="form-error">
            {error}
          </div>
        )}

        <section className="admin-data-section">

          <div className="section-title-row">

            <div>

              <p className="dashboard-label">
                CUSTOMER SUPPORT
              </p>

              <h2>
                All Requests
              </h2>

            </div>

            <span className="admin-count">
              {requests.length}
            </span>

          </div>

          {loading ? (

            <div className="owner-message">
              <h2>Loading...</h2>
            </div>

          ) : requests.length === 0 ? (

            <div className="owner-message">

              <h2>
                No support requests
              </h2>

              <p>
                There are currently no customer
                support requests.
              </p>

            </div>

          ) : (

            <div className="booking-list">

              {requests.map((request) => (

                <article
                  className="booking-card"
                  key={request.id}
                >

                  <div>

                    <span className="booking-id">
                      REQUEST #{request.id}
                    </span>

                    <h3>
                      {request.subject}
                    </h3>

                    <p>
                      Customer #{request.customerId}
                    </p>

                    <p>
                      {request.message}
                    </p>

                  </div>

                  <div className="booking-right">

                    <select
                      value={
                        statuses[request.id] ||
                        request.status
                      }
                      onChange={(event) =>
                        setStatuses((previous) => ({
                          ...previous,
                          [request.id]:
                            event.target.value,
                        }))
                      }
                    >

                      <option value="OPEN">
                        OPEN
                      </option>

                      <option value="IN_PROGRESS">
                        IN PROGRESS
                      </option>

                      <option value="RESOLVED">
                        RESOLVED
                      </option>

                    </select>

                    <textarea
                      rows="4"
                      value={
                        responses[request.id] || ""
                      }
                      onChange={(event) =>
                        setResponses((previous) => ({
                          ...previous,
                          [request.id]:
                            event.target.value,
                        }))
                      }
                      placeholder="Write a response to the customer..."
                    />

                    <button
                      className="small-button"
                      onClick={() =>
                        updateRequest(request.id)
                      }
                    >
                      Save Response
                    </button>

                  </div>

                </article>

              ))}

            </div>

          )}

        </section>

      </main>

    </div>
  );
}

export default StaffSupport;