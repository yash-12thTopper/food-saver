package com.foodsaver.app.ui.ngo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.foodsaver.app.R
import com.foodsaver.app.databinding.FragmentNgoDashboardBinding
import com.foodsaver.app.util.SessionManager
import com.foodsaver.app.util.UiState
import com.google.android.material.snackbar.Snackbar

class NgoDashboardFragment : Fragment() {
    private var _binding: FragmentNgoDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: NgoDashboardViewModel by viewModels()
    private lateinit var sessionManager: SessionManager
    private val foodPostAdapter = FoodPostAdapter { post ->
        viewModel.acceptFoodPost(post.id)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNgoDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        binding.toolbar.inflateMenu(R.menu.menu_dashboard)
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            if (menuItem.itemId == R.id.action_logout) {
                logout()
                true
            } else {
                false
            }
        }

        binding.recyclerFoodPosts.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = foodPostAdapter
        }

        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.loadFoodPosts()
        }

        observePosts()
        observeAcceptState()
        viewModel.loadFoodPosts()
    }

    private fun observePosts() {
        viewModel.postsState.observe(viewLifecycleOwner) { state ->
            when (state) {
                UiState.Idle -> binding.swipeRefreshLayout.isRefreshing = false
                UiState.Loading -> binding.swipeRefreshLayout.isRefreshing = true
                is UiState.Success -> {
                    binding.swipeRefreshLayout.isRefreshing = false
                    foodPostAdapter.submitList(state.data)
                    binding.textEmptyState.visibility = if (state.data.isEmpty()) View.VISIBLE else View.GONE
                }
                is UiState.Error -> {
                    binding.swipeRefreshLayout.isRefreshing = false
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
                    binding.textEmptyState.visibility = if (foodPostAdapter.itemCount == 0) View.VISIBLE else View.GONE
                }
            }
        }
    }

    private fun observeAcceptState() {
        viewModel.acceptState.observe(viewLifecycleOwner) { state ->
            when (state) {
                UiState.Idle -> Unit
                UiState.Loading -> Unit
                is UiState.Success -> {
                    Snackbar.make(binding.root, "Food accepted! Please arrange pickup.", Snackbar.LENGTH_LONG).show()
                    viewModel.resetAcceptState()
                }
                is UiState.Error -> {
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
                    viewModel.resetAcceptState()
                }
            }
        }
    }

    private fun logout() {
        sessionManager.clearSession()
        findNavController().navigate(R.id.action_ngoDashboardFragment_to_roleSelectionFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
