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

package org.ds.simple.ink.launcher.apps;

import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;

import com.google.common.base.Optional;

import lombok.NonNull;
import lombok.val;

import static org.ds.simple.ink.launcher.utils.Exceptions.execute;

public final class IconPackDrawableLoader {

    private IconPackDrawableLoader() {
        // do not instantiate
    }

    public static Resources loadPackResources(@NonNull final PackageManager packageManager,
                                              @NonNull final String packageName) {
        if (packageName.isEmpty()) {
            return null;
        }
        return execute(() -> packageManager.getResourcesForApplication(packageName)).orNull();
    }

    public static Optional<Drawable> loadDrawable(@NonNull final PackageManager packageManager,
                                                  @NonNull final String packageName,
                                                  @NonNull final String drawableName) {
        val resources = loadPackResources(packageManager, packageName);
        if (resources == null) {
            return Optional.absent();
        }
        return loadDrawable(resources, packageName, drawableName);
    }

    public static Optional<Drawable> loadDrawable(@NonNull final Resources resources,
                                                  @NonNull final String packageName,
                                                  @NonNull final String drawableName) {
        if (packageName.isEmpty() || drawableName.isEmpty()) {
            return Optional.absent();
        }
        val id = execute(() -> resources.getIdentifier(drawableName, "drawable", packageName)).or(0);
        if (id == 0) {
            return Optional.absent();
        }
        return execute(() -> resources.getDrawable(id));
    }
}
