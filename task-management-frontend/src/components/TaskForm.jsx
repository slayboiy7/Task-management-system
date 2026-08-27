import { useState, useEffect } from 'react';
import { createTask, updateTask } from '../api';

const TaskForm = ({ initialData, onClose, onSuccess, users, currentUser }) => {
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    creatorId: '',
    assignedUserId: '',
    deadlineDate: '',
    priority: 'Medium'
  });

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (initialData) {
      setFormData({
        title: initialData.title || '',
        description: initialData.description || '',
        creatorId: initialData.creatorId || '',
        assignedUserId: initialData.assignedUserId || '',
        deadlineDate: initialData.deadlineDate ? initialData.deadlineDate.substring(0, 16) : '',
        priority: initialData.priority || 'Medium'
      });
    }
  }, [initialData]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      const payload = {
        ...formData,
        creatorId: currentUser?.id, // Sent but ignored by backend or used as fallback
        assignedUserId: formData.assignedUserId ? parseInt(formData.assignedUserId) : null,
        deadlineDate: formData.deadlineDate ? new Date(formData.deadlineDate).toISOString() : null
      };

      if (initialData && initialData.id) {
        await updateTask(initialData.id, payload);
      } else {
        await createTask(payload);
      }
      onSuccess();
    } catch (err) {
      setError('Failed to save task. Please check the inputs.');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} className="task-form">
      {error && <div style={{ color: 'var(--danger)', marginBottom: '1rem' }}>{error}</div>}
      
      <div>
        <label>Title *</label>
        <input 
          type="text" 
          name="title" 
          value={formData.title} 
          onChange={handleChange} 
          required 
          placeholder="Task title"
        />
      </div>

      <div>
        <label>Description</label>
        <textarea 
          name="description" 
          value={formData.description} 
          onChange={handleChange} 
          rows="3"
          placeholder="Task description"
        />
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '1fr', gap: '1rem' }}>
        {currentUser?.role !== 'EMPLOYEE' && (
          <div>
            <label>Assignee (Optional)</label>
            <select 
              name="assignedUserId" 
              value={formData.assignedUserId} 
              onChange={handleChange}
              style={{ width: '100%', padding: '0.8rem', borderRadius: '6px', border: '1px solid var(--border-light)' }}
            >
              <option value="">-- Unassigned --</option>
              {users?.map(u => (
                <option key={u.id} value={u.id}>{u.firstName} {u.lastName}</option>
              ))}
            </select>
          </div>
        )}
      </div>

      <div>
        <label>Deadline *</label>
        <input 
          type="datetime-local" 
          name="deadlineDate" 
          value={formData.deadlineDate} 
          onChange={handleChange} 
          required 
        />
      </div>

      <div>
        <label>Priority *</label>
        <select name="priority" value={formData.priority} onChange={handleChange} required>
          <option value="Low">Low</option>
          <option value="Medium">Medium</option>
          <option value="High">High</option>
        </select>
      </div>

      <div className="form-actions" style={{ display: 'flex', gap: '1rem', marginTop: '1.5rem' }}>
        <button type="button" className="outline" onClick={onClose} disabled={loading} style={{ flex: 1 }}>
          Cancel
        </button>
        <button type="submit" disabled={loading} style={{ flex: 1 }}>
          {loading ? 'Saving...' : 'Save Task'}
        </button>
      </div>
    </form>
  );
};

export default TaskForm;
