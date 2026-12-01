

package io.github.gleidsonmt.todo.view.login;

import io.github.gleidsonmt.glad.base.Root;
import io.github.gleidsonmt.glad.controls.icon.Icon;
import io.github.gleidsonmt.todo.utils.I18n;
import io.github.gleidsonmt.todo.view.login.signup.SignupView;
import javafx.geometry.Insets;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;

import java.util.logging.Logger;

/**
 * Description:
 *
 * @author Gleidson Neves da Silveira | <a href="mailto:gleidisonmt@gmail.com">gleidisonmt@gmail.com</a> <br> <br>
 * Created On: Feb 24, 2026
 * <p>
 * Version History: Initial version
 */
public class LoginView extends StackPane {

    private final Header header;
    private final Footer footer;
    private final LoginForm form;

    public LoginView() {
        this(true);
    }

    public LoginView(boolean needsFooter) {

        var body = new GridPane();
        body.getStyleClass().addAll("w-600 max-w-600 max-h-550 h-550".split("\\s+"));

        getChildren().add(body);
        body.setPadding(new Insets(20));
        this.header = new Header(Icon.VPN_KEY_FILLED, I18n.get("login.title"), I18n.get("login.subtitle"));
        body.getChildren().add(this.header);

        footer = new Footer( I18n.get("login.title"), needsFooter);
        footer.setLinkText(I18n.get("login.footer.linkText"));
        footer.setInfoText(I18n.get("login.footer.infoText"));

        body.getChildren().add(this.footer);

        form = createForm();

        footer.setLinkAction(_ -> {
            var homeLayout =  (HomeLayout) getScene().lookup("#home-layout");
//            if (homeLayout == null) {
//                Root rt = (Root) getScene().getRoot();
//                var homeLayout = new HomeLayout(null);
//                homeLayout.setLeft(new SignupView());
//                rt.setContent(homeLayout);
//            } else {
                homeLayout.setLeft(new SignupView());
//            }
        });

        body.getChildren().add(form);
        GridPane.setMargin(form, new Insets(10));
        //
        GridPane.setRowIndex(this.header, 0);
        GridPane.setRowIndex(form, 1);
        GridPane.setRowIndex(this.footer, 2);
        GridPane.setMargin(footer, new Insets(10));
        //
        GridPane.setHgrow(header, Priority.ALWAYS);
    }

    private LoginForm createForm() {
        LoginForm form = new LoginForm();
        footer.setButtonAction(_ -> {
            if (form.validate()) form.persist();
        });
        return form;
    }

}
