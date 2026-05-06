package com.foodsaver.app.ui.ngo

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.foodsaver.app.databinding.ItemFoodPostBinding
import com.foodsaver.app.model.FoodPostResponse

class FoodPostAdapter(
    private val onAcceptClick: (FoodPostResponse) -> Unit
) : RecyclerView.Adapter<FoodPostAdapter.FoodPostViewHolder>() {
    private val items = mutableListOf<FoodPostResponse>()

    fun submitList(posts: List<FoodPostResponse>) {
        items.clear()
        items.addAll(posts)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodPostViewHolder {
        val binding = ItemFoodPostBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FoodPostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FoodPostViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class FoodPostViewHolder(
        private val binding: ItemFoodPostBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(post: FoodPostResponse) {
            binding.textFoodType.text = post.foodType
            binding.textFoodDescription.text = post.foodDescription
            binding.textQuantityDeadline.text = "${post.quantity} - Pickup by ${post.pickupDeadline}"
            binding.buttonAccept.setOnClickListener {
                onAcceptClick(post)
            }
        }
    }
}
