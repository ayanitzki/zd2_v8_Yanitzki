package com.bignerdranch.android.zd2_v8_yanitzki.presentation

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.gson.Gson
import com.bignerdranch.android.zd2_v8_yanitzki.R
import com.bignerdranch.android.zd2_v8_yanitzki.databinding.*

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null) {
            val prefs = getSharedPreferences("wear_food_prefs", Context.MODE_PRIVATE)
            val savedJson = prefs.getString("user_json", null)
            val startFragment = if (savedJson != null) MenuFragment() else LoginFragment()
            openFragment(startFragment, addToBackStack = false)
        }
    }

    fun openFragment(fragment: Fragment, addToBackStack: Boolean = true) {
        val transaction = supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
        if (addToBackStack) transaction.addToBackStack(null)
        transaction.commit()
    }
}

// Экран 1: Авторизация и сохранение в SharedPreferences в формате JSON
class LoginFragment : Fragment(R.layout.fragment_login) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentLoginBinding.bind(view)

        binding.btnLogin.setOnClickListener {
            val email = binding.etLogin.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Заполните все поля", Toast.LENGTH_SHORT).show()
            } else {
                val json = Gson().toJson(UserSession(email, password))
                requireContext().getSharedPreferences("wear_food_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putString("user_json", json)
                    .apply()

                (activity as? MainActivity)?.openFragment(MenuFragment(), addToBackStack = false)
            }
        }
    }
}

// Экран 2: Меню со значками
class MenuFragment : Fragment(R.layout.fragment_menu) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentMenuBinding.bind(view)

        binding.btnOpenSearch.setOnClickListener {
            (activity as? MainActivity)?.openFragment(SearchFragment())
        }
        binding.btnOpenCart.setOnClickListener {
            (activity as? MainActivity)?.openFragment(CartFragment())
        }
    }
}