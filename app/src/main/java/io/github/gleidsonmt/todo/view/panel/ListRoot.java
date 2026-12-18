package io.github.gleidsonmt.todo.view.panel;

import com.sun.tools.javac.Main;
import io.github.gleidsonmt.glad.base.Anchor;
import io.github.gleidsonmt.glad.base.Root;
import io.github.gleidsonmt.glad.base.dialog.WrapperEffect;
import io.github.gleidsonmt.todo.model.ListType;
import io.github.gleidsonmt.todo.model.ToDoTask;
import io.github.gleidsonmt.todo.view.MainView;
import io.github.gleidsonmt.todo.view.aside.Aside;
import io.github.gleidsonmt.todo.view.panel.containers.*;
import io.github.gleidsonmt.todo.view.panel.containers.sections.ListSection;
import io.github.gleidsonmt.todo.view.panel.containers.sections.SingleSection;
import io.github.gleidsonmt.todo.view.panel.items.TaskItem;
import io.github.gleidsonmt.todo.view_model.ListViewModel;
import io.github.gleidsonmt.todo.view_model.TaskViewModel;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Description:
 *
 * @author Gleidson Neves da Silveira | <a href="mailto:gleidisonmt@gmail.com">gleidisonmt@gmail.com</a> <br>
 * Created On: Mar 23, 2026
 * <p>
 * Version History: Initial version
 */
public class ListRoot extends VBox {

    private ListContainer container;
    private EmptyContainer emptyContainer;
    private Aside aside;

    private final ObjectProperty<ListViewModel> actualList = new SimpleObjectProperty<>();

    private final ObjectProperty<Theme> theme = new SimpleObjectProperty<>();

    private final ChangeListener<Number> updateListener = (_, _, val) -> {
        update(val.intValue() == 0);
    };

    private final EventHandler<MouseEvent> mouseEventHandler = new EventHandler<>() {
        @Override
        public void handle(MouseEvent event) {
            if (event.getButton() == MouseButton.PRIMARY) {
                if (getSelected() == null) return;

                Root root = (Root) getScene().getRoot();

                aside = new Aside(getSelected().getViewModel());
                aside.setOpened(true);
                changeRight(root.getWidth());
            }
        }
    };

    private void changeRight(double val) {
        Root root = (Root) getScene().getRoot();
        MainView mainView = (MainView) root.getContent();


        if (!aside.isOpened()) return;

        double breakPoint = 1000;
        if (val > breakPoint) {

            if (root.isBlocked()) return;
//            if (!root.behavior().drawer().isShowing()) return;

            root.behavior()
                    .drawer()
                    .hide();

            mainView.setRight(aside);
        } else {
//            if (root.behavior().drawer().isShowing()) return;
            mainView.setRight(null);
            if (root.isBlocked()) return;
            root.behavior()
                    .drawer()
                    .content(aside)
                    .with(WrapperEffect.GRAY)
                    .show(Pos.CENTER_RIGHT, Anchor.RIGHT);
        }
    }

    public ListRoot(MainView mainView) {
        init();

        this.actualList.addListener((_, _, newValue) -> {
            if (container != null) {
                container.sizeProperty().unbind();
                container.sizeProperty().removeListener(updateListener);
            }
            this.getChildren().clear();
            updateContainer(newValue);
            container.sizeProperty().addListener(updateListener);

        });

        themeProperty().addListener((_, _, newValue) -> emptyContainer.updateTheme(newValue));

        ChangeListener<Number> updateAsideViewer = (_, _, newVal) -> {
            if (aside == null) return;
            changeRight(newVal.doubleValue());
        };
        mainView.widthProperty().addListener(updateAsideViewer);
    }

    private void init() {
        this.setId("list-root");
        this.emptyContainer = new EmptyContainer();
        VBox.setVgrow(emptyContainer, Priority.ALWAYS);
        VBox.setVgrow(this, Priority.ALWAYS);
    }

    /**
     * Update the container/node type based of the type of the list.
     *
     * @param list The list of tasks to view in the container.
     */
    public void updateContainer(ListViewModel list) {
        var query = "";
//        return dao.fetchWhere(FXCollections.observableArrayList(), "WHERE completed = 0 AND DATE(remind) <= CURRENT_DATE AND TIME(remind) <= CURRENT_TIME");

        query = switch (list.getType()) {
//            case DAILY -> "my_day = 1 and DATE(due_date) == '" + LocalDate.now() + "'";
            case DAILY -> "my_day = 1";
            case IMPORTANT -> "important = 1";
            case TASKS -> "list_id = 1";
            case ALL -> "completed = 0";
            case COMPLETED -> "completed = 1";
            default -> "list_id = " + list.getId();
        };


        if (list.getType().equals(ListType.ALL) || list.getType().equals(ListType.COMPLETED)) {
            container = new MultipleListContainer(list, query);
        } else if (list.getType().equals(ListType.TASKS)) {
            container = new TaskListContainer(list);
        } else if (list.getType().equals(ListType.IMPORTANT)) {
            container = new ImportantContainer(list);
        } else if (list.getType().equals(ListType.DAILY)) {
            container = new MyDayListContainer(list);
        } else
            container = new DoubleListContainer(list);

        Task<ObservableList<ToDoTask>> ts = container.load();
        ts.setOnSucceeded(_ -> update(container.sizeProperty().get() == 0));

        container.sizeProperty().unbind();
        if (list.getType().equals(ListType.COMPLETED) || list.getType().equals(ListType.ALL)) { // count from the db
            container.sizeProperty().bind(list.sizeProperty());
        } else if (list.getType().equals(ListType.IMPORTANT)) { // only count the first section
            var singleSection = (SingleSection) container.getChildren().getFirst();
            container.sizeProperty().bind(Bindings.size(singleSection.getChildren()));
        } else { // count the size of all data
            container.sizeProperty().bind(Bindings.size(container.getData()));
        }

        container.setOnMouseClicked(mouseEventHandler);
    }

    /**
     * If there's no task on the list root, so the image with a message will
     * show.
     *
     * @param empty If it neeeds update the list root node.
     */
    private void update(boolean empty) {
        if (getScene() == null) return;
        this.getChildren().setAll(empty ? emptyContainer : container);
        var panel = (Panel) getScene().lookup("#panel");
        if (!empty) {
            panel.getChildren().removeIf(el -> el instanceof BackgroundLines);
            panel.createBackgroundLines();
        } else panel.removeBackgroundLines();
    }

    public ListContainer getContainer() {
        return this.container;
    }

    public TaskItem getSelected() {
        return this.getContainer().getSelected();
    }

    public ObjectProperty<ListViewModel> actualListProperty() {
        return actualList;
    }

    public ListViewModel getActualList() {
        return this.actualList.get();
    }

    public ObservableList<TaskViewModel> getData() {
        return container.getData();
    }

    public ObjectProperty<Theme> themeProperty() {
        return theme;
    }
}