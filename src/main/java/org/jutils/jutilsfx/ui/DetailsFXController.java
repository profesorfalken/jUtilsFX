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

import java.util.List;
import java.util.function.Supplier;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * Controller for a read-only property table. It is reused by every panel whose
 * data is a flat list of key/value pairs (jHardware and jSensors).
 */
public class DetailsFXController {

    @FXML
    private Label titleLabel;
    @FXML
    private Label warningsLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private TableView<Row> detailsTable;
    @FXML
    private Button refreshButton;
    @FXML
    private ProgressIndicator progressIndicator;

    private Supplier<DetailsModel> supplier;

    @FXML
    private void initialize() {
        TableColumn<Row, String> keyColumn = new TableColumn<>("Property");
        keyColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().key()));

        TableColumn<Row, String> valueColumn = new TableColumn<>("Value");
        valueColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().value()));

        detailsTable.getColumns().setAll(List.of(keyColumn, valueColumn));
        detailsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        detailsTable.setPlaceholder(new Label("The library returned no properties"));

        refreshButton.disableProperty().bind(progressIndicator.visibleProperty());
    }

    /**
     * Sets the data source and loads it in the background.
     *
     * @param title    panel title
     * @param supplier blocking data supplier
     */
    public void setData(String title, Supplier<DetailsModel> supplier) {
        titleLabel.setText(title);
        this.supplier = supplier;
        refresh();
    }

    @FXML
    private void handleRefresh() {
        refresh();
    }

    private void refresh() {
        if (supplier == null) {
            return;
        }
        Async.run(progressIndicator, detailsTable, supplier, this::render,
                error -> Alerts.error(detailsTable, "Cannot load " + titleLabel.getText(), error));
    }

    private void render(DetailsModel model) {
        detailsTable.getItems().setAll(model.rows());

        boolean hasWarnings = !model.warnings().isEmpty();
        warningsLabel.setText(hasWarnings
                ? "\u26a0 " + String.join(System.lineSeparator(), model.warnings())
                : "");
        warningsLabel.setVisible(hasWarnings);
        warningsLabel.setManaged(hasWarnings);

        statusLabel.setText(model.rows().size() + " properties"
                + (hasWarnings ? " \u00b7 " + model.warnings().size() + " warning(s)" : "")
                + " \u00b7 updated " + Formats.timeNow());
    }
}
