/*
 * SPDX-FileCopyrightText: Copyright (c) 2025 jrebuild project contributors as indicated by the @author tags
 * SPDX-License-Identifier: Apache-2.0
 */
package org.l2x6.jrebuild.core.build.service;

import java.util.Optional;
import java.util.regex.Pattern;

import io.smallrye.mutiny.Uni;
import org.l2x6.discotheq.api.DiscoClient;
import org.l2x6.discotheq.api.model.ApiResponse;
import org.l2x6.discotheq.api.model.DiscoPackage;
import org.l2x6.discotheq.api.model.Distribution;
import org.l2x6.discotheq.api.model.OperatingSystem;
import org.l2x6.discotheq.api.model.OperatingSystem.KnownOperatingSystem;
import org.l2x6.jrebuild.api.os.Arch;
import org.l2x6.jrebuild.api.os.Os;
import org.l2x6.jrebuild.common.StackTraceLessException;

public class FoojayDiscoService {

    private final DiscoClient discoClient;

    public FoojayDiscoService() {
        super();
        this.discoClient = DiscoClient.of();
    }

    public Uni<Distribution> findDistro(String distro, String version) {
        return discoClient.distributions().includeSynonyms().includeVersions().call()
            .map(ApiResponse::result)
            .map(distros -> distros
                .stream()
                .filter(dist -> dist.apiParameter().equals(distro) || dist.synonyms().contains(distro))
                .filter(dist -> dist.versions().contains(version))
                .toList()
            )
            .chain(distros -> switch (distros.size()) {
                case 0 -> Uni.createFrom().failure(() -> new StackTraceLessException("No such Java distribution "+ distro + " "+ version));
                case 1 -> Uni.createFrom().item(distros.get(0));
                default -> Uni.createFrom().failure(() -> new StackTraceLessException("Multiple Java distributions found for "+ distro + " and "+ version + ": " + distros));
            });
    }

    public Uni<DiscoPackage> findPackage(Os os, Arch arch, String distro, String version) {
        return findDistro(distro, version)
            .chain(dist -> discoClient.packagesAll().downloadable().call()
                .map(ApiResponse::result)
                .map(pkgs -> pkgs
                    .stream()
                    .filter(pkg -> pkg.))
            );
    }



    static OperatingSystem operatingSystem(Os os) {
        return switch (os) {
            case LINUX -> KnownOperatingSystem.LINUX;
            case MACOS -> KnownOperatingSystem.MACOS;
            case WINDOWS -> KnownOperatingSystem.WINDOWS;
        };
    }

    /**
     * Adapted from
     * https://github.com/gradle/gradle/blob/c29deea7d8cd7625ee4c33155e9d404a981f2a67/platforms/jvm/jvm-services/src/main/java/org/gradle/internal/jvm/inspection/JvmVendor.java#L23
     */
    public enum KnownJvmVendor {
        TEMURIN("temurin", "temurin|adoptium|eclipse foundation", "Eclipse Temurin", "Temurin", "tem"),
        ADOPTOPENJDK("adoptopenjdk", "aoj|adoptopenjdk", "AdoptOpenJDK", "AOJ", "adpt"),
        AMAZON("amazon", "amazon|corretto", "Amazon Corretto", "Corretto", "amzn"),
        ALIBABA("alibaba", "alibaba|dragonwell", "Alibaba", "Dragonwell", null),
        APPLE("apple", "Apple", null, null),
        AZUL("azul systems", "azul|zulu", "Azul Zulu", "Zulu", "zulu"),
        BELLSOFT("bellsoft", "bellsoft|liberica", "BellSoft Liberica", "Liberica", "librca"),
        GRAAL_VM("graalvm community", "graalvm|graal vm", "GraalVM Community", "GraalVM Community", "graalce"),
        HEWLETT_PACKARD("hewlett-packard", "hp|hewlett", "HP-UX", null, null),
        IBM("ibm", "ibm|semeru|international business machines corporation", "IBM", "Semeru", "sem"),
        JETBRAINS("jetbrains", "jbr|jetbrains", "JetBrains", "JetBrains", "jbr"),
        MICROSOFT("microsoft", "Microsoft", "Microsoft", "ms"),
        ORACLE("oracle", "Oracle", "Oracle OpenJDK", "oracle"),
        RED_HAT("red hat", "red ?hat", "Red Hat", "Red Hat", null),
        SAP("sap se", "sap", "SAP SapMachine", "SAP Machine", "sapmchn"),
        TENCENT("tencent", "tencent|kona", "Tencent", "Kona", "kona"),
        UNKNOWN("unknown", "unknown", null, null);

        private final String indicatorString;
        private final Pattern indicatorPattern;
        private final String displayName;
        private final String foojayDistroName;
        private final String sdkManDistroCode;

        public String sdkManDistroCode() {
            return sdkManDistroCode;
        }

        KnownJvmVendor(String indicatorString, String displayName, String foojayDistroName, String sdkManDistroCode) {
            this.indicatorString = indicatorString;
            this.indicatorPattern = Pattern.compile(indicatorString, Pattern.CASE_INSENSITIVE);
            this.displayName = displayName;
            this.foojayDistroName = foojayDistroName;
            this.sdkManDistroCode = sdkManDistroCode;
        }

        KnownJvmVendor(String indicatorString, String pattern, String displayName, String foojayDistroName,
                String sdkManDistroCode) {
            this.indicatorString = indicatorString;
            this.indicatorPattern = Pattern.compile(pattern, Pattern.CASE_INSENSITIVE);
            this.displayName = displayName;
            this.foojayDistroName = foojayDistroName;
            this.sdkManDistroCode = sdkManDistroCode;
        }

        public static Optional<KnownJvmVendor> ofFoojayDistroName(String fooJayDistroName) {
            for (KnownJvmVendor jvmVendor : KnownJvmVendor.values()) {
                if (fooJayDistroName.equals(jvmVendor.foojayDistroName)) {
                    return Optional.of(jvmVendor);
                }
            }
            return Optional.empty();
        }

        static KnownJvmVendor of(String rawVendor) {
            if (rawVendor == null) {
                return UNKNOWN;
            }
            for (KnownJvmVendor jvmVendor : KnownJvmVendor.values()) {
                if (jvmVendor.name().equals(rawVendor)) {
                    return jvmVendor;
                }
                if (jvmVendor.indicatorString.equals(rawVendor)) {
                    return jvmVendor;
                }
                if (jvmVendor.indicatorPattern.matcher(rawVendor).find()) {
                    return jvmVendor;
                }
            }
            return UNKNOWN;
        }

        public String foojayDistroName() {
            return foojayDistroName;
        }
    }
}
