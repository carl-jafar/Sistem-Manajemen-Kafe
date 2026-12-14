package com.informatika.manajemenkafe.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.informatika.manajemenkafe.databinding.ItemMenuBinding
import com.informatika.manajemenkafe.model.Menu

class MenuAdapter(
    private var items: List<Menu> = emptyList(),
    private val onItemClick: (Menu) -> Unit = {}
) : RecyclerView.Adapter<MenuAdapter.ViewHolder>() {

    inner class ViewHolder(
        private val binding: ItemMenuBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(m: Menu) {
            binding.tvNamaProduk.text = m.namaProduk ?: "-"
            binding.tvHarga.text = "Harga: Rp ${m.harga ?: "0"}"
            binding.tvKategori.text = "Kategori: ${m.namaKategori ?: "-"}"

            binding.root.setOnClickListener {
                onItemClick(m)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMenuBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newData: List<Menu>) {
        items = newData
        notifyDataSetChanged()
    }
}