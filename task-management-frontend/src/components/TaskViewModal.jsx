import React from 'react';

const TaskViewModal = ({ task, onClose }) => {
  if (!task) return null;

  const formatDate = (dateString) => {
    if (!dateString) return 'Not set';
    return new Date(dateString).toLocaleString('ru-RU', { 
      day: 'numeric', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' 
    });
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content" onClick={e => e.stopPropagation()} style={{ maxWidth: '500px' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '1.5rem' }}>
          <div>
            <h2 style={{ marginBottom: '0.5rem', color: 'var(--text-main)' }}>
              {task.title || `Task #${task.id}`}
            </h2>
            <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
              <span className={`badge priority-${task.priority || 'Medium'}`}>
                {task.priority || 'Medium'} Priority
              </span>
              <span className={`badge`} style={{ background: '#e2e8f0', color: '#4a5568' }}>
                Status: {task.status || 'CREATED'}
              </span>
            </div>
          </div>
          <button className="btn-icon" onClick={onClose} style={{ fontSize: '1.5rem', color: 'var(--text-muted)' }}>✖</button>
        </div>

        <div style={{ marginBottom: '1.5rem' }}>
          <h4 style={{ color: 'var(--text-muted)', marginBottom: '0.5rem', fontSize: '0.85rem', textTransform: 'uppercase' }}>Description</h4>
          <p style={{ color: 'var(--text-main)', whiteSpace: 'pre-wrap', lineHeight: '1.6' }}>
            {task.description || 'No description provided.'}
          </p>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem', background: 'var(--bg-app)', padding: '1rem', borderRadius: '8px', marginBottom: '1.5rem' }}>
          <div>
            <span style={{ display: 'block', fontSize: '0.75rem', color: 'var(--text-muted)' }}>Creator ID</span>
            <strong style={{ color: 'var(--text-main)' }}>{task.creatorId || 'System'}</strong>
          </div>
          <div>
            <span style={{ display: 'block', fontSize: '0.75rem', color: 'var(--text-muted)' }}>Assignee ID</span>
            <strong style={{ color: 'var(--text-main)' }}>{task.assignedUserId || 'Unassigned'}</strong>
          </div>
          <div>
            <span style={{ display: 'block', fontSize: '0.75rem', color: 'var(--text-muted)' }}>Created At</span>
            <strong style={{ color: 'var(--text-main)', fontSize: '0.9rem' }}>{formatDate(task.createDateTime)}</strong>
          </div>
          <div>
            <span style={{ display: 'block', fontSize: '0.75rem', color: 'var(--text-muted)' }}>Deadline</span>
            <strong style={{ color: 'var(--text-main)', fontSize: '0.9rem' }}>{formatDate(task.deadlineDate)}</strong>
          </div>
          {task.startDateTime && (
            <div>
              <span style={{ display: 'block', fontSize: '0.75rem', color: 'var(--text-muted)' }}>Started At</span>
              <strong style={{ color: 'var(--text-main)', fontSize: '0.9rem' }}>{formatDate(task.startDateTime)}</strong>
            </div>
          )}
          {task.doneDateTime && (
            <div>
              <span style={{ display: 'block', fontSize: '0.75rem', color: 'var(--text-muted)' }}>Completed At</span>
              <strong style={{ color: 'var(--text-main)', fontSize: '0.9rem' }}>{formatDate(task.doneDateTime)}</strong>
            </div>
          )}
        </div>

        <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
          <button onClick={onClose}>Close</button>
        </div>
      </div>
    </div>
  );
};

export default TaskViewModal;
