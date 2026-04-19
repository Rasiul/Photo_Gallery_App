package com.example.photogalleryapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: PhotoAdapter
    private var allPhotos = mutableListOf<Photo>()
    private var filteredPhotos = mutableListOf<Photo>()
    private var selectionMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val grid = findViewById<GridView>(R.id.gridView)
        val selectionBar = findViewById<LinearLayout>(R.id.selectionBar)
        val txtSelected = findViewById<TextView>(R.id.txtSelected)


        for (i in 1..12) {
            allPhotos.add(
                Photo(i, R.drawable.sample, "Photo $i",
                    listOf("Nature","City","Animals","Food","Travel")[i % 5])
            )
        }

        filteredPhotos = allPhotos.toMutableList()

        adapter = PhotoAdapter(this, filteredPhotos, selectionMode)
        grid.adapter = adapter

        grid.setOnItemClickListener { _, _, position, _ ->
            val photo = filteredPhotos[position]

            if (selectionMode) {
                photo.isSelected = !photo.isSelected
                adapter.notifyDataSetChanged()
                updateSelection(txtSelected)
            } else {
                val intent = Intent(this, FullscreenActivity::class.java)
                intent.putExtra("image", photo.resourceId)
                startActivity(intent)
            }
        }

        grid.setOnItemLongClickListener { _, _, position, _ ->
            selectionMode = true
            selectionBar.visibility = LinearLayout.VISIBLE
            adapter.selectionMode = true

            filteredPhotos[position].isSelected = true
            adapter.notifyDataSetChanged()
            updateSelection(txtSelected)

            true
        }

        findViewById<Button>(R.id.btnDelete).setOnClickListener {
            val selected = filteredPhotos.filter { it.isSelected }
            filteredPhotos.removeAll(selected)
            allPhotos.removeAll(selected)

            selectionMode = false
            selectionBar.visibility = LinearLayout.GONE
            adapter.selectionMode = false
            adapter.notifyDataSetChanged()

            Toast.makeText(this, "${selected.size} photos deleted", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnShare).setOnClickListener {
            Toast.makeText(this, "Share clicked", Toast.LENGTH_SHORT).show()
        }

        // Filter Tabs
        setupFilter(R.id.tabAll, "All")
        setupFilter(R.id.tabNature, "Nature")
        setupFilter(R.id.tabCity, "City")
        setupFilter(R.id.tabAnimals, "Animals")
        setupFilter(R.id.tabFood, "Food")
        setupFilter(R.id.tabTravel, "Travel")

        // FAB
        findViewById<Button>(R.id.fab).setOnClickListener {
            val newPhoto = Photo(
                allPhotos.size + 1,
                R.drawable.sample,
                "New Photo",
                "Nature"
            )
            allPhotos.add(newPhoto)
            filteredPhotos.add(newPhoto)
            adapter.notifyDataSetChanged()
        }
    }

    private fun setupFilter(id: Int, category: String) {
        findViewById<Button>(id).setOnClickListener {
            filteredPhotos = if (category == "All") {
                allPhotos.toMutableList()
            } else {
                allPhotos.filter { it.category == category }.toMutableList()
            }
            adapter.updateList(filteredPhotos)
        }
    }

    private fun updateSelection(txt: TextView) {
        val count = filteredPhotos.count { it.isSelected }
        txt.text = "$count selected"
    }
}
