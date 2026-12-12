package com.practicum.playlistmaker.search.ui

import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.core.ui.TrackUi

class TrackAdapter(private val onElementClick: (TrackUi) -> Unit) :
    RecyclerView.Adapter<TrackAdapter.TrackViewHolder>() {
    private val trackList = mutableListOf<TrackUi>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrackViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.track_list_element, parent, false)
        return TrackViewHolder(view, onElementClick)
    }

    override fun onBindViewHolder(holder: TrackViewHolder, position: Int) {
        holder.bind(trackList[position])
    }

    override fun getItemCount() = trackList.size

    fun updateTrackList(newTrackList: List<TrackUi>) {
        if (trackList == newTrackList) return
        trackList.clear()
        trackList.addAll(newTrackList)
        notifyDataSetChanged()
    }

    class TrackViewHolder(itemView: View, onElementClick: (TrackUi) -> Unit) :
        RecyclerView.ViewHolder(itemView) {
        private var track: TrackUi? = null
        private val trackListElement =
            itemView.findViewById<ConstraintLayout>(R.id.track_list_element)
        private val trackNameView = itemView.findViewById<TextView>(R.id.track_name)
        private val artistNameView = itemView.findViewById<TextView>(R.id.artist_name)
        private val trackTimeView = itemView.findViewById<TextView>(R.id.track_time)
        private val trackArtView = itemView.findViewById<ImageView>(R.id.track_art)

        init {
            trackListElement.setOnClickListener { track?.let { onElementClick(it) } }
        }

        private val dpRadius: RoundedCorners = RoundedCorners(
            TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                2f,
                itemView.context.resources.displayMetrics
            ).toInt()
        )

        fun bind(track: TrackUi) {

            this.track = track

            trackNameView.text = track.trackName
            artistNameView.text = track.artistName
            trackTimeView.text = track.trackTime

            Glide.with(trackArtView)
                .load(track.artworkUrl100)
                .placeholder(R.drawable.track_placeholder)
                .transform(dpRadius)
                .into(trackArtView)
        }
    }
}