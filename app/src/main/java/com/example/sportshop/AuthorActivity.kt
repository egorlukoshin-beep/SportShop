package com.example.sportshop

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.sportshop.databinding.ActivityAuthorBinding

// Экран с информацией об авторе проекта
class AuthorActivity : AppCompatActivity() {

    private var _binding: ActivityAuthorBinding? = null
    private val binding: ActivityAuthorBinding
        get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAuthorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvAuthorInfo.text = getString(
            R.string.author_info,
            getString(R.string.author_project_theme),
            getString(R.string.author_student),
            getString(R.string.author_group),
            getString(R.string.author_supervisor)
        )

        // Возврат на главный экран
        binding.btnBack.setOnClickListener { finish() }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
