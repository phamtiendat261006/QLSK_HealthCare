package com.example.qlsk.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.qlsk.databinding.ItemRequestBinding

/** Adapter hiển thị danh sách yêu cầu hỗ trợ từ người dùng */
class RequestAdapter(
    private val items: List<RequestItem>
) : RecyclerView.Adapter<RequestAdapter.VH>() {

    inner class VH(private val b: ItemRequestBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: RequestItem, position: Int) {
            b.tvRequestNumber.text = "Yêu cầu ${position + 1}"
            b.tvRequestName.text = item.name
            b.tvRequestContact.text = "📞/📧  ${item.contact}"
            b.tvRequestContent.text = item.content
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemRequestBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) =
        holder.bind(items[position], position)

    override fun getItemCount() = items.size
}
