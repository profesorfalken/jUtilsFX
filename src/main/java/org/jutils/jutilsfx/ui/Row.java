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

/**
 * One property shown in the details table.
 *
 * @param key   property label; for multi-instance data it is prefixed with the
 *              device it belongs to (for example {@code eth0 · IPv4})
 * @param value property value
 */
public record Row(String key, String value) {
}
