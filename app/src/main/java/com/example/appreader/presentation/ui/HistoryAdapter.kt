package com.example.appreader.presentation.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.appreader.R
import com.example.appreader.domain.model.Leitura
import java.text.SimpleDateFormat
import java.util.*

class HistoryAdapter(
    private val items: List<Leitura>,
    private val onClick: (Leitura) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val txtMain: TextView = view.findViewById(R.id.historyText)
        val txtSub: TextView = view.findViewById(R.id.historySub)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_history, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.txtMain.text = item.texto
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        holder.txtSub.text = sdf.format(Date(item.timestamp))
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount(): Int = items.size
}
