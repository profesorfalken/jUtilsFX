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
package org.jutils.jutilsfx.ui;

import java.io.PrintWriter;
import java.io.StringWriter;

import com.profesorfalken.jpowershell.PowerShellNotAvailableException;

import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;
import javafx.stage.Window;

import org.jutils.jhardware.UnsupportedOperatingSystemException;

/**
 * Application dialogs. Failures are always reported to the user: a library
 * exception must never leave an empty panel without explanation.
 */
public final class Alerts {

    private Alerts() {
    }

    /**
     * Shows an error dialog with the stack trace in the expandable area.
     *
     * @param owner  node used to position the dialog; may be {@code null}
     * @param header short description of the failed operation
     * @param error  failure thrown by the library
     */
    public static void error(Node owner, String header, Throwable error) {
        error(owner, header, error, null);
    }

    /**
     * Shows an error dialog with an environment hint.
     *
     * @param owner     node used to position the dialog; may be {@code null}
     * @param header    short description of the failed operation
     * @param error     failure thrown by the library
     * @param extraHint advice shown instead of the built-in hint; may be {@code null}
     */
    public static void error(Node owner, String header, Throwable error, String extraHint) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("jUtilsFX");
        alert.setHeaderText(header);
        alert.setContentText(describe(error, extraHint));

        TextArea trace = new TextArea(stackTrace(error));
        trace.setEditable(false);
        trace.setWrapText(false);
        trace.setPrefRowCount(14);
        trace.setPrefColumnCount(80);
        alert.getDialogPane().setExpandableContent(trace);
        alert.setResizable(true);

        show(alert, owner);
    }

    /**
     * Shows a warning without a stack trace.
     *
     * @param owner   node used to position the dialog; may be {@code null}
     * @param header  short description
     * @param content details
     */
    public static void warning(Node owner, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("jUtilsFX");
        alert.setHeaderText(header);
        alert.setContentText(content);
        show(alert, owner);
    }

    /**
     * Asks the user to confirm an operation.
     *
     * @param owner   node used to position the dialog; may be {@code null}
     * @param header  question
     * @param content detail of the action to perform
     * @return {@code true} when the user accepts
     */
    public static boolean confirm(Node owner, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("jUtilsFX");
        alert.setHeaderText(header);
        alert.setContentText(content);
        ButtonType cancel = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(ButtonType.OK, cancel);
        show(alert, owner);
        return alert.getResult() == ButtonType.OK;
    }

    private static void show(Alert alert, Node owner) {
        Window window = owner == null || owner.getScene() == null ? null : owner.getScene().getWindow();
        if (window != null) {
            alert.initOwner(window);
        }
        alert.showAndWait();
    }

    private static String describe(Throwable error, String extraHint) {
        StringBuilder text = new StringBuilder();
        text.append(message(error));
        String hint = extraHint != null ? extraHint : hint(error);
        if (hint != null) {
            text.append(System.lineSeparator()).append(System.lineSeparator()).append(hint);
        }
        return text.toString();
    }

    private static String message(Throwable error) {
        String message = error.getMessage();
        return message == null || message.isBlank()
                ? error.getClass().getSimpleName()
                : message;
    }

    private static String hint(Throwable error) {
        if (error instanceof UnsupportedOperatingSystemException) {
            return "jHardware supports Linux and Windows only.";
        }
        if (error instanceof PowerShellNotAvailableException) {
            return "PowerShell was not found. Install PowerShell (pwsh) and make sure it is in the PATH.";
        }
        return null;
    }

    private static String stackTrace(Throwable error) {
        StringWriter writer = new StringWriter();
        error.printStackTrace(new PrintWriter(writer));
        return writer.toString();
    }
}
