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

import org.ds.simple.ink.launcher.apps.ApplicationInfo;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;

import lombok.val;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

@RunWith(JUnit4.class)
public class PinnedApplicationsTest {

    @Test
    public void shouldParseNullAndEmptyStringsAsEmpty() {
        assertThat(PinnedApplications.parse(null).isEmpty(), is(true));
        assertThat(PinnedApplications.parse("").isEmpty(), is(true));
        assertThat(PinnedApplications.parse("\n\n").isEmpty(), is(true));
        assertThat(PinnedApplications.parse("").serialize(), is(""));
    }

    @Test
    public void shouldRoundTripOrderedPinnedApplications() {
        val original = PinnedApplications.empty()
                .add(Arrays.asList("com.one/.Main", "com.two/.Main", "com.three/.Main"));

        val serialized = original.serialize();
        val restored = PinnedApplications.parse(serialized);

        assertThat(serialized, is("com.one/.Main\ncom.two/.Main\ncom.three/.Main"));
        assertThat(restored, is(original));
        assertThat(restored.asList(), contains("com.one/.Main", "com.two/.Main", "com.three/.Main"));
    }

    @Test
    public void shouldAppendInOrderAndIgnoreDuplicatesOnAdd() {
        val initial = PinnedApplications.parse("com.one/.Main\ncom.two/.Main");

        val updated = initial.add(Arrays.asList("com.two/.Main", "com.three/.Main", "com.three/.Main", "com.four/.Main"));

        assertThat(updated.asList(), contains(
                "com.one/.Main",
                "com.two/.Main",
                "com.three/.Main",
                "com.four/.Main"
        ));
    }

    @Test
    public void shouldRemoveSpecifiedApplicationsWhilePreservingOrder() {
        val initial = PinnedApplications.parse("com.one/.Main\ncom.two/.Main\ncom.three/.Main");

        val updated = initial.remove(Arrays.asList("com.two/.Main", "com.missing/.Main"));

        assertThat(updated.asList(), contains("com.one/.Main", "com.three/.Main"));
    }

    @Test
    public void shouldReturnInstalledVisibleAppsInPinOrderAndSkipUninstalledOrHidden() {
        val appOne = appInfo("com.one/.Main");
        val appThree = appInfo("com.three/.Main");
        val appFour = appInfo("com.four/.Main");
        val installed = Arrays.asList(appFour, appThree, appOne);
        val hidden = new HashSet<String>(Collections.singletonList("com.three/.Main"));

        val pinned = PinnedApplications.parse(
                "com.one/.Main\ncom.uninstalled/.Main\ncom.three/.Main\ncom.four/.Main"
        );

        val result = pinned.orderedFor(installed, hidden);

        assertThat(result, contains(appOne, appFour));
    }

    @Test
    public void shouldReturnEmptyListWhenAllPinnedAppsAreHiddenOrUninstalled() {
        val appOne = appInfo("com.one/.Main");
        val pinned = PinnedApplications.parse("com.one/.Main\ncom.uninstalled/.Main");
        val hidden = new HashSet<String>(Collections.singletonList("com.one/.Main"));

        assertThat(pinned.orderedFor(Collections.singletonList(appOne), hidden), is(empty()));
    }

    @Test
    public void shouldComputeGridHiddenUnionOnlyWhenPinnedColumnIsEnabled() {
        val pinned = PinnedApplications.parse("com.pin1/.Main\ncom.pin2/.Main");
        val hidden = new HashSet<String>(Collections.singletonList("com.hidden/.Main"));

        assertThat(
                pinned.hiddenInMainGrid(hidden, PinnedColumnSide.OFF),
                contains("com.hidden/.Main")
        );
        assertThat(
                pinned.hiddenInMainGrid(hidden, PinnedColumnSide.LEFT),
                containsInAnyOrder("com.hidden/.Main", "com.pin1/.Main", "com.pin2/.Main")
        );
        assertThat(
                pinned.hiddenInMainGrid(hidden, PinnedColumnSide.RIGHT),
                containsInAnyOrder("com.hidden/.Main", "com.pin1/.Main", "com.pin2/.Main")
        );
    }

    @Test
    public void shouldPreserveOrReverseOrderForDisplayBasedOnDirection() {
        val appOne = appInfo("com.one/.Main");
        val appTwo = appInfo("com.two/.Main");
        val appThree = appInfo("com.three/.Main");
        val visible = Arrays.asList(appOne, appTwo, appThree);

        assertThat(PinnedApplications.displayOrder(Collections.emptyList(), false), is(empty()));
        assertThat(PinnedApplications.displayOrder(Collections.emptyList(), true), is(empty()));

        assertThat(
                PinnedApplications.displayOrder(Collections.singletonList(appOne), true),
                contains(appOne)
        );

        assertThat(PinnedApplications.displayOrder(visible, false), contains(appOne, appTwo, appThree));
        assertThat(PinnedApplications.displayOrder(visible, true), contains(appThree, appTwo, appOne));
        // Input list must remain untouched
        assertThat(visible, contains(appOne, appTwo, appThree));
    }

    private ApplicationInfo appInfo(final String flattenName) {
        val info = mock(ApplicationInfo.class);
        given(info.getFlattenName()).willReturn(flattenName);
        return info;
    }
}
