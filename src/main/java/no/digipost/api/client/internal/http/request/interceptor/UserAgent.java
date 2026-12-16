/*
 * Copyright (C) Posten Bring AS
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package no.digipost.api.client.internal.http.request.interceptor;

import java.io.InputStream;
import java.util.Properties;
import java.util.regex.Pattern;

/**
 * The value of the {@code User-Agent} header sent by the client, on the form
 * {@code <groupId>:<artifactId>:<version>[:<application name>]:Java<java version>}, e.g.
 * {@code no.digipost:digipost-api-client-java:19.0.0:my-application:Java25.0.1}.
 */
public final class UserAgent {

    private static final String DIGIPOST_USER_AGENT_FALLBACK = "Digipost API Client";
    private static final Pattern VALID_APPLICATION_NAME = Pattern.compile("[\\x21-\\x7E&&[^:]]+");

    private static final String CLIENT_IDENTIFIER;

    /** The user agent of this client, without any application name. */
    public static final String DIGIPOST_USER_AGENT;

    static {
        String clientIdentifier;
        try (InputStream in = UserAgent.class.getResourceAsStream("/user-agent.properties")) {
            Properties properties = new Properties();
            properties.load(in);
            clientIdentifier = properties.getProperty("user-agent", DIGIPOST_USER_AGENT_FALLBACK);
        } catch (Exception e) {
            clientIdentifier = DIGIPOST_USER_AGENT_FALLBACK;
        }
        CLIENT_IDENTIFIER = clientIdentifier;
        DIGIPOST_USER_AGENT = forApplication(null);
    }
    
    public static String forApplication(String applicationName) {
        StringBuilder userAgent = new StringBuilder(CLIENT_IDENTIFIER);
        if (applicationName != null) {
            if (!VALID_APPLICATION_NAME.matcher(applicationName).matches()) {
                throw new IllegalArgumentException("Invalid application name '" + applicationName +
                        "'. It must be non-empty and contain only printable ASCII characters, except ':'.");
            }
            userAgent.append(':').append(applicationName);
        }
        return userAgent.append(":Java").append(System.getProperty("java.version")).toString();
    }

    private UserAgent() {}
}
