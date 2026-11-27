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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class DetailsModelTest {

    @Test
    void duplicateWarningsAreCollapsed() {
        DetailsModel model = new DetailsModel(
                List.of(new Row("CPU", "x")),
                List.of("xrandr not found", "xrandr not found", "lshw not found"));

        assertEquals(List.of("xrandr not found", "lshw not found"), model.warnings());
    }

    @Test
    void nullsAreTreatedAsEmpty() {
        DetailsModel model = new DetailsModel(null, null);

        assertTrue(model.rows().isEmpty());
        assertTrue(model.warnings().isEmpty());
    }

    @Test
    void rowsAreImmutable() {
        DetailsModel model = new DetailsModel(List.of(new Row("a", "b")), List.of());

        assertEquals(1, model.rows().size());
        assertEquals("a", model.rows().get(0).key());
    }
}
