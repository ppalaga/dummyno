/*
 * SPDX-FileCopyrightText: Copyright (c) 2025 jrebuild project contributors as indicated by the @author tags
 * SPDX-License-Identifier: Apache-2.0
 */
package org.l2x6.jrebuild.core.build.disco;

import org.l2x6.jrebuild.api.os.Arch;
import org.l2x6.jrebuild.api.os.Os;
import org.l2x6.jrebuild.api.util.ComparableVersion;

public record JavaPackage(
        String id,
        String ephemeralId,
        JavaDistribution distribution,
        ComparableVersion version,
        Arch arch,
        Os os,
        PackageType packageType,
        ReleaseStatus releaseStatus,
        ArchiveType archiveType,
        TermOfSupport termOfSupport,
        Boolean javafxBundled,
        Boolean latestBuildAvailable,
        Boolean directlyDownloadable,
        String fileName,
        Boolean freeUseInProduction,
        Verification tckTested,
        String tckCertUri,
        Verification aqavitCertified,
        String aqavitCertUri,
        long size,
        Set<Feature> features

) {
}
