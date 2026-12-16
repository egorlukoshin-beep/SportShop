package com.example.sportshop

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.example.sportshop.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    // Backing property для ViewBinding
    private var _binding: ActivityLoginBinding? = null
    private val binding: ActivityLoginBinding
        get() = _binding!!

    // false - режим входа, true - режим регистрации
    private var isRegisterMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Если пользователь уже вошёл, сразу открываем каталог
        if (Shop.currentUser != null) {
            openCatalog()
            return
        }

        _binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSubmit.setOnClickListener {
            if (isRegisterMode) {
                doRegister()
            } else {
                doLogin()
            }
        }

        // Переключение между входом и регистрацией
        binding.tvSwitch.setOnClickListener {
            setMode(!isRegisterMode)
        }
    }

    private fun setMode(register: Boolean) {
        isRegisterMode = register

        with(binding) {
            if (register) {
                tvFormTitle.setText(R.string.title_register)
                btnSubmit.setText(R.string.btn_register)
                tvSwitch.setText(R.string.switch_to_login)
            } else {
                tvFormTitle.setText(R.string.title_login)
                btnSubmit.setText(R.string.btn_login)
                tvSwitch.setText(R.string.switch_to_register)
            }
            etPasswordRepeat.isVisible = register
            etPasswordRepeat.text.clear()
            tvMessage.isVisible = false
        }
    }

    private fun doLogin() {
        val login = binding.etLogin.text.toString().trim()
        val password = binding.etPassword.text.toString()

        if (login.isEmpty() || password.isEmpty()) {
            showMessage(R.string.error_empty_fields, true)
            return
        }

        val user = Shop.login(login, password)
        if (user == null) {
            showMessage(R.string.error_wrong_credentials, true)
        } else {
            Shop.currentUser = user
            openCatalog()
        }
    }

    private fun doRegister() {
        val login = binding.etLogin.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val repeat = binding.etPasswordRepeat.text.toString()

        if (login.isEmpty() || password.isEmpty() || repeat.isEmpty()) {
            showMessage(R.string.error_empty_fields, true)
        } else if (login.length < 3) {
            showMessage(R.string.error_login_short, true)
        } else if (password.length < 3) {
            showMessage(R.string.error_password_short, true)
        } else if (password != repeat) {
            showMessage(R.string.error_password_mismatch, true)
        } else if (!Shop.register(login, password)) {
            showMessage(R.string.error_user_exists, true)
        } else {
            // Регистрация прошла: возвращаемся в режим входа
            setMode(false)
            binding.etLogin.setText(login)
            binding.etPassword.text.clear()
            showMessage(R.string.register_success, false)
        }
    }

    // Показывает красное (ошибка) или зелёное (успех) сообщение
    private fun showMessage(textRes: Int, isError: Boolean) {
        with(binding.tvMessage) {
            setText(textRes)
            if (isError) {
                setBackgroundResource(R.drawable.bg_message_error)
                setTextColor(ContextCompat.getColor(context, R.color.error))
            } else {
                setBackgroundResource(R.drawable.bg_message_success)
                setTextColor(ContextCompat.getColor(context, R.color.success_dark))
            }
            isVisible = true
        }
    }

    private fun openCatalog() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
