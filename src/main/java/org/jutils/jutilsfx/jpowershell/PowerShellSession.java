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
package org.jutils.jutilsfx.jpowershell;

import com.profesorfalken.jpowershell.PowerShell;
import com.profesorfalken.jpowershell.PowerShellNotAvailableException;

/**
 * Opens a jPowerShell session.
 *
 * <p>jPowerShell 3.3.0 uses the legacy {@code powershell} binary name outside
 * Windows, but PowerShell 7 installs itself as {@code pwsh}. When the default
 * executable is not found, this helper retries with {@code pwsh}, which is the
 * name that Linux and macOS users actually have.</p>
 */
public final class PowerShellSession {

    private static final String POWERSHELL_7 = "pwsh";

    private PowerShellSession() {
    }

    /**
     * @return an open session
     * @throws PowerShellNotAvailableException when neither the default
     *                                         executable nor {@code pwsh} works
     */
    public static PowerShell open() {
        try {
            return PowerShell.openSession();
        } catch (PowerShellNotAvailableException defaultFailure) {
            try {
                return PowerShell.openSession(POWERSHELL_7);
            } catch (PowerShellNotAvailableException fallbackFailure) {
                defaultFailure.addSuppressed(fallbackFailure);
                throw defaultFailure;
            }
        }
    }
}
