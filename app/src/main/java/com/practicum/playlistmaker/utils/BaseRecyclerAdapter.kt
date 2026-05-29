package com.practicum.playlistmaker.utils

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

/**
 * Base RecyclerView adapter class that eliminates common boilerplate patterns.
 * Provides reusable infrastructure for list-based UIs across the application.
 *
 * Type parameters:
 * @param T The data type for list items
 * @param VH The ViewHolder type extending BaseViewHolder<T>
 *
 * Usage:
 * class MyAdapter : BaseRecyclerAdapter<MyItem, MyViewHolder>() {
 *     override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
 *         val view = LayoutInflater.from(parent.context)
 *             .inflate(R.layout.my_item, parent, false)
 *         return MyViewHolder(view)
 *     }
 *
 *     override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
 *         holder.bind(getItem(position))
 *     }
 * }
 */
abstract class BaseRecyclerAdapter<T, VH : RecyclerView.ViewHolder>(
    protected val itemList: MutableList<T> = mutableListOf()
) : RecyclerView.Adapter<VH>() {

    /**
     * Get item at position
     */
    protected fun getItem(position: Int): T = itemList[position]

    /**
     * Get total number of items
     */
    override fun getItemCount(): Int = itemList.size

    /**
     * Update the entire list with new items
     * @param newItems The new list of items to display
     */
    open fun updateItems(newItems: List<T>) {
        itemList.clear()
        itemList.addAll(newItems)
        notifyDataSetChanged()
    }

    /**
     * Add a single item to the list
     * @param item The item to add
     */
    open fun addItem(item: T) {
        itemList.add(item)
        notifyItemInserted(itemList.size - 1)
    }

    /**
     * Remove an item from the list
     * @param item The item to remove
     */
    open fun removeItem(item: T) {
        val index = itemList.indexOf(item)
        if (index >= 0) {
            itemList.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    /**
     * Clear all items from the list
     */
    open fun clearItems() {
        val size = itemList.size
        itemList.clear()
        notifyItemRangeRemoved(0, size)
    }

    /**
     * Check if list is empty
     */
    fun isEmpty(): Boolean = itemList.isEmpty()
}
