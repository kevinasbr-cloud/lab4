package com.example.lab4

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HistoryAdapter(
    private val onItemClick: (CalculatorEngine.HistoryEntry) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    private val items = mutableListOf<CalculatorEngine.HistoryEntry>()

    fun submitList(newItems: List<CalculatorEngine.HistoryEntry>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val entry = items[position]
        holder.bind(entry, onItemClick)
    }

    override fun getItemCount(): Int = items.size

    class HistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val expressionView: TextView = itemView.findViewById(R.id.tvHistoryExpression)
        private val resultView: TextView = itemView.findViewById(R.id.tvHistoryResult)

        fun bind(
            entry: CalculatorEngine.HistoryEntry,
            onItemClick: (CalculatorEngine.HistoryEntry) -> Unit
        ) {
            expressionView.text = entry.expression
            resultView.text = entry.result
            itemView.setOnClickListener { onItemClick(entry) }
        }
    }
}
