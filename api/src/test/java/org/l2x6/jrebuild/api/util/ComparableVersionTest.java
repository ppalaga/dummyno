/*
 * SPDX-FileCopyrightText: Copyright (c) 2025 jrebuild project contributors as indicated by the @author tags
 * SPDX-License-Identifier: Apache-2.0
 */
package org.l2x6.jrebuild.api.util;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

public class ComparableVersionTest {
    @Test
    void getSegmentCount() {
        Assertions.assertThat(new ComparableVersion("1").getSegmentCount()).isEqualTo(1);
        Assertions.assertThat(new ComparableVersion("1.2").getSegmentCount()).isEqualTo(2);
        Assertions.assertThat(new ComparableVersion("1.2.3").getSegmentCount()).isEqualTo(3);
        Assertions.assertThat(new ComparableVersion("1.2.3-SNAPSHOT").getSegmentCount()).isEqualTo(4);
    }

    @Test
    void getMajor() {
        Assertions.assertThat(new ComparableVersion("1").getMajor()).isEqualTo("1");
        Assertions.assertThat(new ComparableVersion("1.2").getMajor()).isEqualTo("1");
        Assertions.assertThat(new ComparableVersion("1.2.3").getMajor()).isEqualTo("1");
        Assertions.assertThat(new ComparableVersion("1.2.3-SNAPSHOT").getMajor()).isEqualTo("1");
    }
}
