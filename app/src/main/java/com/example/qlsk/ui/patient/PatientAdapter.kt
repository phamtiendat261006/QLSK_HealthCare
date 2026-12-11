package com.example.qlsk.ui.patient

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.qlsk.R
import com.example.qlsk.data.model.Patient
import com.example.qlsk.databinding.ItemPatientBinding
import com.example.qlsk.utils.ImageUtils

class PatientAdapter(
    private val onItemClick:   (Patient) -> Unit,
    private val onEditClick:   (Patient) -> Unit,
    private val onDeleteClick: (Patient) -> Unit
) : ListAdapter<Patient, PatientAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Patient>() {
            override fun areItemsTheSame(a: Patient, b: Patient) = a.id == b.id
            override fun areContentsTheSame(a: Patient, b: Patient) = a == b
        }
    }

    inner class VH(private val b: ItemPatientBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(p: Patient) {
            b.tvName.text    = p.fullName
            b.tvPhone.text   = p.phone
            b.tvDob.text     = p.dateOfBirth
            b.tvAddress.text = p.address.ifEmpty { "—" }

            // Badge giới tính
            b.tvGender.text = p.gender
            when (p.gender) {
                "Nam"  -> { b.tvGender.setBackgroundResource(R.drawable.bg_gender_tag_male);   b.tvGender.setTextColor(Color.parseColor("#1565C0")) }
                "Nữ"   -> { b.tvGender.setBackgroundResource(R.drawable.bg_gender_tag_female); b.tvGender.setTextColor(Color.parseColor("#AD1457")) }
                else   -> { b.tvGender.setBackgroundResource(R.drawable.bg_specialty_tag);     b.tvGender.setTextColor(Color.parseColor("#4527A0")) }
            }

            ImageUtils.loadAvatar(b.ivAvatar.context, p.avatarPath, b.ivAvatar)
            b.root.setOnClickListener    { onItemClick(p) }
            b.btnEdit.setOnClickListener   { onEditClick(p) }
            b.btnDelete.setOnClickListener { onDeleteClick(p) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemPatientBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))
}
