/*
 * Copyright (c) 2023 Oracle and/or its affiliates. All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v. 2.0, which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the
 * Eclipse Public License v. 2.0 are satisfied: GNU General Public License,
 * version 2 with the GNU Classpath Exception, which is available at
 * https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 */

package org.glassfish.json.tests;

import junit.framework.TestCase;

import javax.json.Json;
import javax.json.JsonException;
import javax.json.stream.JsonParser;
import java.io.StringReader;

/**
 * Deeply nested documents must be rejected before the parser overflows the call stack.
 */
public class JsonNestingTest extends TestCase {

    public void testArrayNestingRejected() {
        assertRejected(500, JsonParser.Event.START_ARRAY);
    }

    public void testArrayNestingAccepted() {
        parse(createDeepNestedDoc(499), JsonParser.Event.START_ARRAY);
    }

    public void testObjectNestingRejected() {
        assertRejected(500, JsonParser.Event.START_OBJECT);
    }

    public void testObjectNestingAccepted() {
        parse(createDeepNestedDoc(499), JsonParser.Event.START_OBJECT);
    }

    private static void assertRejected(int depth, JsonParser.Event event) {
        try {
            parse(createDeepNestedDoc(depth), event);
            fail("Expected deeply nested input to be rejected");
        } catch (JsonException expected) {
            // depth limit
        }
    }

    private static void parse(String json, JsonParser.Event consume) {
        try (JsonParser parser = Json.createParser(new StringReader(json))) {
            while (parser.hasNext()) {
                JsonParser.Event event = parser.next();
                if (event == consume && event == JsonParser.Event.START_ARRAY) {
                    parser.getArray();
                } else if (event == consume && event == JsonParser.Event.START_OBJECT) {
                    parser.getObject();
                }
            }
        }
    }

    private static String createDeepNestedDoc(final int depth) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < depth; i++) {
            sb.append("{ \"a\": [");
        }
        sb.append(" \"val\" ");
        for (int i = 0; i < depth; i++) {
            sb.append("]}");
        }
        sb.append("]");
        return sb.toString();
    }
}
