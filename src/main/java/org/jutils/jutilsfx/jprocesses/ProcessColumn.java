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
package org.jutils.jutilsfx.jprocesses;

import java.util.Comparator;
import java.util.function.Function;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.TableColumn;

import org.jutils.jprocesses.model.ProcessInfo;
import org.jutils.jutilsfx.ui.Formats;

/**
 * Columns of the process table.
 *
 * <p>Keeping the title and the extractor together makes the mapping explicit
 * and testable: the previous implementation had the "Process" column bound to
 * the process time and the "Process Time" column bound to the name.</p>
 */
public enum ProcessColumn {

    PID("PID", 70, ProcessInfo::getPid),
    PROCESS("Process", 220, ProcessInfo::getName),
    USER("User", 130, ProcessInfo::getUser),
    CPU("CPU %", 75, ProcessInfo::getCpuUsage),
    MEMORY("Memory", 105, ProcessInfo::getPhysicalMemory),
    STARTED("Started", 150, ProcessInfo::getStartTime),
    TIME("Time", 100, ProcessInfo::getTime);

    private final String title;
    private final double width;
    private final Function<ProcessInfo, String> extractor;

    ProcessColumn(String title, double width, Function<ProcessInfo, String> extractor) {
        this.title = title;
        this.width = width;
        this.extractor = extractor;
    }

    /** @return the column header */
    public String title() {
        return title;
    }

    /**
     * @param process process to read
     * @return the value shown in this column for the given process
     */
    public String value(ProcessInfo process) {
        return Formats.orDash(extractor.apply(process));
    }

    /**
     * Builds the JavaFX column, with numeric ordering for the PID.
     *
     * @return a configured table column
     */
    public TableColumn<ProcessInfo, String> newColumn() {
        TableColumn<ProcessInfo, String> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value(cell.getValue())));
        if (this == PID) {
            column.setComparator(Comparator.comparingInt(ProcessColumn::parsePid));
        }
        return column;
    }

    /**
     * @param pid PID as returned by jProcesses
     * @return the numeric PID, or {@link Integer#MAX_VALUE} when it is not a number
     */
    static int parsePid(String pid) {
        if (pid == null) {
            return Integer.MAX_VALUE;
        }
        try {
            return Integer.parseInt(pid.trim());
        } catch (NumberFormatException notANumber) {
            return Integer.MAX_VALUE;
        }
    }
}
