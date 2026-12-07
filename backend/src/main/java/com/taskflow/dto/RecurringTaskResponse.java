
package com.taskflow.dto;

import java.time.LocalDate;
import java.util.List;

public record RecurringTaskResponse(

        String title,

        String frequency,

        int interval,

        int totalOccurrences,

        LocalDate firstOccurrence,

        LocalDate lastOccurrence,

        List<LocalDate> scheduledDates,

        List<TaskResponse> createdTasks,

        String message

) {
}
