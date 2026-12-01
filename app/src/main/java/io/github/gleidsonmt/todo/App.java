package io.github.gleidsonmt.todo;

import io.github.gleidsonmt.glad.HotTools;
import io.github.gleidsonmt.glad.Launch;
import io.github.gleidsonmt.glad.base.Root;
import io.github.gleidsonmt.glad.tail.ClassConverter;
import io.github.gleidsonmt.glad.theme.Css;
import io.github.gleidsonmt.glad.theme.Font;
import io.github.gleidsonmt.glad.theme.ThemeProvider;
import io.github.gleidsonmt.todo.bd.sqlite.SQLiteConnection;
import io.github.gleidsonmt.todo.global.Global;
import io.github.gleidsonmt.todo.logger.LogFormatter;
import io.github.gleidsonmt.todo.utils.Assets;
import io.github.gleidsonmt.todo.utils.I18n;
import io.github.gleidsonmt.todo.view.MainView;
import io.github.gleidsonmt.todo.view.login.LoginView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.List;
import java.util.Locale;
import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.prefs.Preferences;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Description:
 *
 * @author Gleidson Neves da Silveira | <a href="mailto:gleidisonmt@gmail.com">gleidisonmt@gmail.com</a> <br>
 * Created On: Feb 22, 2026
 */
public class App extends Application {

    // Chaves para identificar os valores no registro/arquivo
    private static final String WIDTH_KEY = "window_width";
    private static final String HEIGHT_KEY = "window_height";

    // Valores padrão caso seja a primeira vez que o app abre
    private static final double DEFAULT_WIDTH = 1200;
    private static final double DEFAULT_HEIGHT = 728;

    private LoaderView loaderView;

    @Override
    public void init() throws Exception {
        ConsoleHandler handler = new ConsoleHandler();
        LogFormatter formatter = new LogFormatter();

        Logger.getGlobal().addHandler(handler);
        Logger.getGlobal().setUseParentHandlers(false);

        handler.setFormatter(formatter);

        Global.hostServices = getHostServices();

        if (Launcher.mode == Launch.MODE.DEBUG) {
            Logger.getGlobal().setLevel(Level.ALL);
            handler.setLevel(Level.ALL);
        }

        loaderView = new LoaderView(Launch.mode);

    }

    @Override
    public void stop() {
        SQLiteConnection.INSTANCE.close();
        Global.removeWindowsRegister();
        Logger.getGlobal().info("Application is closed...");
        System.exit(0);
    }

    @Override
    public void start(Stage stage) throws Exception {
        Platform.setImplicitExit(false); // mudar para falso quando nao estiver em modo desenvolviemnto
        I18n.setLocale(Locale.of("pt", "BR"));
//        I18n.setLocale(Locale.of("en"));
        Preferences prefs = Preferences.userNodeForPackage(App.class);
        double width = prefs.getDouble(WIDTH_KEY, DEFAULT_WIDTH);
        double height = prefs.getDouble(HEIGHT_KEY, DEFAULT_HEIGHT);

        Root root = new Root(loaderView);

        root.contentProperty().addListener(new ChangeListener<Node>() {
            @Override
            public void changed(ObservableValue<? extends Node> observable, Node oldValue, Node newValue) {
                if (newValue instanceof MainView mainView) {
                    mainView.setRight(null);
                }
            }
        });

        Scene scene = new MainScene(root, width, height);

        ThemeProvider.install(scene, Css.ALL, Font.INSTAGRAM, Font.POPPINS);

        scene.getStylesheets().add(Assets.getCss("app.css"));
        scene.getStylesheets().add(Assets.getCss("tailwind.css"));

        stage.getIcons().setAll(Assets.getImage("logo_128.png"));

        stage.setOnCloseRequest(_ -> {
            prefs.putDouble(WIDTH_KEY, stage.getWidth());
            prefs.putDouble(HEIGHT_KEY, stage.getHeight());
            prefs.putBoolean("MAXIMIZED", stage.isMaximized());
        });

        stage.setMaximized(prefs.getBoolean("MAXIMIZED", false));
        stage.setFullScreen(false);

        stage.setMinWidth(400);
        stage.setMinHeight(600);

//        stage.setMaxWidth(1200);
//        stage.setMaxHeight(600);

        stage.setScene(scene);
        stage.setTitle("JavaFx ToDo");

        List<String> args = getParameters().getRaw();
//        System.out.println(" = " + System.getProperty("java.io.tmpdir"));

        System.out.println("last " + Launcher.mode);

        if (args.contains("--background")) {
            // Não faz nada, o app fica rodando só no tray
            System.out.println("Iniciado em segundo plano...");
            System.out.println("System.getProperty(\"APP\") = " + System.getProperty("APP"));
        } else {
            stage.show(); // Abre a janela se o usuário clicou no ícone
        }
        HotTools.init(scene, Launcher.mode);
    }
}