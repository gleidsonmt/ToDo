package io.github.gleidsonmt.todo.view.panel.containers;

import io.github.gleidsonmt.todo.model.ToDoTask;
import io.github.gleidsonmt.todo.view_model.ListViewModel;
import io.github.gleidsonmt.todo.view_model.map.TaskMapper;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.concurrent.WorkerStateEvent;

/**
 * @author Gleidson Neves da Silveira | <a href="mailto:gleidisonmt@gmail.com">gleidisonmt@gmail.com</a> <br>
 * Created on 18/12/2026
 */
public final class TaskListContainer extends DoubleListContainer {

    public TaskListContainer(ListViewModel list) {
        super(list);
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
