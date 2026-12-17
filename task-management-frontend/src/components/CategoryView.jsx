import { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import TaskCard from './TaskCard';
import { fetchTasks } from '../api';

const categoryTitles = {
  CREATED: 'Priority List',
  IN_PROGRESS: 'In Progress',
  DONE: 'Completed'
};

const CategoryView = ({ searchFilters, taskListVersion, onView, onBack, onDelete, onStart, onComplete, onReopen, onEdit, users, currentUser }) => {
  const { categoryKey } = useParams();
  const categoryTitle = categoryTitles[categoryKey] || 'Tasks';

  const [tasks, setTasks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);

  useEffect(() => {
    let active = true;
    setLoading(true);

    const loadPageTasks = async () => {
      try {
        const { data } = await fetchTasks(categoryKey, page, 10, searchFilters);
        if (!active) return;

        const nextTotalPages = data.page?.totalPages ?? data.totalPages ?? 1;
        const lastPage = Math.max(0, nextTotalPages - 1);
        if (page > lastPage) {
          setPage(lastPage);
          return;
        }

        setTasks(data.content || []);
        setTotalPages(nextTotalPages);
      } catch (error) {
        if (active) console.error('Failed to fetch category tasks', error);
      }
      if (active) setLoading(false);
    };

    loadPageTasks();
    return () => { active = false; };
  }, [categoryKey, page, searchFilters, taskListVersion]);

  return (
    <div className="category-view">
      <div className="category-view-header">
        <button className="view-all-btn" onClick={onBack} title="Back to Kanban">
          ⤡
        </button>
        <h2>{categoryTitle}</h2>
      </div>

      <div className="category-grid">
        {tasks.map(task => (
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
        {tasks.length === 0 && !loading && (
          <div style={{ gridColumn: '1 / -1', textAlign: 'center', padding: '3rem', color: 'var(--text-muted)' }}>
            No tasks found in this category.
          </div>
        )}
      </div>

      {totalPages > 1 && (
        <div className="pagination">
          <button 
            disabled={page === 0 || loading} 
            onClick={() => setPage(current => current - 1)}
          >
            &laquo; Prev
          </button>
          <span style={{ color: 'var(--text-muted)' }}>
            Page {page + 1} of {totalPages}
          </span>
          <button 
            disabled={page >= totalPages - 1 || loading} 
            onClick={() => setPage(current => current + 1)}
          >
            Next &raquo;
          </button>
        </div>
      )}
    </div>
  );
};

export default CategoryView;
