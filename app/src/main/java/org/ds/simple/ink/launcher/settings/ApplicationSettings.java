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

package org.ds.simple.ink.launcher.settings;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.view.KeyEvent;

import com.google.common.collect.ImmutableSet;

import org.ds.simple.ink.launcher.R;
import org.ds.simple.ink.launcher.apps.ApplicationInfo;
import org.ds.simple.ink.launcher.apps.IconOverrides;
import org.ds.simple.ink.launcher.drawer.PinnedApplications;
import org.ds.simple.ink.launcher.drawer.PinnedColumnSide;
import org.ds.simple.ink.launcher.settings.ApplicationSettings.OnMainScreenSettingsChangeListener.MainScreenPreferences;
import org.ds.simple.ink.launcher.settings.ApplicationSettings.OnPinnedColumnSettingsChangeListener.PinnedColumnPreferences;
import org.ds.simple.ink.launcher.sorting.SortingStrategies;
import org.ds.simple.ink.launcher.sorting.SortingStrategyName;
import org.ds.simple.ink.launcher.toolbar.ToolbarLocationName;
import org.ds.simple.ink.launcher.utils.ComponentNameUtils;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import lombok.NonNull;
import lombok.Value;
import lombok.val;

import static androidx.preference.PreferenceManager.getDefaultSharedPreferences;
import static com.google.common.collect.Sets.newHashSet;
import static org.ds.simple.ink.launcher.sorting.SortingStrategyName.READER_APP_FIRST;

public class ApplicationSettings implements SharedPreferences.OnSharedPreferenceChangeListener {

    public interface OnIconsThemeChangeListener {

        /**
         * Called after icon theme selection is changed.
         */
        void iconsThemeChanged(final String packageName);
    }

    public interface OnSortingStrategyChangeListener {

        /**
         * Called after application drawer sorting strategy is changed.
         */
        void sortingStrategyChanged(final Comparator<ApplicationInfo> newStrategy);
    }

    public interface OnHideApplicationsChangeListener {

        /**
         * Called after a list of applications which should not be visible on application drawer is changed.
         */
        void hideApplicationsPreferenceChanged(final Set<String> newComponentFlattenNames);
    }

    public interface OnWifiSwitchEnabledChangeListener {

        /**
         * Called after toolbar's wifi switch is enabled or disabled.
         */
        void wifiSwitchEnabled(final boolean whetherEnabled);
    }

    public interface OnBacklightSwitchEnabledChangeListener {


        /**
         * Called after toolbar's backlight switch is enabled or disabled.
         */
        void backlightSwitchEnabled(final boolean whetherEnabled);
    }

    public interface OnToolbarLocationChangeListener {

        /**
         * Called after toolbar changes its location from top <-> bottom.
         */
        void toolbarLocationChanged(final ToolbarLocationName newLocation);
    }

    public interface OnMainScreenSettingsChangeListener {

        /**
         * Called after application grid attributes have changed.
         */
        void mainScreenPreferencesChanged(final MainScreenPreferences newPreferences);

        @Value
        class MainScreenPreferences {
            private int columns;
            private int iconSize;
        }
    }

    public interface OnPinnedColumnSideChangeListener {

        /**
         * Called after pinned apps column side changes between OFF, LEFT, and RIGHT.
         */
        void pinnedColumnSideChanged(final PinnedColumnSide newSide);
    }

    public interface OnPinnedApplicationsChangeListener {

        /**
         * Called after the ordered list of pinned applications changes.
         */
        void pinnedApplicationsChanged(final PinnedApplications newPinnedApplications);
    }

    public interface OnPinnedColumnSettingsChangeListener {

        /**
         * Called after pinned apps column icon size, direction, or edge padding have changed.
         */
        void pinnedColumnPreferencesChanged(final PinnedColumnPreferences newPreferences);

        @Value
        class PinnedColumnPreferences {
            private int iconSize;
            private boolean fillFromBottom;
            private int edgePadding;
        }
    }

    public interface OnIconOverridesChangeListener {

        /**
         * Called after per-app custom icon overrides change.
         */
        void iconOverridesChanged(final IconOverrides newIconOverrides);
    }

    private final SortingStrategies sortingStrategies;
    private final SharedPreferences sharedPreferences;

    private final String iconsThemeKey;
    private final String iconOverridesKey;
    private final String iconOverridesDefault;

    private final String defaultReaderAppKey;
    private final String defaultReaderAppDefault;

    private final String hiddenApplicationsKey;
    private final Set<String> hiddenApplicationsDefault;

    private final String sortingStrategyKey;
    private final String sortingStrategyDefault;

    private final String autoStartReaderAppKey;
    private final boolean autoStartReaderAppDefault;

    private final String showWifiSwitchKey;
    private final boolean showWifiSwitchDefault;

    private final String showBacklightSwitchKey;
    private final boolean showBacklightSwitchDefault;

    private final String toolbarLocationKey;
    private final String toolbarLocationDefault;

    private final String mainScreenColumnsKey;
    private final int mainScreenColumnsDefault;

    private final String mainScreenIconsSizeKey;
    private final int mainScreenIconsSizeDefault;

    private final String pinnedColumnSideKey;
    private final String pinnedColumnSideDefault;

    private final String pinnedApplicationsKey;
    private final String pinnedApplicationsDefault;

    private final String pinnedColumnIconsSizeKey;
    private final int pinnedColumnIconsSizeDefault;

    private final String pinnedColumnFillFromBottomKey;
    private final boolean pinnedColumnFillFromBottomDefault;

    private final String pinnedColumnEdgePaddingKey;
    private final int pinnedColumnEdgePaddingDefault;

    private final String nextPageButtonKeyCodeKey;
    private final String nextPageButtonScanCodeKey;

    private final String previousPageButtonKeyCodeKey;
    private final String previousPageButtonScanCodeKey;

    private final Set<String> mainScreenPreferenceKeys = new HashSet<>();
    private final Set<String> pinnedColumnPreferenceKeys = new HashSet<>();

    private final Map<OnIconsThemeChangeListener, Object> iconsThemeChangeListeners = new WeakHashMap<>();
    private final Map<OnSortingStrategyChangeListener, Object> sortingStrategyListeners = new WeakHashMap<>();
    private final Map<OnToolbarLocationChangeListener, Object> toolbarLocationChangeListeners = new WeakHashMap<>();
    private final Map<OnHideApplicationsChangeListener, Object> hideApplicationsChangeListeners = new WeakHashMap<>();
    private final Map<OnWifiSwitchEnabledChangeListener, Object> wifiSwitchEnabledChangeListeners = new WeakHashMap<>();
    private final Map<OnMainScreenSettingsChangeListener, Object> mainScreenSettingsChangeListeners = new WeakHashMap<>();
    private final Map<OnBacklightSwitchEnabledChangeListener, Object> backlightSwitchEnabledChangeListeners = new WeakHashMap<>();
    private final Map<OnPinnedColumnSideChangeListener, Object> pinnedColumnSideChangeListeners = new WeakHashMap<>();
    private final Map<OnPinnedApplicationsChangeListener, Object> pinnedApplicationsChangeListeners = new WeakHashMap<>();
    private final Map<OnPinnedColumnSettingsChangeListener, Object> pinnedColumnSettingsChangeListeners = new WeakHashMap<>();
    private final Map<OnIconOverridesChangeListener, Object> iconOverridesChangeListeners = new WeakHashMap<>();

    private ApplicationSettings(@NonNull final Resources resources, @NonNull final SharedPreferences sharedPreferences) {
        this.sortingStrategies = new SortingStrategies(this::getDefaultReaderApplication);
        this.sharedPreferences = sharedPreferences;

        this.iconsThemeKey = resources.getString(R.string.icons_theme_key);
        this.iconOverridesKey = resources.getString(R.string.icon_overrides_key);
        this.iconOverridesDefault = "";
        this.defaultReaderAppKey = resources.getString(R.string.default_reader_app_key);
        this.defaultReaderAppDefault = resources.getString(R.string.default_reader_app_default_value);

        this.hiddenApplicationsKey = resources.getString(R.string.hidden_applications_key);
        this.hiddenApplicationsDefault = ImmutableSet.of();

        this.sortingStrategyKey = resources.getString(R.string.sorting_strategy_key);
        this.sortingStrategyDefault = resources.getString(R.string.sorting_strategy_default_value);

        this.autoStartReaderAppKey = resources.getString(R.string.auto_start_reader_app_key);
        this.autoStartReaderAppDefault = resources.getBoolean(R.bool.auto_start_reader_app_default_value);

        this.showWifiSwitchKey = resources.getString(R.string.show_wifi_switch_key);
        this.showWifiSwitchDefault = resources.getBoolean(R.bool.show_wifi_switch_default_value);

        this.showBacklightSwitchKey = resources.getString(R.string.show_backlight_switch_key);
        this.showBacklightSwitchDefault = resources.getBoolean(R.bool.show_backlight_switch_default_value);

        this.toolbarLocationKey = resources.getString(R.string.toolbar_location_key);
        this.toolbarLocationDefault = resources.getString(R.string.toolbar_location_default_value);

        this.mainScreenColumnsKey = resources.getString(R.string.main_screen_columns_key);
        this.mainScreenColumnsDefault = resources.getInteger(R.integer.main_screen_columns_default_value);

        this.mainScreenIconsSizeKey = resources.getString(R.string.main_screen_icons_size_key);
        this.mainScreenIconsSizeDefault = resources.getInteger(R.integer.main_screen_icons_size_default_value);

        this.pinnedColumnSideKey = resources.getString(R.string.pinned_column_side_key);
        this.pinnedColumnSideDefault = resources.getString(R.string.pinned_column_side_default_value);

        this.pinnedApplicationsKey = resources.getString(R.string.pinned_applications_key);
        this.pinnedApplicationsDefault = "";

        this.pinnedColumnIconsSizeKey = resources.getString(R.string.pinned_column_icons_size_key);
        this.pinnedColumnIconsSizeDefault = resources.getInteger(R.integer.pinned_column_icons_size_default_value);

        this.pinnedColumnFillFromBottomKey = resources.getString(R.string.pinned_column_fill_from_bottom_key);
        this.pinnedColumnFillFromBottomDefault = resources.getBoolean(R.bool.pinned_column_fill_from_bottom_default_value);

        this.pinnedColumnEdgePaddingKey = resources.getString(R.string.pinned_column_edge_padding_key);
        this.pinnedColumnEdgePaddingDefault = resources.getInteger(R.integer.pinned_column_edge_padding_default_value);

        this.nextPageButtonKeyCodeKey = resources.getString(R.string.next_page_button_key_code_key);
        this.nextPageButtonScanCodeKey = resources.getString(R.string.next_page_button_scan_code_key);

        this.previousPageButtonKeyCodeKey = resources.getString(R.string.previous_page_button_key_code_key);
        this.previousPageButtonScanCodeKey = resources.getString(R.string.previous_page_button_scan_code_key);

        mainScreenPreferenceKeys.add(mainScreenColumnsKey);
        mainScreenPreferenceKeys.add(mainScreenIconsSizeKey);

        pinnedColumnPreferenceKeys.add(pinnedColumnIconsSizeKey);
        pinnedColumnPreferenceKeys.add(pinnedColumnFillFromBottomKey);
        pinnedColumnPreferenceKeys.add(pinnedColumnEdgePaddingKey);
    }

    public Comparator<ApplicationInfo> getSortingStrategy() {
        return sortingStrategies.forName(getSortingStrategyName());
    }

    public Set<String> getHiddenApplications() {
        return sharedPreferences.getStringSet(hiddenApplicationsKey, hiddenApplicationsDefault);
    }

    public boolean showWifiSwitch() {
        return sharedPreferences.getBoolean(showWifiSwitchKey, showWifiSwitchDefault);
    }

    public boolean showBacklightSwitch() {
        return sharedPreferences.getBoolean(showBacklightSwitchKey, showBacklightSwitchDefault);
    }

    public boolean isReaderApplicationAutoStartEnabled() {
        return sharedPreferences.getBoolean(autoStartReaderAppKey, autoStartReaderAppDefault);
    }

    public String getIconsTheme() {
        val flattenComponentName = sharedPreferences.getString(iconsThemeKey, "");
        return ComponentNameUtils.packageNameFrom(flattenComponentName);
    }

    public IconOverrides getIconOverrides() {
        val serialized = sharedPreferences.getString(iconOverridesKey, iconOverridesDefault);
        return IconOverrides.parse(serialized);
    }

    public void setIconOverride(@NonNull final String flattenComponentName,
                                @NonNull final String packPackageName,
                                @NonNull final String drawableName) {
        val updated = getIconOverrides().with(flattenComponentName, packPackageName, drawableName);
        sharedPreferences.edit()
                .putString(iconOverridesKey, updated.serialize())
                .apply();
    }

    public void clearIconOverride(@NonNull final String flattenComponentName) {
        val updated = getIconOverrides().without(flattenComponentName);
        sharedPreferences.edit()
                .putString(iconOverridesKey, updated.serialize())
                .apply();
    }

    public ComponentName getDefaultReaderApplicationComponentName() {
        val flattenComponentName = getDefaultReaderApplication();
        return ComponentNameUtils.fromFlattenString(flattenComponentName);
    }

    public ToolbarLocationName getToolbarLocation() {
        val toolbarLocation = sharedPreferences.getString(toolbarLocationKey, toolbarLocationDefault);
        return ToolbarLocationName.valueOf(toolbarLocation);
    }

    public MainScreenPreferences getMainScreenPreferences() {
        val columns = sharedPreferences.getInt(mainScreenColumnsKey, mainScreenColumnsDefault);
        val iconsSize = sharedPreferences.getInt(mainScreenIconsSizeKey, mainScreenIconsSizeDefault);
        return new MainScreenPreferences(columns, iconsSize);
    }

    public PinnedColumnSide getPinnedColumnSide() {
        val side = sharedPreferences.getString(pinnedColumnSideKey, pinnedColumnSideDefault);
        return PinnedColumnSide.valueOf(side);
    }

    public PinnedApplications getPinnedApplications() {
        val serialized = sharedPreferences.getString(pinnedApplicationsKey, pinnedApplicationsDefault);
        return PinnedApplications.parse(serialized);
    }

    public PinnedColumnPreferences getPinnedColumnPreferences() {
        val iconSize = sharedPreferences.getInt(pinnedColumnIconsSizeKey, pinnedColumnIconsSizeDefault);
        val fillFromBottom = sharedPreferences.getBoolean(pinnedColumnFillFromBottomKey, pinnedColumnFillFromBottomDefault);
        val edgePadding = sharedPreferences.getInt(pinnedColumnEdgePaddingKey, pinnedColumnEdgePaddingDefault);
        return new PinnedColumnPreferences(iconSize, fillFromBottom, edgePadding);
    }

    public void pinApplications(@NonNull final Collection<String> flattenComponentNames) {
        val updated = getPinnedApplications().add(flattenComponentNames);
        sharedPreferences.edit()
                .putString(pinnedApplicationsKey, updated.serialize())
                .apply();
    }

    public void unpinApplications(@NonNull final Collection<String> flattenComponentNames) {
        val updated = getPinnedApplications().remove(flattenComponentNames);
        sharedPreferences.edit()
                .putString(pinnedApplicationsKey, updated.serialize())
                .apply();
    }

    public KeyAssignment getNextPageButton() {
        val keyCode = sharedPreferences.getInt(nextPageButtonKeyCodeKey, KeyEvent.KEYCODE_UNKNOWN);
        val scanCode = sharedPreferences.getInt(nextPageButtonScanCodeKey, 0);
        return new KeyAssignment(keyCode, scanCode);
    }

    public void setNextPageButton(@NonNull final KeyAssignment assignment) {
        sharedPreferences.edit()
                .putInt(nextPageButtonKeyCodeKey, assignment.getKeyCode())
                .putInt(nextPageButtonScanCodeKey, assignment.getScanCode())
                .apply();
    }

    public KeyAssignment getPreviousPageButton() {
        val keyCode = sharedPreferences.getInt(previousPageButtonKeyCodeKey, KeyEvent.KEYCODE_UNKNOWN);
        val scanCode = sharedPreferences.getInt(previousPageButtonScanCodeKey, 0);
        return new KeyAssignment(keyCode, scanCode);
    }

    public void setPreviousPageButton(@NonNull final KeyAssignment assignment) {
        sharedPreferences.edit()
                .putInt(previousPageButtonKeyCodeKey, assignment.getKeyCode())
                .putInt(previousPageButtonScanCodeKey, assignment.getScanCode())
                .apply();
    }

    private String getDefaultReaderApplication() {
        return sharedPreferences.getString(defaultReaderAppKey, defaultReaderAppDefault);
    }

    private SortingStrategyName getSortingStrategyName() {
        return SortingStrategyName.valueOf(sharedPreferences.getString(sortingStrategyKey, sortingStrategyDefault));
    }

    @SuppressWarnings("ConstantConditions")
    public void registerIconsThemeChangeListener(@NonNull final OnIconsThemeChangeListener listener) {
        iconsThemeChangeListeners.put(listener, null);
    }

    @SuppressWarnings("ConstantConditions")
    public void registerSortingStrategyChangeListener(@NonNull final OnSortingStrategyChangeListener listener) {
        sortingStrategyListeners.put(listener, null);
    }

    @SuppressWarnings("ConstantConditions")
    public void registerWifiSwitchEnabledChangeListener(@NonNull final OnWifiSwitchEnabledChangeListener listener) {
        wifiSwitchEnabledChangeListeners.put(listener, null);
    }

    @SuppressWarnings("ConstantConditions")
    public void registerBacklightSwitchEnabledChangeListener(@NonNull final OnBacklightSwitchEnabledChangeListener listener) {
        backlightSwitchEnabledChangeListeners.put(listener, null);
    }

    @SuppressWarnings("ConstantConditions")
    public void registerHideApplicationsChangeListener(@NonNull final OnHideApplicationsChangeListener listener) {
        hideApplicationsChangeListeners.put(listener, null);
    }

    @SuppressWarnings("ConstantConditions")
    public void registerToolbarLocationChangeListener(@NonNull final OnToolbarLocationChangeListener listener) {
        toolbarLocationChangeListeners.put(listener, null);
    }

    @SuppressWarnings("ConstantConditions")
    public void registerMainScreenPreferencesChangeListener(@NonNull final OnMainScreenSettingsChangeListener listener) {
        mainScreenSettingsChangeListeners.put(listener, null);
    }

    @SuppressWarnings("ConstantConditions")
    public void registerPinnedColumnSideChangeListener(@NonNull final OnPinnedColumnSideChangeListener listener) {
        pinnedColumnSideChangeListeners.put(listener, null);
    }

    @SuppressWarnings("ConstantConditions")
    public void registerPinnedApplicationsChangeListener(@NonNull final OnPinnedApplicationsChangeListener listener) {
        pinnedApplicationsChangeListeners.put(listener, null);
    }

    @SuppressWarnings("ConstantConditions")
    public void registerPinnedColumnPreferencesChangeListener(@NonNull final OnPinnedColumnSettingsChangeListener listener) {
        pinnedColumnSettingsChangeListeners.put(listener, null);
    }

    @SuppressWarnings("ConstantConditions")
    public void registerIconOverridesChangeListener(@NonNull final OnIconOverridesChangeListener listener) {
        iconOverridesChangeListeners.put(listener, null);
    }

    public void notifyApplicationRemoved(final String packageName) {
        if (getIconsTheme().equals(packageName)) {
            val edit = sharedPreferences.edit();
            edit.putString(iconsThemeKey, "");
            edit.apply();
        }
    }

    public void notifyNewHiddenApplications(@NonNull final Set<String> flattenComponentNames) {
        val hiddenApplications = newHashSet(getHiddenApplications());
        hiddenApplications.addAll(flattenComponentNames);

        val edit = sharedPreferences.edit();
        edit.putStringSet(hiddenApplicationsKey, hiddenApplications);
        edit.apply();
    }

    @Override
    public void onSharedPreferenceChanged(final SharedPreferences sharedPreferences, final String key) {
        if (key == null) {
            // Android 11+ passes a null key when the preferences are cleared
            return;
        }
        if (key.equals(iconsThemeKey)) {
            notifyIconsThemeChanged(getIconsTheme());
        }

        if (key.equals(iconOverridesKey)) {
            notifyIconOverridesChanged(getIconOverrides());
        }

        if (key.equals(toolbarLocationKey)) {
            notifyToolbarLocationChanged(getToolbarLocation());
        }

        if (key.equals(showWifiSwitchKey)) {
            notifyWifiSwitchEnabledChanged(showWifiSwitch());
        }

        if (key.equals(sortingStrategyKey)) {
            notifySortingStrategyChanged(getSortingStrategy());
        }

        if (key.equals(hiddenApplicationsKey)) {
            notifyHideApplicationsChanged(getHiddenApplications());
        }

        if (key.equals(showBacklightSwitchKey)) {
            notifyBacklightSwitchEnabledChanged(showBacklightSwitch());
        }

        if (mainScreenPreferenceKeys.contains(key)) {
            notifyMainScreenPreferencesChanged(getMainScreenPreferences());
        }

        if (key.equals(defaultReaderAppKey) && READER_APP_FIRST == getSortingStrategyName()) {
            notifySortingStrategyChanged(getSortingStrategy());
        }

        if (key.equals(pinnedColumnSideKey)) {
            notifyPinnedColumnSideChanged(getPinnedColumnSide());
        }

        if (key.equals(pinnedApplicationsKey)) {
            notifyPinnedApplicationsChanged(getPinnedApplications());
        }

        if (pinnedColumnPreferenceKeys.contains(key)) {
            notifyPinnedColumnPreferencesChanged(getPinnedColumnPreferences());
        }
    }

    private void notifyIconsThemeChanged(final String newPackageName) {
        for (val listener : iconsThemeChangeListeners.keySet()) {
            listener.iconsThemeChanged(newPackageName);
        }
    }

    private void notifySortingStrategyChanged(final Comparator<ApplicationInfo> newStrategy) {
        for (val listener : sortingStrategyListeners.keySet()) {
            listener.sortingStrategyChanged(newStrategy);
        }
    }

    private void notifyHideApplicationsChanged(final Set<String> newComponentFlattenNames) {
        for (val listener : hideApplicationsChangeListeners.keySet()) {
            listener.hideApplicationsPreferenceChanged(newComponentFlattenNames);
        }
    }

    private void notifyWifiSwitchEnabledChanged(final boolean whetherEnabled) {
        for (val listener : wifiSwitchEnabledChangeListeners.keySet()) {
            listener.wifiSwitchEnabled(whetherEnabled);
        }
    }

    private void notifyBacklightSwitchEnabledChanged(final boolean whetherEnabled) {
        for (val listener : backlightSwitchEnabledChangeListeners.keySet()) {
            listener.backlightSwitchEnabled(whetherEnabled);
        }
    }

    private void notifyToolbarLocationChanged(final ToolbarLocationName newLocation) {
        for (val listener : toolbarLocationChangeListeners.keySet()) {
            listener.toolbarLocationChanged(newLocation);
        }
    }

    private void notifyMainScreenPreferencesChanged(final MainScreenPreferences newPreferences) {
        for (val listener : mainScreenSettingsChangeListeners.keySet()) {
            listener.mainScreenPreferencesChanged(newPreferences);
        }
    }

    private void notifyPinnedColumnSideChanged(final PinnedColumnSide newSide) {
        for (val listener : pinnedColumnSideChangeListeners.keySet()) {
            listener.pinnedColumnSideChanged(newSide);
        }
    }

    private void notifyPinnedApplicationsChanged(final PinnedApplications newPinnedApplications) {
        for (val listener : pinnedApplicationsChangeListeners.keySet()) {
            listener.pinnedApplicationsChanged(newPinnedApplications);
        }
    }

    private void notifyPinnedColumnPreferencesChanged(final PinnedColumnPreferences newPreferences) {
        for (val listener : pinnedColumnSettingsChangeListeners.keySet()) {
            listener.pinnedColumnPreferencesChanged(newPreferences);
        }
    }

    private void notifyIconOverridesChanged(final IconOverrides newIconOverrides) {
        for (val listener : iconOverridesChangeListeners.keySet()) {
            listener.iconOverridesChanged(newIconOverrides);
        }
    }

    public static ApplicationSettings from(@NonNull final Context context) {
        return new ApplicationSettings(context.getResources(), getDefaultSharedPreferences(context));
    }
}