package com.example.nammasantheledger

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TransactionAdapter(
    private val list: List<TransactionModel>
) :

    RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvItem: TextView =
            itemView.findViewById(R.id.tvItem)

        val layoutCard: LinearLayout =
            itemView.findViewById(R.id.layoutCard)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val view =
            LayoutInflater.from(parent.context)
                .inflate(
                    R.layout.item_transaction,
                    parent,
                    false
                )

        return ViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {

        val item =
            list[position].text

        holder.tvItem.text = item

        if (item.contains("CREDIT")) {

            holder.layoutCard.setBackgroundColor(
                Color.parseColor("#E8F5E9")
            )

            holder.tvItem.setTextColor(
                Color.parseColor("#1B5E20")
            )

        } else {

            holder.layoutCard.setBackgroundColor(
                Color.parseColor("#E3F2FD")
            )

            holder.tvItem.setTextColor(
                Color.parseColor("#0D47A1")
            )
        }
    }

    override fun getItemCount(): Int {

        return list.size
    }
}