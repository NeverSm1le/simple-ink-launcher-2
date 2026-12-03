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

import lombok.NonNull;
import lombok.Value;

@Value
public class KeyAssignment {

    public static final KeyAssignment UNASSIGNED = new KeyAssignment(KeyEvent.KEYCODE_UNKNOWN, 0);

    int keyCode;
    int scanCode;

    public boolean isAssigned() {
        return keyCode != KeyEvent.KEYCODE_UNKNOWN || scanCode != 0;
    }

    public boolean matches(final int eventKeyCode, final int eventScanCode) {
        if (!isAssigned()) {
            return false;
        }
        if (keyCode != KeyEvent.KEYCODE_UNKNOWN) {
            return keyCode == eventKeyCode;
        }
        return scanCode == eventScanCode;
    }

    public boolean conflictsWith(@NonNull final KeyAssignment other) {
        if (!isAssigned() || !other.isAssigned()) {
            return false;
        }
        if (keyCode != KeyEvent.KEYCODE_UNKNOWN && other.keyCode != KeyEvent.KEYCODE_UNKNOWN) {
            return keyCode == other.keyCode;
        }
        if (keyCode == KeyEvent.KEYCODE_UNKNOWN && other.keyCode == KeyEvent.KEYCODE_UNKNOWN) {
            return scanCode == other.scanCode;
        }
        return false;
    }

    public static boolean isForbiddenKey(final int keyCode) {
        return keyCode == KeyEvent.KEYCODE_BACK;
    }
}
