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

package org.ds.simple.ink.launcher;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import org.ds.simple.ink.launcher.apps.ApplicationInfo;
import org.ds.simple.ink.launcher.apps.IconCatalog;
import org.ds.simple.ink.launcher.apps.IconPackCatalogLoader;
import org.ds.simple.ink.launcher.apps.IconPackDrawableLoader;
import org.ds.simple.ink.launcher.utils.ComponentNameUtils;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import lombok.NonNull;
import lombok.val;

import static org.ds.simple.ink.launcher.utils.Exceptions.execute;

public class IconPickerActivity extends BaseLauncherActivity {

    public static final String EXTRA_COMPONENT_FLATTEN_NAME = "component_flatten_name";
    public static final String EXTRA_APP_LABEL = "app_label";
    private static final String STATE_SELECTED_PACK_PACKAGE = "selected_pack_package";

    private String componentFlattenName;
    private String selectedPackPackage;
    private Resources selectedPackResources;
    private IconCatalog currentCatalog = IconCatalog.empty();
    private List<ApplicationInfo> installedPacks = Collections.emptyList();

    private TextView packNameView;
    private Button changePackButton;
    private EditText filterInput;
    private GridView iconsGrid;
    private TextView emptyMessageView;
    private IconGridAdapter gridAdapter;

    private LoadPackIconsTask loadTask;
    private AlertDialog packDialog;

    public static Intent createIntent(@NonNull final Context context, @NonNull final ApplicationInfo app) {
        val intent = new Intent(context, IconPickerActivity.class);
        intent.putExtra(EXTRA_COMPONENT_FLATTEN_NAME, app.getFlattenName());
        intent.putExtra(EXTRA_APP_LABEL, app.getLabel());
        return intent;
    }

    @Override
    protected void onCreate(final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.icon_picker);
        applySystemBarInsets(findViewById(R.id.icon_picker_root));

        componentFlattenName = getIntent().getStringExtra(EXTRA_COMPONENT_FLATTEN_NAME);
        val appLabel = getIntent().getStringExtra(EXTRA_APP_LABEL);
        if (componentFlattenName == null || componentFlattenName.isEmpty()) {
            finish();
            return;
        }

        val previewIcon = (ImageView) findViewById(R.id.icon_picker_preview);
        val appLabelView = (TextView) findViewById(R.id.icon_picker_app_label);
        val defaultIconButton = (Button) findViewById(R.id.icon_picker_default_button);
        packNameView = findViewById(R.id.icon_picker_pack_name);
        changePackButton = findViewById(R.id.icon_picker_change_pack_button);
        filterInput = findViewById(R.id.icon_picker_filter);
        iconsGrid = findViewById(R.id.icon_picker_grid);
        emptyMessageView = findViewById(R.id.icon_picker_empty_message);

        appLabelView.setText(appLabel != null ? appLabel : "");
        previewIcon.setImageDrawable(resolveCurrentAppIcon());

        val hasOverride = getApplicationSettings().getIconOverrides().get(componentFlattenName).isPresent();
        defaultIconButton.setVisibility(hasOverride ? View.VISIBLE : View.GONE);
        defaultIconButton.setOnClickListener(v -> {
            getApplicationSettings().clearIconOverride(componentFlattenName);
            finish();
        });

        gridAdapter = new IconGridAdapter(this);
        iconsGrid.setAdapter(gridAdapter);
        iconsGrid.setOnItemClickListener((parent, view, position, id) -> {
            val drawableName = gridAdapter.getItem(position);
            if (drawableName != null && selectedPackPackage != null) {
                getApplicationSettings().setIconOverride(componentFlattenName, selectedPackPackage, drawableName);
                finish();
            }
        });

        filterInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(final CharSequence s, final int start, final int count, final int after) {
            }

            @Override
            public void onTextChanged(final CharSequence s, final int start, final int before, final int count) {
                applyFilter(s != null ? s.toString() : "");
            }

            @Override
            public void afterTextChanged(final Editable s) {
            }
        });

        installedPacks = loadInstalledPacks();
        if (installedPacks.isEmpty()) {
            packNameView.setText(R.string.icon_picker_no_packs);
            changePackButton.setEnabled(false);
            filterInput.setEnabled(false);
            showEmptyMessage(R.string.icon_picker_no_packs);
            return;
        }

        changePackButton.setOnClickListener(v -> showChangePackDialog());

        val restoredPack = (savedInstanceState != null)
                ? savedInstanceState.getString(STATE_SELECTED_PACK_PACKAGE)
                : null;
        selectPack(resolveInitialPack(restoredPack));
    }

    @Override
    protected void onSaveInstanceState(@NonNull final Bundle outState) {
        super.onSaveInstanceState(outState);
        if (selectedPackPackage != null) {
            outState.putString(STATE_SELECTED_PACK_PACKAGE, selectedPackPackage);
        }
    }

    @Override
    protected void onDestroy() {
        if (loadTask != null) {
            loadTask.cancel(true);
            loadTask = null;
        }
        if (packDialog != null && packDialog.isShowing()) {
            packDialog.dismiss();
            packDialog = null;
        }
        super.onDestroy();
    }

    private Drawable resolveCurrentAppIcon() {
        val override = getApplicationSettings().getIconOverrides().get(componentFlattenName);
        if (override.isPresent()) {
            val entry = override.get();
            val custom = IconPackDrawableLoader.loadDrawable(
                    getPackageManager(), entry.getPackageName(), entry.getDrawableName());
            if (custom.isPresent()) {
                return custom.get();
            }
        }
        for (val app : getApplicationRepository().listAll(false)) {
            if (componentFlattenName.equals(app.getFlattenName())) {
                return app.getIcon();
            }
        }
        val component = ComponentNameUtils.fromFlattenString(componentFlattenName);
        return execute(() -> getPackageManager().getActivityIcon(component)).orNull();
    }

    private List<ApplicationInfo> loadInstalledPacks() {
        val packs = new ArrayList<ApplicationInfo>();
        for (val theme : getIconsThemeRepository().getAvailableThemes()) {
            if (!ComponentNameUtils.DUMMY_COMPONENT.equals(theme.getComponentName())) {
                packs.add(theme);
            }
        }
        return packs;
    }

    private ApplicationInfo resolveInitialPack(final String restoredPackPackage) {
        if (restoredPackPackage != null) {
            val restored = findPackByPackage(restoredPackPackage);
            if (restored != null) {
                return restored;
            }
        }
        val override = getApplicationSettings().getIconOverrides().get(componentFlattenName);
        if (override.isPresent()) {
            val overridePack = findPackByPackage(override.get().getPackageName());
            if (overridePack != null) {
                return overridePack;
            }
        }
        val activeThemePackage = getApplicationSettings().getIconsTheme();
        if (!activeThemePackage.isEmpty()) {
            val activePack = findPackByPackage(activeThemePackage);
            if (activePack != null) {
                return activePack;
            }
        }
        return installedPacks.get(0);
    }

    private ApplicationInfo findPackByPackage(final String packageName) {
        for (val pack : installedPacks) {
            if (packageName.equals(pack.getComponentName().getPackageName())) {
                return pack;
            }
        }
        return null;
    }

    private void selectPack(@NonNull final ApplicationInfo pack) {
        selectedPackPackage = pack.getComponentName().getPackageName();
        selectedPackResources = IconPackDrawableLoader.loadPackResources(getPackageManager(), selectedPackPackage);
        packNameView.setText(pack.getLabel());
        currentCatalog = IconCatalog.empty();
        gridAdapter.setIcons(selectedPackPackage, selectedPackResources, Collections.emptyList());

        if (loadTask != null) {
            loadTask.cancel(true);
        }
        loadTask = new LoadPackIconsTask(this, selectedPackPackage);
        loadTask.execute();
    }

    private void showChangePackDialog() {
        if (installedPacks.isEmpty()) {
            return;
        }
        val labels = new CharSequence[installedPacks.size()];
        int checkedIndex = 0;
        for (int i = 0; i < installedPacks.size(); i++) {
            val pack = installedPacks.get(i);
            labels[i] = pack.getLabel();
            if (pack.getComponentName().getPackageName().equals(selectedPackPackage)) {
                checkedIndex = i;
            }
        }
        packDialog = new AlertDialog.Builder(this)
                .setTitle(R.string.icon_picker_change_pack)
                .setSingleChoiceItems(labels, checkedIndex, (dialog, which) -> {
                    dialog.dismiss();
                    selectPack(installedPacks.get(which));
                })
                .setNegativeButton(R.string.cancel_button, null)
                .show();
    }

    private void applyFilter(final String query) {
        val filtered = currentCatalog.filter(query);
        gridAdapter.setIcons(selectedPackPackage, selectedPackResources, filtered);
        if (filtered.isEmpty()) {
            showEmptyMessage(R.string.icon_picker_no_icons);
        } else {
            emptyMessageView.setVisibility(View.GONE);
            iconsGrid.setVisibility(View.VISIBLE);
        }
    }

    private void showEmptyMessage(final int messageResId) {
        iconsGrid.setVisibility(View.GONE);
        emptyMessageView.setText(messageResId);
        emptyMessageView.setVisibility(View.VISIBLE);
    }

    private static class LoadPackIconsTask extends AsyncTask<Void, Void, IconCatalog> {

        private final WeakReference<IconPickerActivity> activityRef;
        private final IconPackCatalogLoader catalogLoader;
        private final String targetPackageName;

        private LoadPackIconsTask(final IconPickerActivity activity, final String targetPackageName) {
            this.activityRef = new WeakReference<>(activity);
            this.catalogLoader = IconPackCatalogLoader.from(activity);
            this.targetPackageName = targetPackageName;
        }

        @Override
        protected IconCatalog doInBackground(final Void... voids) {
            if (isCancelled()) {
                return null;
            }
            return catalogLoader.loadCatalog(targetPackageName);
        }

        @Override
        protected void onPostExecute(final IconCatalog catalog) {
            val activity = activityRef.get();
            if (activity == null || activity.isFinishing() || activity.isDestroyed() || isCancelled()) {
                return;
            }
            if (!targetPackageName.equals(activity.selectedPackPackage)) {
                return;
            }
            activity.currentCatalog = (catalog != null) ? catalog : IconCatalog.empty();
            val query = activity.filterInput.getText() != null
                    ? activity.filterInput.getText().toString()
                    : "";
            activity.applyFilter(query);
        }
    }

    private static class IconGridAdapter extends BaseAdapter {

        private final LayoutInflater inflater;
        private String packPackageName;
        private Resources packResources;
        private List<String> iconNames = Collections.emptyList();

        private IconGridAdapter(final Context context) {
            this.inflater = LayoutInflater.from(context);
        }

        private void setIcons(final String packPackageName,
                              final Resources packResources,
                              final List<String> iconNames) {
            this.packPackageName = packPackageName;
            this.packResources = packResources;
            this.iconNames = iconNames;
            notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return iconNames.size();
        }

        @Override
        public String getItem(final int position) {
            return iconNames.get(position);
        }

        @Override
        public long getItemId(final int position) {
            return position;
        }

        @Override
        public View getView(final int position, final View convertView, final ViewGroup parent) {
            View view = convertView;
            ViewHolder holder;
            if (view == null) {
                view = inflater.inflate(R.layout.icon_picker_item, parent, false);
                holder = new ViewHolder(view.findViewById(R.id.icon_picker_item_image));
                view.setTag(holder);
            } else {
                holder = (ViewHolder) view.getTag();
            }

            val drawableName = iconNames.get(position);
            val drawable = (packResources != null && packPackageName != null)
                    ? IconPackDrawableLoader.loadDrawable(packResources, packPackageName, drawableName).orNull()
                    : null;
            holder.imageView.setImageDrawable(drawable);
            return view;
        }

        private static class ViewHolder {
            private final ImageView imageView;

            private ViewHolder(final ImageView imageView) {
                this.imageView = imageView;
            }
        }
    }
}
