import { useState, useEffect } from 'react';
import './App.css';
import { fetchTasks, deleteTask, startTask, completeTask } from './api';
import TaskList from './components/TaskList';
import TaskForm from './components/TaskForm';
import CategoryView from './components/CategoryView';
import TaskViewModal from './components/TaskViewModal';

function App() {
  const [tasks, setTasks] = useState([]);
  const [isFormOpen, setIsFormOpen] = useState(false);
  const [editingTask, setEditingTask] = useState(null);
  const [viewingTask, setViewingTask] = useState(null);

  // Drill-down view state
  const [viewMode, setViewMode] = useState('board'); // 'board' or 'category'
  const [activeCategory, setActiveCategory] = useState({ key: null, title: '' });
  const [columnCounts, setColumnCounts] = useState({ CREATED: 0, IN_PROGRESS: 0, DONE: 0 });

  const loadTasks = async () => {
    try {
      const [created, inProgress, done] = await Promise.all([
        fetchTasks('CREATED', 0, 5),
        fetchTasks('IN_PROGRESS', 0, 5),
        fetchTasks('DONE', 0, 5)
      ]);
      setTasks([
        ...created.data.content, 
        ...inProgress.data.content, 
        ...done.data.content
      ]);
      setColumnCounts({
        CREATED: created.data.totalElements || 0,
        IN_PROGRESS: inProgress.data.totalElements || 0,
        DONE: done.data.totalElements || 0
      });
    } catch (error) {
      console.error('Failed to fetch tasks', error);
    }
  };

  useEffect(() => {
    loadTasks();
  }, []);

  const [taskToDelete, setTaskToDelete] = useState(null);

  const handleDelete = (id) => {
    setTaskToDelete(id);
  };

  const confirmDelete = async () => {
    if (taskToDelete) {
      try {
        await deleteTask(taskToDelete);
        setTaskToDelete(null);
        loadTasks();
      } catch (error) {
        console.error('Failed to delete task', error);
      }
    }
  };

  const cancelDelete = () => {
    setTaskToDelete(null);
  };

  const handleStart = async (id) => {
    try {
      await startTask(id);
      loadTasks();
    } catch (error) {
      console.error('Failed to start task', error);
      const msg = error.response?.data?.detailedMessage || 'Cannot start task. Please ensure an Assignee ID is set.';
      alert('Error: ' + msg);
    }
  };

  const handleComplete = async (id) => {
    try {
      await completeTask(id);
      loadTasks();
    } catch (error) {
      console.error('Failed to complete task', error);
      const msg = error.response?.data?.detailedMessage || 'Cannot complete task. Please ensure Assignee ID and Deadline are set.';
      alert('Error: ' + msg);
    }
  };

  const handleEdit = (task) => {
    setEditingTask(task);
    setIsFormOpen(true);
  };

  const openNewForm = () => {
    setEditingTask(null);
    setIsFormOpen(true);
  };

  const closeForm = () => {
    setEditingTask(null);
    setIsFormOpen(false);
  };

  const handleSelectCategory = (key, title) => {
    setActiveCategory({ key, title });
    setViewMode('category');
  };

  const handleBackToBoard = () => {
    setViewMode('board');
    setActiveCategory({ key: null, title: '' });
  };

  // Filter tasks if in category view
  const categoryTasks = activeCategory.key 
    ? tasks.filter(t => (t.status || 'CREATED') === activeCategory.key)
    : [];

  return (
    <div className="app-layout">
      {/* Sidebar Placeholder */}
      <aside className="sidebar">
        <div className="logo-placeholder"></div>
        <div className="nav-icons">
          <div className="nav-icon active"></div>
          <div className="nav-icon"></div>
          <div className="nav-icon"></div>
          <div className="nav-icon"></div>
        </div>
      </aside>

      {/* Main Content Area */}
      <div className="main-content">
        {/* Top Header */}
        <header className="top-header">
          <div className="search-bar">
            <input type="text" placeholder="Search..." disabled />
          </div>
          <div className="user-profile">
            <div className="avatar"></div>
          </div>
        </header>

        {/* Board Header (Only show in board mode) */}
        {viewMode === 'board' && (
          <div className="board-header">
            <h1>TASKIFY Board</h1>
            <p>Manage your tasks across different stages with this minimalist Kanban board.</p>
            <button onClick={openNewForm}>+ Quick Add</button>
          </div>
        )}

        {/* Views */}
        {viewMode === 'board' ? (
        <TaskList 
          tasks={tasks} 
          columnCounts={columnCounts}
          onView={setViewingTask}
          onDelete={handleDelete}
          onStart={handleStart}
          onComplete={handleComplete}
          onEdit={handleEdit}
          onSelectCategory={handleSelectCategory}
        />
      ) : (
        <CategoryView 
          categoryKey={activeCategory?.key}
          categoryTitle={activeCategory?.title}
          onView={setViewingTask}
          onBack={handleBackToBoard}
          onDelete={handleDelete}
          onStart={handleStart}
          onComplete={handleComplete}
          onEdit={handleEdit}
        />
      )}

      {/* Task View Modal */}
      {viewingTask && (
        <TaskViewModal 
          task={viewingTask} 
          onClose={() => setViewingTask(null)} 
        />
      )}
      </div>

      {/* Modal */}
      {isFormOpen && (
        <div className="modal-overlay">
          <div className="modal-content">
            <h2>{editingTask ? 'Edit Task' : 'Quick Add Task'}</h2>
            <TaskForm 
              initialData={editingTask} 
              onClose={closeForm} 
              onSuccess={() => {
                closeForm();
                loadTasks();
              }} 
            />
          </div>
        </div>
      )}
      {/* Delete Confirmation Modal */}
      {taskToDelete && (
        <div className="modal-overlay">
          <div className="modal-content" style={{ maxWidth: '400px', textAlign: 'center' }}>
            <h2 style={{ marginBottom: '1rem', color: 'var(--text-main)' }}>Delete Task</h2>
            <p style={{ color: 'var(--text-muted)', marginBottom: '2rem' }}>
              Are you sure you want to delete this task? This action cannot be undone.
            </p>
            <div style={{ display: 'flex', gap: '1rem', justifyContent: 'center' }}>
              <button 
                onClick={cancelDelete}
                style={{
                  background: '#fff',
                  border: '1px solid var(--border-light)',
                  color: 'var(--text-main)',
                  padding: '0.5rem 1.5rem',
                  borderRadius: '6px',
                  cursor: 'pointer'
                }}
              >
                Cancel
              </button>
              <button 
                onClick={confirmDelete}
                style={{
                  background: '#e53e3e',
                  border: 'none',
                  color: '#fff',
                  padding: '0.5rem 1.5rem',
                  borderRadius: '6px',
                  cursor: 'pointer'
                }}
              >
                Delete
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export default App;
