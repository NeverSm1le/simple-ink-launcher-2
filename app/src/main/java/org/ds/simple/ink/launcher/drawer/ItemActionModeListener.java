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

import android.content.Intent;
import android.net.Uri;
import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.AbsListView;

import com.google.common.base.Function;
import com.google.common.collect.FluentIterable;

import org.ds.simple.ink.launcher.BaseLauncherActivity;
import org.ds.simple.ink.launcher.IconPickerActivity;
import org.ds.simple.ink.launcher.R;
import org.ds.simple.ink.launcher.apps.ApplicationInfo;

import java.util.Map;
import java.util.TreeMap;

import lombok.RequiredArgsConstructor;
import lombok.val;

import static com.google.common.collect.Iterables.getOnlyElement;

@RequiredArgsConstructor
public class ItemActionModeListener implements AbsListView.MultiChoiceModeListener {

    private final BaseLauncherActivity activity;
    private final Map<Integer, ApplicationInfo> selectionsByPosition = new TreeMap<>();
    private final Function<Integer, ApplicationInfo> selectionSupplier;

    @Override
    public boolean onCreateActionMode(final ActionMode mode, final Menu menu) {
        mode.getMenuInflater().inflate(R.menu.app_drawer_item_menu, menu);
        updatePinActionVisibility(menu);
        return true;
    }

    private void updatePinActionVisibility(final Menu menu) {
        val pinItem = menu.findItem(R.id.pin_action);
        if (pinItem != null) {
            val side = activity.getApplicationSettings().getPinnedColumnSide();
            pinItem.setVisible(side != PinnedColumnSide.OFF);
        }
    }

    @Override
    public void onItemCheckedStateChanged(final ActionMode mode, final int position, final long id, final boolean checked) {
        val selection = selectionSupplier.apply(position);
        if (updateSelections(position, selection, checked)) {
            mode.setTitle("  " + selectionsByPosition.size());
            val singleSelection = selectionsByPosition.size() <= 1;
            val deleteItem = mode.getMenu().findItem(R.id.delete_action);
            deleteItem.setVisible(singleSelection);
            val changeIconItem = mode.getMenu().findItem(R.id.change_icon_action);
            if (changeIconItem != null) {
                changeIconItem.setVisible(singleSelection);
            }
        }
    }

    private boolean updateSelections(final int position, final ApplicationInfo selection, final boolean checked) {
        if (checked) {
            return selectionsByPosition.put(position, selection) == null;
        }
        return selectionsByPosition.remove(position) != null;
    }

    @Override
    public boolean onActionItemClicked(final ActionMode mode, final MenuItem item) {
        // resource ids are not compile-time constants since AGP 8, so a switch cannot be used here
        final int itemId = item.getItemId();
        if (itemId == R.id.pin_action) {
            pinSelections();
        } else if (itemId == R.id.hide_action) {
            markSelectionsAsHidden();
        } else if (itemId == R.id.change_icon_action) {
            openIconPicker();
        } else if (itemId == R.id.delete_action) {
            requestSelectionDelete();
        } else {
            return false;
        }
        mode.finish();
        return true;
    }

    private void pinSelections() {
        val appsToPin = FluentIterable.from(selectionsByPosition.values())
                .transform(ApplicationInfo::getFlattenName)
                .toList();

        val settings = activity.getApplicationSettings();
        settings.pinApplications(appsToPin);
    }

    private void markSelectionsAsHidden() {
        val newHiddenApps = FluentIterable.from(selectionsByPosition.values())
                .transform(ApplicationInfo::getFlattenName)
                .toSet();

        val settings = activity.getApplicationSettings();
        settings.notifyNewHiddenApplications(newHiddenApps);
    }

    private void openIconPicker() {
        val selectedApp = getOnlyElement(selectionsByPosition.values());
        activity.startActivity(IconPickerActivity.createIntent(activity, selectedApp));
    }

    private void requestSelectionDelete() {
        val packageName = getOnlyElement(selectionsByPosition.values())
                .getComponentName()
                .getPackageName();

        val uninstallIntent = new Intent(Intent.ACTION_UNINSTALL_PACKAGE);
        uninstallIntent.setData(Uri.parse("package:" + packageName));
        activity.startActivity(uninstallIntent);
    }

    @Override
    public boolean onPrepareActionMode(final ActionMode mode, final Menu menu) {
        updatePinActionVisibility(menu);
        return true;
    }

    @Override
    public void onDestroyActionMode(final ActionMode mode) {
        selectionsByPosition.clear();
    }
}