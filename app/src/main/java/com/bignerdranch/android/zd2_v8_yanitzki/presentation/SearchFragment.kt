package com.bignerdranch.android.zd2_v8_yanitzki.presentation

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.bignerdranch.android.zd2_v8_yanitzki.R
import com.bignerdranch.android.zd2_v8_yanitzki.databinding.FragmentSearchBinding
import com.google.gson.Gson
import kotlinx.coroutines.launch

class SearchFragment : Fragment(R.layout.fragment_search) {

    private val queue by lazy { Volley.newRequestQueue(requireContext().applicationContext) }
    private val gson = Gson()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentSearchBinding.bind(view)
        val db = AppDatabase.getDatabase(requireContext())

        binding.rvSearch.setupCurvedScaling()

        val adapter = FoodAdapter("+") { item ->
            val meal = item.rawObject as MealDto
            lifecycleScope.launch {
                db.cartDao().insert(
                    CartItem(
                        mealId = meal.id.toString(),
                        name = meal.name,
                        category = meal.cuisine ?: "Еда"
                    )
                )
                Toast.makeText(requireContext(), "Добавлено в корзину", Toast.LENGTH_SHORT).show()
            }
        }
        binding.rvSearch.adapter = adapter

        binding.btnBackSearch.setOnClickListener { parentFragmentManager.popBackStack() }

        binding.etSearchQuery.doAfterTextChanged {
            loadMeals(binding, adapter)
        }

        loadMeals(binding, adapter)
    }

    private fun loadMeals(binding: FragmentSearchBinding, adapter: FoodAdapter) {
        val query = Uri.encode(binding.etSearchQuery.text.toString().trim())
        val url = "https://dummyjson.com/recipes/search?q=$query"

        val request = StringRequest(
            Request.Method.GET,
            url,
            { response ->
                val meals = gson.fromJson(response, MealResponse::class.java)?.recipes ?: emptyList()
                adapter.submitList(
                    meals.map { FoodUiModel(it.id.toString(), it.name, it.cuisine ?: "Блюдо", it) }
                )
            },
            { error ->
                Toast.makeText(requireContext(), "Ошибка: $error", Toast.LENGTH_LONG).show()
            }
        )
        queue.add(request)
    }
}