

package io.github.gleidsonmt.todo.bd;

import io.github.gleidsonmt.glad.Launch;
import io.github.gleidsonmt.glad.Resources;
import io.github.gleidsonmt.glad.base.Root;
import io.github.gleidsonmt.todo.App;
import io.github.gleidsonmt.todo.Launcher;
import io.github.gleidsonmt.todo.bd.dao.DaoUser;
import io.github.gleidsonmt.todo.bd.sqlite.SQLiteConnection;
import io.github.gleidsonmt.todo.events.DialogEvent;
import io.github.gleidsonmt.todo.events.LoginEvent;
import io.github.gleidsonmt.todo.global.Global;
import io.github.gleidsonmt.todo.model.User;
import io.github.gleidsonmt.todo.utils.I18n;
import io.github.gleidsonmt.todo.view.login.presentation.InfoContent;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.event.Event;
import javafx.scene.Node;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;
import org.yaml.snakeyaml.inspector.TagInspector;

import java.io.*;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

/**
 *
 * @author Gleidson Neves da Silveira | <a href="mailto:gleidisonmt@gmail.com">gleidisonmt@gmail.com</a> <br> <br>
 * Created on  27/04/2026
 */
public class Setup {

    public StringProperty message = new SimpleStringProperty();
    private final Node destiny;

    public Setup(Node destiny) {
        this.destiny = destiny;
    }

    public User start(Launch.MODE mode) {
//        System.out.println("Launcher.modd5= " + Launcher.mode);
        CompletableFuture.supplyAsync(() -> {
                    System.out.println("Launcher.modd6= " + Launcher.mode);
                    if (mode.equals(Launch.MODE.DEV)) {
                        try {
                            PrintStream out = new PrintStream(new FileOutputStream(System.getProperty("java.io.tmpdir") + "JavaFxToDolog.txt"), true);

                            System.setOut(out);
                            System.setErr(out);
                            updateMessage("Log file created in " + System.getProperty("java.io.tmpdir"));

                        } catch (FileNotFoundException e) {
                            throw new RuntimeException(e);
                        }
                    }


                    try {
                        Logger.getGlobal().info("Starting Loader..");
                        SQLiteConnection database = SQLiteConnection.INSTANCE;
                        database.connect();
                        Logger.getGlobal().info("Iniciando o banco de dados...");
                        updateMessage("Iniciando o banco de dados..." + (database.hasConnection() ? " [ OK ] " : " [ FAILED ]"));
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                    return null;
                }).thenApply(_ -> {
                    if (Global.isRunningOnExecutable()) {
                        updateMessage("Criando arquivo de log..");

                        updateMessage("Criando registro no windows..");
                        var install = Global.installWindowsRegister();
                        updateMessage("Registro no windows.. " + (install ? " [ OK ] " : " [ FAILED ]"));
                        if (!install) {
                            fireError("Erro!", "Erro ao registrar serviço no windows.", new RuntimeException("Error on registry service."));
                        }
                    }
                    return null;
                }).thenAccept(_ -> {

                    Platform.runLater(() -> {
                        DaoUser daoUser = new DaoUser();
                        Optional<User> optional = daoUser.findWhere("logged = 1");
                        if (optional.isPresent()) {
                            Event.fireEvent(destiny.getScene(), new LoginEvent(LoginEvent.LOGIN_SUCCESS, optional.get()));
                        } else {
                            Event.fireEvent(destiny.getScene(), new LoginEvent(LoginEvent.LOGIN_FAILED, 0));
                        }
                    });
                })
                .exceptionally(e -> {
                            fireError("Error!", "Error on setting app.", (Exception) e);
                            throw new RuntimeException(e);
                        }
                );
        return null;
    }

    /**
     * Show an error dialog on the javafx UI thread. (In this case in LoaderView).
     *
     * @param title   The error title.
     * @param message The error message.
     * @param e       The exception.
     */
    private void fireError(String title, String message, Exception e) {
        Logger.getGlobal().severe(message + e.getMessage());
        Platform.runLater(() -> Event.fireEvent(destiny, new DialogEvent(DialogEvent.DIALOG_ERROR, title, message + "\n" + e)));
    }

    private void updateMessage(String msg) {
        Platform.runLater(() -> message.set(msg));
        System.out.println(msg);
    }

    private File getExecutable() {
        return new File(new File(System.getProperty("user.dir")), "JavaFx ToDo.exe");
    }

    public StringProperty messageProperty() {
        return message;
    }
}