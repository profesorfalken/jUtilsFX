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
import java.util.ResourceBundle;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.StackPane;

import org.jutils.jutilsfx.jhardware.HardwareType;
import org.jutils.jutilsfx.ui.Alerts;

/**
 * Main window controller: builds the navigation tree and swaps the right-hand
 * panel.
 */
public class JUtilsFXController implements Initializable {

    @FXML
    private TreeView<NavEntry> navigationTree;
    @FXML
    private StackPane contentPane;
    @FXML
    private Label environmentLabel;

    private TreeItem<NavEntry> lastSelected;
    private NavEntry currentEntry;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        environmentLabel.setText(environment());

        navigationTree.setRoot(buildNavigation());
        navigationTree.setShowRoot(false);
        navigationTree.setCellFactory(tree -> new NavCell());
        navigationTree.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> onSelected(newValue));

        TreeItem<NavEntry> first = firstLeaf(navigationTree.getRoot());
        if (first != null) {
            navigationTree.getSelectionModel().select(first);
        }
    }

    private TreeItem<NavEntry> buildNavigation() {
        TreeItem<NavEntry> root = new TreeItem<>(new NavEntry.Group("jUtils"));

        TreeItem<NavEntry> hardware = new TreeItem<>(new NavEntry.Group("jHardware"));
        for (HardwareType type : HardwareType.values()) {
            hardware.getChildren().add(new TreeItem<>(new NavEntry.HardwareLeaf(type)));
        }
        hardware.setExpanded(true);
        root.getChildren().add(hardware);

        for (Tool tool : Tool.values()) {
            root.getChildren().add(new TreeItem<>(new NavEntry.ToolLeaf(tool)));
        }
        return root;
    }

    private TreeItem<NavEntry> firstLeaf(TreeItem<NavEntry> item) {
        if (!(item.getValue() instanceof NavEntry.Group)) {
            return item;
        }
        for (TreeItem<NavEntry> child : item.getChildren()) {
            TreeItem<NavEntry> leaf = firstLeaf(child);
            if (leaf != null) {
                return leaf;
            }
        }
        return null;
    }

    private void onSelected(TreeItem<NavEntry> item) {
        if (item == null || item.getValue() == null) {
            return;
        }
        if (item.getValue() instanceof NavEntry.Group) {
            // Groups only expand/collapse: keep showing the current panel.
            item.setExpanded(!item.isExpanded());
            if (lastSelected != null && !lastSelected.getValue().equals(item.getValue())) {
                navigationTree.getSelectionModel().select(lastSelected);
            }
            return;
        }
        lastSelected = item;
        show(item.getValue());
    }

    private void show(NavEntry entry) {
        if (entry.equals(currentEntry)) {
            return;
        }
        try {
            contentPane.getChildren().setAll(Panels.create(entry));
            currentEntry = entry;
        } catch (RuntimeException error) {
            Alerts.error(contentPane, "Cannot open " + entry.title(), error);
        }
    }

    private String environment() {
        return System.getProperty("os.name") + " " + System.getProperty("os.version")
                + " \u00b7 " + System.getProperty("os.arch")
                + " \u00b7 Java " + System.getProperty("java.version");
    }

    /** Renders group entries in bold and leaves as regular links. */
    private static final class NavCell extends TreeCell<NavEntry> {

        @Override
        protected void updateItem(NavEntry item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setText(null);
                setGraphic(null);
                setStyle("");
                return;
            }
            setText(item.title());
            setStyle(item instanceof NavEntry.Group
                    ? "-fx-font-weight: bold; -fx-opacity: 0.85;"
                    : "");
            setGraphic(null);
        }
    }
}
