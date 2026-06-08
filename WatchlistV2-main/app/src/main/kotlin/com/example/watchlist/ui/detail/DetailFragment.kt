package com.example.watchlist.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.watchlist.BuildConfig
import com.example.watchlist.R
import com.example.watchlist.api.RetrofitClient
import com.example.watchlist.data.AppDatabase
import com.example.watchlist.data.MovieRepository
import com.example.watchlist.databinding.FragmentDetailBinding
import com.example.watchlist.viewmodel.DetailViewModel
import com.example.watchlist.viewmodel.ViewModelFactory
import com.google.android.material.slider.Slider

class DetailFragment : Fragment() {
    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!
    private val args: DetailFragmentArgs by navArgs()
    private lateinit var viewModel: DetailViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val db = AppDatabase.getDatabase(requireContext())
        val repository = MovieRepository(db.movieDao(), BuildConfig.TMDB_API_KEY)
        viewModel = ViewModelProvider(this, ViewModelFactory(repository))[DetailViewModel::class.java]
        viewModel.loadMovie(args.movieId)

        viewModel.movieDetails.observe(viewLifecycleOwner) { details ->
            details ?: return@observe
            binding.textTitle.text = details.title
            binding.textOverview.text = details.overview
            binding.textRating.text = "TMDB: ${String.format("%.1f", details.voteAverage)}/10"
            binding.textYear.text = details.releaseDate?.take(4) ?: "—"
            binding.textRuntime.text = details.runtime?.let { "${it} min" } ?: "—"
            binding.textTagline.text = details.tagline ?: ""
            binding.textTagline.visibility = if (details.tagline.isNullOrBlank()) View.GONE else View.VISIBLE
            binding.textGenres.text = details.genres?.joinToString(", ") { it.name } ?: "—"
            Glide.with(this)
                .load(details.posterPath?.let { RetrofitClient.IMAGE_BASE_URL + it })
                .placeholder(R.drawable.ic_movie_placeholder)
                .error(R.drawable.ic_movie_placeholder)
                .into(binding.imagePoster)
            binding.buttonWatchlist.setOnClickListener {
                viewModel.addToWatchlist(details)
                Toast.makeText(requireContext(), "Dodano do listy", Toast.LENGTH_SHORT).show()
            }
            binding.buttonRate.setOnClickListener {
                showRatingDialog(details.id, details.title)
            }
        }

        viewModel.localMovie.observe(viewLifecycleOwner) { localMovie ->
            val inWatchlist = localMovie?.isInWatchlist == true
            binding.buttonWatchlist.text = if (inWatchlist) "Na liście ✓" else "Dodaj do listy"
            binding.buttonWatchlist.isEnabled = !inWatchlist
            if (localMovie?.isWatched == true && localMovie.userRating > 0f) {
                binding.textUserRating.visibility = View.VISIBLE
                binding.textUserRating.text = "Twoja ocena: ${localMovie.userRating}/10"
            } else {
                binding.textUserRating.visibility = View.GONE
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            binding.contentGroup.visibility = if (loading) View.GONE else View.VISIBLE
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show() }
        }
    }

    private fun showRatingDialog(movieId: Int, title: String) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_rating, null)
        val slider = dialogView.findViewById<Slider>(R.id.sliderRating)
        slider.value = 5f
        AlertDialog.Builder(requireContext())
            .setTitle("Oceń: $title")
            .setView(dialogView)
            .setPositiveButton("Zapisz") { _, _ ->
                viewModel.rateMovie(movieId, slider.value)
                Toast.makeText(requireContext(), "Ocena zapisana: ${slider.value}/10", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Anuluj", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
