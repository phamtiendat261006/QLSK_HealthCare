package com.example.qlsk.ui.medicalrecord

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.qlsk.data.model.MedicalRecordWithDetails
import com.example.qlsk.databinding.ItemMedicalRecordBinding

class MedicalRecordAdapter(
    private val onItemClick:   (MedicalRecordWithDetails) -> Unit,
    private val onEditClick:   (MedicalRecordWithDetails) -> Unit,
    private val onDeleteClick: (MedicalRecordWithDetails) -> Unit,
    private val readOnly: Boolean = false
) : ListAdapter<MedicalRecordWithDetails, MedicalRecordAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<MedicalRecordWithDetails>() {
            override fun areItemsTheSame(a: MedicalRecordWithDetails, b: MedicalRecordWithDetails) =
                a.record.id == b.record.id
            override fun areContentsTheSame(a: MedicalRecordWithDetails, b: MedicalRecordWithDetails) =
                a == b
        }
    }

    inner class VH(private val b: ItemMedicalRecordBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: MedicalRecordWithDetails) {
            val rec = item.record

            // Ngày khám
            b.tvDate.text = "Ngày khám: ${rec.visitDate}"

            // Bệnh nhân
            b.tvPatient.text      = item.patient.fullName
            b.tvPatientPhone.text = "(${item.patient.phone})"

            // Bác sĩ
            b.tvDoctor.text = item.doctor?.fullName ?: "—"

            // Chẩn đoán
            b.tvDiagnosis.text = if (rec.diagnosis.isNotEmpty()) "Chẩn đoán: ${rec.diagnosis}"
                                  else "Chẩn đoán: Chưa có"

            // Triệu chứng
            if (rec.symptoms.isNotEmpty()) {
                b.tvSymptoms.visibility = View.VISIBLE
                b.tvSymptoms.text = "Triệu chứng: ${rec.symptoms}"
            } else {
                b.tvSymptoms.visibility = View.GONE
            }

            // Đơn thuốc
            if (rec.prescription.isNotEmpty()) {
                b.layoutPrescription.visibility = View.VISIBLE
                b.tvPrescription.text = "Đơn thuốc: ${rec.prescription}"
            } else {
                b.layoutPrescription.visibility = View.GONE
            }

            b.root.setOnClickListener { onItemClick(item) }

            if (readOnly) {
                b.btnEdit.visibility       = View.GONE
                b.btnDelete.visibility     = View.GONE
                b.dividerButtons.visibility = View.GONE
            } else {
                b.btnEdit.visibility       = View.VISIBLE
                b.btnDelete.visibility     = View.VISIBLE
                b.dividerButtons.visibility = View.VISIBLE
                b.btnEdit.setOnClickListener   { onEditClick(item) }
                b.btnDelete.setOnClickListener { onDeleteClick(item) }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemMedicalRecordBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))
}
