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

package org.ds.simple.ink.launcher.drawer;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

@RunWith(JUnit4.class)
public class GridColumnsTest {

    @Test
    public void shouldSubtractOneColumnOnlyWhenPinnedColumnIsShown() {
        assertThat(GridColumns.effective(4, true), is(3));
        assertThat(GridColumns.effective(4, false), is(4));
        assertThat(GridColumns.effective(2, true), is(1));
        assertThat(GridColumns.effective(1, true), is(1));
        assertThat(GridColumns.effective(6, true), is(5));
        assertThat(GridColumns.effective(6, false), is(6));
    }

    @Test
    public void shouldClampNonPositiveColumnCountsToAtLeastOne() {
        assertThat(GridColumns.effective(0, false), is(1));
        assertThat(GridColumns.effective(0, true), is(1));
    }
}
