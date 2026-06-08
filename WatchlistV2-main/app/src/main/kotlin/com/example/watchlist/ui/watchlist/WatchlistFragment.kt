package com.example.watchlist.ui.watchlist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.watchlist.BuildConfig
import com.example.watchlist.R
import com.example.watchlist.data.AppDatabase
import com.example.watchlist.data.Movie
import com.example.watchlist.data.MovieRepository
import com.example.watchlist.databinding.FragmentWatchlistBinding
import com.example.watchlist.viewmodel.ViewModelFactory
import com.example.watchlist.viewmodel.WatchlistViewModel
import com.google.android.material.slider.Slider

class WatchlistFragment : Fragment() {
    private var _binding: FragmentWatchlistBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: WatchlistViewModel
    private lateinit var adapter: WatchlistAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentWatchlistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val db = AppDatabase.getDatabase(requireContext())
        val repository = MovieRepository(db.movieDao(), BuildConfig.TMDB_API_KEY)
        viewModel = ViewModelProvider(this, ViewModelFactory(repository))[WatchlistViewModel::class.java]

        adapter = WatchlistAdapter(
            onMovieClick = { movie ->
                val action = WatchlistFragmentDirections.actionWatchlistFragmentToDetailFragment(movie.id)
                findNavController().navigate(action)
            },
            onRemoveClick = { movie -> showRemoveDialog(movie) },
            onRateClick = { movie -> showRatingDialog(movie) }
        )

        binding.recyclerWatchlist.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerWatchlist.adapter = adapter

        viewModel.watchlist.observe(viewLifecycleOwner) { movies ->
            adapter.submitList(movies)
            binding.textEmpty.visibility = if (movies.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun showRemoveDialog(movie: Movie) {
        AlertDialog.Builder(requireContext())
            .setTitle("Usuń film")
            .setMessage("Czy na pewno chcesz usunąć \"${movie.title}\" z listy?")
            .setPositiveButton("Usuń") { _, _ ->
                viewModel.removeFromWatchlist(movie.id)
                Toast.makeText(requireContext(), "Usunięto z listy", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Anuluj", null)
            .show()
    }

    private fun showRatingDialog(movie: Movie) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_rating, null)
        val slider = dialogView.findViewById<Slider>(R.id.sliderRating)
        slider.value = if (movie.userRating > 0f) movie.userRating else 5f
        AlertDialog.Builder(requireContext())
            .setTitle("Oceń: ${movie.title}")
            .setView(dialogView)
            .setPositiveButton("Zapisz") { _, _ ->
                viewModel.rateMovie(movie.id, slider.value)
                Toast.makeText(requireContext(), "Ocena: ${slider.value}/10", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Anuluj", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}