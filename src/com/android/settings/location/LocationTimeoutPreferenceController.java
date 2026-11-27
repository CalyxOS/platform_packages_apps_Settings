/*
 * Copyright (C) 2026 The Calyx Institute
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.settings.location;

import android.content.Context;
import android.provider.Settings;
import android.util.Log;

import androidx.preference.ListPreference;
import androidx.preference.Preference;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;
import com.android.settings.core.PreferenceControllerMixin;
import com.android.settings.privacy.MicTimeoutPreferenceController;

/** Controls how long location stays on when no app is using it. */
public class LocationTimeoutPreferenceController extends BasePreferenceController implements
        PreferenceControllerMixin, Preference.OnPreferenceChangeListener {
    private static final String TAG = "LocationTimeoutPrefCtrl";

    public static final long FALLBACK_LOCATION_TIMEOUT_VALUE = 0;

    public LocationTimeoutPreferenceController(Context context, String key) {
        super(context, key);
    }

    @Override
    public int getAvailabilityStatus() {
        return AVAILABLE;
    }

    @Override
    public void updateState(Preference preference) {
        final ListPreference timeoutListPreference = (ListPreference) preference;
        final long currentTimeout = Settings.Secure.getLong(mContext.getContentResolver(),
                Settings.Secure.LOCATION_OFF_TIMEOUT, FALLBACK_LOCATION_TIMEOUT_VALUE);
        timeoutListPreference.setValue(String.valueOf(currentTimeout));
        updateTimeoutPreferenceDescription(timeoutListPreference, currentTimeout);
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        try {
            long value = Long.parseLong((String) newValue);
            Settings.Secure.putLong(mContext.getContentResolver(),
                    Settings.Secure.LOCATION_OFF_TIMEOUT, value);
            updateTimeoutPreferenceDescription((ListPreference) preference, value);
        } catch (NumberFormatException e) {
            Log.e(TAG, "could not persist location timeout setting", e);
        }
        return true;
    }

    private void updateTimeoutPreferenceDescription(ListPreference preference,
                                                    long currentTimeout) {
        final CharSequence timeoutDescription =
                MicTimeoutPreferenceController.getTimeoutDescription(
                        currentTimeout, preference.getEntries(), preference.getEntryValues());
        String summary = "";
        if (timeoutDescription != null) {
            if (currentTimeout != 0) {
                summary = mContext.getString(R.string.location_timeout_description,
                        timeoutDescription);
            } else {
                summary = mContext.getString(R.string.location_timeout_description2);
            }
        }
        preference.setSummary(summary);
    }
}
