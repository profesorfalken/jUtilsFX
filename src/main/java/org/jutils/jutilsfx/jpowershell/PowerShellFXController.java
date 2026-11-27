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
package org.jutils.jutilsfx.jpowershell;

import java.util.List;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextArea;

import com.profesorfalken.jpowershell.PowerShellResponse;

import org.jutils.jutilsfx.ui.Alerts;
import org.jutils.jutilsfx.ui.Async;
import org.jutils.jutilsfx.ui.Formats;

/**
 * jPowerShell panel: runs a command and shows its output.
 *
 * <p>A new session is opened for every command and closed afterwards, so the
 * panel never leaks a PowerShell process. The library reports availability
 * problems as {@code PowerShellNotAvailableException}, which is shown to the
 * user instead of being swallowed.</p>
 */
public class PowerShellFXController {

    private static final int HISTORY_LIMIT = 25;
    private static final List<String> EXAMPLES = List.of(
            "Get-Process | Sort-Object CPU -Descending | Select-Object -First 15",
            "Get-Service | Where-Object Status -eq 'Running' | Select-Object -First 15",
            "$PSVersionTable",
            "Get-CimInstance Win32_Processor | Format-List *");

    @FXML
    private ComboBox<String> commandBox;
    @FXML
    private Button runButton;
    @FXML
    private Button clearButton;
    @FXML
    private TextArea outputArea;
    @FXML
    private ProgressIndicator progressIndicator;
    @FXML
    private Label statusLabel;

    @FXML
    private void initialize() {
        commandBox.getItems().setAll(EXAMPLES);
        commandBox.setValue(EXAMPLES.get(0));
        runButton.disableProperty().bind(progressIndicator.visibleProperty());
        statusLabel.setText("Ready");
    }

    @FXML
    private void handleRun() {
        String command = commandBox.getValue();
        if (command == null || command.isBlank()) {
            statusLabel.setText("Type a command first");
            return;
        }
        statusLabel.setText("Running\u2026");

        Async.run(progressIndicator, outputArea, () -> execute(command),
                result -> showResult(command, result),
                error -> {
                    outputArea.clear();
                    statusLabel.setText("Failed \u00b7 " + Formats.timeNow());
                    Alerts.error(outputArea, "Cannot execute the PowerShell command", error);
                });
    }

    @FXML
    private void handleClear() {
        outputArea.clear();
        statusLabel.setText("Ready");
    }

    private void showResult(String command, CommandResult result) {
        outputArea.setText(result.output().isBlank() ? "(no output)" : result.output());
        outputArea.positionCaret(0);

        if (result.timeout()) {
            statusLabel.setText("Timed out \u00b7 " + Formats.timeNow());
        } else if (result.error()) {
            statusLabel.setText("The command reported an error \u00b7 " + Formats.timeNow());
        } else {
            statusLabel.setText("Completed \u00b7 " + Formats.timeNow());
        }
        remember(command);
    }

    private void remember(String command) {
        commandBox.getItems().remove(command);
        commandBox.getItems().add(0, command);
        while (commandBox.getItems().size() > HISTORY_LIMIT) {
            commandBox.getItems().remove(commandBox.getItems().size() - 1);
        }
        commandBox.setValue(command);
    }

    private static CommandResult execute(String command) {
        try (var session = PowerShellSession.open()) {
            PowerShellResponse response = session.executeCommand(command);
            if (response == null) {
                throw new IllegalStateException("jPowerShell returned no response");
            }
            String output = response.getCommandOutput();
            return new CommandResult(output == null ? "" : output, response.isError(), response.isTimeout());
        }
    }

    private record CommandResult(String output, boolean error, boolean timeout) {
    }
}
