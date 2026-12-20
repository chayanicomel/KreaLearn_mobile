package com.example.krealearn.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SimpleAdapter
import androidx.fragment.app.Fragment
import com.example.krealearn.R
import com.example.krealearn.data.DataKelas
import com.example.krealearn.databinding.FragmentTabKurikulumBinding

class TabKurikulumFragment : Fragment() {

    private var _binding: FragmentTabKurikulumBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentTabKurikulumBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val kelasId = requireActivity().intent.getIntExtra("KELAS_ID", 0)
        val kelas = DataKelas.cariById(kelasId)
        if (kelas != null) {
            // Data tiap modul untuk SimpleAdapter: 2 modul pertama = pratinjau gratis
            val daftarModul = mutableListOf<Map<String, Any>>()
            for (i in kelas.kurikulum.indices) {
                val gratis = i < 2
                daftarModul.add(
                    mapOf(
                        "latar" to if (gratis) R.drawable.bg_lingkaran_mint else R.drawable.bg_lingkaran_biru,
                        "nomor" to "0${i + 1}",
                        "judul" to kelas.kurikulum[i].substringAfter(": "),
                        "info" to if (gratis) "${kelas.durasiModul[i]} mnt • Pratinjau Gratis" else "${kelas.durasiModul[i]} mnt",
                        "status" to if (gratis) R.drawable.ic_cek else R.drawable.ic_kunci
                    )
                )
            }

            // ListView + SimpleAdapter dengan layout item_kurikulum
            val adapter = SimpleAdapter(
                requireContext(),
                daftarModul,
                R.layout.item_kurikulum,
                arrayOf("latar", "nomor", "judul", "info", "status"),
                intArrayOf(R.id.imgLatarNomor, R.id.tvNomorModul, R.id.tvJudulModul, R.id.tvInfoModul, R.id.imgStatusModul)
            )
            binding.listKurikulum.adapter = adapter
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
