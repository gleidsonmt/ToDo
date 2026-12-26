package io.github.gleidsonmt.todo.view.panel.items;

import io.github.gleidsonmt.todo.global.Global;
import io.github.gleidsonmt.todo.model.ListType;
import io.github.gleidsonmt.todo.model.recurrence.Recurrence;
import io.github.gleidsonmt.todo.utils.RecurrenceUtils;
import io.github.gleidsonmt.todo.view.panel.containers.ListContainer;
import io.github.gleidsonmt.todo.view.panel.containers.sections.SingleSection;
import io.github.gleidsonmt.todo.view.panel.events.TaskChangeEvent;
import io.github.gleidsonmt.todo.view.panel.input.menu.TaskItemContextMenu;
import io.github.gleidsonmt.todo.view.panel.items.options.Options;
import io.github.gleidsonmt.todo.view_model.ListViewModel;
import io.github.gleidsonmt.todo.view_model.TaskViewModel;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.css.PseudoClass;
import javafx.event.EventType;
import javafx.geometry.VPos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import org.jspecify.annotations.NonNull;

import java.time.LocalDate;

/**
 * Description: UI component. Represents a task in the panel.
 *
 * @author Gleidson Neves da Silveira | <a href="mailto:gleidisonmt@gmail.com">gleidisonmt@gmail.com</a> <br> <br>
 * Created On: Feb 26, 2026
 * <p>
 * Version History: Initial version
 */
public class TaskItem extends GridToggle {

    // Components
    private final CheckBox circleIcon;
    private final Label text;
    private final FavoriteButton favorite;

    private final BooleanProperty needDetails = new SimpleBooleanProperty();

    private Options options;

    private final TaskViewModel viewModel;
    private final ListViewModel listViewModel;

    private static final PseudoClass DETAILS = PseudoClass.getPseudoClass("details");

    public TaskItem(@NonNull TaskViewModel viewModel, ListViewModel listViewModel) {

        this.viewModel = viewModel;
        this.listViewModel = listViewModel;

        this.setId(String.valueOf(viewModel.getId()));
        this.setUserData(viewModel);

        this.circleIcon = new CheckBox();
        this.favorite = new FavoriteButton(viewModel);
        this.text = new Title();

        this.options = new Options(this);
        needDetails.bindBidirectional(options.hasProperty());

        init();
        bind();
        setActions();
        registerListeners();
//
        this.addEventFilter(MouseEvent.MOUSE_RELEASED, _ -> setSelected(true));
    }

    private void init() {

        this.circleIcon.getStyleClass().add("check-circle");
        this.getStyleClass().add("task-item");
        this.getChildren().addAll(circleIcon, text, favorite);
        this.setPrefWidth(Double.MAX_VALUE);
        this.setHgap(5);

        pseudoClassStateChanged(DETAILS, needDetails.get());
        pseudoClassStateChanged(PseudoClass.getPseudoClass("completed"), viewModel.isCompleted());

        if (needDetails.get()) {
            detailsLayout();
        } else {
            minLayout();
        }
    }

    private void bind() {
        this.text.textProperty().bind(viewModel.nameProperty());

        this.circleIcon.selectedProperty().set(viewModel.isCompleted());
        this.favorite.selectedProperty().set(viewModel.isImportant());

        this.circleIcon.selectedProperty().bindBidirectional(viewModel.completedProperty());
        this.favorite.selectedProperty().bindBidirectional(viewModel.importantProperty());
    }

    private void setActions() {
        this.addEventFilter(MouseEvent.MOUSE_CLICKED, e -> {
            if (e.getButton() == MouseButton.SECONDARY) {
                var contextMenu = new TaskItemContextMenu(viewModel);
                contextMenu.show(this, e.getScreenX(), e.getScreenY());
            }
        });
    }

    private void registerListeners() {
        completedProperty().addListener((_, _, newVal) -> {
            if (!inScene())
                return;
            if (newVal) {
                this.text.getStyleClass().add("strike");
            } else {
                this.text.getStyleClass().remove("strike");
            }

            pseudoClassStateChanged(PseudoClass.getPseudoClass("completed"), newVal);
            fireEvent(TaskChangeEvent.COMPLETE);

            System.out.println("getViewModel().isCompleted() = " + getViewModel().isCompleted());
            System.out.println("getViewModel().getRecurrence() = " + getViewModel().getRecurrence());

            // Duplicate if the task has a recurrence
            if (getViewModel().isCompleted() && getViewModel().getRecurrence() != null) {
                // create a new view model based on the actual
                TaskViewModel temp = RecurrenceUtils.converge(getViewModel());
                // create a new due date based on the recurrence
                LocalDate newDueDate = RecurrenceUtils.adjustGap(getViewModel().getRecurrence(), getViewModel().getDueDate());

                if (this.getParent().getParent() instanceof ListContainer section) {
                    // filter if there's an equal task before than
                    var has = section.getData().stream().filter(model -> {
                        if (model.getDueDate() == null) return false;
                        else {
                            return getViewModel().getName().equals(model.getName()) && model.getDueDate().isEqual(newDueDate);
                        }
//
                    }).findAny();

                    //  if there's no task with the same name and a duedate before than, add the new task created by the last completd one
                    if (has.isEmpty()) {
                        if (!section.getList().getType().equals(ListType.DAILY)) {
                            section.getData().addAll(temp);
                            temp.setDueDate(newDueDate);
                            temp.save();
                            var rec = RecurrenceUtils.cloneFor(temp.getRecurrence(), temp.getId());
                            temp.storeRecurrence(rec);
                            temp.setRecurrence(rec);
                        }
                    }

                    fireEvent(TaskChangeEvent.ADD, temp);
                }
            }


        });

        this.text.getStyleClass().add(completedProperty().get() ? "strike" : "");

        needDetails.addListener((_, _, newVal) -> {
            this.pseudoClassStateChanged(PseudoClass.getPseudoClass("details"), !newVal);
            if (!newVal) {
                minLayout();
            } else {
                detailsLayout();
            }
        });

        this.getViewModel().dueDateProperty().addListener((_, _, newValue) -> {
            if (newValue == null) return;
            if (newValue.equals(LocalDate.now())) {
                getViewModel().myDayProperty().set(true);
            }
        });
    }

    private void fireEvent(EventType<TaskChangeEvent> type) {
        fireEvent(type, this.getViewModel());
    }

    private void fireEvent(EventType<TaskChangeEvent> type, TaskViewModel viewModel) {
        Global.fireEvent(this, new TaskChangeEvent(type, viewModel));
    }

    private boolean inScene() {
        return getScene() != null;
    }

    public void minLayout() {
        this.getChildren().remove(options);

        GridPane.setHgrow(text, Priority.ALWAYS);

        GridPane.setColumnIndex(circleIcon, 0);
        GridPane.setColumnIndex(text, 1);

        GridPane.setColumnIndex(favorite, 2);
        GridPane.setValignment(circleIcon, VPos.TOP);
    }

    private void detailsLayout() {

        this.getChildren().add(options);

        GridPane.setColumnIndex(circleIcon, 0);
        GridPane.setRowIndex(circleIcon, 0);
        GridPane.setColumnIndex(text, 1);
        GridPane.setRowIndex(text, 0);

        GridPane.setColumnIndex(favorite, 2);
        GridPane.setRowIndex(favorite, 0);

        GridPane.setColumnIndex(options, 1);
        GridPane.setRowIndex(options, 1);

        GridPane.setHgrow(text, Priority.ALWAYS);
        GridPane.setHgrow(options, Priority.ALWAYS);
    }

    public BooleanProperty favoriteProperty() {
        return this.favorite.selectedProperty();
    }

    public BooleanProperty completedProperty() {
        return this.circleIcon.selectedProperty();
    }

    public TaskViewModel getViewModel() {
        return this.viewModel;
    }

    public ListViewModel getListViewModel() {
        return this.listViewModel;
    }

    @Override
    public String toString() {
        return "TaskItem[" +
               "{id=" + viewModel.getId() + ", " +
               "name=" + viewModel.getName() + ", " +
               "}]";
    }
}