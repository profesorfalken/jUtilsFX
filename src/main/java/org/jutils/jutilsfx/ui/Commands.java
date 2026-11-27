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

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Detects the external commands that the jUtils libraries rely on, so the
 * application can explain an environment problem instead of showing a bare
 * stack trace.
 */
public final class Commands {

    private Commands() {
    }

    /**
     * @param command command name without extension, for example {@code service}
     * @return {@code true} when the command is an executable found in the PATH
     */
    public static boolean exists(String command) {
        String path = System.getenv("PATH");
        if (path == null || path.isBlank()) {
            return false;
        }
        for (String directory : path.split(File.pathSeparator)) {
            if (directory.isBlank()) {
                continue;
            }
            if (Files.isExecutable(Path.of(directory, command))) {
                return true;
            }
            if (isWindows() && Files.isExecutable(Path.of(directory, command + ".exe"))) {
                return true;
            }
        }
        return false;
    }

    /** @return {@code true} when the application runs on Windows */
    public static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    }
}
