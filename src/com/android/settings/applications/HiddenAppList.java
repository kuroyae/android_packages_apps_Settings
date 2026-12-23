package com.android.settings.applications;

import android.app.AppLockManager;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.UserHandle;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** One AppLock snapshot per list rebuild. Never apply personal rules to another profile. */
public final class HiddenAppList {
    private final int mUserId;
    private final Set<String> mPackages;
    private final PackageManager mPm;
    private Set<Integer> mUids;

    public HiddenAppList(Context context) {
        mUserId = context.getUserId();
        mPm = context.getPackageManager();
        AppLockManager manager = context.getSystemService(AppLockManager.class);
        mPackages = manager == null ? Collections.emptySet()
                : new HashSet<>(manager.getHiddenPackages());
    }

    public boolean contains(ApplicationInfo app) {
        return UserHandle.getUserId(app.uid) == mUserId && contains(app.packageName);
    }

    public boolean contains(String pkg) {
        return mPackages.contains(pkg);
    }

    /** For lists keyed by UID. A UID counts as hidden when any of its packages is hidden. */
    public boolean containsUid(int uid) {
        // Never drop system UIDs, their entries cover far more than the hidden package.
        if (mPackages.isEmpty() || !UserHandle.isApp(uid)) {
            return false;
        }
        if (mUids == null) {
            mUids = new HashSet<>();
            for (String pkg : mPackages) {
                try {
                    mUids.add(mPm.getPackageUidAsUser(
                            pkg, PackageManager.MATCH_DISABLED_COMPONENTS, mUserId));
                } catch (PackageManager.NameNotFoundException ignored) {
                    // Uninstalled since the snapshot was taken.
                }
            }
        }
        return mUids.contains(uid);
    }
}
