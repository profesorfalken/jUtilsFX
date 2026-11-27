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
package org.jutils.jutilsfx.jservices;

import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import com.profesorfalken.jservices.JServices;
import com.profesorfalken.jservices.model.JServicesResponse;
import com.profesorfalken.jservices.model.ServiceInfo;
import com.profesorfalken.jservices.model.ServiceStatus;

import org.jutils.jutilsfx.ui.Alerts;
import org.jutils.jutilsfx.ui.Async;
import org.jutils.jutilsfx.ui.Commands;
import org.jutils.jutilsfx.ui.Formats;

/**
 * jServices panel: list services, filter them and start/stop a service.
 *
 * <p>It only uses jServices. When the library cannot run on this machine, the
 * panel shows no rows and explains the cause in a controlled way: no fallback
 * data is displayed, no exception escapes and no stack trace is shown in a
 * dialog.</p>
 */
public class ServicesFXController {

    @FXML
    private TextField filterField;
    @FXML
    private TableView<ServiceInfo> servicesTable;
    @FXML
    private Button refreshButton;
    @FXML
    private Button startButton;
    @FXML
    private Button stopButton;
    @FXML
    private ProgressIndicator progressIndicator;
    @FXML
    private Label statusLabel;
    @FXML
    private Label errorLabel;

    private final ObservableList<ServiceInfo> services = FXCollections.observableArrayList();
    private FilteredList<ServiceInfo> filtered;
    private String lastUpdate = Formats.timeNow();

    @FXML
    private void initialize() {
        servicesTable.getColumns().setAll(nameColumn(), statusColumn());
        servicesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        servicesTable.setPlaceholder(new Label("jServices returned no services"));

        filtered = new FilteredList<>(services, service -> true);
        SortedList<ServiceInfo> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(servicesTable.comparatorProperty());
        servicesTable.setItems(sorted);

        filterField.textProperty().addListener((observable, oldText, newText) -> {
            filtered.setPredicate(filterFor(newText));
            updateStatus();
        });

        BooleanBinding nothingSelected = Bindings.isNull(
                servicesTable.getSelectionModel().selectedItemProperty());
        startButton.disableProperty().bind(nothingSelected.or(progressIndicator.visibleProperty()));
        stopButton.disableProperty().bind(nothingSelected.or(progressIndicator.visibleProperty()));
        refreshButton.disableProperty().bind(progressIndicator.visibleProperty());

        refresh();
    }

    private TableColumn<ServiceInfo, String> nameColumn() {
        TableColumn<ServiceInfo, String> column = new TableColumn<>("Name");
        column.setPrefWidth(420);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                Formats.orDash(cell.getValue().getName())));
        return column;
    }

    private TableColumn<ServiceInfo, String> statusColumn() {
        TableColumn<ServiceInfo, String> column = new TableColumn<>("Status");
        column.setPrefWidth(140);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                statusOf(cell.getValue()).toString()));
        column.setCellFactory(tableColumn -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll(List.of("status-running", "status-stopped", "status-unknown"));
                if (empty || item == null) {
                    setText(null);
                    return;
                }
                setText(item);
                switch (item) {
                    case "RUNNING" -> getStyleClass().add("status-running");
                    case "STOPPED" -> getStyleClass().add("status-stopped");
                    default -> getStyleClass().add("status-unknown");
                }
            }
        });
        return column;
    }

    private static ServiceStatus statusOf(ServiceInfo service) {
        return service.getStatus() == null ? ServiceStatus.UNKNOWN : service.getStatus();
    }

    @FXML
    private void handleRefresh() {
        refresh();
    }

    @FXML
    private void handleStart() {
        changeService(true);
    }

    @FXML
    private void handleStop() {
        changeService(false);
    }

    private void changeService(boolean start) {
        ServiceInfo service = servicesTable.getSelectionModel().getSelectedItem();
        if (service == null || service.getName() == null) {
            return;
        }
        String name = service.getName();
        String action = start ? "start" : "stop";
        if (!Alerts.confirm(servicesTable, Character.toUpperCase(action.charAt(0)) + action.substring(1) + " service?",
                "Run '" + action + "' on service '" + name + "'?")) {
            return;
        }

        Async.run(progressIndicator, servicesTable,
                () -> start ? JServices.start(name) : JServices.stop(name),
                response -> onChangeFinished(response, name, start),
                error -> Alerts.error(servicesTable, "Cannot " + action + " the service", error));
    }

    private void onChangeFinished(JServicesResponse response, String name, boolean start) {
        String action = start ? "started" : "stopped";
        if (response != null && response.isSuccess()) {
            refresh();
            return;
        }
        Alerts.warning(servicesTable, "The service could not be " + action,
                response == null
                        ? "jServices returned no response for '" + name + "'."
                        : Formats.orDash(response.getMessage()));
    }

    private void refresh() {
        if (!Commands.isWindows() && !Commands.exists("service")) {
            // jServices would fail with an obscure NullPointerException and log
            // its stack trace. The cause is known, so report it directly and
            // leave the table empty.
            showError("jServices 1.0 requires the 'service' command, "
                            + "which is not available on this system.",
                    "jServices is not available on this system");
            return;
        }

        hideError();
        Async.run(progressIndicator, servicesTable, JServices::listAll,
                this::showServices,
                error -> showError("Cannot retrieve the service list: " + describe(error),
                        "Could not retrieve the service list"));
    }

    private void showServices(List<ServiceInfo> list) {
        hideError();
        servicesTable.setPlaceholder(new Label("jServices returned no services"));
        services.setAll(list == null ? List.of() : list);
        lastUpdate = Formats.timeNow();
        updateStatus();
    }

    /**
     * Clears the table and shows the reason below the toolbar. No dialog and no
     * stack trace: the panel stays usable and the failure is explicit.
     */
    private void showError(String message, String placeholder) {
        services.clear();
        servicesTable.setPlaceholder(new Label(placeholder));
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
        statusLabel.setText("No results \u00b7 " + Formats.timeNow());
    }

    private void hideError() {
        errorLabel.setText("");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    private static String describe(Throwable error) {
        String message = error.getMessage();
        return message == null || message.isBlank() ? error.getClass().getSimpleName() : message;
    }

    private void updateStatus() {
        int total = services.size();
        int shown = filtered == null ? total : filtered.size();
        String count = shown == total
                ? total + " services"
                : shown + " of " + total + " services";
        statusLabel.setText(count + " \u00b7 updated " + lastUpdate);
    }

    private Predicate<ServiceInfo> filterFor(String text) {
        if (text == null || text.isBlank()) {
            return service -> true;
        }
        String needle = text.trim().toLowerCase(Locale.ROOT);
        return service -> contains(service.getName(), needle)
                || contains(statusOf(service).toString(), needle);
    }

    private static boolean contains(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }
}
