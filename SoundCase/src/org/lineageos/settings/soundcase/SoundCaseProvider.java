/*
 * Copyright (C) 2026 The LineageOS Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.soundcase;

import android.os.FileUtils;
import android.os.SystemProperties;
import android.os.UEventObserver;

import com.android.settingslib.drawer.DynamicSummary;
import com.android.settingslib.drawer.SwitchController;
import com.android.settingslib.drawer.SwitchesProvider;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class SoundCaseProvider extends SwitchesProvider {

    private final SoundCaseController mController = new SoundCaseController();

    // The switch follows the case while the settings show it
    private final UEventObserver mObserver = new UEventObserver() {
        @Override
        public void onUEvent(UEvent event) {
            mController.notifyCheckedChanged(getContext());
            mController.notifySummaryChanged(getContext());
        }
    };

    @Override
    public boolean onCreate() {
        mObserver.startObserving("SOUND_CASE=");
        return super.onCreate();
    }

    @Override
    protected List<SwitchController> createSwitchControllers() {
        return List.of(mController);
    }

    private class SoundCaseController extends SwitchController implements DynamicSummary {
        private static final String CATEGORY_SOUND = "com.android.settings.category.ia.sound";

        // init hands it to the kernel, which turns the speaker off without the case
        private static final String ENABLE_PROP = "persist.vendor.audio.sound_case";

        private static final String CASE_PATH = "/sys/devices/platform/sound/sound_case";

        @Override
        public String getSwitchKey() {
            return "sound_case";
        }

        @Override
        protected MetaData getMetaData() {
            return new MetaData(CATEGORY_SOUND)
                    .setTitle(R.string.sound_case_title);
        }

        @Override
        public String getDynamicSummary() {
            return getContext().getString(isCaseOn()
                    ? R.string.sound_case_summary_on : R.string.sound_case_summary_off);
        }

        @Override
        protected boolean isChecked() {
            return isCaseOn() && SystemProperties.getBoolean(ENABLE_PROP, true);
        }

        @Override
        protected boolean onCheckedChanged(boolean checked) {
            if (!isCaseOn()) {
                return false;
            }
            SystemProperties.set(ENABLE_PROP, checked ? "1" : "0");
            return true;
        }

        @Override
        protected String getErrorMessage(boolean attemptedChecked) {
            return getContext().getString(R.string.sound_case_summary_off);
        }

        private boolean isCaseOn() {
            try {
                return FileUtils.readTextFile(new File(CASE_PATH), 0, null).startsWith("1");
            } catch (IOException e) {
                return false;
            }
        }
    }
}
