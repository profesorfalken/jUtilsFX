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

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;

import javafx.concurrent.Task;
import javafx.scene.Node;
import javafx.scene.control.ProgressIndicator;

/**
 * Runs blocking library calls outside the JavaFX application thread.
 *
 * <p>Every jUtils library call that may spawn a process (WMI, {@code ps},
 * {@code dmidecode}, {@code systemctl}, PowerShell...) is executed on a daemon
 * worker so the user interface never freezes. Callbacks are invoked on the
 * JavaFX application thread.</p>
 */
public final class Async {

    private static final ExecutorService EXECUTOR = Executors.newCachedThreadPool(runnable -> {
        Thread thread = new Thread(runnable, "jutilsfx-worker");
        thread.setDaemon(true);
        return thread;
    });

    private Async() {
    }

    /**
     * Starts {@code work} on a background thread.
     *
     * @param progress    indicator shown while the work runs; may be {@code null}
     * @param busyNode    node disabled while the work runs; may be {@code null}
     * @param work        blocking operation
     * @param onSuccess   called on the JavaFX thread with the result
     * @param onFailure   called on the JavaFX thread with the thrown error
     */
    public static <T> void run(ProgressIndicator progress, Node busyNode, Supplier<T> work,
            Consumer<T> onSuccess, Consumer<Throwable> onFailure) {

        Task<T> task = new Task<>() {
            @Override
            protected T call() {
                return work.get();
            }
        };

        Runnable cleanup = () -> {
            if (progress != null) {
                progress.setVisible(false);
            }
            if (busyNode != null) {
                busyNode.setDisable(false);
            }
        };

        task.setOnSucceeded(event -> {
            cleanup.run();
            onSuccess.accept(task.getValue());
        });
        task.setOnFailed(event -> {
            cleanup.run();
            Throwable error = task.getException();
            onFailure.accept(error == null ? new IllegalStateException("Unknown error") : error);
        });

        if (progress != null) {
            progress.setVisible(true);
        }
        if (busyNode != null) {
            busyNode.setDisable(true);
        }
        EXECUTOR.submit(task);
    }

    /** Stops the worker pool. Called when the application shuts down. */
    public static void shutdown() {
        EXECUTOR.shutdownNow();
    }
}
