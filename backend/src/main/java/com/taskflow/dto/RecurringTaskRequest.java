
package com.taskflow.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public record RecurringTaskRequest(

        @NotBlank(message = "Task title is required")
        @Size(max = 150)
        String title,

        @Size(max = 1000)
        String description,

        @Pattern(
                regexp = "LOW|MEDIUM|HIGH",
                message = "Invalid task priority"
        )
        String priority,

        @Size(max = 50)
        String category,

        @NotNull(message = "Start date is required")
        LocalDate startDate,

        LocalDate endDate,

        @NotBlank(message = "Frequency is required")
        @Pattern(
                regexp = "DAILY|WEEKLY|MONTHLY|YEARLY",
                message = "Invalid recurrence frequency"
        )
        String frequency,

        @Min(value = 1)
        @Max(value = 365)
        int interval,

        @Min(value = 1)
        @Max(value = 100)
        int occurrences,

        Set<@NotNull DayOfWeek> weekdays,

        @Size(max = 50)
        List<@NotNull @Valid SubTaskDto> subtasks

) {
}
