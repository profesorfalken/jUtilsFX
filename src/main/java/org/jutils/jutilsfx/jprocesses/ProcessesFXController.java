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
package org.jutils.jutilsfx.jprocesses;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import org.jutils.jprocesses.JProcesses;
import org.jutils.jprocesses.model.JProcessesResponse;
import org.jutils.jprocesses.model.ProcessInfo;
import org.jutils.jutilsfx.ui.Alerts;
import org.jutils.jutilsfx.ui.Async;
import org.jutils.jutilsfx.ui.Formats;

/**
 * jProcesses panel: process list, filter, metadata and process termination.
 */
public class ProcessesFXController {

    @FXML
    private TextField filterField;
    @FXML
    private TableView<ProcessInfo> processesTable;
    @FXML
    private Button refreshButton;
    @FXML
    private Button detailsButton;
    @FXML
    private Button killButton;
    @FXML
    private ProgressIndicator progressIndicator;
    @FXML
    private Label statusLabel;

    private final ObservableList<ProcessInfo> processes = FXCollections.observableArrayList();
    private FilteredList<ProcessInfo> filtered;
    private String lastUpdate = Formats.timeNow();

    @FXML
    private void initialize() {
        for (ProcessColumn definition : ProcessColumn.values()) {
            processesTable.getColumns().add(definition.newColumn());
        }
        processesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        processesTable.setPlaceholder(new Label("jProcesses returned no processes"));

        filtered = new FilteredList<>(processes, process -> true);
        SortedList<ProcessInfo> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(processesTable.comparatorProperty());
        processesTable.setItems(sorted);

        filterField.textProperty().addListener((observable, oldText, newText) -> {
            filtered.setPredicate(filterFor(newText));
            updateStatus();
        });

        BooleanBinding nothingSelected = Bindings.isNull(
                processesTable.getSelectionModel().selectedItemProperty());
        detailsButton.disableProperty().bind(nothingSelected);
        killButton.disableProperty().bind(nothingSelected.or(progressIndicator.visibleProperty()));
        refreshButton.disableProperty().bind(progressIndicator.visibleProperty());

        processesTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                showSelectedDetails();
            }
        });

        refresh();
    }

    @FXML
    private void handleRefresh() {
        refresh();
    }

    @FXML
    private void handleDetails() {
        showSelectedDetails();
    }

    @FXML
    private void handleKill() {
        ProcessInfo process = processesTable.getSelectionModel().getSelectedItem();
        if (process == null) {
            return;
        }
        Integer pid = numericPid(process);
        if (pid == null) {
            Alerts.warning(processesTable, "The selected process has no valid PID",
                    "jProcesses returned '" + Formats.orDash(process.getPid()) + "' as PID.");
            return;
        }
        if (!Alerts.confirm(processesTable, "Kill process?",
                "Send a kill signal to " + Formats.orDash(process.getName())
                        + " (PID " + pid + ")?")) {
            return;
        }

        Async.run(progressIndicator, processesTable, () -> JProcesses.killProcess(pid),
                response -> onKilled(response, process),
                error -> Alerts.error(processesTable, "Cannot kill the process", error));
    }

    private void onKilled(JProcessesResponse response, ProcessInfo process) {
        if (response != null && response.isSuccess()) {
            refresh();
            return;
        }
        Alerts.warning(processesTable, "The process could not be killed",
                response == null
                        ? "jProcesses returned no response for " + Formats.orDash(process.getName()) + "."
                        : Formats.orDash(response.getMessage()));
    }

    private void refresh() {
        Async.run(progressIndicator, processesTable, JProcesses::getProcessList,
                list -> {
                    processes.setAll(list == null ? List.of() : list);
                    lastUpdate = Formats.timeNow();
                    updateStatus();
                },
                error -> {
                    statusLabel.setText("Cannot retrieve the process list \u00b7 " + Formats.timeNow());
                    Alerts.error(processesTable, "Cannot retrieve the process list", error);
                });
    }

    private void updateStatus() {
        int total = processes.size();
        int shown = filtered == null ? total : filtered.size();
        String count = shown == total
                ? total + " processes"
                : shown + " of " + total + " processes";
        statusLabel.setText(count + " \u00b7 updated " + lastUpdate);
    }

    private void showSelectedDetails() {
        ProcessInfo process = processesTable.getSelectionModel().getSelectedItem();
        if (process == null) {
            return;
        }

        StringBuilder content = new StringBuilder()
                .append("PID:          ").append(Formats.orDash(process.getPid())).append('\n')
                .append("Name:         ").append(Formats.orDash(process.getName())).append('\n')
                .append("User:         ").append(Formats.orDash(process.getUser())).append('\n')
                .append("CPU usage:    ").append(Formats.orDash(process.getCpuUsage())).append('\n')
                .append("Physical mem: ").append(Formats.orDash(process.getPhysicalMemory())).append('\n')
                .append("Virtual mem:  ").append(Formats.orDash(process.getVirtualMemory())).append('\n')
                .append("Start time:   ").append(Formats.orDash(process.getStartTime())).append('\n')
                .append("CPU time:     ").append(Formats.orDash(process.getTime())).append('\n')
                .append("Priority:     ").append(Formats.orDash(process.getPriority())).append('\n')
                .append("Command:      ").append(Formats.orDash(process.getCommand()));

        Map<String, String> extraData = process.getExtraData();
        if (extraData != null && !extraData.isEmpty()) {
            content.append('\n').append('\n').append("Platform specific data:");
            extraData.forEach((key, value) -> content.append('\n')
                    .append("  ").append(key).append(": ").append(Formats.orDash(value)));
        }

        TextArea details = new TextArea(content.toString());
        details.setEditable(false);
        details.setWrapText(false);
        details.setPrefColumnCount(70);
        details.setPrefRowCount(14);
        details.getStyleClass().add("output");

        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle("jUtilsFX");
        dialog.setHeaderText(Formats.orDash(process.getName()) + " (PID " + Formats.orDash(process.getPid()) + ")");
        dialog.getDialogPane().setContent(details);
        dialog.setResizable(true);
        if (processesTable.getScene() != null) {
            dialog.initOwner(processesTable.getScene().getWindow());
        }
        dialog.showAndWait();
    }

    private static Integer numericPid(ProcessInfo process) {
        String raw = process.getPid();
        if (raw == null) {
            return null;
        }
        try {
            return Integer.valueOf(raw.trim());
        } catch (NumberFormatException notANumber) {
            return null;
        }
    }

    private Predicate<ProcessInfo> filterFor(String text) {
        if (text == null || text.isBlank()) {
            return process -> true;
        }
        String needle = text.trim().toLowerCase(Locale.ROOT);
        return process -> contains(process.getPid(), needle)
                || contains(process.getName(), needle)
                || contains(process.getUser(), needle);
    }

    private static boolean contains(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }
}
