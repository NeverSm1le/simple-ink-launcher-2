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

/**
 * Pure arithmetic for turning pages in a vertically scrolling grid.
 * <p>
 * Page boundaries are the multiples of {@code pageStride} (rows per page * row stride), so going
 * forward and going back always land on the same positions. The last page is clamped to
 * {@code maxScrollY} so the final row sits flush with the bottom of the viewport.
 */
final class PageScrollMath {

    private PageScrollMath() {
    }

    /** Smallest page boundary strictly after {@code currentScrollY}, clamped to {@code maxScrollY}. */
    static int nextTarget(final int currentScrollY, final int maxScrollY, final int pageStride) {
        if (currentScrollY >= maxScrollY) {
            return currentScrollY;
        }
        final int boundary = (currentScrollY / pageStride + 1) * pageStride;
        return Math.min(boundary, maxScrollY);
    }

    /** Greatest page boundary strictly before {@code currentScrollY}, never below zero. */
    static int previousTarget(final int currentScrollY, final int pageStride) {
        if (currentScrollY <= 0) {
            return 0;
        }
        return ((currentScrollY - 1) / pageStride) * pageStride;
    }

    /** Limits one scroll step to {@code maxStep} pixels while keeping the sign of {@code remaining}. */
    static int clampStep(final int remaining, final int maxStep) {
        if (remaining > 0) {
            return Math.min(remaining, maxStep);
        }
        return Math.max(remaining, -maxStep);
    }
}
