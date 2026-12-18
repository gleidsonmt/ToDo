package io.github.gleidsonmt.todo.view.panel.containers;

import io.github.gleidsonmt.todo.model.ToDoTask;
import io.github.gleidsonmt.todo.view.panel.containers.sections.SingleSection;
import io.github.gleidsonmt.todo.view_model.ListViewModel;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;

/**
 * @author Gleidson Neves da Silveira | <a href="mailto:gleidisonmt@gmail.com">gleidisonmt@gmail.com</a> <br>
 * Created on 18/12/2026
 */
public class SingleContainer extends ListContainer {

    protected final SingleSection sectionIncomplete;

    public SingleContainer(ListViewModel list) {
        super(list);

        this.sectionIncomplete = new SingleSection(list);
        this.getChildren().addFirst(sectionIncomplete);
    }

    @Override
    public Task<ObservableList<ToDoTask>> load() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
