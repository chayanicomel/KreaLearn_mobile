package com.example.krealearn.ui.home

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.krealearn.data.DataKelas
import com.example.krealearn.data.DataKelasSaya
import com.example.krealearn.data.DataKreator
import com.example.krealearn.data.KreaDatabase
import com.example.krealearn.data.api.RetrofitClient
import com.example.krealearn.data.entity.FavoritEntity
import com.example.krealearn.data.model.Kelas
import com.example.krealearn.databinding.FragmentHomeBinding
import com.example.krealearn.ui.cari.CariKelasActivity
import com.example.krealearn.ui.common.KelasPopulerAdapter
import com.example.krealearn.ui.common.KreatorAdapter
import com.example.krealearn.ui.detail.DetailKelasActivity
import com.example.krealearn.ui.materi.PemutarMateriActivity
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: KreaDatabase
    private lateinit var kelasAdapter: KelasPopulerAdapter
    private val daftarPopuler = mutableListOf<Kelas>()
    private val favoritIds = mutableSetOf<Int>()
    private var kategoriDipilih = "Semua"
    private var email = ""
    private var kelasLanjutId = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val nama = sharedPref.getString("username", "Kreator") ?: "Kreator"
        email = sharedPref.getString("email", "") ?: ""
        binding.tvAvatar.text = nama.take(1).uppercase()

        db = KreaDatabase.getInstance(requireContext())

        // Daftar Kelas Populer (RecyclerView vertikal)
        kelasAdapter = KelasPopulerAdapter(
            daftarPopuler,
            favoritIds,
            onItemClick = { kelas -> bukaDetail(kelas.id) },
            onFavoritClick = { kelas -> ubahFavorit(kelas) }
        )
        binding.rvKelasPopuler.layoutManager = LinearLayoutManager(requireContext())
        binding.rvKelasPopuler.adapter = kelasAdapter
        tampilkanKelas()

        // Daftar Kreator Lokal Pilihan (RecyclerView horizontal)
        binding.rvKreator.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvKreator.adapter = KreatorAdapter(DataKreator.semua)

        // Chip kategori menyaring Kelas Populer
        binding.chipGroupFilter.setOnCheckedStateChangeListener { group, checkedIds ->
            val selectedChipId = checkedIds.firstOrNull()
            if (selectedChipId != null) {
                val chip = group.findViewById<Chip>(selectedChipId)
                kategoriDipilih = chip.text.toString()
            } else {
                kategoriDipilih = "Semua" // chip dilepas = tampilkan semua
            }
            tampilkanKelas()
        }

        binding.cardCari.setOnClickListener {
            startActivity(Intent(requireContext(), CariKelasActivity::class.java))
        }
        binding.btnLihatSemua.setOnClickListener {
            startActivity(Intent(requireContext(), CariKelasActivity::class.java))
        }
        binding.btnLihatKreator.setOnClickListener {
            Toast.makeText(requireContext(), "Geser ke samping untuk melihat kreator lain", Toast.LENGTH_SHORT).show()
        }

        binding.btnNotifikasi.setOnClickListener {
            val notifikasi = arrayOf(
                "🎉 Kelas baru: Desain Maskot Vektor",
                "⏰ Jangan lupa lanjutkan modulmu hari ini",
                "🏷️ Diskon 25% kelas Kriya minggu ini"
            )
            AlertDialog.Builder(requireContext())
                .setTitle("Notifikasi")
                .setItems(notifikasi, null)
                .setPositiveButton("Tutup", null)
                .show()
        }

        binding.btnLanjut.setOnClickListener {
            val intent = Intent(requireContext(), PemutarMateriActivity::class.java)
            intent.putExtra("KELAS_ID", kelasLanjutId)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        muatFavorit()
        muatLanjutBelajar()
    }

    private fun tampilkanKelas() {
        daftarPopuler.clear()
        if (kategoriDipilih == "Semua") {
            daftarPopuler.addAll(DataKelas.semua.take(2)) // 2 kelas teratas
        } else {
            daftarPopuler.addAll(DataKelas.semua.filter { it.kategori == kategoriDipilih })
        }
        kelasAdapter.notifyDataSetChanged()
    }

    // Ambil progres dari Supabase, tampilkan kelas pertama yang belum selesai
    private fun muatLanjutBelajar() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val daftar = RetrofitClient.service.getProgres(RetrofitClient.API_KEY, "eq.$email")
                if (_binding == null) return@launch
                val progres = daftar.firstOrNull { !DataKelasSaya.sudahSelesai(it) }
                val kelas = if (progres != null) DataKelas.cariById(progres.kelasId) else null
                if (progres == null || kelas == null) {
                    binding.cardLanjut.visibility = View.GONE
                } else {
                    kelasLanjutId = kelas.id
                    val persen = DataKelasSaya.persen(progres)
                    binding.cardLanjut.visibility = View.VISIBLE
                    binding.tvLanjutJudul.text = kelas.judul
                    binding.tvLanjutPersen.text = "$persen% Selesai"
                    binding.tvLanjutModul.text =
                        "Modul ${progres.modulSelesai} dari ${kelas.kurikulum.size} Selesai • $persen%"
                    binding.progressLanjut.progress = persen
                    Glide.with(requireContext()).load(kelas.gambar).into(binding.imgLanjut)
                }
            } catch (e: Exception) {
                if (_binding != null) binding.cardLanjut.visibility = View.GONE
            }
        }
    }

    private fun bukaDetail(kelasId: Int) {
        val intent = Intent(requireContext(), DetailKelasActivity::class.java)
        intent.putExtra("KELAS_ID", kelasId)
        startActivity(intent)
    }

    private fun muatFavorit() {
        viewLifecycleOwner.lifecycleScope.launch {
            val ids = db.favoritDao().semuaId()
            favoritIds.clear()
            favoritIds.addAll(ids)
            kelasAdapter.notifyDataSetChanged()
        }
    }

    private fun ubahFavorit(kelas: Kelas) {
        viewLifecycleOwner.lifecycleScope.launch {
            if (favoritIds.contains(kelas.id)) {
                db.favoritDao().hapus(kelas.id)
                favoritIds.remove(kelas.id)
                Snackbar.make(binding.root, "Dihapus dari favorit", Snackbar.LENGTH_SHORT).show()
            } else {
                db.favoritDao().tambah(FavoritEntity(kelas.id))
                favoritIds.add(kelas.id)
                Snackbar.make(binding.root, "Masuk ke Kelas Favorit", Snackbar.LENGTH_LONG)
                    .setAction("BATAL") { ubahFavorit(kelas) }
                    .show()
            }
            kelasAdapter.notifyDataSetChanged()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
