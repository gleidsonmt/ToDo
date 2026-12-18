

package io.github.gleidsonmt.todo.view.panel.containers;

import io.github.gleidsonmt.todo.bd.dao.DaoTask;
import io.github.gleidsonmt.todo.model.ToDoTask;
import io.github.gleidsonmt.todo.model.recurrence.Recurrence;
import io.github.gleidsonmt.todo.utils.RecurrenceUtils;
import io.github.gleidsonmt.todo.view.panel.containers.sections.Comparators;
import io.github.gleidsonmt.todo.view.panel.containers.sections.SingleSection;
import io.github.gleidsonmt.todo.view.panel.items.TaskItem;
import io.github.gleidsonmt.todo.view_model.ListViewModel;
import io.github.gleidsonmt.todo.view_model.TaskViewModel;
import io.github.gleidsonmt.todo.view_model.map.TaskMapper;
import javafx.beans.Observable;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Comparator;

/**
 * Description: The core of the list container.
 *
 * @author Gleidson Neves da Silveira | <a href="mailto:gleidisonmt@gmail.com">gleidisonmt@gmail.com</a> <br> <br>
 * Created On: Feb 26, 2026
 * <p>
 * Version History: Initial version
 */
public abstract class ListContainer extends VBox {

    protected ObservableList<TaskViewModel> data = FXCollections.observableArrayList(
            viewModel -> new Observable[]{
                    viewModel.completedProperty(),
                    viewModel.dueDateProperty(),
                    viewModel.importantProperty(),
                    viewModel.myDayProperty(),
                    viewModel.listIDProperty()
            });

//    protected ObservableList<TaskViewModel> data = FXCollections.observableArrayList(viewModel -> new Observable[] { viewModel.completedProperty() });

    private final ObjectProperty<TaskItem> selected = new SimpleObjectProperty<>();
    private final ObjectProperty<Comparators> comparator = new SimpleObjectProperty<>(Comparators.NONE);

    private final IntegerProperty size = new SimpleIntegerProperty(0);

    protected ListViewModel list;
    protected ToggleGroup group;

    protected final DaoTask dao;


    /**
     * Constructor
     *
     * @param list The filtered list.
     */
    // public ListContainer(List list, ObservableList<ToDoTask> data) {
    public ListContainer(ListViewModel list) {
        this.list = list;
        this.dao = new DaoTask();

        // this.data = data;
        this.group = new ToggleGroup();
        this.setId("list-container");

        // create a bind to maintain the selected property update from the
        // froup.
        selected.bind(group.selectedToggleProperty().map(e -> (TaskItem) e));

        setSpacing(5);

        // update the comparator for the all sections
        comparator.addListener((_, _, val) -> this.getChildren().stream().filter(el -> el instanceof SingleSection).map(el -> (SingleSection) el)
                .forEach(section -> section.getSortedList().setComparator(switchComparator(val))));

        // list container has an observable list that observe changes in the data
        // if i change a task item property if its listed in the observable the change will be catch here
        data.addListener((ListChangeListener<TaskViewModel>) c -> {
            if (c.next()) {

                if (c.wasUpdated()) { // if one of the task items are updated
                    for (TaskViewModel model : c.getList()) {
                        // cal his update method

                        model.update();

                    }
                }
            }
        });
        VBox.setVgrow(this, Priority.ALWAYS);
    }

    private Comparator<TaskViewModel> switchComparator(Comparators comparator) {
        switch (comparator) {
            case ALPHABETICALLY -> {
                return createAlphabeticallyComparator();
            }
            case IMPORTANCE -> {
                return createImportanceComparator();
            }
            default -> throw new AssertionError();
        }
    }

    private Comparator<TaskViewModel> createAlphabeticallyComparator() {
        return (TaskViewModel o1, TaskViewModel o2) -> o2.getName().compareToIgnoreCase(o1.getName());
    }

    private Comparator<TaskViewModel> createImportanceComparator() {
        return (TaskViewModel o1, TaskViewModel o2) -> o2.isImportant() && o1.isImportant() ? 0
                : o2.isImportant() && !o1.isImportant() ? -1 : 1;
    }

    public ToggleGroup getGroup() {
        return this.group;
    }

    public TaskItem getSelected() {
        return this.selected.get();
    }

    public void select(TaskItem value) {
        this.group.selectToggle(value);
    }

    public ListViewModel getList() {
        return this.list;
    }

    public abstract Task<ObservableList<ToDoTask>> load();

    public ObservableList<TaskViewModel> getData() {
        return this.data;
    }

    public void setComparator(Comparators comparator) {
        this.comparator.set(comparator);
    }

    /**
     * Create a UI component based on a domain object.
     * Store this object in db using the view model.
     * Add the task with id settled to the data list.
     *
     * @param viewModel The object model to create a UI Component.
     */
    public void add(TaskViewModel viewModel) {
        data.add(viewModel);
    }

    /**
     * Delete the object from database.
     * And remove this object from this UI container.
     *
     * @param viewModel The task to delete.
     */
    public void remove(TaskViewModel viewModel) {
        data.remove(viewModel);
    }

    public IntegerProperty sizeProperty() {
        return this.size;
    }

    public ObjectProperty<TaskItem> selectedProperty() {
        return selected;
    }
}