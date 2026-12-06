package com.example.krealearn.ui.profil

import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.krealearn.databinding.FragmentAkunBinding
import com.example.krealearn.ui.auth.LoginActivity
import com.example.krealearn.ui.favorit.FavoritActivity
import com.example.krealearn.ui.kreator.KelasKreatorActivity
import com.example.krealearn.ui.materi.MateriActivity
import com.example.krealearn.ui.tentang.ToolbarActivity

class AkunFragment : Fragment() {

    private var _binding: FragmentAkunBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentAkunBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "Profil"

        val sharedPref = requireContext().getSharedPreferences("user_pref", MODE_PRIVATE)

        val username = sharedPref.getString("username", "Pengguna")
        binding.tvNama.text = username

        binding.btnToolbar.setOnClickListener {
            startActivity(Intent(requireContext(), ToolbarActivity::class.java))
        }

        binding.btnMateri.setOnClickListener {
            startActivity(Intent(requireContext(), MateriActivity::class.java))
        }

        binding.btnKreator.setOnClickListener {
            startActivity(Intent(requireContext(), KelasKreatorActivity::class.java))
        }

        binding.btnKelasFavorit.setOnClickListener {
            startActivity(Intent(requireContext(), FavoritActivity::class.java))
        }

        binding.btnKembali.setOnClickListener {
            requireActivity().finish()
        }

        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Apakah Anda yakin ingin keluar?")
                .setPositiveButton("Ya") { dialog, _ ->
                    val editor = sharedPref.edit()
                    editor.clear()
                    editor.apply()
                    dialog.dismiss()
                    startActivity(Intent(requireContext(), LoginActivity::class.java))
                    requireActivity().finish()
                }
                .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
                .show()
        }
    }
}