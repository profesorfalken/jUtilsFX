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
package org.jutils.jutilsfx.jsensors;

import java.util.ArrayList;
import java.util.List;

import com.profesorfalken.jsensors.JSensors;
import com.profesorfalken.jsensors.model.components.Component;
import com.profesorfalken.jsensors.model.components.Components;
import com.profesorfalken.jsensors.model.sensors.Fan;
import com.profesorfalken.jsensors.model.sensors.Load;
import com.profesorfalken.jsensors.model.sensors.Sensors;
import com.profesorfalken.jsensors.model.sensors.Temperature;

import org.jutils.jutilsfx.ui.DetailsModel;
import org.jutils.jutilsfx.ui.Formats;
import org.jutils.jutilsfx.ui.Row;

/**
 * Reads the jSensors components and flattens every sensor into a row whose key
 * identifies the component it belongs to.
 */
public final class SensorsDetails {

    static final String SEPARATOR = " \u00b7 ";

    private SensorsDetails() {
    }

    /**
     * @return every sensor reading reported by the library
     */
    public static DetailsModel load() {
        Components components = JSensors.get.components();
        List<Row> rows = new ArrayList<>();

        addComponents(rows, "CPU", components.cpus);
        addComponents(rows, "GPU", components.gpus);
        addComponents(rows, "Disk", components.disks);
        addComponents(rows, "Motherboard", components.mobos);
        addComponents(rows, "Other", components.others);

        return new DetailsModel(rows, List.of());
    }

    private static void addComponents(List<Row> rows, String kind, List<? extends Component> components) {
        if (components == null) {
            return;
        }
        int index = 0;
        for (Component component : components) {
            index++;
            String name = component.name == null || component.name.isBlank()
                    ? kind + " " + index
                    : component.name;
            addSensors(rows, name, component.sensors);
        }
    }

    private static void addSensors(List<Row> rows, String component, Sensors sensors) {
        if (sensors == null) {
            return;
        }
        for (Temperature temperature : safe(sensors.temperatures)) {
            rows.add(new Row(component + SEPARATOR + "temperature" + SEPARATOR + name(temperature.name),
                    Formats.number(temperature.value)));
        }
        for (Fan fan : safe(sensors.fans)) {
            rows.add(new Row(component + SEPARATOR + "fan" + SEPARATOR + name(fan.name),
                    Formats.number(fan.value)));
        }
        for (Load load : safe(sensors.loads)) {
            rows.add(new Row(component + SEPARATOR + "load" + SEPARATOR + name(load.name),
                    Formats.number(load.value)));
        }
    }

    private static <T> List<T> safe(List<T> values) {
        return values == null ? List.of() : values;
    }

    private static String name(String sensorName) {
        return sensorName == null || sensorName.isBlank() ? "unnamed" : sensorName;
    }
}
