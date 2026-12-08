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

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;

import lombok.NonNull;
import lombok.val;

import static android.util.Xml.Encoding.UTF_8;

public final class IconPackCatalogLoader {

    private final PackageManager packageManager;

    private IconPackCatalogLoader(@NonNull final PackageManager packageManager) {
        this.packageManager = packageManager;
    }

    public static IconPackCatalogLoader from(@NonNull final Context context) {
        return new IconPackCatalogLoader(context.getPackageManager());
    }

    public IconCatalog loadCatalog(@NonNull final String packageName) {
        val collected = new HashSet<String>();
        val resources = IconPackDrawableLoader.loadPackResources(packageManager, packageName);
        if (resources == null) {
            return IconCatalog.empty();
        }
        collectXmlFile(resources, packageName, "appfilter", "appfilter.xml", collected);
        collectXmlFile(resources, packageName, "drawable", "drawable.xml", collected);
        return IconCatalog.from(collected);
    }

    private void collectXmlFile(final Resources resources,
                                final String packageName,
                                final String xmlResourceName,
                                final String assetFileName,
                                final Set<String> collected) {
        try {
            val resId = resources.getIdentifier(xmlResourceName, "xml", packageName);
            if (resId > 0) {
                try (XmlResourceParser parser = resources.getXml(resId)) {
                    collectFromParser(parser, collected);
                }
                return;
            }
        } catch (final Throwable ignored) {
            // Fall through to assets or keep whatever was collected
        }

        try (InputStream stream = resources.getAssets().open(assetFileName)) {
            val factory = XmlPullParserFactory.newInstance();
            factory.setNamespaceAware(true);
            val parser = factory.newPullParser();
            parser.setInput(stream, UTF_8.name());
            collectFromParser(parser, collected);
        } catch (final Throwable ignored) {
            // Optional file or parse error: keep whatever was collected
        }
    }

    private void collectFromParser(final XmlPullParser parser, final Set<String> collected) {
        for (final AppFilterItems.Item item : new AppFilterItems(parser)) {
            val drawableName = item.getDrawableName();
            if (drawableName != null && !drawableName.isEmpty()) {
                collected.add(drawableName);
            }
        }
    }
}
