package com.system.reschange

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AppListAdapter(
    private var apps: List<AppInfo>,
    private val onClick: (AppInfo) -> Unit
) : RecyclerView.Adapter<AppListAdapter.AppViewHolder>() {

    inner class AppViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.appIcon)
        val name: TextView = view.findViewById(R.id.appName)
        val packageName: TextView = view.findViewById(R.id.packageName)
        val currentScale: TextView = view.findViewById(R.id.currentScale)
        val modifiedContainer: LinearLayout = view.findViewById(R.id.modifiedContainer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_app, parent, false)
        return AppViewHolder(view)
    }

    fun submitList(newList: List<AppInfo>) {
        apps = newList
        notifyDataSetChanged()
    }

    override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
        val app = apps[position]
        val context = holder.itemView.context
        
        holder.icon.setImageDrawable(app.icon)
        holder.name.text = app.name
        holder.packageName.text = app.packageName

        // Show current scale and modified indicator
        val savedScale = ScalePrefs.getScale(context, app.packageName)
        val isModified = savedScale != 1.0f
        
        if (isModified) {
            val percentage = (savedScale * 100).toInt()
            holder.currentScale.text = context.getString(R.string.current_scale, percentage)
            holder.currentScale.visibility = View.VISIBLE
            holder.modifiedContainer.visibility = View.VISIBLE
        } else {
            holder.currentScale.visibility = View.GONE
            holder.modifiedContainer.visibility = View.GONE
        }

        holder.itemView.setOnClickListener { onClick(app) }
    }

    override fun getItemCount(): Int = apps.size
}
