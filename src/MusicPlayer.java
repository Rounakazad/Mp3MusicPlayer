import javazoom.jl.player.advanced.AdvancedPlayer;
import javazoom.jl.player.advanced.PlaybackEvent;
import javazoom.jl.player.advanced.PlaybackListener;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.File;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;

public class MusicPlayer extends PlaybackListener{
    // Playback sync
    private static final Object playSignal = new Object();

    // GUI reference
    private MusicPlayerGUI musicPlayerGUI;

    // Current song
    private Song currentSong;
    public Song getCurrentSong(){
        return currentSong;
    }

    // Song playlist
    private ArrayList<Song> playlist;
    // Playlist index
    private int currentPlaylistIndex;

    // JLayer player
    private AdvancedPlayer advancedPlayer;

    // Pause flag
    private boolean isPaused;
    // Song end flag
    private boolean songFinished;
    // Nav flags
    private boolean pressedNext, pressedPrev;

    // Last frame played
    private int currentFrame;
    public void setCurrentFrame(int frame){
        this.currentFrame = frame;
    }

    // Time in milliseconds
    private int currentTimeInMilli;
    public void setCurrentTimeInMilli(int timeInMilli){
        this.currentTimeInMilli = timeInMilli;
    }

    // Song start time
    private long songStartingTime;

    // Input streams
    private FileInputStream fileInputStream;
    private BufferedInputStream bufferedInputStream;

    public MusicPlayer(MusicPlayerGUI musicPlayerGUI){
        this.musicPlayerGUI = musicPlayerGUI;
        // Init flags
        this.isPaused = false;
        this.songFinished = false;
        this.pressedNext = false;
        this.pressedPrev = false;
        this.currentFrame = 0;
        this.currentTimeInMilli = 0;
    }

    public void loadSong(Song song){
        currentSong = song;
        // Clear playlist
        playlist = null;

        // Stop existing
        if(advancedPlayer != null && (!isPaused || !songFinished)) {
            stopSong();
        }

        if(currentSong != null){
            // Reset state
            currentFrame = 0;
            currentTimeInMilli = 0;
            isPaused = false;
            songFinished = false;
            pressedNext = false;
            pressedPrev = false;

            // Update GUI
            musicPlayerGUI.setPlaybackSliderValue(0);
            musicPlayerGUI.updateSongTitleAndArtist(currentSong);
            musicPlayerGUI.updatePlaybackSlider(currentSong);
            musicPlayerGUI.enablePauseButtonDisablePlayButton();

            // Play song
            playCurrentSong();
        }
    }

    public void loadPlaylist(File playlistFile){
        // New playlist
        playlist = new ArrayList<>();
        try{
            // Read file
            FileReader fileReader = new FileReader(playlistFile);
            BufferedReader bufferedReader = new BufferedReader(fileReader);
            String songPath;
            // Add songs
            while((songPath = bufferedReader.readLine()) != null){
                Song song = new Song(songPath);
                playlist.add(song);
            }
            bufferedReader.close();
        }catch(Exception e){
            e.printStackTrace();
        }

        if(playlist.size() > 0){
            // Reset state
            musicPlayerGUI.setPlaybackSliderValue(0);
            currentTimeInMilli = 0;
            currentPlaylistIndex = 0;
            currentSong = playlist.get(0);
            currentFrame = 0;
            isPaused = false;
            songFinished = false;
            pressedNext = false;
            pressedPrev = false;

            // Update GUI
            musicPlayerGUI.enablePauseButtonDisablePlayButton();
            musicPlayerGUI.updateSongTitleAndArtist(currentSong);
            musicPlayerGUI.updatePlaybackSlider(currentSong);

            // Play first
            playCurrentSong();
        }
    }

    public void pauseSong(){
        if(advancedPlayer != null){
            // Set paused
            isPaused = true;
            // Stop player
            stopSong();
        }
    }

    public void stopSong(){
        if(advancedPlayer != null){
            // Stop player
            advancedPlayer.stop();
            advancedPlayer.close();
            advancedPlayer = null;
        }
        // Close streams
        try {
            if (bufferedInputStream != null) {
                bufferedInputStream.close();
                bufferedInputStream = null;
            }
            if (fileInputStream != null) {
                fileInputStream.close();
                fileInputStream = null;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void nextSong(){
        if(playlist == null || playlist.isEmpty()) return;
        // Check end
        if(currentPlaylistIndex + 1 > playlist.size() - 1) {
            stopSong();
            musicPlayerGUI.enablePlayButtonDisablePauseButton();
            return;
        }

        // Set flag
        pressedNext = true;
        // Stop current
        if(advancedPlayer != null && !songFinished && !isPaused)
            stopSong();

        // Inc index
        currentPlaylistIndex++;
        currentSong = playlist.get(currentPlaylistIndex);
        // Reset state
        currentFrame = 0;
        currentTimeInMilli = 0;
        isPaused = false;
        songFinished = false;
        pressedPrev = false;

        // Update GUI
        musicPlayerGUI.enablePauseButtonDisablePlayButton();
        musicPlayerGUI.setPlaybackSliderValue(0);
        musicPlayerGUI.updateSongTitleAndArtist(currentSong);
        musicPlayerGUI.updatePlaybackSlider(currentSong);

        // Play next
        playCurrentSong();
    }

    public void prevSong(){
        if(playlist == null || playlist.isEmpty()) return;
        // Check start
        if(currentPlaylistIndex - 1 < 0) {
            stopSong();
            musicPlayerGUI.enablePlayButtonDisablePauseButton();
            return;
        }

        // Set flag
        pressedPrev = true;
        // Stop current
        if(advancedPlayer != null && !songFinished && !isPaused)
            stopSong();

        // Dec index
        currentPlaylistIndex--;
        currentSong = playlist.get(currentPlaylistIndex);
        // Reset state
        currentFrame = 0;
        currentTimeInMilli = 0;
        isPaused = false;
        songFinished = false;
        pressedNext = false;

        // Update GUI
        musicPlayerGUI.enablePauseButtonDisablePlayButton();
        musicPlayerGUI.setPlaybackSliderValue(0);
        musicPlayerGUI.updateSongTitleAndArtist(currentSong);
        musicPlayerGUI.updatePlaybackSlider(currentSong);

        // Play previous
        playCurrentSong();
    }

    public void playCurrentSong(){
        if(currentSong == null){
            return;
        }

        try{
            // Open streams
            this.fileInputStream = new FileInputStream(currentSong.getFilePath());
            this.bufferedInputStream = new BufferedInputStream(this.fileInputStream);

            // Init player
            advancedPlayer = new AdvancedPlayer(this.bufferedInputStream);
            advancedPlayer.setPlayBackListener(this);

            // Set start time
            songStartingTime = System.currentTimeMillis() - currentTimeInMilli;

            // Start threads
            startMusicThread();
            startPlaybackSliderThread();

        }catch (Exception e){
            e.printStackTrace();
            // Error GUI
            musicPlayerGUI.enablePlayButtonDisablePauseButton();
            musicPlayerGUI.updateSongTitleAndArtist(new Song(""));
        }
    }

    private void startMusicThread(){
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    if(isPaused){
                        // Resume sync
                        synchronized(playSignal){
                            isPaused = false;
                            playSignal.notify();
                        }
                        // Play from frame
                        advancedPlayer.play(currentFrame, Integer.MAX_VALUE);
                    }else{
                        // Play from start
                        advancedPlayer.play();
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void startPlaybackSliderThread(){
        new Thread(new Runnable() {
            @Override
            public void run() {
                if(isPaused){
                    try{
                        // Wait for play
                        synchronized(playSignal){
                            playSignal.wait();
                        }
                    }catch(Exception e){
                        e.printStackTrace();
                    }
                }

                // Update loop
                while(!isPaused && !songFinished && !pressedNext && !pressedPrev){
                    try{
                        // Calc elapsed
                        long elapsedTime = System.currentTimeMillis() - songStartingTime;
                        // Calc current time
                        currentTimeInMilli = (int) (elapsedTime + (currentFrame / currentSong.getFrameRatePerMilliseconds()));

                        // Cap time
                        int totalSongLengthMilli = (int) currentSong.getMp3File().getLengthInMilliseconds();
                        if (currentTimeInMilli > totalSongLengthMilli) {
                            currentTimeInMilli = totalSongLengthMilli;
                        }

                        // Calc frame
                        int calculatedFrame = (int) (currentTimeInMilli * currentSong.getFrameRatePerMilliseconds());

                        // Cap frame
                        if (calculatedFrame > currentSong.getMp3File().getFrameCount()) {
                            calculatedFrame = currentSong.getMp3File().getFrameCount();
                        }

                        // Update slider
                        musicPlayerGUI.setPlaybackSliderValue(calculatedFrame);

                        // Small delay
                        Thread.sleep(100);
                    }catch(Exception e){
                        break;
                    }
                }
            }
        }).start();
    }

    @Override
    public void playbackStarted(PlaybackEvent evt) {
        // Play started
        System.out.println("Playback Started");
        // Reset flags
        songFinished = false;
        pressedNext = false;
        pressedPrev = false;

        // Set start time
        songStartingTime = System.currentTimeMillis() - (long)(currentFrame / currentSong.getFrameRatePerMilliseconds());
    }

    public void playbackFinished(PlaybackEvent evt){
        // Play finished
        System.out.println("Playback Finished, Event Frame: " + evt.getFrame());

        if(isPaused){
            // Save frame
            currentFrame = evt.getFrame();
            // Save time
            currentTimeInMilli = (int) (currentFrame / currentSong.getFrameRatePerMilliseconds());
            System.out.println("Song Paused at Frame: " + currentFrame + ", Time: " + currentTimeInMilli + "ms");
        }else{
            // If navigated
            if(pressedNext || pressedPrev) {
                // Reset flags
                pressedNext = false;
                pressedPrev = false;
                return;
            }

            // Song ended
            songFinished = true;
            // Set end
            currentFrame = currentSong.getMp3File().getFrameCount();
            currentTimeInMilli = (int) currentSong.getMp3File().getLengthInMilliseconds();
            musicPlayerGUI.setPlaybackSliderValue(currentFrame);

            if(playlist == null || playlist.isEmpty()){
                // No playlist
                musicPlayerGUI.enablePlayButtonDisablePauseButton();
                musicPlayerGUI.updateSongTitleAndArtist(currentSong);
            }else{
                // Last song
                if(currentPlaylistIndex == playlist.size() - 1){
                    musicPlayerGUI.enablePlayButtonDisablePauseButton();
                    musicPlayerGUI.updateSongTitleAndArtist(currentSong);
                }else{
                    // Play next
                    nextSong();
                }
            }
        }
    }
}