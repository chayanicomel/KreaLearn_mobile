package com.example.krealearn.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.krealearn.data.DataKelas
import com.example.krealearn.databinding.FragmentTabTentangBinding

class TabTentangFragment : Fragment() {

    private var _binding: FragmentTabTentangBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentTabTentangBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val kelasId = requireActivity().intent.getIntExtra("KELAS_ID", 0)
        val kelas = DataKelas.cariById(kelasId)
        if (kelas != null) {
            binding.tvTentang.text = kelas.tentang
            binding.tvMateri.text = kelas.materi.joinToString("\n") { "• $it" }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}