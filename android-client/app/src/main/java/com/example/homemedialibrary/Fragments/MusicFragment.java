package com.example.homemedialibrary.Fragments;

import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.homemedialibrary.API.ApiClient;
import com.example.homemedialibrary.API.ApiService;
import com.example.homemedialibrary.Adapters.MediaAdapter;
import com.example.homemedialibrary.DTO.MediaLibDTO;
import com.example.homemedialibrary.R;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MusicFragment extends Fragment {

    private RecyclerView recyclerView;
    private MediaAdapter adapter;

    private MediaPlayer mediaPlayer;
    private List<MediaLibDTO> musicList;
    private int currentIndex = -1;

    private TextView trackName, trackAuthor;
    private ImageButton playPauseBtn, nextBtn, prevBtn;
    private SeekBar seekBar;
    private View playerPanel;

    private Handler handler = new Handler();

    private Runnable updateSeekbar;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_music, container, false);
        recyclerView = view.findViewById(R.id.recycler_music);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // инициализация панели плеера
        playerPanel = view.findViewById(R.id.player_panel);
        trackName = view.findViewById(R.id.player_track_name);
        trackAuthor = view.findViewById(R.id.player_track_author);
        playPauseBtn = view.findViewById(R.id.button_play_pause);
        nextBtn = view.findViewById(R.id.button_next);
        prevBtn = view.findViewById(R.id.button_prev);
        seekBar = view.findViewById(R.id.player_seekbar);

        playPauseBtn.setOnClickListener(v -> togglePlayPause());
        nextBtn.setOnClickListener(v -> playNext());
        prevBtn.setOnClickListener(v -> playPrevious());

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                }
            }

            public void onStartTrackingTouch(SeekBar seekBar) {}
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        loadMusic();

        return view;
    }

    private void loadMusic(){
        ApiService service = ApiClient.getApiService();
        service.getAllMediaByTypes("Music").enqueue(new Callback<List<MediaLibDTO>>() {
            @Override
            public void onResponse(Call<List<MediaLibDTO>> call, Response<List<MediaLibDTO>> response) {
                if(response.isSuccessful() && response.body() != null){
                    musicList = response.body();
                    adapter = new MediaAdapter(musicList , item -> {
                        currentIndex = musicList.indexOf(item);
                        playMusic(item);
                    });
                    recyclerView.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<List<MediaLibDTO>> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка сервера", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void playMusic(MediaLibDTO item) {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
        }

        String BASE_URL = "http://172.20.10.2:8081/api/values/";
        Uri audioUri = Uri.parse(BASE_URL + item.getFilename());

        mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(getContext(), audioUri);
            mediaPlayer.setOnPreparedListener(mp -> {
                mediaPlayer.start();
                playPauseBtn.setImageResource(android.R.drawable.ic_media_pause);
                seekBar.setMax(mediaPlayer.getDuration());
                updateSeekBar();
            });
            mediaPlayer.prepareAsync();

            trackName.setText(item.getName());
            trackAuthor.setText(item.getDescription());
            playerPanel.setVisibility(View.VISIBLE);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Ошибка воспроизведения", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateSeekBar() {
        updateSeekbar = () -> {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                seekBar.setProgress(mediaPlayer.getCurrentPosition());
                handler.postDelayed(updateSeekbar, 1000);
            }
        };
        handler.post(updateSeekbar);
    }

    private void togglePlayPause() {
        if (mediaPlayer == null) return;

        if (mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            playPauseBtn.setImageResource(android.R.drawable.ic_media_play);
        } else {
            mediaPlayer.start();
            playPauseBtn.setImageResource(android.R.drawable.ic_media_pause);
            updateSeekBar();
        }
    }

    private void playNext() {
        if (musicList == null || currentIndex < 0 || currentIndex + 1 >= musicList.size()) return;
        currentIndex++;
        playMusic(musicList.get(currentIndex));
    }

    private void playPrevious() {
        if (musicList == null || currentIndex <= 0) return;
        currentIndex--;
        playMusic(musicList.get(currentIndex));
    }

    @Override
    public void onDestroy() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        super.onDestroy();
    }
}
