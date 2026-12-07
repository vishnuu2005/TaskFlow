
package com.taskflow.service;

import com.taskflow.dto.RecurringTaskRequest;
import com.taskflow.dto.RecurringTaskResponse;
import com.taskflow.dto.SubTaskDto;
import com.taskflow.dto.TaskRequest;
import com.taskflow.dto.TaskResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RecurringTaskServiceTest {

    private TaskService taskService;

    private RecurringTaskService recurringTaskService;

    private LocalDate startDate;

    @BeforeEach
    void setUp() {

        taskService = mock(TaskService.class);

        recurringTaskService =
                new RecurringTaskService(taskService);

        startDate = LocalDate.now().plusDays(1);
    }

    private RecurringTaskRequest request(
            String frequency,
            int interval,
            int occurrences,
            LocalDate start,
            LocalDate end,
            Set<DayOfWeek> weekdays) {

        return new RecurringTaskRequest(
                "Study Java",
                "Complete daily practice",
                "HIGH",
                "Education",
                start,
                end,
                frequency,
                interval,
                occurrences,
                weekdays,
                List.of()
        );
    }

    @Test
    void shouldGenerateDailySchedule() {

        RecurringTaskResponse response =
                recurringTaskService.previewSchedule(
                        request(
                                "DAILY",
                                1,
                                5,
                                startDate,
                                null,
                                null
                        )
                );

        assertEquals(5, response.totalOccurrences());

        assertEquals(
                startDate,
                response.firstOccurrence()
        );

        assertEquals(
                startDate.plusDays(4),
                response.lastOccurrence()
        );

        verifyNoInteractions(taskService);
    }

    @Test
    void shouldSupportCustomDailyInterval() {

        RecurringTaskResponse response =
                recurringTaskService.previewSchedule(
                        request(
                                "DAILY",
                                3,
                                4,
                                startDate,
                                null,
                                null
                        )
                );

        assertEquals(
                List.of(
                        startDate,
                        startDate.plusDays(3),
                        startDate.plusDays(6),
                        startDate.plusDays(9)
                ),
                response.scheduledDates()
        );
    }

    @Test
    void shouldGenerateWeeklySchedule() {

        RecurringTaskResponse response =
                recurringTaskService.previewSchedule(
                        request(
                                "WEEKLY",
                                1,
                                3,
                                startDate,
                                null,
                                null
                        )
                );

        assertEquals(
                startDate.plusWeeks(2),
                response.lastOccurrence()
        );
    }

    @Test
    void shouldSupportSelectedWeekdays() {

        LocalDate monday = startDate.with(
                TemporalAdjusters.nextOrSame(
                        DayOfWeek.MONDAY
                )
        );

        RecurringTaskResponse response =
                recurringTaskService.previewSchedule(
                        request(
                                "WEEKLY",
                                1,
                                4,
                                monday,
                                null,
                                Set.of(
                                        DayOfWeek.MONDAY,
                                        DayOfWeek.WEDNESDAY
                                )
                        )
                );

        assertEquals(
                List.of(
                        monday,
                        monday.plusDays(2),
                        monday.plusWeeks(1),
                        monday.plusWeeks(1).plusDays(2)
                ),
                response.scheduledDates()
        );
    }

    @Test
    void shouldPreserveMonthlyDateAnchor() {

        LocalDate january = LocalDate.of(
                startDate.getYear() + 1,
                1,
                31
        );

        RecurringTaskResponse response =
                recurringTaskService.previewSchedule(
                        request(
                                "MONTHLY",
                                1,
                                3,
                                january,
                                null,
                                null
                        )
                );

        assertEquals(
                january.plusMonths(1),
                response.scheduledDates().get(1)
        );

        assertEquals(
                january.plusMonths(2),
                response.scheduledDates().get(2)
        );

        assertEquals(
                31,
                response.lastOccurrence().getDayOfMonth()
        );
    }

    @Test
    void shouldGenerateYearlySchedule() {

        RecurringTaskResponse response =
                recurringTaskService.previewSchedule(
                        request(
                                "YEARLY",
                                1,
                                3,
                                startDate,
                                null,
                                null
                        )
                );

        assertEquals(
                startDate.plusYears(2),
                response.lastOccurrence()
        );
    }

    @Test
    void shouldRespectEndDate() {

        RecurringTaskResponse response =
                recurringTaskService.previewSchedule(
                        request(
                                "DAILY",
                                1,
                                20,
                                startDate,
                                startDate.plusDays(3),
                                null
                        )
                );

        assertEquals(
                4,
                response.totalOccurrences()
        );
    }

    @Test
    void shouldRejectInvalidInterval() {

        assertThrows(
                ResponseStatusException.class,
                () -> recurringTaskService.previewSchedule(
                        request(
                                "DAILY",
                                0,
                                5,
                                startDate,
                                null,
                                null
                        )
                )
        );
    }

    @Test
    void shouldRejectInvalidDateRange() {

        assertThrows(
                ResponseStatusException.class,
                () -> recurringTaskService.previewSchedule(
                        request(
                                "DAILY",
                                1,
                                5,
                                startDate,
                                startDate.minusDays(1),
                                null
                        )
                )
        );
    }

    @Test
    void shouldRejectExcessiveOccurrences() {

        assertThrows(
                ResponseStatusException.class,
                () -> recurringTaskService.previewSchedule(
                        request(
                                "DAILY",
                                1,
                                101,
                                startDate,
                                null,
                                null
                        )
                )
        );
    }

    @Test
    void shouldRejectUnsupportedFrequency() {

        assertThrows(
                ResponseStatusException.class,
                () -> recurringTaskService.previewSchedule(
                        request(
                                "HOURLY",
                                1,
                                5,
                                startDate,
                                null,
                                null
                        )
                )
        );
    }

    @Test
    void shouldCreateRequestedTasks() {

        when(taskService.createTask(any(TaskRequest.class)))
                .thenAnswer(invocation -> {

                    TaskRequest task =
                            invocation.getArgument(0);

                    return new TaskResponse(
                            1L,
                            task.title(),
                            task.description(),
                            false,
                            task.priority(),
                            task.dueDate()
                    );
                });

        RecurringTaskResponse response =
                recurringTaskService.createRecurringTasks(
                        request(
                                "DAILY",
                                1,
                                3,
                                startDate,
                                null,
                                null
                        )
                );

        assertEquals(
                3,
                response.createdTasks().size()
        );

        verify(taskService, times(3))
                .createTask(any(TaskRequest.class));
    }

    @Test
    void shouldResetSubtaskCompletion() {

        RecurringTaskRequest recurringRequest =
                new RecurringTaskRequest(
                        "Weekly revision",
                        "Revise previous lessons",
                        "MEDIUM",
                        "Education",
                        startDate,
                        null,
                        "WEEKLY",
                        1,
                        1,
                        null,
                        List.of(
                                new SubTaskDto(
                                        10L,
                                        "Read notes",
                                        true
                                )
                        )
                );

        when(taskService.createTask(any(TaskRequest.class)))
                .thenAnswer(invocation -> {

                    TaskRequest task =
                            invocation.getArgument(0);

                    assertFalse(
                            task.subtasks().getFirst().completed()
                    );

                    assertNull(
                            task.subtasks().getFirst().id()
                    );

                    return new TaskResponse(
                            1L,
                            task.title(),
                            task.description(),
                            false,
                            task.priority(),
                            task.dueDate()
                    );
                });

        recurringTaskService.createRecurringTasks(
                recurringRequest
        );

        verify(taskService)
                .createTask(any(TaskRequest.class));
    }
}
inked main simple ink kick