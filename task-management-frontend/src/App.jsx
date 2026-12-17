import { useState, useEffect } from 'react';
import { Routes, Route, useNavigate, useLocation } from 'react-router-dom';
import './App.css';
import { fetchTasks, deleteTask, startTask, completeTask, reopenTask, fetchUsers, fetchCurrentUser, logout } from './api';
import TaskList from './components/TaskList';
import TaskForm from './components/TaskForm';
import CategoryView from './components/CategoryView';
import TaskViewModal from './components/TaskViewModal';
import Login from './Login';
import Register from './Register';
import Avatar from './components/Avatar';
import ProfileModal from './components/ProfileModal';
import CalendarView from './components/CalendarView';
import AdminDashboard from './components/AdminDashboard';
import { BarChart3, CalendarDays, LayoutDashboard, ShieldX } from 'lucide-react';
import taskifyIcon from './assets/branding/taskify-icon.png';
import { formatRole } from './utils/formatRole';

function App() {
  const [token, setToken] = useState(localStorage.getItem('token'));
  const [userEmail, setUserEmail] = useState(localStorage.getItem('userEmail'));
  const [tasks, setTasks] = useState([]);
  const [taskListVersion, setTaskListVersion] = useState(0);
  const [isFormOpen, setIsFormOpen] = useState(false);
  const [editingTask, setEditingTask] = useState(null);
  const [viewingTask, setViewingTask] = useState(null);
  const [columnCounts, setColumnCounts] = useState({ CREATED: 0, IN_PROGRESS: 0, DONE: 0 });
  const [searchFilters, setSearchFilters] = useState({
    title: '', priority: '', assignedUserId: '', from: '', to: ''
  });
  const [users, setUsers] = useState([]);
  const [currentUser, setCurrentUser] = useState(null);
  const [isProfileOpen, setIsProfileOpen] = useState(false);

  const navigate = useNavigate();
  const location = useLocation();
  const isCalendarView = location.pathname === '/calendar';
  const isAdminView = location.pathname.startsWith('/admin');

  useEffect(() => {
    if (!token || isCalendarView || isAdminView) return;

    let active = true;
    const loadTasks = async () => {
      try {
        const [created, inProgress, done] = await Promise.all([
          fetchTasks('CREATED', 0, 5, searchFilters),
          fetchTasks('IN_PROGRESS', 0, 5, searchFilters),
          fetchTasks('DONE', 0, 5, searchFilters)
        ]);
        if (!active) return;

        setTasks([
          ...created.data.content,
          ...inProgress.data.content,
          ...done.data.content
        ]);
        setColumnCounts({
          CREATED: created.data.page?.totalElements ?? created.data.totalElements ?? 0,
          IN_PROGRESS: inProgress.data.page?.totalElements ?? inProgress.data.totalElements ?? 0,
          DONE: done.data.page?.totalElements ?? done.data.totalElements ?? 0
        });
      } catch (error) {
        if (active) console.error('Failed to fetch tasks', error);
      }
    };

    loadTasks();
    return () => { active = false; };
  }, [searchFilters, token, isCalendarView, isAdminView, taskListVersion]);

  useEffect(() => {
    const loadUsers = async () => {
      try {
        const [usersResponse, currentUserResponse] = await Promise.all([
          fetchUsers(),
          fetchCurrentUser(),
        ]);
        setUsers(usersResponse.data);
        setCurrentUser(currentUserResponse.data);
      } catch (error) {
        console.error('Failed to fetch users', error);
      }
    };
    if (token) {
      loadUsers();
    }
  }, [token]);

  const refreshTaskLists = () => {
    setTaskListVersion(version => version + 1);
  };

  const handleLogin = (newToken, email) => {
    localStorage.setItem('token', newToken);
    localStorage.setItem('userEmail', email);
    setToken(newToken);
    setUserEmail(email);
    navigate('/', { replace: true });
  };

  const handleLogout = async () => {
    try {
      await logout();
    } catch (error) {
      console.error('Failed to revoke token', error);
    } finally {
      localStorage.removeItem('token');
      localStorage.removeItem('userEmail');
      setToken(null);
      setUserEmail(null);
      setCurrentUser(null);
      setUsers([]);
      navigate('/login', { replace: true });
    }
  };

  const handleProfileUpdated = (updatedUser) => {
    setCurrentUser(updatedUser);
    setUsers(previousUsers => previousUsers.map(user =>
      user.id === updatedUser.id ? updatedUser : user
    ));
  };

  const [taskToDelete, setTaskToDelete] = useState(null);

  const handleDelete = (id) => {
    setTaskToDelete(id);
  };

  const confirmDelete = async () => {
    if (taskToDelete) {
      try {
        await deleteTask(taskToDelete);
        setTaskToDelete(null);
        refreshTaskLists();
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
      refreshTaskLists();
    } catch (error) {
      console.error('Failed to start task', error);
      const msg = error.response?.data?.detailedMessage || 'Cannot start task. Please ensure an Assignee ID is set.';
      alert('Error: ' + msg);
    }
  };

  const handleComplete = async (id) => {
    try {
      await completeTask(id);
      refreshTaskLists();
    } catch (error) {
      console.error('Failed to complete task', error);
      const msg = error.response?.data?.detailedMessage || 'Cannot complete task. Please ensure Assignee ID and Deadline are set.';
      alert('Error: ' + msg);
    }
  };

  const handleReopen = async (id) => {
    try {
      await reopenTask(id);
      refreshTaskLists();
    } catch (error) {
      alert(error.response?.data?.detailedMessage || 'Could not reopen the task.');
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
    navigate(`/category/${key}`);
  };

  const handleBackToBoard = () => {
    navigate('/');
  };

  if (!token) {
    if (location.pathname === '/register') {
      return <Register />;
    }
    return <Login onLogin={handleLogin} />;
  }

  return (
    <div className="app-layout">
      <aside className="sidebar">
        <img className="app-logo" src={taskifyIcon} alt="TASKIFY" />
        <nav className="sidebar-nav" aria-label="Main navigation">
          <button
            className={`sidebar-nav-item${!isCalendarView && !isAdminView ? ' active' : ''}`}
            onClick={() => navigate('/')}
            title="Board"
          >
            <LayoutDashboard size={21} />
            <span>Board</span>
          </button>
          <button
            className={`sidebar-nav-item${isCalendarView ? ' active' : ''}`}
            onClick={() => navigate('/calendar')}
            title="Calendar"
          >
            <CalendarDays size={21} />
            <span>Calendar</span>
          </button>
          {currentUser?.role === 'ADMIN' && (
            <button
              className={`sidebar-nav-item${isAdminView ? ' active' : ''}`}
              onClick={() => navigate('/admin')}
              title="Admin"
            >
              <BarChart3 size={21} />
              <span>Admin</span>
            </button>
          )}
        </nav>
      </aside>

      {/* Main Content Area */}
      <div className="main-content">
        {/* Top Header */}
        <header className="top-header">
          {!isCalendarView && !isAdminView && (
            <div className="task-toolbar" role="group" aria-label="Task filters">
              <div className="search-bar">
                <input
                  type="search"
                  aria-label="Search tasks"
                  placeholder="Search tasks..."
                  value={searchFilters.title}
                  onChange={(e) => setSearchFilters(prev => ({ ...prev, title: e.target.value }))}
                />
              </div>
              <div className="task-filters">
                <label className="task-date-filter">
                  From
                  <input
                    type="date"
                    value={searchFilters.from}
                    max={searchFilters.to || undefined}
                    onChange={({ target: { value } }) => setSearchFilters(prev =>
                      value && prev.to && value > prev.to ? prev : { ...prev, from: value }
                    )}
                  />
                </label>
                <label className="task-date-filter">
                  To
                  <input
                    type="date"
                    value={searchFilters.to}
                    min={searchFilters.from || undefined}
                    onChange={({ target: { value } }) => setSearchFilters(prev =>
                      value && prev.from && value < prev.from ? prev : { ...prev, to: value }
                    )}
                  />
                </label>
                <div className="task-filter">
                  <select
                    aria-label="Priority"
                    value={searchFilters.priority}
                    onChange={(e) => setSearchFilters(prev => ({ ...prev, priority: e.target.value }))}
                  >
                    <option value="">All Priorities</option>
                    <option value="High">High</option>
                    <option value="Medium">Medium</option>
                    <option value="Low">Low</option>
                  </select>
                </div>
                {currentUser?.role !== 'EMPLOYEE' && (
                  <div className="task-filter">
                    <select
                      aria-label="Assignee"
                      value={searchFilters.assignedUserId}
                      onChange={(e) => setSearchFilters(prev => ({ ...prev, assignedUserId: e.target.value }))}
                    >
                      <option value="">All Assignees</option>
                      {users.map(u => (
                        <option key={u.id} value={u.id}>{u.firstName} {u.lastName}</option>
                      ))}
                    </select>
                  </div>
                )}
              </div>
            </div>
          )}
          <div className="user-profile">
            <button className="profile-trigger" onClick={() => setIsProfileOpen(true)} disabled={!currentUser}>
              <Avatar user={currentUser} size={36} />
              <span className="profile-trigger-details">
                <span className="profile-trigger-name">
                  {currentUser ? `${currentUser.firstName} ${currentUser.lastName}` : userEmail}
                </span>
                {currentUser?.role && (
                  <span className="profile-trigger-role">{formatRole(currentUser.role)}</span>
                )}
              </span>
            </button>
            <button className="logout-button" onClick={handleLogout}>Logout</button>
          </div>
        </header>

        {/* Board Header (Only show in board mode) */}
        {location.pathname === '/' && (
          <div className="board-header">
            <h1>TASKIFY Board</h1>
            <p>Manage your tasks across different stages with this minimalist Kanban board.</p>
            <button onClick={openNewForm}>+ Quick Add</button>
          </div>
        )}

        {/* Views */}
        <Routes>
          <Route path="/" element={
            <TaskList 
              tasks={tasks} 
              columnCounts={columnCounts}
              onView={setViewingTask}
              onDelete={handleDelete}
              onStart={handleStart}
              onComplete={handleComplete}
              onReopen={handleReopen}
              onEdit={handleEdit}
              onSelectCategory={handleSelectCategory}
              users={users}
              currentUser={currentUser}
            />
          } />
          <Route path="/category/:categoryKey" element={
            <CategoryView
              key={JSON.stringify([location.pathname, searchFilters])}
              searchFilters={searchFilters}
              taskListVersion={taskListVersion}
              onView={setViewingTask}
              onBack={handleBackToBoard}
              onDelete={handleDelete}
              onStart={handleStart}
              onComplete={handleComplete}
              onReopen={handleReopen}
              onEdit={handleEdit}
              users={users}
              currentUser={currentUser}
            />
          } />
          <Route path="/calendar" element={<CalendarView onView={setViewingTask} />} />
          <Route path="/admin" element={
            currentUser?.role === 'ADMIN' ? (
              <AdminDashboard />
            ) : (
              <section className="access-denied-page">
                <ShieldX size={34} />
                <h1>Access denied</h1>
                <p>Administrator permissions are required.</p>
              </section>
            )
          } />
        </Routes>

      {/* Task View Modal */}
      {viewingTask && (
        <TaskViewModal 
          task={viewingTask}
          users={users}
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
                refreshTaskLists();
              }} 
              users={users}
              currentUser={currentUser}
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
      {isProfileOpen && currentUser && (
        <ProfileModal
          user={currentUser}
          onClose={() => setIsProfileOpen(false)}
          onUpdated={handleProfileUpdated}
        />
      )}
    </div>
  );
}

export default App;
