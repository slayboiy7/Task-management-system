import { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import TaskCard from './TaskCard';
import { fetchTasks } from '../api';

const categoryTitles = {
  CREATED: 'Priority List',
  IN_PROGRESS: 'In Progress',
  DONE: 'Completed'
};

const CategoryView = ({ searchFilters, onView, onBack, onDelete, onStart, onComplete, onEdit, users, currentUser }) => {
  const { categoryKey } = useParams();
  const categoryTitle = categoryTitles[categoryKey] || 'Tasks';

  const [tasks, setTasks] = useState([]);
  const [loading, setLoading] = useState(false);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);

  const loadPageTasks = async (pageNumber) => {
    setLoading(true);
    try {
      const response = await fetchTasks(categoryKey, pageNumber, 10, searchFilters || {});
      setTasks(response.data.content || []);
      setTotalPages(response.data.page?.totalPages ?? response.data.totalPages ?? 1);
      setPage(pageNumber);
    } catch (error) {
      console.error('Failed to fetch category tasks', error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadPageTasks(0);
  }, [categoryKey, searchFilters]);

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
            onClick={() => loadPageTasks(page - 1)}
          >
            &laquo; Prev
          </button>
          <span style={{ color: 'var(--text-muted)' }}>
            Page {page + 1} of {totalPages}
          </span>
          <button 
            disabled={page >= totalPages - 1 || loading} 
            onClick={() => loadPageTasks(page + 1)}
          >
            Next &raquo;
          </button>
        </div>
      )}
    </div>
  );
};

export default CategoryView;
