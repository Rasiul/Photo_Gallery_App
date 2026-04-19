package com.example.photogalleryapp

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.*
import android.view.LayoutInflater

class PhotoAdapter(
        private val context: Context,
        private var photos: MutableList<Photo>,
        var selectionMode: Boolean
) : BaseAdapter() {

    override fun getCount(): Int = photos.size
    override fun getItem(position: Int): Any = photos[position]
    override fun getItemId(position: Int): Long = photos[position].id.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {

        val view = convertView ?: LayoutInflater.from(context)
                .inflate(R.layout.item_photo, parent, false)

        val image = view.findViewById<ImageView>(R.id.imageView)
                val title = view.findViewById<TextView>(R.id.title)
                val checkbox = view.findViewById<CheckBox>(R.id.checkBox)

                val photo = photos[position]

        image.setImageResource(photo.resourceId)
        title.text = photo.title

        checkbox.visibility = if (selectionMode) View.VISIBLE else View.GONE
        checkbox.isChecked = photo.isSelected

        return view
    }

    fun updateList(newList: MutableList<Photo>) {
        photos = newList
        notifyDataSetChanged()
    }
}

