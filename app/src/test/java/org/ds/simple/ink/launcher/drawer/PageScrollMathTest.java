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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class PageScrollMathTest {

    private static final int PAGE = 400;

    @Test
    public void forwardMovesBoundaryByBoundaryAndClampsTheLastPage() {
        assertThat(PageScrollMath.nextTarget(0, 1000, PAGE), is(400));
        assertThat(PageScrollMath.nextTarget(400, 1000, PAGE), is(800));
        assertThat(PageScrollMath.nextTarget(800, 1000, PAGE), is(1000));
    }

    @Test
    public void nothingMovesPastTheEnd() {
        assertThat(PageScrollMath.nextTarget(1000, 1000, PAGE), is(1000));
    }

    @Test
    public void backwardFromClampedEndReturnsToTheBoundaryUsedGoingForward() {
        assertThat(PageScrollMath.previousTarget(1000, PAGE), is(800));
        assertThat(PageScrollMath.previousTarget(800, PAGE), is(400));
        assertThat(PageScrollMath.previousTarget(400, PAGE), is(0));
    }

    @Test
    public void nothingMovesBeforeTheStart() {
        assertThat(PageScrollMath.previousTarget(0, PAGE), is(0));
    }

    @Test
    public void exactFitViewportHasNoClampedPage() {
        assertThat(PageScrollMath.nextTarget(0, 800, PAGE), is(400));
        assertThat(PageScrollMath.nextTarget(400, 800, PAGE), is(800));
        assertThat(PageScrollMath.previousTarget(800, PAGE), is(400));
    }

    @Test
    public void singlePageDoesNotMove() {
        assertThat(PageScrollMath.nextTarget(0, 0, PAGE), is(0));
        assertThat(PageScrollMath.previousTarget(0, PAGE), is(0));
    }

    @Test
    public void unalignedPositionSnapsToTheNearestBoundaryInTheTravelDirection() {
        assertThat(PageScrollMath.nextTarget(350, 1000, PAGE), is(400));
        assertThat(PageScrollMath.previousTarget(350, PAGE), is(0));
    }

    @Test
    public void stepsAreLimitedAndKeepTheirSign() {
        assertThat(PageScrollMath.clampStep(1000, 399), is(399));
        assertThat(PageScrollMath.clampStep(-1000, 399), is(-399));
        assertThat(PageScrollMath.clampStep(100, 399), is(100));
        assertThat(PageScrollMath.clampStep(-100, 399), is(-100));
        assertThat(PageScrollMath.clampStep(0, 399), is(0));
    }
}
