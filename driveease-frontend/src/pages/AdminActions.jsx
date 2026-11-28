import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../services/api";

function AdminActions() {
  const navigate = useNavigate();

  const [actions, setActions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadActions = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await api.get(
        "/management/actions"
      );

      setActions(response.data || []);
    } catch (err) {
      console.error(
        "Admin actions error:",
        err
      );

      setError(
        "Unable to load management actions."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadActions();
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
            Management Actions
          </h1>

          <p>
            View management activity on the
            DriveEase platform.
          </p>

        </section>

        {error && (
          <div className="admin-error">

            <span>
              {error}
            </span>

            <button
              onClick={loadActions}
            >
              Retry
            </button>

          </div>
        )}

        {loading ? (

          <div className="admin-loading">

            <h2>
              Loading actions...
            </h2>

            <p>
              Please wait while the activity data
              is loaded.
            </p>

          </div>

        ) : (

          <section className="admin-data-section">

            <div className="admin-data-header">

              <div>

                <p className="dashboard-label">
                  ACTIVITY
                </p>

                <h2>
                  Management Actions
                </h2>

              </div>

              <span className="admin-count">
                {actions.length}
              </span>

            </div>

            {actions.length === 0 ? (

              <div className="owner-message">

                <h2>
                  No management actions found
                </h2>

                <p>
                  There is currently no management
                  activity to display.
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
                        Action
                      </th>

                      <th>
                        Type
                      </th>

                      <th>
                        Details
                      </th>

                    </tr>

                  </thead>

                  <tbody>

                    {actions.map(
                      (action, index) => (

                        <tr
                          key={
                            action.id || index
                          }
                        >

                          <td>
                            {action.id || "—"}
                          </td>

                          <td>
                            {
                              action.action ||
                              action.actionType ||
                              "—"
                            }
                          </td>

                          <td>
                            {
                              action.type ||
                              action.entityType ||
                              "—"
                            }
                          </td>

                          <td>
                            {
                              action.description ||
                              action.details ||
                              "—"
                            }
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

export default AdminActions;