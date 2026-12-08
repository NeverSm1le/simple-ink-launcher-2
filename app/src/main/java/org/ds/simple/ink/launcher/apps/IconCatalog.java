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

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

import lombok.NonNull;
import lombok.val;

public final class IconCatalog {

    private static final Comparator<String> CASE_INSENSITIVE_ORDER =
            String.CASE_INSENSITIVE_ORDER.thenComparing(Comparator.naturalOrder());

    private static final IconCatalog EMPTY = new IconCatalog(Collections.emptyList());

    private final List<String> iconNames;

    private IconCatalog(final List<String> iconNames) {
        this.iconNames = Collections.unmodifiableList(iconNames);
    }

    public static IconCatalog empty() {
        return EMPTY;
    }

    public static IconCatalog from(@NonNull final Collection<String> rawNames) {
        if (rawNames.isEmpty()) {
            return EMPTY;
        }
        val unique = new HashSet<String>();
        for (val rawName : rawNames) {
            if (rawName == null) {
                continue;
            }
            val trimmed = rawName.trim();
            if (!trimmed.isEmpty()) {
                unique.add(trimmed);
            }
        }
        if (unique.isEmpty()) {
            return EMPTY;
        }
        val sorted = new ArrayList<String>(unique);
        Collections.sort(sorted, CASE_INSENSITIVE_ORDER);
        return new IconCatalog(sorted);
    }

    public List<String> getAll() {
        return iconNames;
    }

    public List<String> filter(final String query) {
        if (query == null || query.trim().isEmpty()) {
            return iconNames;
        }
        val needle = query.trim().toLowerCase(Locale.ROOT);
        val matches = new ArrayList<String>();
        for (val name : iconNames) {
            if (name.toLowerCase(Locale.ROOT).contains(needle)) {
                matches.add(name);
            }
        }
        return Collections.unmodifiableList(matches);
    }

    public boolean isEmpty() {
        return iconNames.isEmpty();
    }

    public int size() {
        return iconNames.size();
    }
}
