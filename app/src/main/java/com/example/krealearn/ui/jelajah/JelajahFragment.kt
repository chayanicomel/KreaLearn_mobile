package com.example.krealearn.ui.jelajah

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.krealearn.data.DataKreator
import com.example.krealearn.databinding.FragmentJelajahBinding
import com.example.krealearn.ui.cari.CariKelasActivity
import com.example.krealearn.ui.common.KreatorAdapter

class JelajahFragment : Fragment() {

    private var _binding: FragmentJelajahBinding? = null
    private val binding get() = _binding!!

    // Nama kategori yang sama dengan isi DataKelas
    private val daftarKategori = arrayOf("Desain Grafis", "Videografi", "Kriya", "Kuliner", "Musik", "Lettering")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentJelajahBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val nama = sharedPref.getString("username", "Kreator") ?: "Kreator"
        binding.tvAvatar.text = nama.take(1).uppercase()

        // Jumlah kelas di setiap kategori

        // Klik kotak kategori -> buka halaman Cari dengan kategori terpilih
        binding.tileDesain.setOnClickListener { bukaCari("Desain Grafis") }
        binding.tileVideo.setOnClickListener { bukaCari("Videografi") }
        binding.tileKriya.setOnClickListener { bukaCari("Kriya") }
        binding.tileKuliner.setOnClickListener { bukaCari("Kuliner") }
        binding.tileMusik.setOnClickListener { bukaCari("Musik") }
        binding.tileLettering.setOnClickListener { bukaCari("Lettering") }
        binding.btnLihatSemua.setOnClickListener { bukaCari("Semua") }

        // Kreator Populer (RecyclerView horizontal)
        binding.rvKreatorPopuler.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvKreatorPopuler.adapter = KreatorAdapter(DataKreator.semua.drop(3), false)

        binding.btnNotifikasi.setOnClickListener {
            Toast.makeText(requireContext(), "Belum ada notifikasi baru", Toast.LENGTH_SHORT).show()
        }

        // Tes bakat sederhana: pilih minat, lalu tampilkan kelasnya
        binding.btnTesBakat.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Kamu paling suka berkarya dengan...")
                .setItems(daftarKategori) { _, posisi ->
                    bukaCari(daftarKategori[posisi])
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    private fun bukaCari(kategori: String) {
        val intent = Intent(requireContext(), CariKelasActivity::class.java)
        intent.putExtra("KATEGORI", kategori)
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
