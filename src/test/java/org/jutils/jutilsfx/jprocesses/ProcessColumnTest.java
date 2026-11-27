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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

import org.jutils.jprocesses.model.ProcessInfo;

class ProcessColumnTest {

    @Test
    void processColumnShowsTheProcessName() {
        ProcessInfo process = sample();

        assertEquals("java", ProcessColumn.PROCESS.value(process));
    }

    @Test
    void timeColumnShowsTheCpuTime() {
        ProcessInfo process = sample();

        assertEquals("00:01:02", ProcessColumn.TIME.value(process));
        assertNotEquals(ProcessColumn.PROCESS.value(process), ProcessColumn.TIME.value(process),
                "Process and Time columns must not show the same field");
    }

    @Test
    void everyColumnReadsItsOwnField() {
        ProcessInfo process = sample();

        assertEquals("4242", ProcessColumn.PID.value(process));
        assertEquals("javier", ProcessColumn.USER.value(process));
        assertEquals("1.5", ProcessColumn.CPU.value(process));
        assertEquals("120 MB", ProcessColumn.MEMORY.value(process));
        assertEquals("10:00", ProcessColumn.STARTED.value(process));
    }

    @Test
    void missingValuesAreShownAsADash() {
        assertEquals("\u2014", ProcessColumn.USER.value(new ProcessInfo()));
    }

    @Test
    void everyColumnHasATitle() {
        assertTrue(Arrays.stream(ProcessColumn.values())
                .allMatch(column -> column.title() != null && !column.title().isBlank()));
        assertEquals(ProcessColumn.values().length,
                Arrays.stream(ProcessColumn.values()).map(ProcessColumn::title).distinct().count());
    }

    @Test
    void pidsAreParsedAndInvalidValuesSortLast() {
        assertEquals(4242, ProcessColumn.parsePid(" 4242 "));
        assertEquals(Integer.MAX_VALUE, ProcessColumn.parsePid("not-a-pid"));
        assertEquals(Integer.MAX_VALUE, ProcessColumn.parsePid(null));
    }

    private ProcessInfo sample() {
        ProcessInfo process = new ProcessInfo();
        process.setPid("4242");
        process.setName("java");
        process.setUser("javier");
        process.setCpuUsage("1.5");
        process.setPhysicalMemory("120 MB");
        process.setStartTime("10:00");
        process.setTime("00:01:02");
        return process;
    }
}
