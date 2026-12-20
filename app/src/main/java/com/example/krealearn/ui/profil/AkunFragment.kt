package com.example.krealearn.ui.profil

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.krealearn.R
import com.example.krealearn.data.DataKelas
import com.example.krealearn.data.DataKelasSaya
import com.example.krealearn.data.api.RetrofitClient
import com.example.krealearn.data.model.Progres
import com.example.krealearn.databinding.FragmentAkunBinding
import com.example.krealearn.ui.auth.LoginActivity
import com.example.krealearn.ui.favorit.FavoritActivity
import com.example.krealearn.ui.kreator.DashboardKreatorActivity
import com.example.krealearn.ui.sertifikat.SertifikatActivity
import com.example.krealearn.ui.tentang.TentangActivity
import kotlinx.coroutines.launch

class AkunFragment : Fragment() {

    private var _binding: FragmentAkunBinding? = null
    private val binding get() = _binding!!

    private var nama = ""
    private var email = ""
    private val kelasSelesai = mutableListOf<Progres>()

    // Data menu Pengaturan Akun untuk SimpleAdapter (4 menu sesuai design)
    private val daftarMenu = listOf(
        mapOf("latar" to R.drawable.bg_lingkaran_mint, "ikon" to R.drawable.ic_orang,
            "judul" to "Edit Profil", "deskripsi" to "Ubah foto, nama, & data diri"),
        mapOf("latar" to R.drawable.bg_lingkaran_ungu_tua, "ikon" to R.drawable.ic_sertifikat,
            "judul" to "Sertifikat Saya", "deskripsi" to "Lihat & unduh sertifikat resmi"),
        mapOf("latar" to R.drawable.bg_lingkaran_kuning, "ikon" to R.drawable.ic_notifikasi,
            "judul" to "Notifikasi", "deskripsi" to "Pengingat kelas & info promo"),
        mapOf("latar" to R.drawable.bg_lingkaran_biru, "ikon" to R.drawable.ic_bantuan,
            "judul" to "Bantuan", "deskripsi" to "Pusat bantuan & tanya KreaLearn")
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentAkunBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        nama = sharedPref.getString("username", "Kreator") ?: "Kreator"
        email = sharedPref.getString("email", "") ?: ""
        tampilkanNama()
        binding.tvEmail.text = email

        val adapter = SimpleAdapter(
            requireContext(),
            daftarMenu,
            R.layout.item_menu_profil,
            arrayOf("latar", "ikon", "judul", "deskripsi"), // key yang diambil dari data
            intArrayOf(R.id.imgLatarMenu, R.id.imgIkonMenu, R.id.tvJudulMenu, R.id.tvDeskripsiMenu) // tempat tampilnya
        )
        binding.listPengaturan.adapter = adapter
        binding.listPengaturan.setOnItemClickListener { _, _, position, _ ->
            when (position) {
                0 -> editProfil()
                1 -> pilihSertifikat()
                2 -> AlertDialog.Builder(requireContext())
                    .setTitle("Notifikasi")
                    .setMessage("Pengingat belajar aktif setiap hari pukul 19.00 WIB.")
                    .setPositiveButton("OK", null)
                    .show()
                3 -> startActivity(Intent(requireContext(), TentangActivity::class.java))
            }
        }

        binding.btnEditFoto.setOnClickListener { editProfil() }

        // Badge "Kreator Muda" membuka Dashboard Kreator
        binding.tvLevel.setOnClickListener {
            startActivity(Intent(requireContext(), DashboardKreatorActivity::class.java))
        }
        // Kartu "Kelas Diikuti" membuka daftar kelas favorit (Room)
        binding.cardDiikuti.setOnClickListener {
            startActivity(Intent(requireContext(), FavoritActivity::class.java))
        }
        binding.btnNotifikasi.setOnClickListener {
            Toast.makeText(requireContext(), "Belum ada notifikasi baru", Toast.LENGTH_SHORT).show()
        }

        binding.btnKeluar.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Keluar")
                .setMessage("Apakah Anda yakin ingin keluar?")
                .setPositiveButton("Ya") { dialog, _ ->
                    val editor = sharedPref.edit()
                    editor.remove("isLogin")
                    editor.remove("username")
                    editor.remove("email")
                    editor.apply()
                    dialog.dismiss()
                    startActivity(Intent(requireContext(), LoginActivity::class.java))
                    requireActivity().finish()
                }
                .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        muatStatistik()
    }

    private fun tampilkanNama() {
        binding.tvNama.text = nama
        binding.tvAvatar.text = nama.take(1).uppercase()
        binding.tvAvatarBesar.text = nama.take(1).uppercase()
    }

    // Statistik dihitung dari data progres di Supabase
    private fun muatStatistik() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val hasil = RetrofitClient.service.getProgres(RetrofitClient.API_KEY, "eq.$email")
                if (_binding == null) return@launch
                kelasSelesai.clear()
                kelasSelesai.addAll(hasil.filter { DataKelasSaya.sudahSelesai(it) })
                binding.tvJmlDiikuti.text = hasil.size.toString()
                binding.tvJmlSelesai.text = kelasSelesai.size.toString()
                binding.tvJmlSertifikat.text = kelasSelesai.size.toString()
                binding.tvLevel.text = "Kreator Muda Level ${kelasSelesai.size + 1}"
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Koneksi gagal", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Edit Profil: ubah nama lalu simpan ke Supabase (PATCH)
    private fun editProfil() {
        val input = EditText(requireContext())
        input.setText(nama)
        AlertDialog.Builder(requireContext())
            .setTitle("Edit Nama")
            .setView(input)
            .setPositiveButton("Simpan") { _, _ ->
                val namaBaru = input.text.toString().trim()
                if (namaBaru.isBlank()) return@setPositiveButton
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.service.editPengguna(
                            RetrofitClient.API_KEY, "eq.$email", mapOf("nama" to namaBaru)
                        )
                        if (response.isSuccessful) {
                            nama = namaBaru
                            requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
                                .edit().putString("username", namaBaru).apply()
                            if (_binding != null) tampilkanNama()
                            Toast.makeText(requireContext(), "Nama berhasil diubah", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(requireContext(), "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), "Koneksi gagal", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // Sertifikat Saya: pilih kelas yang sudah selesai
    private fun pilihSertifikat() {
        if (kelasSelesai.isEmpty()) {
            Toast.makeText(requireContext(), "Belum ada kelas yang selesai", Toast.LENGTH_SHORT).show()
            return
        }
        val judul = kelasSelesai.map { DataKelas.cariById(it.kelasId)?.judul ?: "-" }.toTypedArray()
        AlertDialog.Builder(requireContext())
            .setTitle("Sertifikat Saya")
            .setItems(judul) { _, posisi ->
                val intent = Intent(requireContext(), SertifikatActivity::class.java)
                intent.putExtra("KELAS_ID", kelasSelesai[posisi].kelasId)
                startActivity(intent)
            }
            .setNegativeButton("Tutup", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
