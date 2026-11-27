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

import java.util.LinkedHashSet;
import java.util.List;

/**
 * Data shown by a details panel: the rows plus the non-fatal warnings reported
 * by the library.
 *
 * @param rows     properties to display
 * @param warnings non-fatal problems found while collecting the data
 */
public record DetailsModel(List<Row> rows, List<String> warnings) {

    public DetailsModel {
        rows = rows == null ? List.of() : List.copyOf(rows);
        warnings = warnings == null || warnings.isEmpty()
                ? List.of()
                : List.copyOf(new LinkedHashSet<>(warnings));
    }
}
