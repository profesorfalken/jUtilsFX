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
package org.jutils.jutilsfx.cli;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.profesorfalken.jpowershell.PowerShellNotAvailableException;
import com.profesorfalken.jpowershell.PowerShellResponse;
import com.profesorfalken.jservices.JServices;

import org.jutils.jhardware.UnsupportedOperatingSystemException;
import org.jutils.jprocesses.JProcesses;
import org.jutils.jutilsfx.jhardware.HardwareDetails;
import org.jutils.jutilsfx.jhardware.HardwareType;
import org.jutils.jutilsfx.jpowershell.PowerShellSession;
import org.jutils.jutilsfx.jsensors.SensorsDetails;
import org.jutils.jutilsfx.ui.Commands;
import org.jutils.jutilsfx.ui.DetailsModel;

/**
 * Headless smoke test of every library used by the application.
 *
 * <p>It does not start JavaFX, so it can run in a CI pipeline. The exit code is
 * {@code 0} when every check passed or was skipped for environment reasons, and
 * {@code 1} when any check failed.</p>
 */
public final class SmokeRunner {

    private SmokeRunner() {
    }

    public static void main(String[] args) {
        System.exit(run());
    }

    /**
     * Runs every check and prints a report.
     *
     * @return the process exit code
     */
    public static int run() {
        System.out.println("jUtilsFX smoke test");
        System.out.println("OS:   " + System.getProperty("os.name") + " "
                + System.getProperty("os.version") + " (" + System.getProperty("os.arch") + ")");
        System.out.println("Java: " + System.getProperty("java.version"));
        System.out.println();

        List<Result> results = new ArrayList<>();
        for (HardwareType type : HardwareType.values()) {
            results.add(check("jHardware " + type.label(), () -> {
                DetailsModel model = HardwareDetails.of(type);
                return model.rows().size() + " rows, " + model.warnings().size() + " warning(s)";
            }));
        }
        results.add(check("jProcesses", () -> JProcesses.getProcessList().size() + " processes"));
        results.add(check("jServices", () -> {
            if (!Commands.isWindows() && !Commands.exists("service")) {
                throw new EnvironmentProblem(
                        "jServices 1.0 runs 'service --status-all'; this system does not provide it");
            }
            return JServices.listAll().size() + " services";
        }));
        results.add(check("jSensors", () -> SensorsDetails.load().rows().size() + " sensor readings"));
        results.add(check("jPowerShell", () -> {
            try (var session = PowerShellSession.open()) {
                PowerShellResponse response = session.executeCommand("Write-Output 'jUtilsFX'");
                if (response == null) {
                    throw new IllegalStateException("jPowerShell returned no response");
                }
                if (response.isError()) {
                    throw new IllegalStateException("Command failed: " + response.getCommandOutput());
                }
                return "output: " + response.getCommandOutput().trim();
            }
        }));

        int ok = 0;
        int skipped = 0;
        int failed = 0;
        for (Result result : results) {
            System.out.printf("%-11s %-28s %s (%d ms)%n",
                    "[" + result.status() + "]", result.name(), result.detail(), result.millis());
            switch (result.status()) {
                case OK -> ok++;
                case SKIPPED -> skipped++;
                case FAILED -> failed++;
            }
        }

        System.out.println();
        System.out.printf("Summary: %d ok, %d skipped, %d failed%n", ok, skipped, failed);
        System.out.flush();
        return failed == 0 ? 0 : 1;
    }

    private static Result check(String name, Supplier<String> check) {
        long start = System.nanoTime();
        try {
            String detail = check.get();
            return new Result(name, Status.OK, detail, millisSince(start));
        } catch (Throwable error) {
            Status status = isEnvironmentProblem(error) ? Status.SKIPPED : Status.FAILED;
            String detail = (status == Status.SKIPPED ? "environment: " : "") + describe(error);
            return new Result(name, status, detail, millisSince(start));
        }
    }

    /**
     * Distinguishes "this machine cannot provide the data" from a real library
     * failure.
     */
    private static boolean isEnvironmentProblem(Throwable error) {
        return error instanceof EnvironmentProblem
                || error instanceof UnsupportedOperatingSystemException
                || error instanceof PowerShellNotAvailableException
                || error instanceof UnsupportedOperationException
                || error instanceof UnsatisfiedLinkError;
    }

    private static String describe(Throwable error) {
        if (error instanceof EnvironmentProblem) {
            return error.getMessage();
        }
        String message = error.getMessage();
        return error.getClass().getSimpleName()
                + (message == null || message.isBlank() ? "" : ": " + message.replace('\n', ' '));
    }

    private static long millisSince(long start) {
        return (System.nanoTime() - start) / 1_000_000L;
    }

    private enum Status {
        OK, SKIPPED, FAILED
    }

    /** A check that cannot run on this machine, not a library failure. */
    private static final class EnvironmentProblem extends RuntimeException {

        private static final long serialVersionUID = 1L;

        EnvironmentProblem(String message) {
            super(message);
        }
    }

    private record Result(String name, Status status, String detail, long millis) {
    }
}
