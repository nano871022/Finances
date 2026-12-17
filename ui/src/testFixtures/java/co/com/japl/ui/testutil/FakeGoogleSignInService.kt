package co.com.japl.ui.testutil

import co.com.japl.finances.iports.inbounds.common.IGoogleSignInService
import android.app.Activity
import android.content.Intent

class FakeGoogleSignInService : IGoogleSignInService {

    override fun logoutAndOnComplete(onComplete: () -> Unit) {
        onComplete()
    }

    override fun login(resultCode: Int, dataCode: Int, data: Intent): String {
        return ""
    }

    override fun check(): Boolean {
        return true
    }

    override fun getAccount(): Any? {
        return null
    }

    override fun isGoogleDriveGranted(): Boolean {
        return true
    }

    override fun isEmailAccessGranted(): Boolean {
        return true
    }

    override fun isSmsAccessGranted(): Boolean {
        return true
    }

    override fun getConnection(): Any? {
        return null
    }

    override fun requestPermissions(activity: Activity) {
        // No-op for tests
    }

    override fun requestSmsPermission(activity: Activity) {
        // No-op for tests
    }
}