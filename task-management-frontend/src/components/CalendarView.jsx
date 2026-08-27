import { useEffect, useMemo, useState } from 'react';
import { CalendarDays, ChevronLeft, ChevronRight } from 'lucide-react';
import { fetchDeadlines } from '../api';

const WEEKDAYS = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];

const addDays = (date, amount) => {
  const result = new Date(date);
  result.setDate(result.getDate() + amount);
  return result;
};

const dateKey = (date) => {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
};

const getCalendarDays = (month) => {
  const firstDay = new Date(month.getFullYear(), month.getMonth(), 1);
  const mondayOffset = (firstDay.getDay() + 6) % 7;
  const gridStart = addDays(firstDay, -mondayOffset);
  return Array.from({ length: 42 }, (_, index) => addDays(gridStart, index));
};

const formatTime = (dateTime) => dateTime?.slice(11, 16) || '';

const CalendarView = ({ onView }) => {
  const today = useMemo(() => new Date(), []);
  const [visibleMonth, setVisibleMonth] = useState(
    () => new Date(today.getFullYear(), today.getMonth(), 1)
  );
  const [selectedDate, setSelectedDate] = useState(() => dateKey(today));
  const [deadlines, setDeadlines] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const calendarDays = useMemo(() => getCalendarDays(visibleMonth), [visibleMonth]);

  useEffect(() => {
    const loadDeadlines = async () => {
      setLoading(true);
      setError('');
      try {
        const response = await fetchDeadlines(
          dateKey(calendarDays[0]),
          dateKey(calendarDays[calendarDays.length - 1])
        );
        setDeadlines(response.data);
      } catch (requestError) {
        console.error('Failed to fetch deadlines', requestError);
        setError('Could not load deadlines.');
      } finally {
        setLoading(false);
      }
    };

    loadDeadlines();
  }, [calendarDays]);

  const deadlinesByDate = useMemo(() => deadlines.reduce((grouped, task) => {
    const key = task.deadlineDate?.slice(0, 10);
    if (key) {
      grouped[key] = [...(grouped[key] || []), task];
    }
    return grouped;
  }, {}), [deadlines]);

  const selectedDeadlines = deadlinesByDate[selectedDate] || [];

  const changeMonth = (offset) => {
    const nextMonth = new Date(visibleMonth.getFullYear(), visibleMonth.getMonth() + offset, 1);
    setVisibleMonth(nextMonth);
    setSelectedDate(dateKey(nextMonth));
  };

  const goToToday = () => {
    setVisibleMonth(new Date(today.getFullYear(), today.getMonth(), 1));
    setSelectedDate(dateKey(today));
  };

  const selectedDateLabel = new Date(`${selectedDate}T00:00:00`).toLocaleDateString('en-US', {
    weekday: 'long',
    month: 'long',
    day: 'numeric',
  });

  return (
    <section className="calendar-page">
      <div className="calendar-page-header">
        <div>
          <h1>My deadlines</h1>
          <p>Tasks assigned to you, organized by due date.</p>
        </div>
        <div className="calendar-controls">
          <button className="calendar-today-button" onClick={goToToday}>Today</button>
          <div className="calendar-month-controls">
            <button className="calendar-icon-button" onClick={() => changeMonth(-1)} aria-label="Previous month">
              <ChevronLeft size={18} />
            </button>
            <strong>{visibleMonth.toLocaleDateString('en-US', { month: 'long', year: 'numeric' })}</strong>
            <button className="calendar-icon-button" onClick={() => changeMonth(1)} aria-label="Next month">
              <ChevronRight size={18} />
            </button>
          </div>
        </div>
      </div>

      {error && <div className="calendar-error" role="alert">{error}</div>}

      <div className="calendar-layout">
        <div className="calendar-scroll">
          <div className="calendar-shell" aria-busy={loading}>
            <div className="calendar-weekdays">
              {WEEKDAYS.map(day => <div key={day}>{day}</div>)}
            </div>
            <div className="calendar-grid">
              {calendarDays.map(day => {
                const key = dateKey(day);
                const dayDeadlines = deadlinesByDate[key] || [];
                const outsideMonth = day.getMonth() !== visibleMonth.getMonth();
                const isToday = key === dateKey(today);
                const isSelected = key === selectedDate;

                return (
                  <div
                    key={key}
                    className={`calendar-day${outsideMonth ? ' outside-month' : ''}${isSelected ? ' selected' : ''}`}
                  >
                    <button
                      className={`calendar-day-number${isToday ? ' today' : ''}`}
                      onClick={() => setSelectedDate(key)}
                      aria-label={`Select ${day.toLocaleDateString('en-US')}`}
                    >
                      {day.getDate()}
                    </button>
                    <div className="calendar-day-deadlines">
                      {dayDeadlines.slice(0, 3).map(task => (
                        <button
                          key={task.id}
                          className={`calendar-deadline status-${task.status}`}
                          onClick={() => onView(task)}
                          title={`${task.title || `Task #${task.id}`} at ${formatTime(task.deadlineDate)}`}
                        >
                          <span>{formatTime(task.deadlineDate)}</span>
                          {task.title || `Task #${task.id}`}
                        </button>
                      ))}
                      {dayDeadlines.length > 3 && (
                        <button className="calendar-more" onClick={() => setSelectedDate(key)}>
                          +{dayDeadlines.length - 3} more
                        </button>
                      )}
                    </div>
                  </div>
                );
              })}
            </div>
            {loading && (
              <div className="calendar-loading">
                <CalendarDays size={20} /> Loading deadlines...
              </div>
            )}
          </div>
        </div>

        <aside className="calendar-agenda">
          <span className="calendar-agenda-label">Selected day</span>
          <h2>{selectedDateLabel}</h2>
          {selectedDeadlines.length === 0 ? (
            <p className="calendar-empty">No deadlines for this day.</p>
          ) : (
            <div className="calendar-agenda-list">
              {selectedDeadlines.map(task => (
                <button key={task.id} className="calendar-agenda-item" onClick={() => onView(task)}>
                  <span className={`calendar-status-dot status-${task.status}`} />
                  <span className="calendar-agenda-time">{formatTime(task.deadlineDate)}</span>
                  <span>
                    <strong>{task.title || `Task #${task.id}`}</strong>
                    <small>{task.priority || 'Medium'} priority</small>
                  </span>
                </button>
              ))}
            </div>
          )}
        </aside>
      </div>
    </section>
  );
};

export default CalendarView;
