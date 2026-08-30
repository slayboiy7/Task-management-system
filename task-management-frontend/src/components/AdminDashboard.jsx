import { useEffect, useMemo, useState } from 'react';
import { CheckCheck, ClipboardPlus, ClockAlert, UsersRound } from 'lucide-react';
import { fetchAdminDashboard } from '../api';
import { formatRole } from '../utils/formatRole';
import Avatar from './Avatar';

const currentMonthKey = () => {
  const now = new Date();
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
};

const formatMonth = (month) => new Date(`${month}-01T00:00:00`).toLocaleDateString('en-US', {
  month: 'long',
  year: 'numeric',
});

const Metric = ({ icon: Icon, label, value, tone }) => (
  <div className={`admin-metric admin-metric-${tone}`}>
    <span className="admin-metric-icon"><Icon size={19} /></span>
    <div>
      <span>{label}</span>
      <strong>{value}</strong>
    </div>
  </div>
);

const AdminDashboard = () => {
  const [month, setMonth] = useState(currentMonthKey);
  const [dashboard, setDashboard] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let cancelled = false;

    const loadDashboard = async () => {
      setLoading(true);
      setError('');
      try {
        const response = await fetchAdminDashboard(month);
        if (!cancelled) setDashboard(response.data);
      } catch (requestError) {
        console.error('Failed to fetch admin dashboard', requestError);
        if (!cancelled) setError('Could not load team metrics.');
      } finally {
        if (!cancelled) setLoading(false);
      }
    };

    loadDashboard();
    return () => {
      cancelled = true;
    };
  }, [month]);

  const maxCompleted = useMemo(() => Math.max(
    1,
    ...(dashboard?.leaderboard || []).map(user => user.completed)
  ), [dashboard]);

  return (
    <section className="admin-page" aria-busy={loading}>
      <div className="admin-page-header">
        <div>
          <span className="admin-eyebrow">Admin</span>
          <h1>Team performance</h1>
        </div>
        <label className="admin-month-picker">
          <span>Reporting month</span>
          <input
            type="month"
            value={month}
            onChange={event => setMonth(event.target.value || currentMonthKey())}
          />
        </label>
      </div>

      {error && <div className="admin-error" role="alert">{error}</div>}

      <div className="admin-metrics">
        <Metric icon={ClipboardPlus} label="Created" value={dashboard?.totalCreated ?? 0} tone="blue" />
        <Metric icon={CheckCheck} label="Completed" value={dashboard?.totalCompleted ?? 0} tone="green" />
        <Metric icon={ClockAlert} label="Completed late" value={dashboard?.completedLate ?? 0} tone="red" />
        <Metric icon={UsersRound} label="Active contributors" value={dashboard?.activeContributors ?? 0} tone="gold" />
      </div>

      <div className="admin-section-heading">
        <div>
          <h2>Leaderboard</h2>
          <span>{formatMonth(month)}</span>
        </div>
        <div className="admin-overall-rate">
          <span>On-time rate</span>
          <strong>{dashboard?.onTimeRate?.toFixed(1) ?? '0.0'}%</strong>
        </div>
      </div>

      <div className="admin-table-scroll">
        <table className="admin-table">
          <thead>
            <tr>
              <th scope="col">Rank</th>
              <th scope="col">Team member</th>
              <th scope="col">Role</th>
              <th scope="col">Completed</th>
              <th scope="col">On time</th>
              <th scope="col">Late</th>
              <th scope="col">On-time rate</th>
            </tr>
          </thead>
          <tbody>
            {!loading && dashboard?.leaderboard?.map(user => (
              <tr key={user.userId}>
                <td><span className={`admin-rank rank-${user.rank}`}>{user.rank}</span></td>
                <td>
                  <div className="admin-user-cell">
                    <Avatar user={user} size={34} />
                    <div>
                      <strong>{user.firstName} {user.lastName}</strong>
                      <span>{user.email}</span>
                    </div>
                  </div>
                </td>
                <td><span className={`admin-role role-${user.role}`}>{formatRole(user.role)}</span></td>
                <td>
                  <div className="admin-completed-cell">
                    <strong>{user.completed}</strong>
                    <span className="admin-volume-track" aria-hidden="true">
                      <span style={{ width: `${(user.completed / maxCompleted) * 100}%` }} />
                    </span>
                  </div>
                </td>
                <td className="admin-number-positive">{user.completedOnTime}</td>
                <td className="admin-number-negative">{user.completedLate}</td>
                <td>
                  <div className="admin-rate-cell">
                    <span>{user.onTimeRate.toFixed(1)}%</span>
                    <span className="admin-rate-track" aria-hidden="true">
                      <span style={{ width: `${user.onTimeRate}%` }} />
                    </span>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {loading && <div className="admin-table-state">Loading metrics...</div>}
        {!loading && !error && dashboard?.leaderboard?.length === 0 && (
          <div className="admin-table-state">No users found.</div>
        )}
      </div>
    </section>
  );
};

export default AdminDashboard;
