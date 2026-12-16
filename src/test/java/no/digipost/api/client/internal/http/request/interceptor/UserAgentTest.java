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

import org.junit.jupiter.api.Test;

import static no.digipost.api.client.internal.http.request.interceptor.UserAgent.DIGIPOST_USER_AGENT;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.endsWith;
import static org.hamcrest.CoreMatchers.startsWith;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class UserAgentTest {

    private static final String JAVA = ":Java" + System.getProperty("java.version");

    @Test
    public void should_return_correct_user_agent() {
        assertThat(DIGIPOST_USER_AGENT, startsWith("no.digipost:digipost-api-client-java:"));
        assertThat(DIGIPOST_USER_AGENT, endsWith(JAVA));
    }

    @Test
    public void includes_application_name_before_java_version() {
        String userAgent = UserAgent.forApplication("offentlig-adapter");
        assertThat(userAgent, startsWith("no.digipost:digipost-api-client-java:"));
        assertThat(userAgent, containsString(":offentlig-adapter" + JAVA));
    }

    @Test
    public void rejects_invalid_application_names() {
        for (String invalid : new String[] { "", " ", "a:b", "a b", "a\r\nX-Evil: 1" }) {
            assertThrows(IllegalArgumentException.class, () -> UserAgent.forApplication(invalid));
        }
    }

}
