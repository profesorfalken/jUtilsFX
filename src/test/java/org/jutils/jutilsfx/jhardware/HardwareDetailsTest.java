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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import org.jutils.jhardware.model.Display;
import org.jutils.jhardware.model.DisplayInfo;
import org.jutils.jhardware.model.GraphicsCard;
import org.jutils.jhardware.model.GraphicsCardInfo;
import org.jutils.jhardware.model.NetworkInfo;
import org.jutils.jhardware.model.NetworkInterfaceInfo;
import org.jutils.jutilsfx.ui.DetailsModel;
import org.jutils.jutilsfx.ui.Row;

class HardwareDetailsTest {

    private static final String SEP = HardwareDetails.SEPARATOR;

    @Test
    void networkRowsArePrefixedWithTheInterfaceName() {
        NetworkInterfaceInfo ethernet = new NetworkInterfaceInfo();
        ethernet.setName("eth0");
        ethernet.setIpv4("10.0.0.2");
        ethernet.setMacAddress("aa:bb:cc:dd:ee:ff");

        NetworkInterfaceInfo wireless = new NetworkInterfaceInfo();
        wireless.setName("wlan0");
        wireless.setIpv4("192.168.1.5");

        NetworkInfo info = new NetworkInfo();
        info.setNetworkInterfaces(List.of(ethernet, wireless));

        DetailsModel model = HardwareDetails.network(info);

        assertEquals("10.0.0.2", value(model, "eth0" + SEP + "IPv4"));
        assertEquals("192.168.1.5", value(model, "wlan0" + SEP + "IPv4"));
        assertEquals("aa:bb:cc:dd:ee:ff", value(model, "eth0" + SEP + "MAC"));
        assertEquals(16, model.rows().size(), "eight properties per interface");
    }

    @Test
    void networkKeepsTheWarningsReportedByTheLibrary() {
        NetworkInfo info = new NetworkInfo();
        info.setNetworkInterfaces(List.of());
        info.setWarnings(List.of("ifconfig is not available", "ifconfig is not available"));

        DetailsModel model = HardwareDetails.network(info);

        assertEquals(List.of("ifconfig is not available"), model.warnings());
    }

    @Test
    void networkFallsBackToTheRawPayloadWhenThereAreNoInterfaces() {
        NetworkInfo info = new NetworkInfo();
        info.setNetworkInterfaces(List.of());
        info.setFullInfo(Map.of("raw-key", "raw-value"));

        DetailsModel model = HardwareDetails.network(info);

        assertEquals("raw-value", value(model, "raw-key"));
    }

    @Test
    void networkNamesBlankInterfaces() {
        NetworkInterfaceInfo unnamed = new NetworkInterfaceInfo();
        unnamed.setName("  ");

        NetworkInfo info = new NetworkInfo();
        info.setNetworkInterfaces(List.of(unnamed));

        DetailsModel model = HardwareDetails.network(info);

        assertEquals("\u2014", value(model, "Interface 1" + SEP + "IPv4"));
    }

    @Test
    void displaysJoinTheSupportedResolutions() {
        Display display = new Display();
        display.setName("eDP-1");
        display.setCurrentResolution("1920x1080");
        display.setRefreshRate("60");
        display.setSupportedResolutions(new String[] {"1920x1080", "1280x720"});

        DisplayInfo info = new DisplayInfo();
        info.setDisplayDevices(List.of(display));

        DetailsModel model = HardwareDetails.displays(info);

        assertEquals("1920x1080", value(model, "eDP-1" + SEP + "Current resolution"));
        assertEquals("1920x1080, 1280x720", value(model, "eDP-1" + SEP + "Supported resolutions"));
    }

    @Test
    void graphicsCardsKeepEveryField() {
        GraphicsCard card = new GraphicsCard();
        card.setName("GPU 0");
        card.setManufacturer("Vendor");
        card.setChipType("Chip");
        card.setTemperature("45");

        GraphicsCardInfo info = new GraphicsCardInfo();
        info.setGraphicsCards(List.of(card));

        DetailsModel model = HardwareDetails.graphicsCards(info);

        assertEquals("Vendor", value(model, "GPU 0" + SEP + "Manufacturer"));
        assertEquals("45", value(model, "GPU 0" + SEP + "Temperature"));
        assertTrue(model.rows().stream().anyMatch(row -> row.key().endsWith("Fan speed")));
    }

    @Test
    void everyHardwareTypeHasAUniqueLabel() {
        List<String> labels = java.util.Arrays.stream(HardwareType.values())
                .map(HardwareType::label)
                .toList();
        assertEquals(HardwareType.values().length, labels.stream().distinct().count());
    }

    private static String value(DetailsModel model, String key) {
        return model.rows().stream()
                .filter(row -> row.key().equals(key))
                .map(Row::value)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing row '" + key + "' in " + model.rows()));
    }
}
