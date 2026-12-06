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

package org.ds.simple.ink.launcher;

import android.os.Bundle;
import android.view.KeyEvent;
import android.widget.LinearLayout;

import androidx.activity.OnBackPressedCallback;
import androidx.constraintlayout.widget.ConstraintLayout;

import org.ds.simple.ink.launcher.drawer.ApplicationDrawer;
import org.ds.simple.ink.launcher.drawer.PinnedAppsColumn;
import org.ds.simple.ink.launcher.drawer.PinnedColumnController;
import org.ds.simple.ink.launcher.toolbar.ApplicationDrawerToolbar;
import org.ds.simple.ink.launcher.toolbar.ToolbarPositioner;

import lombok.val;

public class LauncherMainActivity extends BaseLauncherActivity {

    @SuppressWarnings("FieldCanBeLocal")
    private ToolbarPositioner toolbarPositioner;

    @SuppressWarnings("FieldCanBeLocal")
    private ApplicationDrawer applicationDrawer;

    @SuppressWarnings("FieldCanBeLocal")
    private ApplicationDrawerToolbar applicationDrawerToolbar;

    @SuppressWarnings("FieldCanBeLocal")
    private PinnedColumnController pinnedColumnController;

    @Override
    protected void onCreate(final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        applySystemBarInsets(getContentLayout());
        disableBackNavigation();

        val applicationSettings = getApplicationSettings();
        val applicationRepository = getApplicationRepository();

        applicationDrawer = findViewById(R.id.apps_grid);
        applicationDrawer.setApplications(applicationRepository.listAll(false));
        applicationDrawer.sortApplications(applicationSettings.getSortingStrategy());
        applicationDrawer.applyMainScreenPreferences(applicationSettings.getMainScreenPreferences());

        val appsArea = (LinearLayout) findViewById(R.id.apps_area);
        val pinnedAppsColumn = (PinnedAppsColumn) findViewById(R.id.pinned_apps_column);
        pinnedColumnController = new PinnedColumnController(
                applicationSettings,
                applicationRepository,
                applicationDrawer,
                appsArea,
                pinnedAppsColumn
        );
        pinnedColumnController.initialize();

        applicationRepository.registerCacheUpdateListener(applicationDrawer);
        applicationRepository.registerCacheUpdateListener(pinnedColumnController);
        applicationSettings.registerSortingStrategyChangeListener(applicationDrawer);
        applicationSettings.registerMainScreenPreferencesChangeListener(applicationDrawer);
        applicationSettings.registerPinnedColumnPreferencesChangeListener(pinnedColumnController);
        applicationSettings.registerHideApplicationsChangeListener(pinnedColumnController);
        applicationSettings.registerPinnedApplicationsChangeListener(pinnedColumnController);
        applicationSettings.registerPinnedColumnSideChangeListener(pinnedColumnController);

        applicationDrawerToolbar = findViewById(R.id.app_drawer_toolbar);
        applicationDrawerToolbar.setTotalItemsCount(applicationDrawer.getCount());
        applicationDrawerToolbar.showWifiSwitch(applicationSettings.showWifiSwitch());
        applicationDrawerToolbar.showBacklightSwitch(applicationSettings.showBacklightSwitch());

        applicationDrawer.registerOnTotalCountChangeListener(applicationDrawerToolbar);
        applicationSettings.registerWifiSwitchEnabledChangeListener(applicationDrawerToolbar);
        applicationSettings.registerBacklightSwitchEnabledChangeListener(applicationDrawerToolbar);

        toolbarPositioner = new ToolbarPositioner(this);
        toolbarPositioner.positionTo(applicationSettings.getToolbarLocation());
        applicationSettings.registerToolbarLocationChangeListener(toolbarPositioner);
    }

    @Override
    public boolean dispatchKeyEvent(final KeyEvent event) {
        val applicationSettings = getApplicationSettings();
        val nextButton = applicationSettings.getNextPageButton();
        val previousButton = applicationSettings.getPreviousPageButton();

        val keyCode = event.getKeyCode();
        val scanCode = event.getScanCode();
        val isNext = nextButton.matches(keyCode, scanCode);
        val isPrevious = !isNext && previousButton.matches(keyCode, scanCode);

        if (isNext || isPrevious) {
            if (event.getAction() == KeyEvent.ACTION_DOWN
                    && event.getRepeatCount() == 0
                    && applicationDrawer != null
                    && applicationDrawer.getCheckedItemCount() == 0) {
                applicationDrawer.turnPage(isNext ? 1 : -1);
            }
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    private void disableBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // block possibility to go back on launcher main activity
            }
        });
    }

    public ConstraintLayout getContentLayout() {
        return findViewById(R.id.launcher_layout_id);
    }
}