/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.jutils.jutilsfx.main;

import java.net.URL;
import java.util.Arrays;
import java.util.Objects;

import com.profesorfalken.jsensors.JSensors;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import org.jutils.jutilsfx.cli.SmokeRunner;
import org.jutils.jutilsfx.ui.Async;

/**
 * jUtilsFX entry point.
 *
 * <p>Without arguments it opens the desktop application. With {@code --smoke}
 * it runs the headless smoke test of every library and exits with a status
 * code, which makes it usable from a CI pipeline.</p>
 *
 * @author Javier Garcia Alonso
 */
public class JUtilsFX extends Application {

    private static final String USAGE = """
            jUtilsFX - inspect the jUtils libraries

              (no arguments)   open the JavaFX application
              --smoke          run the headless smoke test (exit code 1 on failure)
              --help           show this help

            From Maven:
              mvn javafx:run                    open the application
              mvn -q compile exec:exec@smoke    run the smoke test
            """;

    @Override
    public void start(Stage stage) throws Exception {
        URL view = Objects.requireNonNull(getClass().getResource("/org/jutils/jutilsfx/main/JUtilsFX.fxml"),
                "JUtilsFX.fxml not found");
        Parent root = FXMLLoader.load(view);

        Scene scene = new Scene(root, 1120, 700);
        URL stylesheet = getClass().getResource("/org/jutils/jutilsfx/app.css");
        if (stylesheet != null) {
            scene.getStylesheets().add(stylesheet.toExternalForm());
        }

        stage.setTitle("jUtilsFX \u2014 jUtils inspection toolkit");
        stage.setMinWidth(860);
        stage.setMinHeight(540);
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        Async.shutdown();
        try {
            // On Windows jSensors keeps a PowerShell session open that would
            // otherwise prevent the JVM from terminating.
            JSensors.get.close();
        } catch (RuntimeException | LinkageError ignored) {
            // Shutting down must never fail because of an optional library.
        }
    }

    /**
     * @param args command line arguments
     */
    public static void main(String[] args) {
        if (Arrays.asList(args).contains("--smoke")) {
            System.exit(SmokeRunner.run());
        }
        if (Arrays.asList(args).contains("--help") || Arrays.asList(args).contains("-h")) {
            System.out.print(USAGE);
            return;
        }
        launch(args);
    }
}
