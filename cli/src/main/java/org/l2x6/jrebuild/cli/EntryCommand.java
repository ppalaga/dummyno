/*
 * SPDX-FileCopyrightText: Copyright (c) 2025 jrebuild project contributors as indicated by the @author tags
 * SPDX-License-Identifier: Apache-2.0
 */
package org.l2x6.jrebuild.cli;

import io.quarkus.picocli.runtime.annotations.TopCommand;
import picocli.CommandLine;

@TopCommand
@CommandLine.Command(
        name = "jrebuild",
        mixinStandardHelpOptions = true,
        subcommands = { AnalyzeCommand.class, FindPncBuildsCommand.class, GuessCommand.class, RebuildCommand.class,
                VersionCommand.class })
public class EntryCommand {
}
