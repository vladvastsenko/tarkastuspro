package fi.vladi.valvontapoytakirja

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts

/** Keep failure logs useful without copying a photo URI or its filename into logcat. */
internal fun logPhotoLaunchFailure(route: String, error: Throwable) {
    Log.w("TarkastusPhotoLaunch", "$route: ${error.javaClass.simpleName}")
}

/** Some system photo pickers support fewer selections than the normal app limit. */
internal fun reportPhotoPickerLimit(): Int =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        try {
            minOf(12, MediaStore.getPickImagesMaxLimit())
        } catch (_: RuntimeException) {
            // Let the AndroidX launcher try another supported path; catch failures at launch.
            12
        }
    } else 12

/** OEM picker contracts can reject a request before the picker activity becomes visible. */
internal fun launchReportPhotoPicker(primary: () -> Unit, documents: () -> Unit): Boolean {
    try {
        primary()
        return true
    } catch (error: RuntimeException) {
        logPhotoLaunchFailure("primary-picker", error)
    }
    return try {
        documents()
        true
    } catch (error: RuntimeException) {
        logPhotoLaunchFailure("documents-picker", error)
        false
    }
}

/** Some OEM camera activities require the output Uri grant to be explicit. */
internal class ReportPhotoCamera : ActivityResultContracts.TakePicture() {
    override fun createIntent(context: Context, input: Uri): Intent =
        super.createIntent(context, input).apply {
            clipData = ClipData.newRawUri("report photo", input)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        }
}
