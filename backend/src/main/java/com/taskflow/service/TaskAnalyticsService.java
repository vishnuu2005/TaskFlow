
package com.taskflow.service;

import com.taskflow.dto.TaskResponse;
import com.taskflow.dto.SubTaskDto;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class TaskAnalyticsService {

    private final TaskService taskService;

    public TaskAnalyticsService(TaskService taskService) {
        this.taskService = taskService;
    }

    public Map<String, Object> getAnalytics() {

        List<TaskResponse> tasks = taskService.getAllTasks();
        LocalDate today = LocalDate.now();

        Map<String, Object> analytics = new LinkedHashMap<>();

        analytics.put("generatedOn", today);
        analytics.put("overview", calculateOverview(tasks));
        analytics.put("priorities", calculatePriorities(tasks));
        analytics.put("categories", calculateCategories(tasks));
        analytics.put("deadlines", calculateDeadlines(tasks, today));
        analytics.put("subtasks", calculateSubtasks(tasks));
        analytics.put("weeklyTrend", calculateWeeklyTrend(tasks, today));
        analytics.put("workload", calculateWorkload(tasks, today));
        analytics.put("recommendations",
                generateRecommendations(tasks, today));

        return analytics;
    }

    private Map<String, Object> calculateOverview(
            List<TaskResponse> tasks) {

        long total = tasks.size();

        long completed = tasks.stream()
                .filter(TaskResponse::completed)
                .count();

        long inProgress = tasks.stream()
                .filter(task -> !task.completed())
                .filter(task -> "IN_PROGRESS".equalsIgnoreCase(
                        task.status()))
                .count();

        long pending = total - completed - inProgress;

        Map<String, Object> overview = new LinkedHashMap<>();

        overview.put("totalTasks", total);
        overview.put("completedTasks", completed);
        overview.put("pendingTasks", pending);
        overview.put("inProgressTasks", inProgress);
        overview.put("completionRate",
                calculatePercentage(completed, total));

        return overview;
    }

    private Map<String, Object> calculatePriorities(
            List<TaskResponse> tasks) {

        Map<String, Object> result = new LinkedHashMap<>();

        for (String priority : List.of("HIGH", "MEDIUM", "LOW")) {

            List<TaskResponse> matchingTasks = tasks.stream()
                    .filter(task -> priority.equalsIgnoreCase(
                            task.priority()))
                    .toList();

            long completed = matchingTasks.stream()
                    .filter(TaskResponse::completed)
                    .count();

            Map<String, Object> statistics = new LinkedHashMap<>();

            statistics.put("total", matchingTasks.size());
            statistics.put("completed", completed);
            statistics.put("remaining",
                    matchingTasks.size() - completed);

            statistics.put("completionRate",
                    calculatePercentage(
                            completed, matchingTasks.size()));

            result.put(priority, statistics);
        }

        return result;
    }

    private Map<String, Object> calculateCategories(
            List<TaskResponse> tasks) {

        Map<String, List<TaskResponse>> groupedTasks =
                tasks.stream()
                        .collect(Collectors.groupingBy(
                                this::resolveCategory,
                                TreeMap::new,
                                Collectors.toList()));

        Map<String, Object> result = new LinkedHashMap<>();

        groupedTasks.forEach((category, categoryTasks) -> {

            long completed = categoryTasks.stream()
                    .filter(TaskResponse::completed)
                    .count();

            Map<String, Object> statistics = new LinkedHashMap<>();

            statistics.put("total", categoryTasks.size());
            statistics.put("completed", completed);
            statistics.put("remaining",
                    categoryTasks.size() - completed);

            statistics.put("completionRate",
                    calculatePercentage(
                            completed, categoryTasks.size()));

            result.put(category, statistics);
        });

        return result;
    }

    private String resolveCategory(TaskResponse task) {

        if (task.category() == null
                || task.category().isBlank()) {
            return "General";
        }

        return task.category().trim();
    }

    private Map<String, Object> calculateDeadlines(
            List<TaskResponse> tasks,
            LocalDate today) {

        long overdue = 0;
        long dueToday = 0;
        long dueTomorrow = 0;
        long dueThisWeek = 0;
        long dueLater = 0;
        long noDeadline = 0;

        for (TaskResponse task : tasks) {

            if (task.completed()) {
                continue;
            }

            LocalDate dueDate = task.dueDate();

            if (dueDate == null) {
                noDeadline++;
            } else if (dueDate.isBefore(today)) {
                overdue++;
            } else if (dueDate.equals(today)) {
                dueToday++;
            } else if (dueDate.equals(today.plusDays(1))) {
                dueTomorrow++;
            } else if (!dueDate.isAfter(today.plusDays(7))) {
                dueThisWeek++;
            } else {
                dueLater++;
            }
        }

        Map<String, Object> deadlines = new LinkedHashMap<>();

        deadlines.put("overdue", overdue);
        deadlines.put("dueToday", dueToday);
        deadlines.put("dueTomorrow", dueTomorrow);
        deadlines.put("dueInTwoToSevenDays", dueThisWeek);
        deadlines.put("dueLater", dueLater);
        deadlines.put("withoutDeadline", noDeadline);

        return deadlines;
    }

    private Map<String, Object> calculateSubtasks(
            List<TaskResponse> tasks) {

        long total = 0;
        long completed = 0;
        long tasksWithSubtasks = 0;

        for (TaskResponse task : tasks) {

            List<SubTaskDto> subtasks = task.subtasks();

            if (subtasks == null || subtasks.isEmpty()) {
                continue;
            }

            tasksWithSubtasks++;

            for (SubTaskDto subtask : subtasks) {

                if (subtask == null) {
                    continue;
                }

                total++;

                if (subtask.completed()) {
                    completed++;
                }
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("totalSubtasks", total);
        result.put("completedSubtasks", completed);
        result.put("remainingSubtasks", total - completed);
        result.put("tasksWithSubtasks", tasksWithSubtasks);
        result.put("completionRate",
                calculatePercentage(completed, total));

        return result;
    }

    private List<Map<String, Object>> calculateWeeklyTrend(
            List<TaskResponse> tasks,
            LocalDate today) {

        List<Map<String, Object>> trend = new ArrayList<>();

        for (int offset = 6; offset >= 0; offset--) {

            LocalDate date = today.minusDays(offset);

            long created = tasks.stream()
                    .filter(task -> task.createdAt() != null)
                    .filter(task -> task.createdAt()
                            .toLocalDate().equals(date))
                    .count();

            long scheduled = tasks.stream()
                    .filter(task -> date.equals(task.dueDate()))
                    .count();

            Map<String, Object> day = new LinkedHashMap<>();

            day.put("date", date);
            day.put("createdTasks", created);
            day.put("scheduledTasks", scheduled);

            trend.add(day);
        }

        return trend;
    }

    private Map<String, Object> calculateWorkload(
            List<TaskResponse> tasks,
            LocalDate today) {

        long pending = tasks.stream()
                .filter(task -> !task.completed())
                .count();

        long urgent = tasks.stream()
                .filter(task -> !task.completed())
                .filter(task -> "HIGH".equalsIgnoreCase(
                        task.priority()))
                .count();

        long overdue = countOverdue(tasks, today);

        String workloadLevel;

        if (pending >= 20 || overdue >= 5) {
            workloadLevel = "HIGH";
        } else if (pending >= 10 || overdue >= 2) {
            workloadLevel = "MODERATE";
        } else {
            workloadLevel = "LOW";
        }

        Map<String, Object> workload = new LinkedHashMap<>();

        workload.put("pendingTasks", pending);
        workload.put("urgentTasks", urgent);
        workload.put("overdueTasks", overdue);
        workload.put("level", workloadLevel);

        return workload;
    }

    private List<String> generateRecommendations(
            List<TaskResponse> tasks,
            LocalDate today) {

        List<String> recommendations = new ArrayList<>();

        if (tasks.isEmpty()) {
            recommendations.add(
                    "Create your first task to begin tracking progress.");
            return recommendations;
        }

        long overdue = countOverdue(tasks, today);

        if (overdue > 0) {
            recommendations.add(
                    "Review your " + overdue + " overdue tasks.");
        }

        long urgent = tasks.stream()
                .filter(task -> !task.completed())
                .filter(task -> "HIGH".equalsIgnoreCase(
                        task.priority()))
                .count();

        if (urgent > 0) {
            recommendations.add(
                    "Prioritize your " + urgent
                            + " unfinished high-priority tasks.");
        }

        long withoutDeadline = tasks.stream()
                .filter(task -> !task.completed())
                .filter(task -> task.dueDate() == null)
                .count();

        if (withoutDeadline > 0) {
            recommendations.add(
                    "Consider assigning deadlines to "
                            + withoutDeadline + " tasks.");
        }

        long completed = tasks.stream()
                .filter(TaskResponse::completed)
                .count();

        if (completed == tasks.size()) {
            recommendations.add(
                    "All current tasks are completed.");
        }

        if (recommendations.isEmpty()) {
            recommendations.add(
                    "Continue reviewing your upcoming deadlines.");
        }

        return recommendations;
    }

    private long countOverdue(
            List<TaskResponse> tasks,
            LocalDate today) {

        return tasks.stream()
                .filter(task -> !task.completed())
                .filter(task -> task.dueDate() != null)
                .filter(task -> task.dueDate().isBefore(today))
                .count();
    }

    private double calculatePercentage(long value, long total) {

        if (total == 0) {
            return 0.0;
        }

        return Math.round(value * 10000.0 / total) / 100.0;
    }
}
