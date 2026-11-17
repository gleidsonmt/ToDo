package io.github.gleidsonmt.todo.utils;

import io.github.gleidsonmt.todo.model.RecurrenceType;
import io.github.gleidsonmt.todo.model.RecurrenceViewModel;
import io.github.gleidsonmt.todo.model.recurrence.Recurrence;
import io.github.gleidsonmt.todo.view_model.TaskViewModel;
import io.github.gleidsonmt.todo.view_model.map.TaskMapper;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * @author Gleidson Neves da Silveira | <a href="mailto:gleidisonmt@gmail.com">gleidisonmt@gmail.com</a> <br>
 * Created on 17/11/2026
 */
public class RecurrenceUtils {

    // 1 passo clonar
    // 2 passo aumentar due date
    // 3 passo retornar algo

    public static TaskViewModel converge(TaskViewModel task) {
        TaskMapper mapper = TaskMapper.INSTANCE;
        var dto = task.convert();
        var clone = mapper.toViewModel(dto);
        clone.setCompleted(false);
        var recurrence = task.getRecurrence();

        task.getDueDate();
        task.getRemind();

        var adjustedGap = adjustGap(recurrence, task.getDueDate());
        clone.setDueDate(adjustedGap);
//        clone.setRecurrence(recurrence);

        return clone;
    }

    /**
     * Add days, weeks etc. to your final date.
     * @param rec The actual recurrence.
     * @param date The date to add.
     * @return The adjusted date.
     */
    private static LocalDate adjustGap(Recurrence rec, LocalDate date) {
        int gap = rec.gap();
        switch (rec.type()) {
            case DAILY, WEEKDAYS -> date = date.plusDays(gap);
            case WEEKLY -> date = date.plusWeeks(gap);
            case MONTHLY -> date = date.plusMonths(gap);
            case YEARLY -> date = date.plusYears(gap);
        }
        return adjustDays(date, rec.daysOfWeek());
    }

    /**
     * Based on the customizade days of the week, the day can be outside the date.
     * Supose you have a rec with a type of week and a gap of 2.. and the days to complete the task
     * are only Monday and Sunday.. but the add of two weeks will be outside the days.. so you put another days..
     * @param date The date to modify.
     * @param daysOfWeek The interval of days of the week.
     * @return Adjusted days.
     */
    private static LocalDate adjustDays(LocalDate date, Set<DayOfWeek> daysOfWeek) {
        if (daysOfWeek.contains(date.getDayOfWeek())) {
            return date;
        } else {
            return adjustDays(date.plusDays(1), daysOfWeek);
        }
    }
}
