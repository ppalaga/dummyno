/*
 * SPDX-FileCopyrightText: Copyright (c) 2025 jrebuild project contributors as indicated by the @author tags
 * SPDX-License-Identifier: Apache-2.0
 */
package org.l2x6.jrebuild.core.build.disco;

import eu.hansolo.jdktools.util.OutputFormat;
import java.util.Arrays;
import java.util.List;

import static eu.hansolo.jdktools.Constants.COLON;
import static eu.hansolo.jdktools.Constants.COMMA;
import static eu.hansolo.jdktools.Constants.COMMA_NEW_LINE;
import static eu.hansolo.jdktools.Constants.CURLY_BRACKET_CLOSE;
import static eu.hansolo.jdktools.Constants.CURLY_BRACKET_OPEN;
import static eu.hansolo.jdktools.Constants.INDENTED_QUOTES;
import static eu.hansolo.jdktools.Constants.NEW_LINE;
import static eu.hansolo.jdktools.Constants.QUOTES;

public enum PackageType {
    JDK("JDK", "jdk"),
    JRE("JRE", "jre"),
    NONE("-", ""),
    NOT_FOUND("", "");

    private final String uiString;
    private final String apiString;

    PackageType(final String uiString, final String apiString) {
        this.uiString = uiString;
        this.apiString = apiString;
    }

    @Override
    public String getUiString() {
        return uiString;
    }

    public String getApiString() {
        return apiString;
    }

    @Override
    public PackageType getDefault() {
        return PackageType.NONE;
    }

    @Override
    public PackageType getNotFound() {
        return PackageType.NOT_FOUND;
    }

    @Override
    public PackageType[] getAll() {
        return values();
    }

    @Override
    public String toString(final OutputFormat outputFormat) {
        StringBuilder msgBuilder = new StringBuilder();
        switch (outputFormat) {
        case FULL, REDUCED, REDUCED_ENRICHED ->
            msgBuilder.append(CURLY_BRACKET_OPEN).append(NEW_LINE)
                    .append(INDENTED_QUOTES).append("name").append(QUOTES).append(COLON).append(QUOTES).append(name())
                    .append(QUOTES).append(COMMA_NEW_LINE)
                    .append(INDENTED_QUOTES).append("ui_string").append(QUOTES).append(COLON).append(QUOTES).append(uiString)
                    .append(QUOTES).append(COMMA_NEW_LINE)
                    .append(INDENTED_QUOTES).append("api_string").append(QUOTES).append(COLON).append(QUOTES).append(apiString)
                    .append(QUOTES).append(NEW_LINE)
                    .append(CURLY_BRACKET_CLOSE);
        default ->
            msgBuilder.append(CURLY_BRACKET_OPEN)
                    .append(QUOTES).append("name").append(QUOTES).append(COLON).append(QUOTES).append(name()).append(QUOTES)
                    .append(COMMA)
                    .append(QUOTES).append("ui_string").append(QUOTES).append(COLON).append(QUOTES).append(uiString)
                    .append(QUOTES).append(COMMA)
                    .append(QUOTES).append("api_string").append(QUOTES).append(COLON).append(QUOTES).append(apiString)
                    .append(QUOTES)
                    .append(CURLY_BRACKET_CLOSE);
        }
        return msgBuilder.toString();
    }

    @Override
    public String toString() {
        return toString(OutputFormat.FULL_COMPRESSED);
    }

    /**
     * Returns PackageType parsed from a given text
     *
     * @param  text Name of the package type to parse usually the api_string of a package type e.g. 'jdk'
     * @return      PackageType parsed from a given text
     */
    public static PackageType fromText(final String text) {
        if (null == text) {
            return NOT_FOUND;
        }
        return switch (text) {
        case "-jdk", "JDK", "jdk", "jdk+fx", "JDK+FX" -> JDK;
        case "-jre", "JRE", "jre", "jre+fx", "JRE+FX" -> JRE;
        default -> NOT_FOUND;
        };
    }

    /**
     * Returns the values of the enum as list
     *
     * @return the values of the enum as list
     */
    public static List<PackageType> getAsList() {
        return Arrays.asList(values());
    }
}
