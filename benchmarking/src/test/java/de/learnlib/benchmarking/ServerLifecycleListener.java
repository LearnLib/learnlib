/* Copyright (C) 2013-2026 TU Dortmund University
 * This file is part of LearnLib <https://learnlib.de>.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package de.learnlib.benchmarking;

import io.avaje.http.client.HttpClient;
import io.avaje.jex.Jex.Server;
import org.kohsuke.MetaInfServices;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestNGListener;

@MetaInfServices(ITestNGListener.class)
public class ServerLifecycleListener implements ISuiteListener {

    private static Server server;

    private static HttpClient client;

    @Override
    public void onStart(ISuite suite) {
        server = Main.buildJex().port(0).start();
        client = HttpClient.builder().baseUrl("http://localhost:" + server.port()).build();
    }

    @Override
    public void onFinish(ISuite suite) {
        if (server != null) {
            server.shutdown();
        }
    }

    public static <T> T provide(Class<T> clazz) {
        return client.create(clazz);
    }

    public static HttpClient getClient() {
        return client;
    }
}
