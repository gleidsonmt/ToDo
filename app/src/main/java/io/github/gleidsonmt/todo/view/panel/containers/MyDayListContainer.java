package io.github.gleidsonmt.todo.view.panel.containers;

import io.github.gleidsonmt.todo.model.ToDoTask;
import io.github.gleidsonmt.todo.view.panel.containers.sections.AnimatedSection;
import io.github.gleidsonmt.todo.view.panel.containers.sections.SingleSection;
import io.github.gleidsonmt.todo.view_model.ListViewModel;
import io.github.gleidsonmt.todo.view_model.map.TaskMapper;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.concurrent.WorkerStateEvent;

import java.time.LocalDate;
import java.util.function.Predicate;

/**
 * @author Gleidson Neves da Silveira | <a href="mailto:gleidisonmt@gmail.com">gleidisonmt@gmail.com</a> <br>
 * Created on 18/12/2026
 */
public class MyDayListContainer extends ListContainer {

    private final SingleSection sectionIncomplete;
    private final AnimatedSection sectionCompleted;

    public MyDayListContainer(ListViewModel list) {
        super(list);

        this.sectionIncomplete = new SingleSection(list);
        this.sectionCompleted = new AnimatedSection(list);

        this.getChildren().add(0, sectionIncomplete);
        this.getChildren().add(1, sectionCompleted);
    }

    @Override
    public Task<ObservableList<ToDoTask>> load() {
        Task<ObservableList<ToDoTask>> task = dao.fetch(70, 0, "my_day = 1 and (" + "due_date = '" + LocalDate.now() + "' or due_date is null)");

        new Thread(task).start();

        task.addEventHandler(WorkerStateEvent.WORKER_STATE_SUCCEEDED, _-> {
            task.getValue().forEach(el -> data.add(TaskMapper.INSTANCE.toViewModel(el)));

            sectionIncomplete.setList(data.filtered(el -> !el.isCompleted() && el.isMyDay() && (el.getDueDate() == null || el.getDueDate().equals(LocalDate.now()))));
            sectionCompleted.setList(data.filtered(el -> el.isCompleted() && el.isMyDay() && (el.getDueDate() == null || el.getDueDate().equals(LocalDate.now()))));
        });
        return task;
    }
}
