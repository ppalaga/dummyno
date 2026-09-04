/*
 * SPDX-FileCopyrightText: Copyright (c) 2025 jrebuild project contributors as indicated by the @author tags
 * SPDX-License-Identifier: Apache-2.0
 */
package org.l2x6.jrebuild.cli;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import picocli.CommandLine;

@CommandLine.Command(name = "version")
public class VersionCommand implements Runnable {

    @ConfigProperty(name = "jrebuild.git.sha1")
    String jrebuildGitSha1;
    @ConfigProperty(name = "jrebuild.version")
    String jrebuildVersion;

    public VersionCommand() {
    }

    @Override
    public void run() {
        System.out.println("jrebuild version: " + jrebuildVersion + "@" + jrebuildGitSha1);
    }

}
