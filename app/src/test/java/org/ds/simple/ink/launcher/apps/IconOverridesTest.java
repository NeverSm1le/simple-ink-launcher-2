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

import org.junit.Test;

import lombok.val;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

public class IconOverridesTest {

    @Test
    public void parseEmptyAndNullStringReturnsEmpty() {
        val fromEmpty = IconOverrides.parse("");
        val fromNull = IconOverrides.parse(null);

        assertThat(fromEmpty.isEmpty(), is(true));
        assertThat(fromNull.isEmpty(), is(true));
        assertThat(fromEmpty.serialize(), is(equalTo("")));
        assertThat(fromNull.serialize(), is(equalTo("")));
    }

    @Test
    public void roundTripSerializeAndParse() {
        val original = IconOverrides.empty()
                .with("org.koreader.launcher/.MainActivity", "com.example.pack1", "ic_book")
                .with("com.android.settings/.Settings", "com.example.pack2", "ic_gear");

        val restored = IconOverrides.parse(original.serialize());

        assertThat(restored, is(equalTo(original)));
        assertThat(restored.get("org.koreader.launcher/.MainActivity").isPresent(), is(true));
        assertThat(restored.get("org.koreader.launcher/.MainActivity").get(),
                is(equalTo(new IconOverrides.Entry("com.example.pack1", "ic_book"))));
        assertThat(restored.get("com.android.settings/.Settings").get(),
                is(equalTo(new IconOverrides.Entry("com.example.pack2", "ic_gear"))));
    }

    @Test
    public void withAndWithoutModifyEntriesImmutably() {
        val initial = IconOverrides.empty();
        val withOne = initial.with("org.koreader.launcher/.MainActivity", "com.example.pack", "ic_reader");

        assertThat(initial.isEmpty(), is(true));
        assertThat(withOne.isEmpty(), is(false));
        assertThat(withOne.get("org.koreader.launcher/.MainActivity").isPresent(), is(true));

        val afterRemoveMissing = withOne.without("com.nonexistent/.App");
        assertThat(afterRemoveMissing, is(equalTo(withOne)));

        val afterRemove = withOne.without("org.koreader.launcher/.MainActivity");
        assertThat(afterRemove.isEmpty(), is(true));
        assertThat(afterRemove.get("org.koreader.launcher/.MainActivity").isPresent(), is(false));
    }

    @Test
    public void replacingEntryOverwritesPreviousValue() {
        val overrides = IconOverrides.empty()
                .with("org.koreader.launcher/.MainActivity", "com.example.pack1", "ic_old")
                .with("org.koreader.launcher/.MainActivity", "com.example.pack2", "ic_new");

        val entry = overrides.get("org.koreader.launcher/.MainActivity");
        assertThat(entry.isPresent(), is(true));
        assertThat(entry.get(), is(equalTo(new IconOverrides.Entry("com.example.pack2", "ic_new"))));
        assertThat(IconOverrides.parse(overrides.serialize()), is(equalTo(overrides)));
    }

    @Test
    public void malformedLinesAreIgnored() {
        val raw = String.join("\n",
                "",
                "missing_tabs",
                "only_two\tfields",
                "too\tmany\tfields\there",
                "\tempty_component\tic_icon",
                "comp/.A\t\tic_icon",
                "comp/.B\tpack.name\t",
                "comp/.Valid\tcom.example.pack\tic_valid"
        );

        val parsed = IconOverrides.parse(raw);

        assertThat(parsed.isEmpty(), is(false));
        assertThat(parsed.get("comp/.Valid").isPresent(), is(true));
        assertThat(parsed.get("comp/.Valid").get(),
                is(equalTo(new IconOverrides.Entry("com.example.pack", "ic_valid"))));
        assertThat(parsed.get("comp/.A").isPresent(), is(false));
        assertThat(parsed.get("comp/.B").isPresent(), is(false));
    }

    @Test
    public void tabsAndNewlinesInInputDoNotBreakParsing() {
        val withControlChars = IconOverrides.empty()
                .with("comp/.App\t1", "pack\n1", "icon\r1");

        val reparsed = IconOverrides.parse(withControlChars.serialize());
        assertThat(reparsed, is(equalTo(withControlChars)));
        assertThat(reparsed.get("comp/.App1").isPresent(), is(true));

        val crlfInput = "\n\r\ncomp/.One\tpack.one\tic_one\r\n\ncomp/.Two\tpack.two\tic_two\r\n";
        val parsedCrlf = IconOverrides.parse(crlfInput);
        assertThat(parsedCrlf.get("comp/.One").isPresent(), is(true));
        assertThat(parsedCrlf.get("comp/.Two").isPresent(), is(true));
    }
}
