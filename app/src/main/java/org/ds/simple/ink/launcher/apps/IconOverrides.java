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

import com.google.common.base.Optional;

import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import lombok.EqualsAndHashCode;
import lombok.Value;
import lombok.val;

@EqualsAndHashCode
public final class IconOverrides {

    @Value
    public static class Entry {
        String packageName;
        String drawableName;
    }

    private static final String FIELD_SEPARATOR = "\t";
    private static final String LINE_SEPARATOR = "\n";
    private static final IconOverrides EMPTY = new IconOverrides(Collections.emptyMap());

    private final Map<String, Entry> entries;

    private IconOverrides(final Map<String, Entry> entries) {
        this.entries = Collections.unmodifiableMap(new LinkedHashMap<>(entries));
    }

    public static IconOverrides empty() {
        return EMPTY;
    }

    public static IconOverrides parse(final String serialized) {
        if (serialized == null || serialized.isEmpty()) {
            return EMPTY;
        }

        val parsed = new LinkedHashMap<String, Entry>();
        val lines = serialized.split(LINE_SEPARATOR, -1);
        for (String line : lines) {
            if (line.endsWith("\r")) {
                line = line.substring(0, line.length() - 1);
            }
            if (line.isEmpty()) {
                continue;
            }
            val parts = line.split(FIELD_SEPARATOR, -1);
            if (parts.length != 3) {
                continue;
            }
            val component = parts[0];
            val packageName = parts[1];
            val drawableName = parts[2];
            if (component.isEmpty() || packageName.isEmpty() || drawableName.isEmpty()) {
                continue;
            }
            parsed.put(component, new Entry(packageName, drawableName));
        }
        return parsed.isEmpty() ? EMPTY : new IconOverrides(parsed);
    }

    public String serialize() {
        if (entries.isEmpty()) {
            return "";
        }
        val builder = new StringBuilder();
        final Iterator<Map.Entry<String, Entry>> iterator = entries.entrySet().iterator();
        while (iterator.hasNext()) {
            val mapEntry = iterator.next();
            val entry = mapEntry.getValue();
            builder.append(mapEntry.getKey())
                    .append(FIELD_SEPARATOR)
                    .append(entry.getPackageName())
                    .append(FIELD_SEPARATOR)
                    .append(entry.getDrawableName());
            if (iterator.hasNext()) {
                builder.append(LINE_SEPARATOR);
            }
        }
        return builder.toString();
    }

    public IconOverrides with(final String component, final String packageName, final String drawableName) {
        val cleanComponent = sanitize(component);
        val cleanPackage = sanitize(packageName);
        val cleanDrawable = sanitize(drawableName);
        if (cleanComponent.isEmpty() || cleanPackage.isEmpty() || cleanDrawable.isEmpty()) {
            return this;
        }
        val updated = new LinkedHashMap<String, Entry>(entries);
        updated.put(cleanComponent, new Entry(cleanPackage, cleanDrawable));
        return new IconOverrides(updated);
    }

    public IconOverrides without(final String component) {
        if (component == null || !entries.containsKey(component)) {
            return this;
        }
        val updated = new LinkedHashMap<String, Entry>(entries);
        updated.remove(component);
        return updated.isEmpty() ? EMPTY : new IconOverrides(updated);
    }

    public Optional<Entry> get(final String component) {
        if (component == null) {
            return Optional.absent();
        }
        return Optional.fromNullable(entries.get(component));
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    private static String sanitize(final String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\t", "")
                .replace("\r", "")
                .replace("\n", "");
    }
}
