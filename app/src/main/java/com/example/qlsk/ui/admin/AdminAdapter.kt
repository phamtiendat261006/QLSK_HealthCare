package com.example.qlsk.ui.admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.qlsk.data.model.Admin
import com.example.qlsk.databinding.ItemAdminBinding
import com.example.qlsk.utils.ImageUtils

class AdminAdapter(
    private val currentAdminId: Long = -1L,
    private val onEditClick: (Admin) -> Unit,
    private val onDeleteClick: (Admin) -> Unit,
    private val onChangePasswordClick: (Admin) -> Unit
) : ListAdapter<Admin, AdminAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Admin>() {
            override fun areItemsTheSame(a: Admin, b: Admin) = a.id == b.id
            override fun areContentsTheSame(a: Admin, b: Admin) = a == b
        }
    }

    inner class VH(private val b: ItemAdminBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(admin: Admin) {
            b.tvFullName.text = admin.fullName
            b.tvUsername.text = "@${admin.username}"
            b.tvEmail.text    = admin.email.ifEmpty { "—" }
            ImageUtils.loadAvatar(b.ivAvatar.context, admin.avatarPath, b.ivAvatar)

            // Badge "Đang đăng nhập"
            b.badgeLoggedIn.visibility = if (admin.id == currentAdminId) View.VISIBLE else View.GONE

            // Badge "Quản trị gốc"
            b.badgeRoot.visibility = if (admin.username == "admin") View.VISIBLE else View.GONE

            b.btnEdit.setOnClickListener           { onEditClick(admin) }
            b.btnDelete.setOnClickListener         { onDeleteClick(admin) }
            b.btnChangePassword.setOnClickListener { onChangePasswordClick(admin) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemAdminBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))
}
