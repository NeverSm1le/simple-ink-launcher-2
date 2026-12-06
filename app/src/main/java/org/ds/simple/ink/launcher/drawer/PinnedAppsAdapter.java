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

import android.content.Context;

import org.ds.simple.ink.launcher.R;
import org.ds.simple.ink.launcher.apps.ApplicationInfo;
import org.ds.simple.ink.launcher.common.BaseListAdapter;

public class PinnedAppsAdapter extends BaseListAdapter<ApplicationDrawerItem, ApplicationInfo> {

    private int itemIconSize;

    PinnedAppsAdapter(final Context context) {
        super(context, R.layout.app_drawer_item);
    }

    @Override
    protected ApplicationDrawerItem getView(final ApplicationDrawerItem itemView, final ApplicationInfo item) {
        itemView.updateWith(item, itemIconSize);
        return itemView;
    }

    void setItemIconSize(final int size) {
        itemIconSize = size;
        notifyDataSetChanged();
    }
}
