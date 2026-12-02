package com.bignerdranch.android.zd2_v8_yanitzki.presentation

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.wear.widget.WearableLinearLayoutManager
import androidx.wear.widget.WearableRecyclerView
import kotlin.math.abs
import com.bignerdranch.android.zd2_v8_yanitzki.R
import com.bignerdranch.android.zd2_v8_yanitzki.databinding.*

data class FoodUiModel(
    val id: String,
    val name: String,
    val category: String,
    val rawObject: Any
)

fun WearableRecyclerView.setupCurvedScaling() {
    isEdgeItemsCenteringEnabled = true
    layoutManager = WearableLinearLayoutManager(
        context,
        object : WearableLinearLayoutManager.LayoutCallback() {
            override fun onLayoutFinished(child: View, parent: RecyclerView) {
                val centerOffset = child.height.toFloat() / 2.0f / parent.height.toFloat()
                val yRelativeToCenterOffset = child.y / parent.height + centerOffset
                val progressToCenter = abs(0.5f - yRelativeToCenterOffset).coerceAtMost(0.5f)

                val scale = 1.0f - (progressToCenter * 0.5f)
                child.scaleX = scale
                child.scaleY = scale
                child.alpha = 1.0f - (progressToCenter * 0.8f)
            }
        }
    )
}

class FoodAdapter(
    private val actionSymbol: String,
    private val onActionClick: (FoodUiModel) -> Unit
) : RecyclerView.Adapter<FoodAdapter.FoodViewHolder>() {

    private val items = mutableListOf<FoodUiModel>()

    fun submitList(newItems: List<FoodUiModel>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
        val binding = ItemFoodBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FoodViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvFoodName.text = item.name
        holder.binding.tvFoodCategory.text = item.category
        holder.binding.btnAction.text = actionSymbol
        holder.binding.btnAction.setOnClickListener { onActionClick(item) }
    }

    override fun getItemCount() = items.size

    class FoodViewHolder(val binding: ItemFoodBinding) : RecyclerView.ViewHolder(binding.root)
}