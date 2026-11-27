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

import org.jutils.jutilsfx.jhardware.HardwareType;

/**
 * Entry of the navigation tree. Groups only expand/collapse; leaves open a
 * panel. Using typed entries removes the old fragile mapping from the label of
 * a hyperlink to a hardware type.
 */
public sealed interface NavEntry
        permits NavEntry.Group, NavEntry.HardwareLeaf, NavEntry.ToolLeaf {

    /** @return the text shown in the navigation tree */
    String title();

    /**
     * A non-selectable entry that groups other entries.
     *
     * @param title group label
     */
    record Group(String title) implements NavEntry {
    }

    /**
     * One jHardware component type.
     *
     * @param type component to display
     */
    record HardwareLeaf(HardwareType type) implements NavEntry {
        @Override
        public String title() {
            return type.label();
        }
    }

    /**
     * One single-panel library.
     *
     * @param tool library to display
     */
    record ToolLeaf(Tool tool) implements NavEntry {
        @Override
        public String title() {
            return tool.label();
        }
    }
}
