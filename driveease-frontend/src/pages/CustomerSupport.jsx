import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../services/api";

function CustomerSupport() {
  const navigate = useNavigate();

  const [subject, setSubject] = useState("");
  const [message, setMessage] = useState("");

  const [requests, setRequests] = useState([]);

  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);

  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const loadRequests = async () => {
    try {

      setLoading(true);
      setError("");

      const response =
        await api.get("/management/support/my");

      setRequests(response.data || []);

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

  const submitRequest = async (event) => {

    event.preventDefault();

    if (!subject.trim() || !message.trim()) {
      setError(
        "Please enter both subject and message."
      );
      return;
    }

    try {

      setSubmitting(true);
      setError("");
      setSuccess("");

      await api.post(
        "/management/support",
        {
          subject: subject.trim(),
          message: message.trim(),
        }
      );

      setSubject("");
      setMessage("");

      setSuccess(
        "Your support request has been submitted."
      );

      await loadRequests();

    } catch (err) {

      setError(
        typeof err.response?.data === "string"
          ? err.response.data
          : "Unable to submit support request."
      );

    } finally {

      setSubmitting(false);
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
          onClick={() => navigate("/customer")}
        >
          DriveEase
        </div>

        <div className="dashboard-nav-right">

          <button
            className="dashboard-secondary-button"
            onClick={() => navigate("/customer")}
          >
            Dashboard
          </button>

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
            How can we help?
          </h1>

          <p>
            Send us your booking or vehicle-related
            issue and our support team will assist you.
          </p>

        </section>

        {error && (
          <div className="form-error">
            {error}
          </div>
        )}

        {success && (
          <div className="admin-success">
            {success}
          </div>
        )}

        <section className="admin-data-section">

          <div className="section-title-row">

            <div>
              <p className="dashboard-label">
                SUPPORT
              </p>

              <h2>
                Create Support Request
              </h2>
            </div>

          </div>

          <form
            className="form-card"
            onSubmit={submitRequest}
          >

            <label>
              Subject
            </label>

            <input
              type="text"
              value={subject}
              onChange={(event) =>
                setSubject(event.target.value)
              }
              placeholder="Example: Booking cancellation"
            />

            <label>
              Message
            </label>

            <textarea
              value={message}
              onChange={(event) =>
                setMessage(event.target.value)
              }
              placeholder="Describe your problem..."
              rows="5"
            />

            <button
              type="submit"
              className="dashboard-primary-button"
              disabled={submitting}
            >
              {submitting
                ? "Submitting..."
                : "Submit Request"}
            </button>

          </form>

        </section>

        <section className="admin-data-section">

          <div className="section-title-row">

            <div>
              <p className="dashboard-label">
                HISTORY
              </p>

              <h2>
                My Support Requests
              </h2>
            </div>

          </div>

          {loading ? (

            <p className="muted">
              Loading requests...
            </p>

          ) : requests.length === 0 ? (

            <p className="muted">
              You have not submitted any support
              requests.
            </p>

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
                      {request.message}
                    </p>

                    {request.response && (
                      <p>
                        <strong>
                          Staff Response:
                        </strong>{" "}
                        {request.response}
                      </p>
                    )}

                  </div>

                  <div className="booking-right">

                    <span
                      className={`status status-${String(
                        request.status
                      ).toLowerCase()}`}
                    >
                      {request.status}
                    </span>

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

export default CustomerSupport;