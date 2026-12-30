package com.practicum.playlistmaker.search.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.ConcatAdapter
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.core.ui.TrackUi
import com.practicum.playlistmaker.core.ui.initializePlaceHolderIconText
import com.practicum.playlistmaker.player.ui.AudioPlayerActivity
import com.practicum.playlistmaker.core.ui.initializeToolbar
import com.practicum.playlistmaker.databinding.ActivitySearchBinding
import org.koin.androidx.viewmodel.ext.android.viewModel

class SearchActivity : AppCompatActivity() {

    private val viewModel: SearchActivityViewModel by viewModel()
    private lateinit var trackAdapter: TrackAdapter
    private lateinit var clearButtonAdapter: ClearButtonAdapter

    private lateinit var binding: ActivitySearchBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.search)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initializeToolbar(
            R.string.search,
            binding.searchHead.toolbarButtonArrowBack,
            binding.searchHead.toolbarText
        )
        initializeViews()

        viewModel.openTrack.observe(this) {
            val intent = Intent(
                this,
                AudioPlayerActivity::class.java
            ).apply { putExtra(TrackUi.EXTRA_TRACK, it) }
            startActivity(intent)
        }
        viewModel.screenState.observe(this, ::render)

        viewModel.searchString.observe(this) {
            if (it.isNullOrEmpty()) {
                binding.clearIcon.visibility = View.INVISIBLE
            } else {
                binding.clearIcon.visibility = View.VISIBLE
            }
        }
    }

    private fun initializeViews() {

        trackAdapter = TrackAdapter { track ->
            viewModel.throttleOpenTrack(track)
        }
        clearButtonAdapter = ClearButtonAdapter { viewModel.clearTrackHistory() }

        binding.trackRecyclerView.adapter = ConcatAdapter(trackAdapter, clearButtonAdapter)

        binding.inputEditText.addTextChangedListener(
            onTextChanged = { s, _, _, _ ->
                viewModel.onSearchStringChanged(s?.toString().orEmpty())
            })

        binding.inputEditText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                viewModel.onClickSearchButton()
                true
            } else {
                false
            }
        }

        binding.inputEditText.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus && binding.inputEditText.text.isEmpty()) viewModel.onSearchStringChanged(
                binding.inputEditText.text.toString()
            )
        }

        binding.clearIcon.setOnClickListener {
            binding.inputEditText.setText("")
            val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.hideSoftInputFromWindow(binding.inputEditText.windowToken, 0)
        }

        binding.searchPlaceHolderUpdateButton.setOnClickListener { viewModel.onClickSearchButton() }
    }

    private fun render(screenState: SearchScreenState) {
        when (screenState) {
            is SearchScreenState.Start -> {
                hidePlaceHolder()
                hideProgressBar()
                hideSearchHistoryViewsElements()
                trackAdapter.updateTrackList(emptyList())
            }

            is SearchScreenState.History -> {
                hidePlaceHolder()
                hideProgressBar()
                showSearchHistoryViewsElements()
                trackAdapter.updateTrackList(screenState.trackList)
            }

            is SearchScreenState.InProgress -> {
                hidePlaceHolder()
                showProgressBar()
                hideSearchHistoryViewsElements()
                trackAdapter.updateTrackList(emptyList())
            }

            is SearchScreenState.Empty -> {
                showPlaceHolder(R.drawable.ic_search_not_found, R.string.not_found)
                hideProgressBar()
                hideSearchHistoryViewsElements()
                trackAdapter.updateTrackList(emptyList())
            }

            is SearchScreenState.Error -> {
                showPlaceHolder(R.drawable.ic_search_no_connect, R.string.no_connect, true)
                hideProgressBar()
                hideSearchHistoryViewsElements()
                trackAdapter.updateTrackList(emptyList())
            }

            is SearchScreenState.Successful -> {
                hidePlaceHolder()
                hideProgressBar()
                hideSearchHistoryViewsElements()
                trackAdapter.updateTrackList(screenState.trackList)
            }
        }
    }

    private fun hidePlaceHolder() {
        binding.searchPlaceHolder.visibility = View.GONE
    }

    private fun showPlaceHolder(
        @DrawableRes iconId: Int, @StringRes textId: Int, visibleButton: Boolean = false
    ) {
        initializePlaceHolderIconText(
            binding.placeHolderIconText.ic, binding.placeHolderIconText.text,
            iconId, textId
        )
        binding.searchPlaceHolder.visibility = View.VISIBLE
        binding.searchPlaceHolderUpdateButton.visibility =
            if (visibleButton) View.VISIBLE else View.INVISIBLE
    }

    private fun hideSearchHistoryViewsElements() {
        binding.searchHistoryHeader.visibility = View.GONE
        clearButtonAdapter.visible = false
    }

    private fun hideProgressBar() {
        binding.searchProgressBar.visibility = View.GONE
    }

    private fun showProgressBar() {
        binding.searchProgressBar.visibility = View.VISIBLE
    }

    private fun showSearchHistoryViewsElements() {
        binding.searchHistoryHeader.visibility = View.VISIBLE
        clearButtonAdapter.visible = true
    }
}