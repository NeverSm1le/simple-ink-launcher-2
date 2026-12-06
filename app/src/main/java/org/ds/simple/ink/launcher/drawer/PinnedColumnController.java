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

import android.view.View;
import android.widget.LinearLayout;

import org.ds.simple.ink.launcher.apps.ApplicationInfo;
import org.ds.simple.ink.launcher.apps.ApplicationRepository;
import org.ds.simple.ink.launcher.settings.ApplicationSettings;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.val;

@RequiredArgsConstructor
public class PinnedColumnController implements ApplicationRepository.OnCacheUpdateListener,
                                               ApplicationSettings.OnHideApplicationsChangeListener,
                                               ApplicationSettings.OnPinnedApplicationsChangeListener,
                                               ApplicationSettings.OnPinnedColumnSideChangeListener,
                                               ApplicationSettings.OnPinnedColumnSettingsChangeListener {

    @NonNull
    private final ApplicationSettings applicationSettings;

    @NonNull
    private final ApplicationRepository applicationRepository;

    @NonNull
    private final ApplicationDrawer applicationDrawer;

    @NonNull
    private final LinearLayout appsArea;

    @NonNull
    private final PinnedAppsColumn pinnedAppsColumn;

    private List<ApplicationInfo> installedApplications = Collections.emptyList();

    public void initialize() {
        this.installedApplications = applicationRepository.listAll(false);
        syncGridHiddenApplications();
        pinnedAppsColumn.applyPinnedColumnPreferences(applicationSettings.getPinnedColumnPreferences());
        refreshPinnedColumn();
    }

    @Override
    public void cacheUpdated(final List<ApplicationInfo> newEntries) {
        this.installedApplications = newEntries;
        refreshPinnedColumn();
    }

    @Override
    public void hideApplicationsPreferenceChanged(final Set<String> newComponentFlattenNames) {
        syncGridHiddenApplications();
        refreshPinnedColumn();
    }

    @Override
    public void pinnedApplicationsChanged(final PinnedApplications newPinnedApplications) {
        syncGridHiddenApplications();
        refreshPinnedColumn();
    }

    @Override
    public void pinnedColumnSideChanged(final PinnedColumnSide newSide) {
        syncGridHiddenApplications();
        refreshPinnedColumn();
    }

    @Override
    public void pinnedColumnPreferencesChanged(final PinnedColumnPreferences newPreferences) {
        pinnedAppsColumn.applyPinnedColumnPreferences(newPreferences);
        refreshPinnedColumn();
    }

    private void syncGridHiddenApplications() {
        val hidden = applicationSettings.getHiddenApplications();
        val pinned = applicationSettings.getPinnedApplications();
        val side = applicationSettings.getPinnedColumnSide();
        applicationDrawer.hideApplications(pinned.hiddenInMainGrid(hidden, side));
    }

    private void refreshPinnedColumn() {
        val side = applicationSettings.getPinnedColumnSide();
        positionColumnForSide(side);
        pinnedAppsColumn.setSide(side);

        if (side == PinnedColumnSide.OFF) {
            pinnedAppsColumn.setApplications(Collections.emptyList());
            pinnedAppsColumn.setVisibility(View.GONE);
            applicationDrawer.setPinnedColumnShown(false);
            return;
        }

        val hidden = applicationSettings.getHiddenApplications();
        val pinned = applicationSettings.getPinnedApplications();
        val visiblePinned = pinned.orderedFor(installedApplications, hidden);
        val preferences = applicationSettings.getPinnedColumnPreferences();
        val displayPinned = PinnedApplications.displayOrder(visiblePinned, preferences.isFillFromBottom());
        val columnShown = !displayPinned.isEmpty();

        pinnedAppsColumn.setApplications(displayPinned);
        pinnedAppsColumn.setVisibility(columnShown ? View.VISIBLE : View.GONE);
        applicationDrawer.setPinnedColumnShown(columnShown);
    }

    private void positionColumnForSide(final PinnedColumnSide side) {
        if (side == PinnedColumnSide.LEFT) {
            if (appsArea.getChildAt(0) != pinnedAppsColumn) {
                appsArea.removeView(pinnedAppsColumn);
                appsArea.addView(pinnedAppsColumn, 0);
            }
        } else if (side == PinnedColumnSide.RIGHT) {
            if (appsArea.getChildAt(appsArea.getChildCount() - 1) != pinnedAppsColumn) {
                appsArea.removeView(pinnedAppsColumn);
                appsArea.addView(pinnedAppsColumn);
            }
        }
    }
}
