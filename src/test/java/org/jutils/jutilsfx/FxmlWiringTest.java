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
package org.jutils.jutilsfx;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * Checks that every FXML file is wired to a real controller: the controller
 * class exists, has a public no-arg constructor, and every {@code fx:id} and
 * {@code onAction} used in the layout exists in the controller.
 *
 * <p>This covers the wiring without starting the JavaFX toolkit, so it runs in
 * a headless CI build.</p>
 */
class FxmlWiringTest {

    private static final Path RESOURCES = Path.of("src/main/resources");

    @Test
    void everyLayoutIsWiredToItsController() throws Exception {
        List<Path> files;
        try (Stream<Path> walk = Files.walk(RESOURCES)) {
            files = walk.filter(path -> path.toString().endsWith(".fxml")).sorted().toList();
        }
        assertFalse(files.isEmpty(), "No FXML files found under " + RESOURCES.toAbsolutePath());

        for (Path file : files) {
            assertWired(file);
        }
    }

    private void assertWired(Path file) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        Document document = factory.newDocumentBuilder().parse(file.toFile());

        Element root = document.getDocumentElement();
        String controllerName = root.getAttribute("fx:controller");
        assertFalse(controllerName.isBlank(), file + ": missing fx:controller");

        Class<?> controller = Class.forName(controllerName);
        assertTrue(Modifier.isPublic(controller.getModifiers()), controllerName + " must be public");
        assertNotNull(publicNoArgConstructor(controller),
                controllerName + " needs a public no-arg constructor");

        NodeList elements = document.getElementsByTagName("*");
        for (int index = 0; index < elements.getLength(); index++) {
            Element element = (Element) elements.item(index);

            String id = element.getAttribute("fx:id");
            if (!id.isBlank()) {
                assertTrue(hasField(controller, id),
                        file.getFileName() + ": no field '" + id + "' in " + controllerName);
            }

            String action = element.getAttribute("onAction");
            if (!action.isBlank()) {
                // FXML writes handlers as "#methodName"
                String method = action.startsWith("#") ? action.substring(1) : action;
                assertTrue(hasMethod(controller, method),
                        file.getFileName() + ": no method '" + method + "()' in " + controllerName);
            }
        }
    }

    private static Constructor<?> publicNoArgConstructor(Class<?> type) {
        try {
            return type.getConstructor();
        } catch (NoSuchMethodException notFound) {
            return null;
        }
    }

    private static boolean hasField(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                return field != null;
            } catch (NoSuchFieldException notFound) {
                // keep looking in the superclass
            }
        }
        return false;
    }

    private static boolean hasMethod(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (method.getName().equals(name)) {
                    return true;
                }
            }
        }
        return false;
    }
}
