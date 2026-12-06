package com.example.krealearn.ui.katalog

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.krealearn.data.DataKelas
import com.example.krealearn.data.KreaDatabase
import com.example.krealearn.data.entity.FavoritEntity
import com.example.krealearn.data.model.Kelas
import com.example.krealearn.databinding.FragmentTabKatalogBinding
import com.example.krealearn.ui.common.KelasCardAdapter
import com.example.krealearn.ui.detail.DetailKelasActivity
import kotlinx.coroutines.launch

class TabKatalogFragment : Fragment() {
    private var _binding: FragmentTabKatalogBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: KreaDatabase
    private lateinit var adapter: KelasCardAdapter
    private val daftarTampil = mutableListOf<Kelas>()
    private val favoritIds = mutableSetOf<Int>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentTabKatalogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = KreaDatabase.getInstance(requireContext())
        daftarTampil.addAll(DataKelas.semua)

        adapter = KelasCardAdapter(
            daftarTampil,
            favoritIds,
            onItemClick = { kelas ->
                val intent = Intent(requireContext(), DetailKelasActivity::class.java)
                intent.putExtra("KELAS_ID", kelas.id)
                startActivity(intent)
            },
            onFavoritClick = { kelas -> ubahFavorit(kelas) }
        )
        binding.rvKatalog.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvKatalog.adapter = adapter

        binding.etCari.doOnTextChanged { teks, _, _, _ ->
            filterKelas(teks.toString())
        }
    }

    override fun onResume() {
        super.onResume()
        muatFavorit()
    }

    private fun filterKelas(kata: String) {
        val kunci = kata.trim().lowercase()
        daftarTampil.clear()
        daftarTampil.addAll(
            DataKelas.semua.filter {
                it.judul.lowercase().contains(kunci) ||
                        it.kategori.lowercase().contains(kunci) ||
                        it.kreator.lowercase().contains(kunci)
            }
        )
        adapter.notifyDataSetChanged()
    }

    private fun muatFavorit() {
        lifecycleScope.launch {
            val ids = db.favoritDao().semuaId()
            favoritIds.clear()
            favoritIds.addAll(ids)
            adapter.notifyDataSetChanged()
        }
    }

    private fun ubahFavorit(kelas: Kelas) {
        lifecycleScope.launch {
            if (favoritIds.contains(kelas.id)) {
                db.favoritDao().hapus(kelas.id)
                favoritIds.remove(kelas.id)
            } else {
                db.favoritDao().tambah(FavoritEntity(kelas.id))
                favoritIds.add(kelas.id)
            }
            adapter.notifyDataSetChanged()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}