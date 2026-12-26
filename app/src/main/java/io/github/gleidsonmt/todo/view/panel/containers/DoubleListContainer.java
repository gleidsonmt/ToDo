package io.github.gleidsonmt.todo.view.panel.containers;

import io.github.gleidsonmt.todo.bd.dao.DaoTask;
import io.github.gleidsonmt.todo.model.ListType;
import io.github.gleidsonmt.todo.model.ToDoTask;
import io.github.gleidsonmt.todo.view.panel.containers.sections.AnimatedSection;
import io.github.gleidsonmt.todo.view.panel.containers.sections.SingleSection;
import io.github.gleidsonmt.todo.view_model.ListViewModel;
import io.github.gleidsonmt.todo.view_model.TaskViewModel;
import io.github.gleidsonmt.todo.view_model.map.TaskMapper;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.concurrent.WorkerStateEvent;

import java.time.LocalDate;
import java.util.function.Predicate;

/**
 * Description:
 *
 * @author Gleidson Neves da Silveira | <a href="mailto:gleidisonmt@gmail.com">gleidisonmt@gmail.com</a> <br> <br>
 * Created On: Feb 26, 2026
 * <p>
 * Version History: Initial version
 */
public class DoubleListContainer extends SingleContainer {

    protected final AnimatedSection sectionCompleted;

    public DoubleListContainer(ListViewModel list) {
        super(list);
        this.sectionCompleted = new AnimatedSection(list);

        this.getChildren().add(1, sectionCompleted);
    }

    @Override
    public Task<ObservableList<ToDoTask>> load() {
        Task<ObservableList<ToDoTask>> task = dao.fetch(70, 0, "list_id = " + list.getId());
        new Thread(task).start();
        task.addEventHandler(WorkerStateEvent.WORKER_STATE_SUCCEEDED, _-> {
            task.getValue().forEach(el -> data.add(TaskMapper.INSTANCE.toViewModel(el)));

            sectionIncomplete.setList(data.filtered(el -> !el.isCompleted() && list.getId() == el.getListID()));
            sectionCompleted.setList(data.filtered(el -> el.isCompleted() && list.getId() == el.getListID()));
        });

        return task;
    }
}