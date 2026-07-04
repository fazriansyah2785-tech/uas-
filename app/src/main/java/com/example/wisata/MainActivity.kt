package com.example.wisata

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.ArrayAdapter
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.wisata.adapter.WisataAdapter
import com.example.wisata.model.Destinasi
import com.example.wisata.network.RetrofitClient
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var loadingText: TextView
    private lateinit var searchInput: TextInputEditText
    private lateinit var categorySpinner: Spinner
    private val allDestinasi = mutableListOf<Destinasi>()
    private val visibleDestinasi = mutableListOf<Destinasi>()
    private lateinit var adapter: WisataAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerViewWisata)
        progressBar = findViewById(R.id.progressBar)
        loadingText = findViewById(R.id.textLoading)
        searchInput = findViewById(R.id.editTextSearch)
        categorySpinner = findViewById(R.id.spinnerCategory)

        val topAppBar: com.google.android.material.appbar.MaterialToolbar = findViewById(R.id.topAppBar)
        setSupportActionBar(topAppBar)

        adapter = WisataAdapter(visibleDestinasi) { destinasi ->
            val intent = Intent(this, DetailActivity::class.java).apply {
                putExtra("DESTINASI_NAME", destinasi.name)
                putExtra("DESTINASI_CATEGORY", destinasi.category)
                putExtra("DESTINASI_LOCATION", destinasi.location)
                putExtra("DESTINASI_DESCRIPTION", destinasi.description)
                putExtra("DESTINASI_IMAGE_URL", destinasi.imageUrl)
                putExtra("DESTINASI_FLIGHT_PRICE", destinasi.flightPrice)
            }
            startActivity(intent)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        setupCategoryFilter()
        setupSearchListener()
        loadDestinasi()
    }

    private fun setupSearchListener() {
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterDestinasi(s.toString(), categorySpinner.selectedItem?.toString() ?: "Semua Kategori")
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupCategoryFilter() {
        val categories = listOf("Semua Kategori", "Alam", "Budaya", "Pantai", "Sejarah", "Rekreasi")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = spinnerAdapter
        categorySpinner.setSelection(0)
        categorySpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                filterDestinasi(searchInput.text.toString(), parent.getItemAtPosition(position).toString())
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>) {}
        }
    }

    private fun loadDestinasi() {
        progressBar.visibility = android.view.View.VISIBLE
        loadingText.visibility = android.view.View.GONE

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.getDestinasi()
                withContext(Dispatchers.Main) {
                    allDestinasi.clear()
                    allDestinasi.addAll(response)
                    applyFilters()
                    progressBar.visibility = android.view.View.GONE
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    allDestinasi.clear()
                    allDestinasi.addAll(getFallbackDestinasi())
                    applyFilters()
                    progressBar.visibility = android.view.View.GONE
                    loadingText.text = "Menggunakan Database Lokal (Akses Gambar Cepat)"
                    loadingText.visibility = android.view.View.VISIBLE
                }
            }
        }
    }

    private fun applyFilters() {
        filterDestinasi(searchInput.text.toString(), categorySpinner.selectedItem?.toString() ?: "Semua Kategori")
    }

    private fun filterDestinasi(query: String, category: String) {
        val normalizedQuery = query.trim().lowercase()
        val filtered = allDestinasi.filter { destinasi ->
            val matchesText = normalizedQuery.isEmpty() || destinasi.name.lowercase().contains(normalizedQuery) || destinasi.location.lowercase().contains(normalizedQuery)
            val matchesCategory = category == "Semua Kategori" || destinasi.category == category
            matchesText && matchesCategory
        }
        visibleDestinasi.apply {
            clear()
            addAll(filtered)
        }
        adapter.notifyDataSetChanged()
        loadingText.visibility = if (visibleDestinasi.isEmpty()) android.view.View.VISIBLE else 
                                (if (allDestinasi.isEmpty()) android.view.View.GONE else android.view.View.VISIBLE)
        
        if (visibleDestinasi.isEmpty() && progressBar.visibility == android.view.View.GONE) {
            loadingText.text = "Tidak ada destinasi yang cocok."
        } else if (allDestinasi.isNotEmpty() && visibleDestinasi.isNotEmpty()) {
            if (loadingText.text.contains("Lokal")) loadingText.visibility = android.view.View.VISIBLE
            else loadingText.visibility = android.view.View.GONE
        }
    }

    private fun getFallbackDestinasi(): List<Destinasi> = listOf(
        Destinasi(
            id = 1,
            name = "Pantai Kuta",
            category = "Pantai",
            location = "Bali",
            description = "Ikon pariwisata Bali yang terkenal dengan garis pantai melengkung dan matahari terbenam yang memukau.",
            imageUrl = "https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=800&q=80",
            flightPrice = "Rp 1.850.000"
        ),
        Destinasi(
            id = 2,
            name = "Candi Borobudur",
            category = "Sejarah",
            location = "Magelang, Jateng",
            description = "Monumen Buddha terbesar di dunia yang dibangun pada abad ke-9.",
            imageUrl = "https://images.unsplash.com/photo-1588668214407-6ea9a6d8c272?auto=format&fit=crop&w=800&q=80",
            flightPrice = "Rp 1.420.000"
        ),
        Destinasi(
            id = 3,
            name = "Danau Toba",
            category = "Alam",
            location = "Sumatera Utara",
            description = "Danau vulkanik purba raksasa dengan Pulau Samosir di tengahnya.",
            imageUrl = "https://images.unsplash.com/photo-1626244101419-74e2d363b841?auto=format&fit=crop&w=800&q=80",
            flightPrice = "Rp 450.000 (Via Silangit)"
        ),
        Destinasi(
            id = 4,
            name = "Raja Ampat",
            category = "Alam",
            location = "Papua Barat",
            description = "Kepulauan yang memiliki keanekaragaman hayati laut terkaya di planet bumi.",
            imageUrl = "https://images.unsplash.com/photo-1516690561799-46d8f74f9abf?auto=format&fit=crop&w=800&q=80",
            flightPrice = "Rp 4.500.000"
        ),
        Destinasi(
            id = 5,
            name = "Gunung Bromo",
            category = "Alam",
            location = "Jawa Timur",
            description = "Gunung berapi aktif dengan kawah yang berasap di tengah lautan pasir luas.",
            imageUrl = "https://images.unsplash.com/photo-1611658983468-9dcedf91db61?auto=format&fit=crop&w=800&q=80",
            flightPrice = "Rp 1.250.000"
        ),
        Destinasi(
            id = 6,
            name = "Labuan Bajo",
            category = "Alam",
            location = "Nusa Tenggara Timur",
            description = "Gerbang menuju Taman Nasional Komodo. Menawarkan pengalaman 'Live on Board'.",
            imageUrl = "https://images.unsplash.com/photo-1549413289-4e760920d0f4?auto=format&fit=crop&w=800&q=80",
            flightPrice = "Rp 2.800.000"
        ),
        Destinasi(
            id = 7,
            name = "Wakatobi",
            category = "Alam",
            location = "Sulawesi Tenggara",
            description = "Cagar Biosfer Dunia yang memiliki ratusan spesies terumbu karang.",
            imageUrl = "https://images.unsplash.com/photo-1629813134107-73934304892c?auto=format&fit=crop&w=800&q=80",
            flightPrice = "Rp 3.100.000"
        ),
        Destinasi(
            id = 8,
            name = "Dufan (Dunia Fantasi)",
            category = "Rekreasi",
            location = "Ancol, Jakarta",
            description = "Taman hiburan terbesar di Indonesia yang terletak di kompleks Ancol.",
            imageUrl = "https://images.unsplash.com/photo-1513889959040-67a5d7e3bd4a?auto=format&fit=crop&w=800&q=80",
            flightPrice = "Rp 980.000"
        ),
        Destinasi(
            id = 9,
            name = "Tanah Lot",
            category = "Budaya",
            location = "Tabanan, Bali",
            description = "Pura di atas bongkahan batu besar di lepas pantai.",
            imageUrl = "https://images.unsplash.com/photo-1518548419970-58e3b4079ab2?auto=format&fit=crop&w=800&q=80",
            flightPrice = "Rp 1.850.000"
        ),
        Destinasi(
            id = 10,
            name = "Kota Tua Jakarta",
            category = "Sejarah",
            location = "Jakarta Barat",
            description = "Kawasan peninggalan kolonial Belanda yang masih terjaga.",
            imageUrl = "https://images.unsplash.com/photo-1590483736622-39da8af75bba?auto=format&fit=crop&w=800&q=80",
            flightPrice = "Rp 950.000"
        )
    )
}
