package com.example.krealearn.ui.kelassaya

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.krealearn.R
import com.example.krealearn.data.DataKelasSaya
import com.example.krealearn.data.api.RetrofitClient
import com.example.krealearn.data.model.Progres
import com.example.krealearn.databinding.FragmentTabSedangBelajarBinding
import com.example.krealearn.ui.materi.PemutarMateriActivity
import com.example.krealearn.ui.sertifikat.SertifikatActivity
import kotlinx.coroutines.launch

class TabSedangBelajarFragment : Fragment() {

    private var _binding: FragmentTabSedangBelajarBinding? = null
    private val binding get() = _binding!!

    private val daftar = mutableListOf<Progres>()
    private lateinit var adapter: KelasSayaAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentTabSedangBelajarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = KelasSayaAdapter(
            requireContext(),
            daftar,
            onLanjut = { progres ->
                val intent = Intent(requireContext(), PemutarMateriActivity::class.java)
                intent.putExtra("KELAS_ID", progres.kelasId)
                startActivity(intent)
            },
            onSertifikat = { progres ->
                val intent = Intent(requireContext(), SertifikatActivity::class.java)
                intent.putExtra("KELAS_ID", progres.kelasId)
                startActivity(intent)
            }
        )
        // Footer "Belajar Tanpa Kuota" di bawah daftar kelas
        val footer = layoutInflater.inflate(R.layout.item_banner_offline, binding.listKelas, false)
        footer.findViewById<View>(R.id.btnUnduhSemua).setOnClickListener {
            Toast.makeText(requireContext(), "Mengunduh materi untuk belajar offline...", Toast.LENGTH_SHORT).show()
        }
        binding.listKelas.addFooterView(footer, null, false)
        binding.listKelas.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        muatData()
    }

    // GET progres milik pengguna dari Supabase
    private fun muatData() {
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val email = sharedPref.getString("email", "") ?: ""
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val hasil = RetrofitClient.service.getProgres(RetrofitClient.API_KEY, "eq.$email")
                if (_binding == null) return@launch
                daftar.clear()
                daftar.addAll(hasil.filter { !DataKelasSaya.sudahSelesai(it) })
                adapter.notifyDataSetChanged()
                if (daftar.isEmpty()) {
                    binding.tvKosong.visibility = View.VISIBLE
                } else {
                    binding.tvKosong.visibility = View.GONE
                }
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Gagal memuat kelas", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
