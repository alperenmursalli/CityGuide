package com.example.cityguide.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cityguide.R
import com.example.cityguide.data.MockRepository
import com.example.cityguide.model.User

/**
 * Kullanıcı Giriş ve Kayıt Ekranı.
 * Kullanıcı doğrulaması ve yeni hesap kayıt işlemlerini gerçekleştirir.
 */
class AuthActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)

        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        btnLogin.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Lütfen tüm alanları doldurun", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val found = MockRepository.users.find { it.username == username && it.password == password }
            if (found != null) {
                MockRepository.currentUser = found
                Toast.makeText(this, "Giriş Başarılı: $username", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, ExploreMapActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Kullanıcı adı veya şifre hatalı", Toast.LENGTH_SHORT).show()
            }
        }

        btnRegister.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Kayıt için kullanıcı adı ve şifre gerekli", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val existing = MockRepository.users.find { it.username == username }
            if (existing != null) {
                Toast.makeText(this, "Bu kullanıcı adı zaten alınmış", Toast.LENGTH_SHORT).show()
            } else {
                val newUser = User(System.currentTimeMillis().toString(), username, "$username@example.com", password)
                MockRepository.users.add(newUser)
                MockRepository.currentUser = newUser
                Toast.makeText(this, "Kayıt olundu ve giriş yapıldı: $username", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, ExploreMapActivity::class.java))
                finish()
            }
        }
    }
}
