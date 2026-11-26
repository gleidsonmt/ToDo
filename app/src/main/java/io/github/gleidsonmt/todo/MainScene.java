package io.github.gleidsonmt.todo;

import com.dustinredmond.fxtrayicon.FXTrayIcon;
import io.github.gleidsonmt.glad.HotTools;
import io.github.gleidsonmt.glad.base.Root;
import io.github.gleidsonmt.glad.base.dialog.alert.AlertType;
import io.github.gleidsonmt.glad.controls.button.Button;
import io.github.gleidsonmt.todo.events.DialogEvent;
import io.github.gleidsonmt.todo.events.LoginEvent;
import io.github.gleidsonmt.todo.global.Global;
import io.github.gleidsonmt.todo.model.ToDoTask;
import io.github.gleidsonmt.todo.services.TimerAlertService;
import io.github.gleidsonmt.todo.utils.Assets;
import io.github.gleidsonmt.todo.utils.I18n;
import io.github.gleidsonmt.todo.view.MainView;
import io.github.gleidsonmt.todo.view.login.HomeLayout;
import io.github.gleidsonmt.todo.view.panel.events.TaskChangeEvent;
import io.github.gleidsonmt.todo.view.panel.input.menu.input_menu_items.DateUtils;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Hyperlink;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;

import java.util.logging.Logger;

/**
 * @author Gleidson Neves da Silveira | <a href="mailto:gleidisonmt@gmail.com">gleidisonmt@gmail.com</a> <br>
 * Created on 15/06/2026
 */
public class MainScene extends Scene {

    public MainScene(Parent root, double w, double h) {
        super(root, w, h);

        addEventFilter(LoginEvent.LOGIN_SUCCESS, e -> {
            Root rt = (Root) this.getRoot();
            Logger.getGlobal().info("Login success, re routing to main view.");
            rt.setContent(new MainView(e.getUser()));

            System.out.println(" LoginEvent.LOGIN ");
            Logger.getGlobal().info("LoginEvent");
            var stage = (Stage) root.getScene().getWindow();
            FXTrayIcon trayIcon = new FXTrayIcon(stage, Assets.getImage("logo_128.png"));
            trayIcon.addExitItem(I18n.get("tray.exit"), _ -> {
                Platform.exit();
                System.exit(0);
            });
            trayIcon.addMenuItem(I18n.get("tray.show"), _ -> stage.show());
            trayIcon.show();

            TimerAlertService timerAlertService = new TimerAlertService();
            Platform.runLater(timerAlertService::start);

            timerAlertService.setOnSucceeded(_ -> {
                ObservableList<ToDoTask> tasks = timerAlertService.getValue();
                tasks.forEach(task -> trayIcon.showInfoMessage(task.name(), DateUtils.format(task.remind())));

                trayIcon.setTrayIconTooltip("JavaFx ToDo");
            });
        });

        addEventFilter(LoginEvent.LOGIN_FAILED, e -> {
            Root rt = (Root) this.getRoot();
            Logger.getGlobal().info("Login denied, re routing to login view.");
            rt.setContent(new HomeLayout(null));
        });

        addEventHandler(DialogEvent.DIALOG_EVENT, e -> {
            if (e.getEventType().equals(DialogEvent.DIALOG_ERROR)) {
                Root _root = (Root) getRoot();

                Hyperlink link = new Hyperlink("Get Information");

                link.setOnAction(_ -> Global.openLink("https://github.com/gleidsonmt/ToDo"));
                _root.block();
                _root.behavior()
                        .alert()
                        .title(e.getTitle()) // The main text of the alert
                        .content( // Set a node as your content
                                new TextFlow(new Text(e.getMessage() + "\n"), link)
                        )
                        .buttons(new Button("ok")) // These are actions
                        .type(AlertType.ERROR) // The type of alert (WARNING, INFO, SUCCESS, ERROR),
                        // you can also use .type("error")// this works as well
                        .show();
            }
        });


    }
}
