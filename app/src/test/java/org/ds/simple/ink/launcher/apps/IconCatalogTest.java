/*
 * Simple Ink Launcher
 * Copyright (C) 2019  Dmitriy Simbiriatin <dmitriy.simbiriatin@gmail.com>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package org.ds.simple.ink.launcher.apps;

import org.junit.Test;

import java.util.Arrays;

import lombok.val;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

public class IconCatalogTest {

    @Test
    public void deduplicatesAndSortsCaseInsensitively() {
        val catalog = IconCatalog.from(Arrays.asList(
                "zeta_icon",
                "Alpha_icon",
                "beta_icon",
                "Alpha_icon",
                "GAMMA_icon",
                "",
                "   ",
                null
        ));

        assertThat(catalog.size(), is(4));
        assertThat(catalog.getAll(), contains("Alpha_icon", "beta_icon", "GAMMA_icon", "zeta_icon"));
    }

    @Test
    public void filterMatchesCaseInsensitivelyBySubstring() {
        val catalog = IconCatalog.from(Arrays.asList(
                "ic_camera",
                "ic_calendar",
                "ic_music",
                "Camera_Alt"
        ));

        val results = catalog.filter("CAM");

        assertThat(results, contains("Camera_Alt", "ic_camera"));
    }

    @Test
    public void emptyOrNullQueryReturnsAll() {
        val catalog = IconCatalog.from(Arrays.asList("b_icon", "a_icon"));

        assertThat(catalog.filter(""), is(equalTo(catalog.getAll())));
        assertThat(catalog.filter("   "), is(equalTo(catalog.getAll())));
        assertThat(catalog.filter(null), is(equalTo(catalog.getAll())));
    }

    @Test
    public void noMatchReturnsEmptyList() {
        val catalog = IconCatalog.from(Arrays.asList("ic_camera", "ic_calendar"));

        assertThat(catalog.filter("nonexistent"), is(empty()));
    }
}
