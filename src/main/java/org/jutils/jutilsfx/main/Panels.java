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

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;

import org.jutils.jutilsfx.jhardware.HardwareDetails;
import org.jutils.jutilsfx.jsensors.SensorsDetails;
import org.jutils.jutilsfx.ui.DetailsPanel;

/**
 * Creates the panel for a navigation entry.
 */
public final class Panels {

    private static final String PROCESSES_FXML = "/org/jutils/jutilsfx/jprocesses/ProcessesPanel.fxml";
    private static final String SERVICES_FXML = "/org/jutils/jutilsfx/jservices/ServicesPanel.fxml";
    private static final String POWERSHELL_FXML = "/org/jutils/jutilsfx/jpowershell/PowerShellPanel.fxml";

    private Panels() {
    }

    /**
     * @param entry navigation entry
     * @return the panel that displays the entry
     * @throws UncheckedIOException when a FXML cannot be loaded
     */
    public static Node create(NavEntry entry) {
        if (entry instanceof NavEntry.HardwareLeaf hardware) {
            return DetailsPanel.load(hardware.title(), () -> HardwareDetails.of(hardware.type()));
        }
        if (entry instanceof NavEntry.ToolLeaf leaf) {
            return switch (leaf.tool()) {
                case PROCESSES -> load(PROCESSES_FXML);
                case SERVICES -> load(SERVICES_FXML);
                case SENSORS -> DetailsPanel.load(leaf.title(), SensorsDetails::load);
                case POWERSHELL -> load(POWERSHELL_FXML);
            };
        }
        throw new IllegalArgumentException("Entry has no panel: " + entry.title());
    }

    private static Node load(String path) {
        URL resource = Panels.class.getResource(path);
        if (resource == null) {
            throw new IllegalStateException("Missing FXML resource " + path);
        }
        try {
            return new FXMLLoader(resource).load();
        } catch (IOException cause) {
            throw new UncheckedIOException("Cannot load " + path, cause);
        }
    }
}
