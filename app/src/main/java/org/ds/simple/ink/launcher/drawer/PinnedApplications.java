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

import org.ds.simple.ink.launcher.apps.ApplicationInfo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import lombok.EqualsAndHashCode;
import lombok.NonNull;
import lombok.ToString;
import lombok.val;

@ToString
@EqualsAndHashCode
public final class PinnedApplications {

    private static final PinnedApplications EMPTY = new PinnedApplications(Collections.emptyList());

    private final List<String> flattenNames;

    private PinnedApplications(final List<String> flattenNames) {
        this.flattenNames = flattenNames;
    }

    public static PinnedApplications empty() {
        return EMPTY;
    }

    public static PinnedApplications parse(final String serialized) {
        if (serialized == null || serialized.isEmpty()) {
            return EMPTY;
        }
        val unique = new LinkedHashSet<String>();
        for (val line : serialized.split("\n")) {
            val trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                unique.add(trimmed);
            }
        }
        if (unique.isEmpty()) {
            return EMPTY;
        }
        return new PinnedApplications(Collections.unmodifiableList(new ArrayList<>(unique)));
    }

    public String serialize() {
        if (flattenNames.isEmpty()) {
            return "";
        }
        val builder = new StringBuilder();
        for (int i = 0; i < flattenNames.size(); ++i) {
            if (i > 0) {
                builder.append('\n');
            }
            builder.append(flattenNames.get(i));
        }
        return builder.toString();
    }

    public List<String> asList() {
        return flattenNames;
    }

    public boolean isEmpty() {
        return flattenNames.isEmpty();
    }

    public PinnedApplications add(@NonNull final Collection<String> flattenNamesToAdd) {
        val updated = new LinkedHashSet<String>(flattenNames);
        for (val name : flattenNamesToAdd) {
            if (name != null) {
                val trimmed = name.trim();
                if (!trimmed.isEmpty()) {
                    updated.add(trimmed);
                }
            }
        }
        return new PinnedApplications(Collections.unmodifiableList(new ArrayList<>(updated)));
    }

    public PinnedApplications remove(@NonNull final Collection<String> flattenNamesToRemove) {
        val updated = new LinkedHashSet<String>(flattenNames);
        updated.removeAll(flattenNamesToRemove);
        if (updated.isEmpty()) {
            return EMPTY;
        }
        return new PinnedApplications(Collections.unmodifiableList(new ArrayList<>(updated)));
    }

    public List<ApplicationInfo> orderedFor(@NonNull final Collection<ApplicationInfo> installed,
                                            @NonNull final Set<String> hidden) {
        if (flattenNames.isEmpty()) {
            return Collections.emptyList();
        }
        val installedByFlattenName = new HashMap<String, ApplicationInfo>();
        for (val app : installed) {
            if (app != null && app.getFlattenName() != null && !installedByFlattenName.containsKey(app.getFlattenName())) {
                installedByFlattenName.put(app.getFlattenName(), app);
            }
        }
        val ordered = new ArrayList<ApplicationInfo>();
        for (val flattenName : flattenNames) {
            if (!hidden.contains(flattenName)) {
                val app = installedByFlattenName.get(flattenName);
                if (app != null) {
                    ordered.add(app);
                }
            }
        }
        return Collections.unmodifiableList(ordered);
    }

    public Set<String> hiddenInMainGrid(@NonNull final Set<String> hiddenApplications,
                                        @NonNull final PinnedColumnSide side) {
        val combined = new HashSet<String>(hiddenApplications);
        if (side != PinnedColumnSide.OFF) {
            combined.addAll(flattenNames);
        }
        return Collections.unmodifiableSet(combined);
    }

    public static <T> List<T> displayOrder(@NonNull final List<T> items, final boolean fillFromBottom) {
        if (!fillFromBottom || items.size() <= 1) {
            return Collections.unmodifiableList(new ArrayList<>(items));
        }
        val reversed = new ArrayList<T>(items);
        Collections.reverse(reversed);
        return Collections.unmodifiableList(reversed);
    }
}
