package com.example.universityapp.ui.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.universityapp.R
import com.example.universityapp.model.User
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.nio.charset.StandardCharsets
import java.util.Base64
import java.time.Instant
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

// HMAC-SHA256 signing for QR identity payloads.
// In production the secret key would be fetched from a secure key store / server.
// For the demo build it lives here so that any teacher device can verify.
internal object QrSignatureUtil {

    private const val HMAC_ALGORITHM = "HmacSHA256"

    // Shared secret — replace with a key derived from your backend on real deployments.
    private const val SECRET = "university-campus-qr-secret-2026"

    fun sign(payload: String): String {
        val mac = Mac.getInstance(HMAC_ALGORITHM)
        mac.init(SecretKeySpec(SECRET.toByteArray(StandardCharsets.UTF_8), HMAC_ALGORITHM))
        val hmacBytes = mac.doFinal(payload.toByteArray(StandardCharsets.UTF_8))
        return Base64.getEncoder().encodeToString(hmacBytes)
    }

    fun verify(payload: String, expectedSignature: String): Boolean =
        sign(payload) == expectedSignature
}

object ProfileQrPayloadBuilder {

    fun build(user: User, issuedAt: String = Instant.now().toString()): String {
        val body = buildString {
            appendLine("type=university_profile")
            appendLine("version=1")
            appendLine("userId=${user.id}")
            appendLine("issuedAt=$issuedAt")
            appendLine("name=${user.name}")
            appendLine("email=${user.email}")
            appendLine("role=${user.baseRole}")
            user.group?.takeIf { it.isNotBlank() }?.let { appendLine("group=$it") }
            if (user.managedGroups.isNotEmpty()) {
                appendLine("managedGroups=${user.managedGroups.joinToString(",")}")
            }
            if (user.permissions.isNotEmpty()) {
                appendLine("permissions=${user.permissions.sorted().joinToString(",")}")
            }
        }.trim()

        val signature = QrSignatureUtil.sign(body)
        return "$body\nsignature=$signature"
    }

    // Parses a QR payload string and verifies its HMAC signature.
    // Returns null if the payload is malformed or the signature is invalid.
    fun parseAndVerify(raw: String): Map<String, String>? {
        val lines = raw.lines()
        val signatureLine = lines.lastOrNull { it.startsWith("signature=") } ?: return null
        val signature = signatureLine.removePrefix("signature=")
        val payloadBody = lines.filterNot { it.startsWith("signature=") }.joinToString("\n")

        if (!QrSignatureUtil.verify(payloadBody, signature)) return null

        return lines.associate { line ->
            val eq = line.indexOf('=')
            if (eq < 0) line to "" else line.substring(0, eq) to line.substring(eq + 1)
        }
    }
}

fun Fragment.bindProfileQr(
    user: User,
    imageView: ImageView,
    metaView: TextView,
    sizeDp: Int = 180
) {
    imageView.setImageBitmap(
        ProfileQrCodeGenerator.generate(
            content = ProfileQrPayloadBuilder.build(user),
            sizePx = requireContext().dpToPx(sizeDp)
        )
    )
    metaView.text = requireContext().profileQrMeta(user)
}

fun Fragment.showProfileQrDialog(user: User) {
    val dialogView = layoutInflater.inflate(R.layout.dialog_profile_qr, null)
    val qrImageView = dialogView.findViewById<ImageView>(R.id.ivQrDialogCode)
    val qrMetaView  = dialogView.findViewById<TextView>(R.id.tvQrDialogMeta)

    bindProfileQr(
        user      = user,
        imageView = qrImageView,
        metaView  = qrMetaView,
        sizeDp    = 260
    )

    MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.profile_qr_dialog_title)
        .setView(dialogView)
        .setPositiveButton(R.string.close_action, null)
        .show()
}

private object ProfileQrCodeGenerator {

    fun generate(content: String, sizePx: Int): Bitmap {
        val matrix = QRCodeWriter().encode(
            content,
            BarcodeFormat.QR_CODE,
            sizePx,
            sizePx,
            mapOf(
                EncodeHintType.MARGIN         to 1,
                EncodeHintType.CHARACTER_SET  to StandardCharsets.UTF_8.name()
            )
        )

        val pixels = IntArray(sizePx * sizePx)
        for (y in 0 until sizePx) {
            for (x in 0 until sizePx) {
                pixels[y * sizePx + x] = if (matrix[x, y]) Color.BLACK else Color.WHITE
            }
        }

        return Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
        }
    }
}

private fun Context.profileQrMeta(user: User): String =
    if (user.isTeacher()) {
        getString(
            R.string.profile_qr_teacher_meta_template,
            user.id,
            user.managedGroups.joinToString(", ").ifBlank { "-" }
        )
    } else {
        getString(
            R.string.profile_qr_student_meta_template,
            user.id,
            user.group ?: "-"
        )
    }

private fun Context.dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).toInt()
