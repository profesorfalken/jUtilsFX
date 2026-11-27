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
package org.jutils.jutilsfx.jhardware;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.jutils.jhardware.HardwareInfo;
import org.jutils.jhardware.model.ComponentInfo;
import org.jutils.jhardware.model.Display;
import org.jutils.jhardware.model.DisplayInfo;
import org.jutils.jhardware.model.GraphicsCard;
import org.jutils.jhardware.model.GraphicsCardInfo;
import org.jutils.jhardware.model.NetworkInfo;
import org.jutils.jhardware.model.NetworkInterfaceInfo;
import org.jutils.jutilsfx.ui.DetailsModel;
import org.jutils.jutilsfx.ui.Formats;
import org.jutils.jutilsfx.ui.Row;

/**
 * Turns a jHardware snapshot into the rows of the details panel.
 *
 * <p>Multi-instance components (network interfaces, displays and graphics
 * cards) are prefixed with the device name so the rows of two devices are
 * never mixed, and the warnings reported by jHardware are preserved instead of
 * being swallowed.</p>
 */
public final class HardwareDetails {

    static final String SEPARATOR = " \u00b7 ";

    private HardwareDetails() {
    }

    /**
     * @param type component to inspect
     * @return rows and warnings for that component
     */
    public static DetailsModel of(HardwareType type) {
        return switch (type) {
            case CPU -> fromComponent(HardwareInfo.getProcessorInfo());
            case MEMORY -> fromComponent(HardwareInfo.getMemoryInfo());
            case MOTHERBOARD -> fromComponent(HardwareInfo.getMotherboardInfo());
            case BIOS -> fromComponent(HardwareInfo.getBiosInfo());
            case OS -> fromComponent(HardwareInfo.getOSInfo());
            case NETWORK -> network(HardwareInfo.getNetworkInfo());
            case DISPLAY -> displays(HardwareInfo.getDisplayInfo());
            case GRAPHICS_CARD -> graphicsCards(HardwareInfo.getGraphicsCardInfo());
        };
    }

    static DetailsModel fromComponent(ComponentInfo component) {
        List<Row> rows = new ArrayList<>();
        addAll(rows, component.getFullInfo());
        return new DetailsModel(rows, component.getWarnings());
    }

    static DetailsModel network(NetworkInfo info) {
        List<Row> rows = new ArrayList<>();
        List<String> warnings = new ArrayList<>(info.getWarnings());
        List<NetworkInterfaceInfo> interfaces = info.getNetworkInterfaces();

        if (interfaces == null || interfaces.isEmpty()) {
            addAll(rows, info.getFullInfo());
        } else {
            int index = 0;
            for (NetworkInterfaceInfo nic : interfaces) {
                index++;
                String device = nameOr(nic.getName(), "Interface " + index);
                add(rows, device, "Type", nic.getType());
                add(rows, device, "IPv4", nic.getIpv4());
                add(rows, device, "IPv6", nic.getIpv6());
                add(rows, device, "MAC", nic.getMacAddress());
                add(rows, device, "Received packets", nic.getReceivedPackets());
                add(rows, device, "Received bytes", nic.getReceivedBytes());
                add(rows, device, "Transmitted packets", nic.getTransmittedPackets());
                add(rows, device, "Transmitted bytes", nic.getTransmittedBytes());
                warnings.addAll(nic.getWarnings());
            }
        }
        return new DetailsModel(rows, warnings);
    }

    static DetailsModel displays(DisplayInfo info) {
        List<Row> rows = new ArrayList<>();
        List<Display> displays = info.getDisplayDevices();

        if (displays == null || displays.isEmpty()) {
            addAll(rows, info.getFullInfo());
        } else {
            int index = 0;
            for (Display display : displays) {
                index++;
                String device = nameOr(display.getName(), "Display " + index);
                add(rows, device, "Current resolution", display.getCurrentResolution());
                add(rows, device, "Refresh rate", display.getRefreshRate());
                add(rows, device, "Supported resolutions", join(display.getSupportedResolutions()));
            }
        }
        return new DetailsModel(rows, info.getWarnings());
    }

    static DetailsModel graphicsCards(GraphicsCardInfo info) {
        List<Row> rows = new ArrayList<>();
        List<GraphicsCard> cards = info.getGraphicsCards();

        if (cards == null || cards.isEmpty()) {
            addAll(rows, info.getFullInfo());
        } else {
            int index = 0;
            for (GraphicsCard card : cards) {
                index++;
                String device = nameOr(card.getName(), "Graphics card " + index);
                add(rows, device, "Manufacturer", card.getManufacturer());
                add(rows, device, "Chip type", card.getChipType());
                add(rows, device, "DAC type", card.getDacType());
                add(rows, device, "Device type", card.getDeviceType());
                add(rows, device, "Temperature", card.getTemperature());
                add(rows, device, "Fan speed", card.getFanSpeed());
            }
        }
        return new DetailsModel(rows, info.getWarnings());
    }

    private static void addAll(List<Row> rows, Map<String, String> properties) {
        if (properties == null) {
            return;
        }
        properties.forEach((key, value) -> rows.add(new Row(key, Formats.orDash(value))));
    }

    private static void add(List<Row> rows, String device, String property, String value) {
        rows.add(new Row(device + SEPARATOR + property, Formats.orDash(value)));
    }

    private static String nameOr(String name, String fallback) {
        return name == null || name.isBlank() ? fallback : name;
    }

    private static String join(String[] values) {
        return values == null || values.length == 0 ? null : String.join(", ", values);
    }
}
