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
import android.view.View;
import android.widget.AdapterView;

import org.ds.simple.ink.launcher.apps.ApplicationInfo;

import lombok.val;

import static android.content.Intent.FLAG_ACTIVITY_NEW_TASK;
import static android.content.Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED;

class StartSelectedActivity implements AdapterView.OnItemClickListener {

    @Override
    public void onItemClick(final AdapterView<?> parent, final View view, final int position, final long id) {
        val applicationInfo = (ApplicationInfo) parent.getItemAtPosition(position);
        val intent = Intent.makeMainActivity(applicationInfo.getComponentName());
        intent.setFlags(FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        view.getContext().startActivity(intent);
    }
}
