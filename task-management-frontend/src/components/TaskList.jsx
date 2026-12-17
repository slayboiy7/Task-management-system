import TaskCard from './TaskCard';

const TaskList = ({ tasks, columnCounts, onView, onDelete, onStart, onComplete, onReopen, onEdit, onSelectCategory, users, currentUser }) => {
  const groupedTasks = {
    CREATED: [],
    IN_PROGRESS: [],
    DONE: []
  };

  if (tasks && tasks.length > 0) {
    tasks.forEach(task => {
      const status = task.status || 'CREATED';
      if (groupedTasks[status]) {
        groupedTasks[status].push(task);
      } else {
        groupedTasks['CREATED'].push(task); // Fallback
      }
    });
  }

  const columns = [
    { key: 'CREATED', title: 'Priority List' },
    { key: 'IN_PROGRESS', title: 'In Progress' },
    { key: 'DONE', title: 'Completed' }
  ];

  return (
    <div className="kanban-board">
      {columns.map(col => (
        <div key={col.key} className="kanban-column">
          <div className="column-header">
            <h3>{col.title}</h3>
            <div style={{ display: 'flex', gap: '0.5rem', alignItems: 'center' }}>
              <button 
                className="view-all-btn" 
                onClick={() => onSelectCategory(col.key, col.title)}
                title="View All"
              >
                ⤢
              </button>
              <span className="column-count">{columnCounts ? columnCounts[col.key] : groupedTasks[col.key].length}</span>
            </div>
          </div>
          <div className="column-body">
            {groupedTasks[col.key].map(task => (
              <TaskCard 
                key={task.id} 
                task={task} 
                onView={onView}
                onDelete={() => onDelete(task.id)}
                onStart={() => onStart(task.id)}
                onComplete={() => onComplete(task.id)}
                onReopen={() => onReopen(task.id)}
                onEdit={() => onEdit(task)}
                users={users}
                currentUser={currentUser}
              />
            ))}
            {groupedTasks[col.key].length === 0 && (
              <div style={{ textAlign: 'center', color: 'var(--text-muted)', padding: '2rem 0', fontSize: '0.85rem' }}>
                No tasks
              </div>
            )}
          </div>
        </div>
      ))}
    </div>
  );
};

export default TaskList;
