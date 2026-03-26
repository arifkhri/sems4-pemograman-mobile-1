package com.example.layout

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.layout.databinding.ActivityRegisterBinding

class RegisterActivity : AppCompatActivity() {
//    lateinit var nameField: EditText
//    lateinit var emailField: EditText
//    lateinit var phoneField: EditText
//    lateinit var passwordField: EditText
//    lateinit var confirmPasswordField: EditText
//    lateinit var registerButton: Button
//    lateinit var tvSignIn: TextView

//    fun initUI() {
//        nameField = findViewById<EditText>(R.id.nameField)
//        emailField = findViewById<EditText>(R.id.emailField)
//        phoneField = findViewById<EditText>(R.id.phoneField)
//        passwordField = findViewById<EditText>(R.id.passwordField)
//        confirmPasswordField = findViewById<EditText>(R.id.confirmPasswordField)
//        registerButton = findViewById<Button>(R.id.registerButton)
//        tvSignIn = findViewById<TextView>(R.id.tvSignIn)
//    }

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
//        setContentView(R.layout.activity_register)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
//        initUI()

        binding.tvSignIn.setOnClickListener { view ->
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.registerButton.setOnClickListener { view ->
            if (!binding.name.isNullOrEmpty() && !binding.email.isNullOrEmpty()
                && !binding.phone.isNullOrEmpty() && !binding.password.isNullOrEmpty()
                && !binding.confirmPassword.isNullOrEmpty()
            ) {
                println("Result : Success (Nama : ${binding.name}, Email : ${binding.email}, Phone : ${binding.phone})")
                val intent = Intent(this, LoginActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                println("Result : Failed")
            }
        }
    }
}
