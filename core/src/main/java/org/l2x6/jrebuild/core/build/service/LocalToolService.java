/*
 * SPDX-FileCopyrightText: Copyright (c) 2025 jrebuild project contributors as indicated by the @author tags
 * SPDX-License-Identifier: Apache-2.0
 */
package org.l2x6.jrebuild.core.build.service;

import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.cliassured.maven.InstalledMaven;
import org.cliassured.maven.Maven;
import org.cliassured.sdkman.InstalledCandidate;
import org.cliassured.sdkman.Sdk;
import org.cliassured.sdkman.SdkmanSpec;
import org.l2x6.jrebuild.api.os.Arch;
import org.l2x6.jrebuild.api.os.Os;
import org.l2x6.jrebuild.api.os.Packager;
import org.l2x6.jrebuild.api.os.Tool;
import org.l2x6.jrebuild.api.os.Tool.InstalledTool;

public class LocalToolService {
    private final Map<String, Packager> installedPackagers = new ConcurrentHashMap<>();
    private final Path cacheDir;

    public LocalToolService(Path cacheDir) {
        super();
        this.cacheDir = cacheDir;
    }

    public Uni<InstalledTool> install(Tool tool) {
        String packagerName = tool.packagerName();

        final Packager packager = installedPackagers.computeIfAbsent(packagerName, k -> {
            switch (k) {
            case FoojayPackager.NAME: {
                return new FoojayPackager(cacheDir.resolve("foojay"));
            }
            case Sdkman.NAME: {
                SdkmanSpec defaultSdkMan = org.cliassured.sdkman.Sdkman.given();
                // Reuse ~/.sdkman if available to speedup local tests
                return new Sdkman(defaultSdkMan.isInstalled() ? defaultSdkMan.home() : cacheDir.resolve("sdkman"));
            }
            case CliAssuredPackager.NAME: {
                return new CliAssuredPackager();
            }
            default:
                throw new IllegalArgumentException("Unexpected packager: " + k);
            }
        });
        return packager.install(tool).memoize().indefinitely();
    }

    public static class CliAssuredPackager implements Packager {

        private static final String NAME = "cli-assured";

        @Override
        public String name() {
            return NAME;
        }

        @Override
        public Uni<InstalledTool> install(Tool tool) {
            switch (tool.name()) {
            case "maven": {
                return Uni.createFrom().item(() -> {
                    InstalledMaven installedMaven = Maven.version(tool.version()).installIfNeeded();
                    final Path binDir = installedMaven.home().resolve("bin");
                    String toolHomevarName = tool.name().toUpperCase(Locale.ROOT) + "_HOME";
                    return new InstalledTool(tool, List.of(binDir.toString()), toolHomevarName,
                            installedMaven.home().toString());
                })
                        .runSubscriptionOn(Infrastructure.getDefaultWorkerPool());

            }
            default:
                throw new IllegalArgumentException("Unexpected tool name for cli-assured packager: " + tool.name());
            }
        }

        public static Tool maven(String version) {
            return new Tool(NAME, "maven", version);
        }

    }

    public static class Sdkman implements Packager {

        public static final String NAME = "sdkman";
        private final Sdk sdk;

        public static Tool gradle(String version) {
            return new Tool(NAME, "gradle", version);
        }

        public static Tool ant(String version) {
            return new Tool(NAME, "ant", version);
        }

        public Sdkman(Path cacheDir) {
            super();
            sdk = org.cliassured.sdkman.Sdkman.home(cacheDir).installIfNeeded().sdk();
        }

        @Override
        public Uni<InstalledTool> install(Tool tool) {
            return Uni.createFrom().item(() -> {
                InstalledCandidate installedTool = sdk.installCandidateIfNeeded(tool.name(), tool.version());
                final Path binDir = installedTool.home().resolve("bin");
                String toolHomevarName = tool.name().toUpperCase(Locale.ROOT) + "_HOME";
                return new InstalledTool(tool, List.of(binDir.toString()), toolHomevarName, installedTool.home().toString());
            })
                    .runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
        }

        @Override
        public String name() {
            return NAME;
        }
    }

    public static class FoojayPackager implements Packager {

        public static final String NAME = "foojay";
        private static final Pattern DISTRO_VERSION_PATTERN = Pattern.compile("^([^\\d]+)-(\\d+\\..*)$");
        private final FoojayDiscoService foojayDiscoService;
        private final Path cacheDir;

        public FoojayPackager(Path cacheDir, FoojayDiscoService foojayDiscoService) {
            super();
            this.cacheDir = cacheDir;
            this.foojayDiscoService = foojayDiscoService;
        }

        @Override
        public Uni<InstalledTool> install(Tool tool) {
            switch (tool.name()) {
            case "java": {
                Matcher m = DISTRO_VERSION_PATTERN.matcher(tool.version());
                if (!m.matches()) {
                    throw new IllegalStateException(
                            tool.name() + " version " + tool.version() + " must match " + DISTRO_VERSION_PATTERN.pattern());
                }
                String distro = m.group(1);
                String version = m.group(2);
                Os os = Os.current();
                Arch arch = Arch.current();
                foojayDiscoService.packageUrl(os, arch, distro, version);

            }
            default:
                throw new IllegalArgumentException("Unexpected tool name for " + NAME + " packager: " + tool.name());
            }
        }

        @Override
        public String name() {
            return NAME;
        }
    }

}
