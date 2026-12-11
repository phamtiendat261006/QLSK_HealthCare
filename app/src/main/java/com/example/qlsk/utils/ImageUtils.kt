package com.example.qlsk.utils

import android.content.Context
import android.net.Uri
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.example.qlsk.R
import java.io.File
import java.io.FileOutputStream

/** Tiện ích xử lý ảnh đại diện */
object ImageUtils {

    /**
     * Load avatar vào ImageView, hỗ trợ 3 dạng path:
     * - "drawable://tên" → ảnh trong res/drawable
     * - đường dẫn tuyệt đối → file trong bộ nhớ nội bộ
     * - rỗng → hiện placeholder
     */
    fun loadAvatar(context: Context, path: String, imageView: ImageView) {
        when {
            path.startsWith("drawable://") -> {
                val name = path.removePrefix("drawable://")
                val resId = context.resources.getIdentifier(name, "drawable", context.packageName)
                if (resId != 0)
                    Glide.with(context).load(resId).circleCrop()
                        .placeholder(R.drawable.ic_person_placeholder).into(imageView)
                else
                    imageView.setImageResource(R.drawable.ic_person_placeholder)
            }
            path.isNotEmpty() ->
                Glide.with(context).load(path).circleCrop()
                    .placeholder(R.drawable.ic_person_placeholder).into(imageView)
            else ->
                imageView.setImageResource(R.drawable.ic_person_placeholder)
        }
    }

    /**
     * Copy ảnh từ URI (thư viện) vào filesDir/subFolder/.
     * Trả về đường dẫn tuyệt đối để lưu DB, null nếu lỗi.
     */
    fun copyToInternalStorage(context: Context, uri: Uri, subFolder: String = "avatars"): String? {
        return try {
            val dir = File(context.filesDir, subFolder).apply { mkdirs() }
            val destFile = File(dir, "img_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output -> input.copyTo(output) }
            }
            destFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
