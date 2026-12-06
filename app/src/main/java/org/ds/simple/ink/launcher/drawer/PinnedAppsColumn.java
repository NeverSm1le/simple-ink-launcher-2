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

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.util.AttributeSet;
import android.widget.AbsListView;
import android.widget.ListView;

import androidx.core.content.ContextCompat;

import org.ds.simple.ink.launcher.BaseLauncherActivity;
import org.ds.simple.ink.launcher.R;
import org.ds.simple.ink.launcher.apps.ApplicationInfo;
import org.ds.simple.ink.launcher.common.ActivityTypeAware;
import org.ds.simple.ink.launcher.settings.ApplicationSettings.OnPinnedColumnSettingsChangeListener.PinnedColumnPreferences;

import java.util.List;

import lombok.NonNull;
import lombok.val;

public class PinnedAppsColumn extends ListView implements ActivityTypeAware {

    // The item view is square and must fit the icon plus its label: item width = icon size + 2 * this
    // value - the outer padding and separator, i.e. about icon size + 32dp.
    private static final int TOTAL_SIDE_PADDING_DP = 20;
    private static final int OUTER_PADDING_DP = 4;
    private static final int VERTICAL_PADDING_DP = 10;
    private static final int ITEM_SPACING_DP = 10;
    private static final int SEPARATOR_WIDTH_DP = 1;

    private final Paint separatorPaint = new Paint();
    private final int separatorWidthPx;
    private final int outerPaddingPx;
    private final int verticalPaddingPx;

    private PinnedColumnSide side = PinnedColumnSide.OFF;
    private boolean fillFromBottom = false;
    private int edgePaddingPx = 0;
    private boolean pendingScrollReset = false;

    public PinnedAppsColumn(final Context context, final AttributeSet attrs) {
        super(context, attrs);
        this.separatorWidthPx = Math.max(1, dpToPx(SEPARATOR_WIDTH_DP));
        this.outerPaddingPx = dpToPx(OUTER_PADDING_DP);
        this.verticalPaddingPx = dpToPx(VERTICAL_PADDING_DP);

        separatorPaint.setStyle(Paint.Style.FILL);
        separatorPaint.setColor(ContextCompat.getColor(context, R.color.divider));

        setDivider(new ColorDrawable(Color.TRANSPARENT));
        setDividerHeight(dpToPx(ITEM_SPACING_DP));
        setVerticalScrollBarEnabled(false);
        setSelector(android.R.color.transparent);
        setBackground(null);
        setClipToPadding(false);

        setOnItemClickListener(new StartSelectedActivity());
        setAdapter(new PinnedAppsAdapter(getContext()));

        val activity = getActivity(context, BaseLauncherActivity.class);
        if (activity != null) {
            setMultiChoiceModeListener(new PinnedItemActionModeListener(activity, getAdapter()::getItem));
            setChoiceMode(AbsListView.CHOICE_MODE_MULTIPLE_MODAL);
        }
    }

    public void setApplications(@NonNull final List<ApplicationInfo> applicationInfos) {
        getAdapter().setItems(applicationInfos);
        if (pendingScrollReset && !applicationInfos.isEmpty()) {
            setSelection(fillFromBottom ? applicationInfos.size() - 1 : 0);
            pendingScrollReset = false;
        }
    }

    public void setSide(@NonNull final PinnedColumnSide newSide) {
        if (this.side != newSide) {
            this.side = newSide;
            updatePadding();
            invalidate();
        }
    }

    public void applyPinnedColumnPreferences(@NonNull final PinnedColumnPreferences preferences) {
        val density = getResources().getDisplayMetrics().density;
        val iconSizePx = (int) (preferences.getIconSize() * density);
        getAdapter().setItemIconSize(iconSizePx);

        val newFillFromBottom = preferences.isFillFromBottom();
        if (this.fillFromBottom != newFillFromBottom) {
            this.fillFromBottom = newFillFromBottom;
            setStackFromBottom(newFillFromBottom);
            pendingScrollReset = true;
            if (getCount() > 0) {
                setSelection(newFillFromBottom ? getCount() - 1 : 0);
            }
        }

        this.edgePaddingPx = dpToPx(Math.max(0, preferences.getEdgePadding()));

        val sidePaddingPx = dpToPx(TOTAL_SIDE_PADDING_DP);
        val columnWidthPx = iconSizePx + 2 * sidePaddingPx + separatorWidthPx;

        updatePadding();
        val layoutParams = getLayoutParams();
        if (layoutParams != null && layoutParams.width != columnWidthPx) {
            layoutParams.width = columnWidthPx;
            setLayoutParams(layoutParams);
        }
    }

    private void updatePadding() {
        val leftPaddingPx = outerPaddingPx + (side == PinnedColumnSide.RIGHT ? separatorWidthPx : 0);
        val rightPaddingPx = outerPaddingPx + (side == PinnedColumnSide.LEFT ? separatorWidthPx : 0);
        val topPaddingPx = verticalPaddingPx + (fillFromBottom ? 0 : edgePaddingPx);
        val bottomPaddingPx = verticalPaddingPx + (fillFromBottom ? edgePaddingPx : 0);
        setPadding(leftPaddingPx, topPaddingPx, rightPaddingPx, bottomPaddingPx);
    }

    @Override
    protected void dispatchDraw(final Canvas canvas) {
        super.dispatchDraw(canvas);
        if (side == PinnedColumnSide.LEFT) {
            canvas.drawRect(getWidth() - separatorWidthPx, 0, getWidth(), getHeight(), separatorPaint);
        } else if (side == PinnedColumnSide.RIGHT) {
            canvas.drawRect(0, 0, separatorWidthPx, getHeight(), separatorPaint);
        }
    }

    @Override
    public PinnedAppsAdapter getAdapter() {
        return (PinnedAppsAdapter) super.getAdapter();
    }

    private int dpToPx(final int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
