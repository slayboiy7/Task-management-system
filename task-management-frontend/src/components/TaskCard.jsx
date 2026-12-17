import Avatar from './Avatar';
import { RotateCcw } from 'lucide-react';

const TaskCard = ({ task, onView, onDelete, onStart, onComplete, onReopen, onEdit, users, currentUser }) => {
  const formatDate = (dateString) => {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleDateString('ru-RU', { day: 'numeric', month: 'short' });
  };

  const handleAction = (e, action) => {
    e.stopPropagation();
    action();
  };

  const assignedUser = users?.find(user => user.id === task.assignedUserId);
  const canManage = Boolean(currentUser && (
    currentUser.role !== 'EMPLOYEE'
    || (currentUser.id === task.creatorId && currentUser.id === task.assignedUserId)
  ));

  return (
    <div className="task-card" onClick={onView ? () => onView(task) : undefined} style={{ cursor: onView ? 'pointer' : 'default' }}>
      <div className="card-badges" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <span className={`badge priority-${task.priority || 'Medium'}`}>
          {task.priority || 'Medium'} Priority
        </span>
        <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
          {formatDate(task.createDateTime)}
        </span>
      </div>

      <div>
        <h4>{task.title || `Task #${task.id}`}</h4>
        {task.description && <p className="desc">{task.description}</p>}
      </div>

      <div className="card-footer">
        <div style={{ display: 'flex', gap: '0.5rem', alignItems: 'center' }}>
          <Avatar user={assignedUser} size={24} />
          <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
            {assignedUser
              ? `${assignedUser.firstName} ${assignedUser.lastName}`
              : task.assignedUserId ? `User #${task.assignedUserId}` : 'Unassigned'}
          </span>
        </div>

        <div className="card-actions">
          {task.status === 'DONE' && task.assignedUserId != null && currentUser &&
            (currentUser.role !== 'EMPLOYEE' || currentUser.id === task.assignedUserId) && (
              <button type="button" className="btn-icon" onClick={(e) => handleAction(e, onReopen)}
                title="Reopen task" aria-label="Reopen task">
                <RotateCcw size={15} />
              </button>
            )}
          {task.status !== 'IN_PROGRESS' && task.status !== 'DONE' && (currentUser?.role !== 'EMPLOYEE' || currentUser?.id === task.assignedUserId) && (
            <button className="btn-icon" onClick={(e) => handleAction(e, onStart)} title="Start Task">▶</button>
          )}
          {task.status === 'IN_PROGRESS' && (currentUser?.role !== 'EMPLOYEE' || currentUser?.id === task.assignedUserId) && (
            <button className="btn-icon" onClick={(e) => handleAction(e, onComplete)} title="Complete Task" style={{ color: '#38a169' }}>✔</button>
          )}
          {task.status !== 'DONE' && canManage && (
            <button className="btn-icon" onClick={(e) => handleAction(e, onEdit)} title="Edit Task">✎</button>
          )}
          {canManage && (
            <button className="btn-icon" onClick={(e) => handleAction(e, onDelete)} title="Delete Task" style={{ color: '#e53e3e' }}>✖</button>
          )}
        </div>
      </div>
    </div>
  );
};

export default TaskCard;
