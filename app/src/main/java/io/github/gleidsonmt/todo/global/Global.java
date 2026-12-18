

package io.github.gleidsonmt.todo.global;

import io.github.gleidsonmt.glad.Launch;
import io.github.gleidsonmt.glad.base.Root;
import io.github.gleidsonmt.todo.Launcher;
import io.github.gleidsonmt.todo.model.DTO;
import javafx.application.HostServices;
import javafx.event.Event;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Window;
import org.jetbrains.annotations.ApiStatus;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Objects;
import java.util.prefs.Preferences;

/**
 * Description:
 *
 * @author Gleidson Neves da Silveira | <a href="mailto:gleidisonmt@gmail.com">gleidisonmt@gmail.com</a> <br>
 * Created On: Mar 17, 2026
 * <p>
 * Version History: Initial version
 */
public class Global {

    private static Preferences preferences;

    public static HostServices hostServices;

    public static void openLink(String link) {
        hostServices.showDocument(link);
    }

    public static Preferences getPreferences() {
        if (preferences == null) {
            preferences = Preferences.userNodeForPackage(Global.class);
        }
        return preferences;
    }

    @Deprecated(forRemoval = true)
    public static boolean isRunningOnExecutable() {
        String processName = ProcessHandle.current().info().command().orElse("");
        return processName.endsWith(".exe") && !processName.contains("java.exe");
    }

    private static String getPath() {
        return new File(new File(System.getProperty("user.dir")), "JavaFxToDo.exe").toString();
    }

    private static String getDevPath() {
        System.out.println("System.getProperty(\"user.dir\") = " + System.getProperty("user.dir"));
        return System.getProperty("user.dir") + "\\build\\jpackage\\JavaFxToDo\\JavaFxToDo.exe";
    }

    private static boolean installOrRemoveWindowsRegister(boolean add) {
        String regCommand = "reg " + (add ? "add" : "delete") + " \"HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Run\" /v \"JavaFxToDo\" /t REG_SZ /d \"\\\""
                            + (Launcher.mode.equals(Launch.MODE.DEV) ? getDevPath() : getPath()) + "\\\" background\" /f";

        try {
            ProcessBuilder pb = new ProcessBuilder("cmd", "/c", regCommand);
            Process pro = pb.start();
            pro.waitFor();
            return true;
        } catch (IOException e) {
            return false;
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean installWindowsRegister() {
        return installOrRemoveWindowsRegister(true);
    }

    public static boolean removeWindowsRegister() {
        return installOrRemoveWindowsRegister(false);
    }

    public static void fireEvent(Node node, Event event) {
        Root root = null;
        if (node != null) {
            Scene scene = node.getScene();
            if (scene != null && scene.getRoot() instanceof Root sceneRoot) {
                root = sceneRoot;
            }
        }

        if (root == null) {
            root = Window.getWindows().stream()
                    .filter(Window::isShowing)
                    .map(Window::getScene)
                    .filter(Objects::nonNull)
                    .map(Scene::getRoot)
                    .filter(Root.class::isInstance)
                    .map(Root.class::cast)
                    .findFirst()
                    .orElse(null);
        }

        if (root != null && root.getContent() != null) {
            root.getContent().fireEvent(event);
        }
    }



}
