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

import java.util.HashSet;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import lombok.val;

import static com.google.common.collect.Iterables.getOnlyElement;

@RequiredArgsConstructor
public class PinnedItemActionModeListener implements AbsListView.MultiChoiceModeListener {

    private final BaseLauncherActivity activity;
    private final Set<ApplicationInfo> selections = new HashSet<>();
    private final Function<Integer, ApplicationInfo> selectionSupplier;

    @Override
    public boolean onCreateActionMode(final ActionMode mode, final Menu menu) {
        mode.getMenuInflater().inflate(R.menu.pinned_item_menu, menu);
        return true;
    }

    @Override
    public void onItemCheckedStateChanged(final ActionMode mode, final int position, final long id, final boolean checked) {
        val selection = selectionSupplier.apply(position);
        if (updateSelections(selection, checked)) {
            mode.setTitle("  " + selections.size());
            val changeIconItem = mode.getMenu().findItem(R.id.change_icon_action);
            if (changeIconItem != null) {
                changeIconItem.setVisible(selections.size() <= 1);
            }
        }
    }

    private boolean updateSelections(final ApplicationInfo selection, final boolean checked) {
        return checked ? selections.add(selection) : selections.remove(selection);
    }

    @Override
    public boolean onActionItemClicked(final ActionMode mode, final MenuItem item) {
        // resource ids are not compile-time constants since AGP 8, so a switch cannot be used here
        final int itemId = item.getItemId();
        if (itemId == R.id.unpin_action) {
            unpinSelections();
        } else if (itemId == R.id.change_icon_action) {
            openIconPicker();
        } else {
            return false;
        }
        mode.finish();
        return true;
    }

    private void unpinSelections() {
        val appsToUnpin = FluentIterable.from(selections)
                .transform(ApplicationInfo::getFlattenName)
                .toSet();

        val settings = activity.getApplicationSettings();
        settings.unpinApplications(appsToUnpin);
    }

    private void openIconPicker() {
        val selectedApp = getOnlyElement(selections);
        activity.startActivity(IconPickerActivity.createIntent(activity, selectedApp));
    }

    @Override
    public boolean onPrepareActionMode(final ActionMode mode, final Menu menu) {
        return false;
    }

    @Override
    public void onDestroyActionMode(final ActionMode mode) {
        selections.clear();
    }
}
