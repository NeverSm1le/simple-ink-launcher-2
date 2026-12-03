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

package org.ds.simple.ink.launcher.settings;

import android.view.KeyEvent;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import lombok.val;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

@RunWith(JUnit4.class)
public class KeyAssignmentTest {

    @Test
    public void shouldMatchByKeyCodeWhenKeyCodeIsKnown() {
        val assignment = new KeyAssignment(KeyEvent.KEYCODE_VOLUME_DOWN, 114);

        assertThat(assignment.isAssigned(), is(true));
        assertThat(assignment.matches(KeyEvent.KEYCODE_VOLUME_DOWN, 114), is(true));
        assertThat(assignment.matches(KeyEvent.KEYCODE_VOLUME_DOWN, 0), is(true));
        assertThat(assignment.matches(KeyEvent.KEYCODE_VOLUME_UP, 114), is(false));
    }

    @Test
    public void shouldMatchByScanCodeWhenKeyCodeIsUnknown() {
        val assignment = new KeyAssignment(KeyEvent.KEYCODE_UNKNOWN, 212);

        assertThat(assignment.isAssigned(), is(true));
        assertThat(assignment.matches(KeyEvent.KEYCODE_UNKNOWN, 212), is(true));
        assertThat(assignment.matches(KeyEvent.KEYCODE_UNKNOWN, 213), is(false));
        assertThat(assignment.matches(KeyEvent.KEYCODE_UNKNOWN, 0), is(false));
    }

    @Test
    public void shouldNeverMatchWhenUnassigned() {
        val unassigned = KeyAssignment.UNASSIGNED;

        assertThat(unassigned.isAssigned(), is(false));
        assertThat(unassigned.matches(KeyEvent.KEYCODE_UNKNOWN, 0), is(false));
        assertThat(unassigned.matches(KeyEvent.KEYCODE_VOLUME_DOWN, 114), is(false));
        assertThat(unassigned.matches(KeyEvent.KEYCODE_UNKNOWN, 212), is(false));
    }

    @Test
    public void shouldDetectConflictWhenSameKeyIsAssignedToBothSlots() {
        val volumeDownA = new KeyAssignment(KeyEvent.KEYCODE_VOLUME_DOWN, 114);
        val volumeDownB = new KeyAssignment(KeyEvent.KEYCODE_VOLUME_DOWN, 0);
        val volumeUp = new KeyAssignment(KeyEvent.KEYCODE_VOLUME_UP, 115);

        val scanOnlyA = new KeyAssignment(KeyEvent.KEYCODE_UNKNOWN, 212);
        val scanOnlyB = new KeyAssignment(KeyEvent.KEYCODE_UNKNOWN, 212);
        val scanOnlyOther = new KeyAssignment(KeyEvent.KEYCODE_UNKNOWN, 213);

        assertThat(volumeDownA.conflictsWith(volumeDownB), is(true));
        assertThat(volumeDownA.conflictsWith(volumeUp), is(false));
        assertThat(scanOnlyA.conflictsWith(scanOnlyB), is(true));
        assertThat(scanOnlyA.conflictsWith(scanOnlyOther), is(false));
        assertThat(volumeDownA.conflictsWith(scanOnlyA), is(false));
        assertThat(volumeDownA.conflictsWith(KeyAssignment.UNASSIGNED), is(false));
        assertThat(KeyAssignment.UNASSIGNED.conflictsWith(KeyAssignment.UNASSIGNED), is(false));
    }

    @Test
    public void shouldRejectBackKeyCode() {
        assertThat(KeyAssignment.isForbiddenKey(KeyEvent.KEYCODE_BACK), is(true));
        assertThat(KeyAssignment.isForbiddenKey(KeyEvent.KEYCODE_PAGE_DOWN), is(false));
    }
}
