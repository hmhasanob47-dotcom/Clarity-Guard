package com.example.blocking

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

/**
 * Official Android DeviceAdminReceiver.
 * When active, Android prevents uninstalling Clarity Guard from the launcher,
 * Play Store, or App Info screen until Device Admin is explicitly deactivated.
 */
class ClarityDeviceAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Toast.makeText(
            context,
            "Clarity Guard আনইনস্টল প্রটেকশন চালু হয়েছে",
            Toast.LENGTH_SHORT,
        ).show()
    }

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        return if (BlockRuleEngine.currentSnapshot().appProtectionEnabled) {
            "সতর্কতা: App সুরক্ষা চালু আছে! আনইনস্টল প্রটেকশন বন্ধ করতে আগে Clarity Guard অ্যাপ থেকে App সুরক্ষা বন্ধ করুন।"
        } else {
            "আপনি কি নিশ্চিতভাবে Clarity Guard এর আনইনস্টল প্রটেকশন বন্ধ করতে চান?"
        }
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Toast.makeText(
            context,
            "Clarity Guard আনইনস্টল প্রটেকশন বন্ধ করা হয়েছে",
            Toast.LENGTH_SHORT,
        ).show()
    }
}
