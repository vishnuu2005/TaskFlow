
package com.taskflow.service;

import com.taskflow.dto.RecurringTaskRequest;
import com.taskflow.dto.RecurringTaskResponse;
import com.taskflow.dto.SubTaskDto;
import com.taskflow.dto.TaskRequest;
import com.taskflow.dto.TaskResponse;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class RecurringTaskService {

    private static final int MAX_OCCURRENCES = 100;

    private static final int MAX_SCHEDULE_YEARS = 10;

    private final TaskService taskService;

    public RecurringTaskService(TaskService taskService) {

        this.taskService = taskService;
    }

    // Preview recurring task dates without saving tasks.

    public RecurringTaskResponse previewSchedule(
            RecurringTaskRequest request) {

        validateRequest(request);

        List<LocalDate> dates = generateSchedule(request);

        return buildResponse(
                request,
                dates,
                List.of(),
                "Recurring task schedule generated successfully."
        );
    }

    // Generate and save all recurring tasks.

    @Transactional
    public RecurringTaskResponse createRecurringTasks(
            RecurringTaskRequest request) {

        validateRequest(request);

        List<LocalDate> dates = generateSchedule(request);

        List<TaskResponse> createdTasks = new ArrayList<>();

        for (LocalDate date : dates) {

            TaskRequest taskRequest =
                    buildTaskRequest(request, date);

            TaskResponse createdTask =
                    taskService.createTask(taskRequest);

            createdTasks.add(createdTask);
        }

        return buildResponse(
                request,
                dates,
                createdTasks,
                createdTasks.size()
                        + " recurring tasks created successfully."
        );
    }

    private void validateRequest(
            RecurringTaskRequest request) {

        if (request == null) {

            throw badRequest(
                    "Recurring task request is required."
            );
        }

        if (request.title() == null
                || request.title().isBlank()) {

            throw badRequest(
                    "Task title cannot be empty."
            );
        }

        if (request.title().length() > 150) {

            throw badRequest(
                    "Task title must not exceed 150 characters."
            );
        }

        if (request.startDate() == null) {

            throw badRequest(
                    "Start date is required."
            );
        }

        if (request.startDate().isBefore(LocalDate.now())) {

            throw badRequest(
                    "Start date cannot be in the past."
            );
        }

        if (request.startDate().isAfter(
                LocalDate.now().plusYears(MAX_SCHEDULE_YEARS))) {

            throw badRequest(
                    "Start date exceeds the scheduling limit."
            );
        }

        if (request.endDate() != null
                && request.endDate().isBefore(
                        request.startDate())) {

            throw badRequest(
                    "End date cannot be before the start date."
            );
        }

        if (request.interval() < 1
                || request.interval() > 365) {

            throw badRequest(
                    "Recurrence interval must be between 1 and 365."
            );
        }

        if (request.occurrences() < 1
                || request.occurrences() > MAX_OCCURRENCES) {

            throw badRequest(
                    "Occurrences must be between 1 and 100."
            );
        }

        validateFrequency(request);

        validateWeekdays(request);

        validateSubtasks(request);
    }

    private void validateFrequency(
            RecurringTaskRequest request) {

        String frequency = request.frequency();

        if (frequency == null
                || !Set.of(
                        "DAILY",
                        "WEEKLY",
                        "MONTHLY",
                        "YEARLY"
                ).contains(frequency)) {

            throw badRequest(
                    "Unsupported recurrence frequency."
            );
        }
    }

    private void validateWeekdays(
            RecurringTaskRequest request) {

        Set<DayOfWeek> weekdays = request.weekdays();

        if (weekdays == null || weekdays.isEmpty()) {
            return;
        }

        if (!"WEEKLY".equals(request.frequency())) {

            throw badRequest(
                    "Selected weekdays require weekly recurrence."
            );
        }

        if (weekdays.stream().anyMatch(day -> day == null)) {

            throw badRequest(
                    "Weekdays cannot contain null values."
            );
        }
    }

    private void validateSubtasks(
            RecurringTaskRequest request) {

        if (request.subtasks() == null) {
            return;
        }

        if (request.subtasks().size() > 50) {

            throw badRequest(
                    "A recurring task supports at most 50 subtasks."
            );
        }

        for (SubTaskDto subtask : request.subtasks()) {

            if (subtask == null
                    || subtask.title() == null
                    || subtask.title().isBlank()) {

                throw badRequest(
                        "Every subtask must have a valid title."
                );
            }
        }
    }

    private List<LocalDate> generateSchedule(
            RecurringTaskRequest request) {

        List<LocalDate> dates;

        if ("WEEKLY".equals(request.frequency())
                && request.weekdays() != null
                && !request.weekdays().isEmpty()) {

            dates = generateWeeklySchedule(request);

        } else {

            dates = generateIntervalSchedule(request);
        }

        if (dates.isEmpty()) {

            throw badRequest(
                    "No occurrences match the selected date range."
            );
        }

        return dates;
    }

    private List<LocalDate> generateIntervalSchedule(
            RecurringTaskRequest request) {

        List<LocalDate> dates = new ArrayList<>();

        LocalDate limit = resolveScheduleLimit(request);

        for (int index = 0;
                index < request.occurrences();
                index++) {

            long offset =
                    (long) index * request.interval();

            LocalDate date = calculateOccurrence(
                    request.startDate(),
                    request.frequency(),
                    offset
            );

            if (date.isAfter(limit)) {
                break;
            }

            dates.add(date);
        }

        return dates;
    }

    private LocalDate calculateOccurrence(
            LocalDate startDate,
            String frequency,
            long offset) {

        return switch (frequency) {

            case "DAILY" ->
                    startDate.plusDays(offset);

            case "WEEKLY" ->
                    startDate.plusWeeks(offset);

            case "MONTHLY" ->
                    startDate.plusMonths(offset);

            case "YEARLY" ->
                    startDate.plusYears(offset);

            default ->
                    throw badRequest(
                            "Unsupported recurrence frequency."
                    );
        };
    }

    private List<LocalDate> generateWeeklySchedule(
            RecurringTaskRequest request) {

        List<LocalDate> dates = new ArrayList<>();

        LocalDate currentDate = request.startDate();

        LocalDate limit = resolveScheduleLimit(request);

        LocalDate firstWeek = currentDate.with(
                TemporalAdjusters.previousOrSame(
                        DayOfWeek.MONDAY
                )
        );

        while (!currentDate.isAfter(limit)
                && dates.size() < request.occurrences()) {

            LocalDate currentWeek = currentDate.with(
                    TemporalAdjusters.previousOrSame(
                            DayOfWeek.MONDAY
                    )
            );

            long weeksBetween = ChronoUnit.WEEKS.between(
                    firstWeek,
                    currentWeek
            );

            boolean matchesInterval =
                    weeksBetween % request.interval() == 0;

            boolean matchesWeekday =
                    request.weekdays().contains(
                            currentDate.getDayOfWeek()
                    );

            if (matchesInterval && matchesWeekday) {

                dates.add(currentDate);
            }

            currentDate = currentDate.plusDays(1);
        }

        return dates;
    }

    private LocalDate resolveScheduleLimit(
            RecurringTaskRequest request) {

        LocalDate maximumDate = request.startDate()
                .plusYears(MAX_SCHEDULE_YEARS);

        if (request.endDate() == null) {

            return maximumDate;
        }

        if (request.endDate().isBefore(maximumDate)) {

            return request.endDate();
        }

        return maximumDate;
    }

    private TaskRequest buildTaskRequest(
            RecurringTaskRequest request,
            LocalDate dueDate) {

        String priority = request.priority() == null
                ? "MEDIUM"
                : request.priority();

        String category = request.category() == null
                || request.category().isBlank()
                ? "General"
                : request.category().trim();

        String description = request.description() == null
                ? ""
                : request.description().trim();

        return new TaskRequest(
                request.title().trim(),
                description,
                priority,
                dueDate,
                category,
                "PENDING",
                copySubtasks(request.subtasks())
        );
    }

    private List<SubTaskDto> copySubtasks(
            List<SubTaskDto> originalSubtasks) {

        if (originalSubtasks == null) {

            return List.of();
        }

        List<SubTaskDto> copiedSubtasks =
                new ArrayList<>();

        for (SubTaskDto subtask : originalSubtasks) {

            copiedSubtasks.add(
                    new SubTaskDto(
                            null,
                            subtask.title().trim(),
                            false
                    )
            );
        }

        return copiedSubtasks;
    }

    private RecurringTaskResponse buildResponse(
            RecurringTaskRequest request,
            List<LocalDate> dates,
            List<TaskResponse> createdTasks,
            String message) {

        LocalDate firstDate = dates.isEmpty()
                ? null
                : dates.getFirst();

        LocalDate lastDate = dates.isEmpty()
                ? null
                : dates.getLast();

        return new RecurringTaskResponse(
                request.title(),
                request.frequency(),
                request.interval(),
                dates.size(),
                firstDate,
                lastDate,
                List.copyOf(dates),
                List.copyOf(createdTasks),
                message
        );
    }

    private ResponseStatusException badRequest(
            String message) {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message
        );
    }
}
