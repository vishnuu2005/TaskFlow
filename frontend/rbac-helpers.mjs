const ROLE_ROUTES = {
  ADMIN: ['admin-dashboard', 'users', 'categories', 'courses', 'announcements'],
  TEACHER: ['teacher-dashboard', 'courses', 'assignments', 'announcements', 'calendar'],
  STUDENT: ['student-dashboard', 'tasks', 'courses', 'calendar', 'workload'],
};

export function canAccessRoute(role, route) {
  const allowed = ROLE_ROUTES[String(role || '').toUpperCase()] || [];
  return allowed.includes(route);
}
