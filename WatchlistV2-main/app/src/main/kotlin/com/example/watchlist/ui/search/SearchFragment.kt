package com.example.watchlist.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.watchlist.BuildConfig
import com.example.watchlist.data.AppDatabase
import com.example.watchlist.data.MovieRepository
import com.example.watchlist.databinding.FragmentSearchBinding
import com.example.watchlist.viewmodel.SearchViewModel
import com.example.watchlist.viewmodel.ViewModelFactory

class SearchFragment : Fragment() {
    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: SearchViewModel
    private lateinit var adapter: SearchAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val db = AppDatabase.getDatabase(requireContext())
        val repository = MovieRepository(db.movieDao(), BuildConfig.TMDB_API_KEY)
        viewModel = ViewModelProvider(this, ViewModelFactory(repository))[SearchViewModel::class.java]

        adapter = SearchAdapter(
            onMovieClick = { movie ->
                val action = SearchFragmentDirections.actionSearchFragmentToDetailFragment(movie.id)
                findNavController().navigate(action)
            },
            onAddClick = { movie ->
                viewModel.addToWatchlist(movie)
                Toast.makeText(requireContext(), "Dodano do listy", Toast.LENGTH_SHORT).show()
            }
        )
        binding.recyclerSearch.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext())
        binding.recyclerSearch.adapter = adapter

        binding.editSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                viewModel.searchMovies(binding.editSearch.text.toString())
                true
            } else false
        }

        binding.buttonSearch.setOnClickListener {
            viewModel.searchMovies(binding.editSearch.text.toString())
        }

        viewModel.searchResults.observe(viewLifecycleOwner) { results ->
            adapter.submitList(results)
            binding.textEmpty.visibility = if (results.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                android.util.Log.e("WATCHLIST", it)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
