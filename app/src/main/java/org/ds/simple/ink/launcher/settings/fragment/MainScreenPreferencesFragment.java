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

package org.ds.simple.ink.launcher.settings.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.preference.Preference;

import org.ds.simple.ink.launcher.BaseLauncherActivity;
import org.ds.simple.ink.launcher.R;
import org.ds.simple.ink.launcher.settings.preference.SingleChoiceListPreference;
import org.ds.simple.ink.launcher.settings.ApplicationSettings;
import org.ds.simple.ink.launcher.settings.KeyAssignment;

import lombok.val;

public class MainScreenPreferencesFragment extends BasePreferencesFragment {

    @Override
    public void onCreatePreferences(final Bundle savedInstanceState, final String rootKey) {
        setPreferencesFromResource(R.xml.main_screen_preferences, rootKey);
        setupButtonPreference(R.string.next_page_button_key, true);
        setupButtonPreference(R.string.previous_page_button_key, false);
    }

    @Override
    public void onDisplayPreferenceDialog(final Preference preference) {
        if (preference instanceof SingleChoiceListPreference) {
            val key = preference.getKey();
            if (key.equals(getString(R.string.pinned_column_side_key))) {
                showFragment(new PinnedColumnSideFragment(key));
            }
        } else {
            super.onDisplayPreferenceDialog(preference);
        }
    }

    private void showFragment(final DialogFragment dialogFragment) {
        dialogFragment.setTargetFragment(this, 0);
        dialogFragment.show(getParentFragmentManager(), null);
    }

    private void setupButtonPreference(final int keyResId, final boolean isNext) {
        val preference = findPreference(getString(keyResId));
        if (preference == null) {
            return;
        }
        updateButtonSummary(preference, isNext);
        preference.setOnPreferenceClickListener(clicked -> {
            showKeyCaptureDialog(preference, isNext);
            return true;
        });
    }

    private void updateButtonSummary(final Preference preference, final boolean isNext) {
        val settings = getApplicationSettings();
        val assignment = isNext ? settings.getNextPageButton() : settings.getPreviousPageButton();
        preference.setSummary(formatSummary(assignment));
    }

    private String formatSummary(final KeyAssignment assignment) {
        if (!assignment.isAssigned()) {
            return getString(R.string.button_not_set);
        }
        if (assignment.getKeyCode() != KeyEvent.KEYCODE_UNKNOWN) {
            return KeyEvent.keyCodeToString(assignment.getKeyCode());
        }
        return getString(R.string.button_scan_code_summary, assignment.getScanCode());
    }

    @SuppressLint("InflateParams")
    private void showKeyCaptureDialog(final Preference preference, final boolean isNext) {
        val context = requireContext();
        val settings = getApplicationSettings();
        val inflater = LayoutInflater.from(context);

        val titleLayout = inflater.inflate(R.layout.select_dialog_title, null);
        final TextView titleText = titleLayout.findViewById(R.id.title_text);
        titleText.setText(preference.getTitle());

        val dialogView = inflater.inflate(R.layout.key_capture_dialog, null);
        final TextView messageView = dialogView.findViewById(R.id.key_capture_message);

        val dialog = new AlertDialog.Builder(context)
                .setCustomTitle(titleLayout)
                .setView(dialogView)
                .setNegativeButton(R.string.cancel_button, null)
                .setNeutralButton(R.string.clear_button, (d, which) -> {
                    saveAssignment(settings, isNext, KeyAssignment.UNASSIGNED);
                    updateButtonSummary(preference, isNext);
                })
                .create();

        dialog.setOnKeyListener((d, keyCode, event) -> {
            if (KeyAssignment.isForbiddenKey(keyCode)) {
                // Back is never assigned; let the dialog handle it so it closes as usual
                return false;
            }
            if (event.getAction() != KeyEvent.ACTION_DOWN || event.getRepeatCount() > 0) {
                return true;
            }
            val candidate = new KeyAssignment(keyCode, event.getScanCode());
            if (!candidate.isAssigned()) {
                return true;
            }
            val otherSlot = isNext ? settings.getPreviousPageButton() : settings.getNextPageButton();
            if (candidate.conflictsWith(otherSlot)) {
                messageView.setText(R.string.button_already_assigned);
                messageView.setVisibility(View.VISIBLE);
                return true;
            }
            saveAssignment(settings, isNext, candidate);
            updateButtonSummary(preference, isNext);
            dialog.dismiss();
            return true;
        });

        dialog.show();
    }

    private void saveAssignment(final ApplicationSettings settings, final boolean isNext, final KeyAssignment assignment) {
        if (isNext) {
            settings.setNextPageButton(assignment);
        } else {
            settings.setPreviousPageButton(assignment);
        }
    }

    private ApplicationSettings getApplicationSettings() {
        return ((BaseLauncherActivity) requireActivity()).getApplicationSettings();
    }
}