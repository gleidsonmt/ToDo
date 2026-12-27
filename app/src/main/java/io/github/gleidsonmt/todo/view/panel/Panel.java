package io.github.gleidsonmt.todo.view.panel;

import io.github.gleidsonmt.glad.base.Root;
import io.github.gleidsonmt.glad.base.responsive.Container;
import io.github.gleidsonmt.glad.controls.button.Button;
import io.github.gleidsonmt.glad.controls.icon.Icon;
import io.github.gleidsonmt.glad.controls.icon.SVGIcon;
import io.github.gleidsonmt.todo.App;
import io.github.gleidsonmt.todo.model.ListType;
import io.github.gleidsonmt.todo.utils.Assets;
import io.github.gleidsonmt.todo.utils.IconUtils;
import io.github.gleidsonmt.todo.view.panel.containers.BackgroundLines;
import io.github.gleidsonmt.todo.view.panel.containers.Theme;
import io.github.gleidsonmt.todo.view.panel.containers.ThemeType;
import io.github.gleidsonmt.todo.view.panel.input.InputField;
import io.github.gleidsonmt.todo.view_model.ListViewModel;
import io.github.gleidsonmt.todo.view_model.converter.ListNameConverter;
import javafx.application.Platform;
import javafx.beans.binding.DoubleBinding;
import javafx.beans.property.*;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.effect.BoxBlur;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.prefs.Preferences;

/**
 * Description: The main panel for the main view.
 * every change of the lists will be tigger here.
 * the place where you see the tasks and update them.
 *
 * @author Gleidson Neves da Silveira | <a href="mailto:gleidisonmt@gmail.com">gleidisonmt@gmail.com</a> <br>
 * Created On: Feb 26, 2026
 * <p>
 * Version History: Initial version
 */
@SuppressWarnings("unused")
public class Panel extends Container {

    private final ScrollPane scroll;
    private final VBox container;
    private final HeaderBar bar;
    private final GridPane infoBar;

    private final InputField inputContainer;

    // Since panel has absolute parts that intercalated, this border and
    // padding property will help to maintain the elements properly anchor.
    private final DoubleProperty borderTop = new SimpleDoubleProperty(80);
    private final DoubleProperty borderBottom = new SimpleDoubleProperty(110);
    private final DoubleProperty borderPadding = new SimpleDoubleProperty(50);

    // The title of the panel
    private final TextField title = new TextField("Title");

    private final ObjectProperty<ListViewModel> actualList = new SimpleObjectProperty<>();
    // The actual list in the editor at the moment.

    private final StringProperty iconName = new SimpleStringProperty();
    private final Label label;
    private final ObjectProperty<Node> icon = new SimpleObjectProperty<>();

    private StackPane regionLimitTop;
    private StackPane regionLimitBottom;

    private final Preferences prefs = Preferences.userNodeForPackage(Panel.class);
    private final ObjectProperty<Theme> theme = new SimpleObjectProperty<>();

    private Button settings;

    public Panel() {
        this.label = createLabelIcon();
        this.scroll = createScroll();
        this.container = createContainer();
        this.bar = createHeader();
        this.inputContainer = new InputField();
        this.infoBar = new GridPane();
        settings = new SettingsButton(this);

        setPadding(new Insets(10));
        StackPane.setMargin(settings, new Insets(5));

        title.setOnMouseClicked(e -> title.requestFocus());
        title.getStyleClass().add("inside-field");

        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);


        title.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (actualList.get() == null) return;
            if (actualList.get().isFixed()) return;
            if (!newValue) {
                actualList.get().setName(title.getText());
                actualList.get().update();
            } else {
                if (title.getSelectedText() == null) title.selectAll();
            }
        });
        configLayout();

        this.iconName.addListener((observable, oldValue, newValue) -> {
            updateIcon(!title.isEditable(), newValue);
        });

        actualListProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null) return;
            label.setDisable(newValue.isFixed());
            title.setEditable(!newValue.isFixed());
//            textInfo(newValue.getType().equals(ListType.DAILY));
            title.setText(new ListNameConverter().toString(newValue.getName()));

        });
    }

    private void updateIcon(boolean svg, String iconName) {
        if (svg) {
            icon.set(new SVGIcon(Icon.valueOf(iconName.toUpperCase()), 1.5));
        } else {
            icon.set(Assets.getIcon(iconName, 32));
        }

        var theme = new Theme(
                ThemeType.valueOf(prefs.get("theme-type", "COLOR")),
                prefs.get("theme-color", "white"),
                prefs.get("theme-color", "#F5F7FA"),
                prefs.get("theme-text", "#434A54")
        );
        updateTheme(theme);
    }

    private Label createLabelIcon() {
        var label = new Label();
        label.getStyleClass().add("icon-label");
        label.addEventFilter(MouseEvent.MOUSE_CLICKED, e -> showIconChoose());
        return label;
    }

    private void showIconChoose() {
        IconGrid grid = new IconGrid();
        grid.selectedProperty().addListener((observable, oldValue, newValue) -> {
//            ( (SVGImageView) icon.get() ).setSvgUrl(IconUtils.getIconName(newValue));
            actualList.get().setIcon(IconUtils.getIconName(newValue));
            actualList.get().update();
        });
        Root root = (Root) getScene().getRoot();
        root.flow()
                .content(grid)
                .width(200)
                .pos(Pos.BOTTOM_LEFT)
                .insets(new Insets(0, 0, 10, 100))
                .show((Region) icon.get().getParent());

        grid.setOnMouseExited(e -> root.flow().hide());
    }

    /**
     * Set the content of the panel as a new ListRoot component.
     *
     * @param listRoot The list root.
     */
    public void setContent(ListRoot listRoot) {
        // remove and set all children for this list root
        this.container.getChildren().setAll(listRoot);
        VBox.setMargin(listRoot, new Insets(10,0,0,0));
        listRoot.actualListProperty().addListener((observable, oldValue, newValue) -> this.inputContainer.reset());

//        createBackgroundLines();
    }

    BackgroundLines backgroundLines = new BackgroundLines(prefHeightProperty(), Insets.EMPTY);

    public void createLines(boolean val) {
        createBackgroundLines();
        if (val) {
            createBackgroundLines();
        } else {
            getChildren().remove(backgroundLines);
        }
    }

    public void removeBackgroundLines() {
        getChildren().removeIf(el -> el instanceof BackgroundLines);
        scroll.setFitToHeight(true);
    }

    public void createBackgroundLines() {
        scroll.setFitToHeight(false);
        DoubleProperty heightProperty = new SimpleDoubleProperty();
//        getListRoot()
        DoubleBinding heightBinding =
                // Gets the panel height and subtract the top border and bottom limits.
                this.heightProperty()
                        .subtract(getListRoot().heightProperty())
                        .subtract(borderTop)
                        .subtract(borderBottom);

        heightProperty.bind(heightBinding);
        var insets = new Insets(borderTop.get(), borderPadding.get(), borderBottom.get(), borderPadding.get());
        BackgroundLines backgroundLines = new BackgroundLines(heightProperty, insets);

        getChildren().addFirst(backgroundLines);
        Platform.requestNextPulse();
    }

    public ListRoot getListRoot() {
        return this.container.getChildren().contains(infoBar) ? (ListRoot) this.container.getChildren().get(1) : (ListRoot) this.container.getChildren().get(0) ;
    }

    private ScrollPane createScroll() {
        var scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false); // change
        return scrollPane;
    }

    private VBox createContainer() {
        var _container = new VBox();
        _container.setPadding(new Insets(borderTop.get(), borderPadding.get(), borderBottom.get(), borderPadding.get()));
        _container.setSpacing(10);

        this.borderTop.addListener((observable, oldValue, newValue) -> _container.setPadding(
                new Insets(newValue.doubleValue(), borderPadding.get(), borderBottom.get(), borderPadding.get())));

        this.borderPadding.addListener((observable, oldValue, newValue) -> _container.setPadding(
                new Insets(borderTop.get(), newValue.doubleValue(), borderBottom.get(), newValue.doubleValue())));

        return _container;
    }

    private void configLayout() {
        this.setId("panel");

        this.scroll.setContent(this.container);
        VBox.setVgrow(this.container, Priority.ALWAYS);

        regionLimitTop = createRegionLimit(VPos.TOP, borderTop.get());
        regionLimitBottom = createRegionLimit(VPos.BOTTOM, borderBottom.get());

        this.getChildren().setAll(scroll, regionLimitTop, regionLimitBottom, bar, inputContainer);
        container.getChildren().add(infoBar);

        regionLimitTop.getChildren().addAll(settings);
        StackPane.setAlignment(settings, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(settings, new Insets(0,0,10,0));
        regionLimitTop.getStyleClass().addAll("border-b-2 border-light-gray-2 ".split("\\s+"));

        Button hamb = new Hamburger();

        regionLimitTop.getChildren().addFirst(info);
        StackPane.setAlignment(info, Pos.BOTTOM_LEFT);
        StackPane.setMargin(info, new Insets(5,20,20,30));

        this.addBreakpoint((event) -> {
            bar.setLeft(hamb);
            // body.setLeft(null);
//            if (getChildren().contains(hamb))
//                bar.getChildren().add(hamb);
//            bar.getChildren().forEach(el -> {
//                GridPane.setRowIndex(el, 1);
//            });
//            if (!bar.getChildren().contains(hamb))
//                bar.addRow(0, hamb);
//            // GridPane.setColumnIndex(hamb, 0);
//            GridPane.setConstraints(info, 0, 2);

//            private final DoubleProperty borderTop = new SimpleDoubleProperty(80);
//            private final DoubleProperty borderBottom = new SimpleDoubleProperty(110);
//            private final DoubleProperty borderPadding = new SimpleDoubleProperty(50);
//            borderTop.set(150);

        }, "<MD");

        this.addBreakpoint((event) -> {
            bar.setLeft(null);
            // body.setLeft(sideNav);
//            bar.getChildren().remove(hamb);
//            bar.getChildren().forEach(el -> {
//                GridPane.setRowIndex(el, 0);
//            });
//            GridPane.setConstraints(info, 1, 2);
//            borderTop.set(80);
        }, ">MD");

    }

    private StackPane createRegionLimit(VPos pos, double borderLimit) {
        StackPane regionLimit = new StackPane();
        regionLimit.setMaxHeight(borderLimit);
        regionLimit.setMaxWidth(Region.USE_PREF_SIZE);
        regionLimit.prefWidthProperty().bind(this.widthProperty().subtract(35));

        regionLimit.setPrefHeight(borderLimit);
        // regionLimit.setMaxHeight(30);
        regionLimit.maxHeightProperty().bind(borderTop);

        regionLimit.setEffect(new BoxBlur());

        regionLimit.setBackground(
                new Background(new BackgroundFill(Color.web("white", 0.89), CornerRadii.EMPTY, Insets.EMPTY)));

        if (pos == VPos.BOTTOM) {
            StackPane.setAlignment(regionLimit, Pos.BOTTOM_LEFT);
        } else if (pos == VPos.TOP) {
            StackPane.setAlignment(regionLimit, Pos.TOP_LEFT);
        }

        return regionLimit;
    }

    private final Text info = new Text(DateTimeFormatter.ofPattern("EEEE, dd LLLL").format(LocalDate.now()));

    private void textInfo(boolean active) {
        if (active) {
            GridPane.setColumnIndex(info, 0);
            GridPane.setColumnIndex(settings, 1);

            GridPane.setRowIndex(info, 1);
//            info.setTranslateX(15);
            infoBar.getChildren().addAll(info);
            GridPane.setHgrow(info, Priority.ALWAYS);
            GridPane.setHgrow(settings, Priority.ALWAYS);
            GridPane.setHalignment(settings, HPos.RIGHT);
            regionLimitTop.getChildren().addFirst(info);
            StackPane.setAlignment(info, Pos.BOTTOM_LEFT);
            StackPane.setMargin(info, new Insets(5,20,20,30));
        } else {
            infoBar.getChildren().remove(info);
        }
    }

    private HeaderBar createHeader() {

        HeaderBar grid = new HeaderBar();

        title.getStyleClass().addAll("text-accent h2 ".split("\\s+"));

        title.setStyle("-fx-text-fill: -fx-accent; -fx-font-family: \"Instrument Sans Bold;\"");
        GridPane.setHgrow(title, Priority.ALWAYS);

//        grid.add(label, 0, 0);
        grid.setLeft(label);
        grid.setCenter(title);
        HeaderBar.setDragType(grid, HeaderDragType.DRAGGABLE_SUBTREE);
        title.editableProperty().addListener(new ChangeListener<Boolean>() {
            @Override
            public void changed(ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) {
                    HeaderBar.setDragType(title, !newValue ? HeaderDragType.DRAGGABLE_SUBTREE : HeaderDragType.NONE);

            }
        });
//        grid.add(title, 1, 0);



//        grid.add(button, 2, 0);
//        GridPane.setHalignment(button, HPos.RIGHT);

        label.graphicProperty().bind(icon);

        grid.setMaxHeight(15);
        StackPane.setMargin(grid, new Insets(0, 20, 20, 20));
        StackPane.setAlignment(grid, Pos.TOP_LEFT);


        return grid;
    }

    public void updateTheme(Theme theme) {
        if (label.getGraphic() instanceof SVGIcon icon) {
            icon.getPath().setStyle("-fx-fill: " + theme.textColor() + "; ");
        }

//        title.setStyle("-fx-text-fill: " + theme.textColor() + "; ");
        title.setStyle("-fx-accent:  " + theme.textColor() + "; -fx-font-family: \"Instrument Sans Bold\";");
        info.setStyle("-fx-fill: " + theme.textColor() + "; ");

//        this.setStyle("-fx-background-color: -" + theme.getColor());
        if (theme.type().equals(ThemeType.COLOR)) {
            this.setBackground(new Background(new BackgroundFill(
                    Color.web(theme.color()), new CornerRadii(0), Insets.EMPTY
            )));
//        regionLimitTop.setStyle("-fx-background-color: -" + theme.getColor());
            regionLimitTop.setEffect(null);

//            regionLimitTop.setBackground(new Background(new BackgroundFill(
//                    Color.web(theme.color()), new CornerRadii(10), Insets.EMPTY
//            )));
            regionLimitTop.setStyle("-fx-background-color: linear-gradient(to top, " + theme.color() + "95 0%, #fff 100%); ");
            regionLimitBottom.setEffect(null);

//        regionLimitBottom.setStyle("-fx-background-color: -" + theme.color());
            regionLimitBottom.setBackground(new Background(new BackgroundFill(
                    Color.web(theme.color()), new CornerRadii(10), Insets.EMPTY
            )));
        } else {
            setBackground(new Background(new BackgroundImage(Assets.getImage(theme.color()),
                    BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER,
                    new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, true, true, false, true))));

//            regionLimitTop.setEffect(null);
//            regionLimitBottom.setEffect(null);
//            regionLimitTop.setBackground(null);
//            regionLimitBottom.setBackground(null);

        }
        prefs.put("theme-color", theme.color());
        prefs.put("theme-border", theme.border());
        prefs.put("theme-type", theme.type().toString());
        prefs.put("theme-text", theme.textColor());
        this.theme.setValue(theme);
    }

    public Theme getTheme() {
        return theme.get();
    }

    public ObjectProperty<Theme> themeProperty() {
        return theme;
    }

    public StringProperty titleProperty() {
        return this.title.textProperty();
    }

    public StringProperty titleIconNameProperty() {
        return this.iconName;
    }

    public ObjectProperty<ListViewModel> actualListProperty() {
        return this.actualList;
    }

}
