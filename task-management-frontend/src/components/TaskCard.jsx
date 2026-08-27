const TaskCard = ({ task, onView, onDelete, onStart, onComplete, onEdit, users, currentUser }) => {
  const formatDate = (dateString) => {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleDateString('ru-RU', { day: 'numeric', month: 'short' });
  };

  const handleAction = (e, action) => {
    e.stopPropagation();
    action();
  };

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
          {/* Avatar placeholder */}
          <div className="avatar" style={{ width: '24px', height: '24px' }}></div>
          <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
            {task.assignedUserId ? (
              (() => {
                const u = users?.find(u => u.id === task.assignedUserId);
                return u ? `${u.firstName} ${u.lastName}` : `User #${task.assignedUserId}`;
              })()
            ) : 'Unassigned'}
          </span>
        </div>

        <div className="card-actions">
          {task.status !== 'IN_PROGRESS' && task.status !== 'DONE' && (currentUser?.role !== 'EMPLOYEE' || currentUser?.id === task.assignedUserId) && (
            <button className="btn-icon" onClick={(e) => handleAction(e, onStart)} title="Start Task">▶</button>
          )}
          {task.status === 'IN_PROGRESS' && (currentUser?.role !== 'EMPLOYEE' || currentUser?.id === task.assignedUserId) && (
            <button className="btn-icon" onClick={(e) => handleAction(e, onComplete)} title="Complete Task" style={{ color: '#38a169' }}>✔</button>
          )}
          {task.status !== 'DONE' && (currentUser?.role !== 'EMPLOYEE' || currentUser?.id === task.creatorId) && (
            <button className="btn-icon" onClick={(e) => handleAction(e, onEdit)} title="Edit Task">✎</button>
          )}
          {(currentUser?.role !== 'EMPLOYEE' || currentUser?.id === task.creatorId) && (
            <button className="btn-icon" onClick={(e) => handleAction(e, onDelete)} title="Delete Task" style={{ color: '#e53e3e' }}>✖</button>
          )}
        </div>
      </div>
    </div>
  );
};

export default TaskCard;
