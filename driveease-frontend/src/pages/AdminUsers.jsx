import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../services/api";

function AdminUsers() {
  const navigate = useNavigate();

  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [savingId, setSavingId] = useState(null);
  const [selectedRoles, setSelectedRoles] = useState({});

  const load = async () => {
    try {
      setLoading(true);
      setError("");

      const { data } = await api.get("/management/users");

      const loadedUsers = data || [];

      setUsers(loadedUsers);

      const initialRoles = {};

      loadedUsers.forEach((user) => {
        initialRoles[user.id] = user.role;
      });

      setSelectedRoles(initialRoles);

    } catch (err) {
      setError(
        typeof err.response?.data === "string"
          ? err.response.data
          : "Unable to load users."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleRoleChange = (userId, role) => {
    setSelectedRoles((previous) => ({
      ...previous,
      [userId]: role,
    }));

    setSuccess("");
    setError("");
  };

  const updateRole = async (user) => {
    const newRole = selectedRoles[user.id];

    if (!newRole) {
      setError("Please select a role.");
      return;
    }

    if (newRole === user.role) {
      setSuccess(`${user.name}'s role is already ${user.role}.`);
      return;
    }

    // Prevent accidentally changing the currently logged-in admin
    const currentUserId =
      localStorage.getItem("driveease_user_id");

    if (
      String(user.id) === String(currentUserId) &&
      user.role === "ADMIN"
    ) {
      setError("You cannot change your own ADMIN role.");
      return;
    }

    try {
      setSavingId(user.id);
      setError("");
      setSuccess("");

      await api.put(
        `/api/users/${user.id}/role`,
        {
          role: newRole,
        }
      );

      setSuccess(
        `${user.name}'s role changed from ${user.role} to ${newRole}.`
      );

      await load();

    } catch (err) {
      setError(
        typeof err.response?.data === "string"
          ? err.response.data
          : err.response?.data?.message ||
            "Unable to update user role."
      );
    } finally {
      setSavingId(null);
    }
  };

  const logout = () => {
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
            onClick={logout}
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

          <h1>Users</h1>

          <p>
            Manage registered DriveEase accounts and
            user roles.
          </p>

        </section>

        {error && (
          <div className="admin-error">
            <span>{error}</span>

            <button onClick={load}>
              Retry
            </button>
          </div>
        )}

        {success && (
          <div className="admin-success">
            {success}
          </div>
        )}

        {loading ? (

          <div className="admin-loading">
            <h2>Loading...</h2>
          </div>

        ) : (

          <section className="admin-data-section">

            <div className="admin-data-header">

              <div>

                <p className="dashboard-label">
                  ACCOUNTS
                </p>

                <h2>All Users</h2>

              </div>

              <span className="admin-count">
                {users.length}
              </span>

            </div>

            <div className="admin-table-wrapper">

              <table className="admin-table">

                <thead>

                  <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Phone</th>
                    <th>Role</th>
                    <th>Action</th>
                  </tr>

                </thead>

                <tbody>

                  {users.map((user) => {

                    const selectedRole =
                      selectedRoles[user.id] ||
                      user.role;

                    const isSaving =
                      savingId === user.id;

                    const isCurrentAdmin =
                      String(user.id) ===
                        String(
                          localStorage.getItem(
                            "driveease_user_id"
                          )
                        ) &&
                      user.role === "ADMIN";

                    return (

                      <tr key={user.id}>

                        <td>{user.id}</td>

                        <td>{user.name}</td>

                        <td>{user.email}</td>

                        <td>{user.phone}</td>

                        <td>

                          <select
                            value={selectedRole}
                            onChange={(event) =>
                              handleRoleChange(
                                user.id,
                                event.target.value
                              )
                            }
                            disabled={
                              isCurrentAdmin ||
                              isSaving
                            }
                            className="admin-role-select"
                          >

                            <option value="CUSTOMER">
                              CUSTOMER
                            </option>

                            <option value="OWNER">
                              OWNER
                            </option>

                            <option value="STAFF">
                              STAFF
                            </option>

                            <option value="ADMIN">
                              ADMIN
                            </option>

                          </select>

                        </td>

                        <td>

                          <button
                            className="small-button"
                            onClick={() =>
                              updateRole(user)
                            }
                            disabled={
                              isCurrentAdmin ||
                              isSaving ||
                              selectedRole ===
                                user.role
                            }
                          >

                            {isSaving
                              ? "Saving..."
                              : "Save"}

                          </button>

                        </td>

                      </tr>

                    );

                  })}

                </tbody>

              </table>

            </div>

          </section>

        )}

      </main>

    </div>
  );
}

export default AdminUsers;