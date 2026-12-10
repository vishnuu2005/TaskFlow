# Courses & Assignments API

## Courses
- `GET /api/courses` — List courses for the current user
- `POST /api/courses` — Create a course (Admin/Teacher)
- `POST /api/courses/{id}/enroll` — Enroll a student

## Assignments
- `GET /api/courses/{courseId}/assignments` — List assignments
- `POST /api/courses/{courseId}/assignments` — Create an assignment
