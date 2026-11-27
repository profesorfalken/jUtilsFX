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

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.function.Supplier;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;

/**
 * Loads the generic details panel.
 */
public final class DetailsPanel {

    private static final String FXML = "/org/jutils/jutilsfx/ui/DetailsPanel.fxml";

    private DetailsPanel() {
    }

    /**
     * @param title panel title
     * @param data  blocking supplier of the rows to display
     * @return the loaded panel
     * @throws UncheckedIOException when the FXML cannot be loaded
     */
    public static Node load(String title, Supplier<DetailsModel> data) {
        URL resource = DetailsPanel.class.getResource(FXML);
        if (resource == null) {
            throw new IllegalStateException("Missing FXML resource " + FXML);
        }
        try {
            FXMLLoader loader = new FXMLLoader(resource);
            Node node = loader.load();
            loader.<DetailsFXController>getController().setData(title, data);
            return node;
        } catch (IOException cause) {
            throw new UncheckedIOException("Cannot load " + FXML, cause);
        }
    }
}
