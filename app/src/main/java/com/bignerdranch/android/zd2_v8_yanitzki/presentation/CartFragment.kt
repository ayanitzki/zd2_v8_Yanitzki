package com.bignerdranch.android.zd2_v8_yanitzki.presentation

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.bignerdranch.android.zd2_v8_yanitzki.R
import com.bignerdranch.android.zd2_v8_yanitzki.databinding.*

class CartFragment : Fragment(R.layout.fragment_cart) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentCartBinding.bind(view)
        val db = AppDatabase.getDatabase(requireContext())

        binding.rvCart.setupCurvedScaling()

        lateinit var adapter: FoodAdapter
        adapter = FoodAdapter("✕") { item ->
            val cartItem = item.rawObject as CartItem
            lifecycleScope.launch {
                db.cartDao().delete(cartItem)
                Toast.makeText(requireContext(), "Удалено", Toast.LENGTH_SHORT).show()
                loadCart(db, adapter)
            }
        }
        binding.rvCart.adapter = adapter

        binding.btnBackCart.setOnClickListener { parentFragmentManager.popBackStack() }

        loadCart(db, adapter)
    }

    private fun loadCart(db: AppDatabase, adapter: FoodAdapter) {
        lifecycleScope.launch {
            val items = db.cartDao().getAll().map {
                FoodUiModel(it.id.toString(), it.name, it.category, it)
            }
            adapter.submitList(items)
        }
    }
}