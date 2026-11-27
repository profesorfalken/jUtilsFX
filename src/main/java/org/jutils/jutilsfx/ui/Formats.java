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

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Small formatting helpers shared by the panels.
 */
public final class Formats {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final String DASH = "\u2014";

    private Formats() {
    }

    /**
     * @param value raw value returned by a library
     * @return the value, or an em dash when it is {@code null}/blank
     */
    public static String orDash(String value) {
        return value == null || value.isBlank() ? DASH : value;
    }

    /**
     * @param value sensor measurement
     * @return the value with one decimal, or an em dash when {@code null}
     */
    public static String number(Double value) {
        return value == null ? DASH : String.format(java.util.Locale.ROOT, "%.1f", value);
    }

    /** @return the current local time as {@code HH:mm:ss} */
    public static String timeNow() {
        return LocalTime.now().format(TIME);
    }
}
