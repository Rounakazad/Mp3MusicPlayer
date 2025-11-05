import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Hashtable;

public class MusicPlayerGUI extends JFrame {

    // GUI colors
    public static final Color FRAME_BACKGROUND_COLOR = new Color(24, 24, 24);
    public static final Color TEXT_PRIMARY_COLOR = new Color(230, 230, 230);
    public static final Color ACCENT_COLOR = new Color(29, 185, 84);
    public static final Color BUTTON_BACKGROUND_COLOR = new Color(40, 40, 40);
    public static final Color BUTTON_HOVER_COLOR = new Color(60, 60, 60);

    private MusicPlayer musicPlayer;
    private JFileChooser jFileChooser;
    private JPanel playbackBtnsPanel;

    private JLabel songTitleLabel, songArtistLabel;
    private JSlider playbackSlider;

    public MusicPlayerGUI() {
        super("Music Player");

        // Set properties
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(null);
        getContentPane().setBackground(FRAME_BACKGROUND_COLOR);

        // Init components
        musicPlayer = new MusicPlayer(this);
        jFileChooser = new JFileChooser();
        jFileChooser.setCurrentDirectory(new File(System.getProperty("user.home")));
        jFileChooser.setFileFilter(new FileNameExtensionFilter("MP3 Files", "mp3"));

        // Add elements
        addGuiComponents();
    }

    private void addGuiComponents() {
        addToolbar();

        // Song image
        JLabel songImage = new JLabel(loadImage("/Users/rounakazad/Desktop/java/Mp3MusicPlayer/src/assests/pngegg.png"));
        songImage.setBounds(0, 60, getWidth() - 20, 225);
        add(songImage);

        // Song title
        songTitleLabel = new JLabel("Song Title");
        songTitleLabel.setBounds(0, 295, getWidth() - 10, 30);
        songTitleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        songTitleLabel.setForeground(TEXT_PRIMARY_COLOR);
        songTitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(songTitleLabel);

        // Song artist
        songArtistLabel = new JLabel("Artist");
        songArtistLabel.setBounds(0, 325, getWidth() - 10, 30);
        songArtistLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        songArtistLabel.setForeground(TEXT_PRIMARY_COLOR);
        songArtistLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(songArtistLabel);

        // Playback slider
        playbackSlider = new JSlider(JSlider.HORIZONTAL, 0, 100, 0);
        playbackSlider.setBounds(getWidth() / 2 - 160, 370, 320, 40);
        playbackSlider.setBackground(null);
        playbackSlider.setOpaque(false);
        playbackSlider.setForeground(ACCENT_COLOR);
       // playbackSlider.setUI(new CustomSliderUI(playbackSlider)); // Custom UI

        // Slider listener
        playbackSlider.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                // Pause on drag
                musicPlayer.pauseSong();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                JSlider source = (JSlider) e.getSource();
                // Get frame
                int frame = source.getValue();
                musicPlayer.setCurrentFrame(frame);

                if (musicPlayer.getCurrentSong() != null) {
                    musicPlayer.setCurrentTimeInMilli((int) (frame / musicPlayer.getCurrentSong().getFrameRatePerMilliseconds()));
                }

                // Play from pos
                musicPlayer.playCurrentSong();
                // Update buttons
                enablePauseButtonDisablePlayButton();
            }
        });
        add(playbackSlider);

        addPlaybackControls();
    }

    private void addToolbar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setBounds(0, 0, getWidth(), 30);
        toolBar.setFloatable(false);
        toolBar.setBackground(FRAME_BACKGROUND_COLOR);
        toolBar.setBorder(BorderFactory.createEmptyBorder());

        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(FRAME_BACKGROUND_COLOR);
        menuBar.setBorder(BorderFactory.createEmptyBorder());
        toolBar.add(menuBar);

        // Song menu
        JMenu songMenu = new JMenu("Song");
        songMenu.setForeground(TEXT_PRIMARY_COLOR);
        menuBar.add(songMenu);

        // Load song item
        JMenuItem loadSong = new JMenuItem("Load Song");
        loadSong.setBackground(FRAME_BACKGROUND_COLOR);
        loadSong.setForeground(TEXT_PRIMARY_COLOR);
        loadSong.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Open chooser
                int result = jFileChooser.showOpenDialog(MusicPlayerGUI.this);
                File selectedFile = jFileChooser.getSelectedFile();

                if (result == JFileChooser.APPROVE_OPTION && selectedFile != null) {
                    // Load song
                    Song song = new Song(selectedFile.getPath());
                    musicPlayer.loadSong(song);

                    // Update GUI
                    updateSongTitleAndArtist(song);
                    updatePlaybackSlider(song);
                    enablePauseButtonDisablePlayButton();
                }
            }
        });
        songMenu.add(loadSong);

        // Playlist menu
        JMenu playlistMenu = new JMenu("Playlist");
        playlistMenu.setForeground(TEXT_PRIMARY_COLOR);
        menuBar.add(playlistMenu);

        // Create playlist
        JMenuItem createPlaylist = new JMenuItem("Create Playlist");
        createPlaylist.setBackground(FRAME_BACKGROUND_COLOR);
        createPlaylist.setForeground(TEXT_PRIMARY_COLOR);
        createPlaylist.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Not implemented
                JOptionPane.showMessageDialog(MusicPlayerGUI.this, "Create Playlist functionality Yet to work on this.");
            }
        });
        playlistMenu.add(createPlaylist);

        // Load playlist
        JMenuItem loadPlaylist = new JMenuItem("Load Playlist");
        loadPlaylist.setBackground(FRAME_BACKGROUND_COLOR);
        loadPlaylist.setForeground(TEXT_PRIMARY_COLOR);
        loadPlaylist.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Playlist chooser
                JFileChooser playlistFileChooser = new JFileChooser();
                playlistFileChooser.setFileFilter(new FileNameExtensionFilter("Playlist", "txt"));
                playlistFileChooser.setCurrentDirectory(new File(System.getProperty("user.home")));

                // Show dialog
                int result = playlistFileChooser.showOpenDialog(MusicPlayerGUI.this);
                File selectedFile = playlistFileChooser.getSelectedFile();

                if (result == JFileChooser.APPROVE_OPTION && selectedFile != null) {
                    // Stop current
                    musicPlayer.stopSong();
                    // Load playlist
                    musicPlayer.loadPlaylist(selectedFile);
                }
            }
        });
        playlistMenu.add(loadPlaylist);

        add(toolBar);
    }

    private void addPlaybackControls() {
        playbackBtnsPanel = new JPanel();
        playbackBtnsPanel.setBounds(0, 435, getWidth() - 10, 80);
        playbackBtnsPanel.setBackground(FRAME_BACKGROUND_COLOR);
        playbackBtnsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10)); // Flow layout
        add(playbackBtnsPanel);

        // Previous button
        JButton previousBtn = new JButton(loadImage("/Users/rounakazad/Desktop/java/Mp3MusicPlayer/src/assests/previous.png"));
        styleButton(previousBtn); // Apply style
        previousBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Play previous
                musicPlayer.prevSong();
            }
        });
        playbackBtnsPanel.add(previousBtn);

        // Play button
        JButton playBtn = new JButton(loadImage("/Users/rounakazad/Desktop/java/Mp3MusicPlayer/src/assests/play.png"));
        styleButton(playBtn);
        playBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Show pause
                enablePauseButtonDisablePlayButton();
                // Play song
                musicPlayer.playCurrentSong();
            }
        });
        playbackBtnsPanel.add(playBtn);

        // Pause button
        JButton pauseBtn = new JButton(loadImage("/Users/rounakazad/Desktop/java/Mp3MusicPlayer/src/assests/pause.png"));
        styleButton(pauseBtn);
        pauseBtn.setVisible(false); // Hide initially
        pauseBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Show play
                enablePlayButtonDisablePauseButton();
                // Pause song
                musicPlayer.pauseSong();
            }
        });
        playbackBtnsPanel.add(pauseBtn);

        // Next button
        JButton nextBtn = new JButton(loadImage("/Users/rounakazad/Desktop/java/Mp3MusicPlayer/src/assests/next.png"));
        styleButton(nextBtn);
        nextBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Play next
                musicPlayer.nextSong();
            }
        });
        playbackBtnsPanel.add(nextBtn);
    }

    // Button style
    private void styleButton(JButton button) {
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setBackground(BUTTON_BACKGROUND_COLOR);

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(BUTTON_HOVER_COLOR);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(BUTTON_BACKGROUND_COLOR);
            }
        });
    }

    // Set slider value
    public void setPlaybackSliderValue(int frame){
        SwingUtilities.invokeLater(() -> playbackSlider.setValue(frame));
    }

    // Update song info
    public void updateSongTitleAndArtist(Song song){
        if (song != null) {
            songTitleLabel.setText(song.getSongTitle());
            songArtistLabel.setText(song.getSongArtist());
        } else {
            songTitleLabel.setText("No Song Loaded");
            songArtistLabel.setText("");
        }
    }

    // Update slider range
    public void updatePlaybackSlider(Song song){
        if (song != null && song.getMp3File() != null) {
            playbackSlider.setMaximum(song.getMp3File().getFrameCount());

            // Add labels
            Hashtable<Integer, JLabel> labelTable = new Hashtable<>();
            JLabel labelBeginning = new JLabel("00:00");
            labelBeginning.setFont(new Font("Arial", Font.BOLD, 14));
            labelBeginning.setForeground(TEXT_PRIMARY_COLOR);

            JLabel labelEnd = new JLabel(song.getSongLength());
            labelEnd.setFont(new Font("Arial", Font.BOLD, 14));
            labelEnd.setForeground(TEXT_PRIMARY_COLOR);

            labelTable.put(0, labelBeginning);
            labelTable.put(song.getMp3File().getFrameCount(), labelEnd);

            playbackSlider.setLabelTable(labelTable);
            playbackSlider.setPaintLabels(true);
        } else {
            // Reset slider
            playbackSlider.setMaximum(100);
            playbackSlider.setValue(0);
            playbackSlider.setLabelTable(null);
            playbackSlider.setPaintLabels(false);
        }
    }

    // Show pause
    public void enablePauseButtonDisablePlayButton(){
        JButton playButton = (JButton) playbackBtnsPanel.getComponent(1);
        JButton pauseButton = (JButton) playbackBtnsPanel.getComponent(2);

        playButton.setVisible(false);
        playButton.setEnabled(false);

        pauseButton.setVisible(true);
        pauseButton.setEnabled(true);
    }

    // Show play
    public void enablePlayButtonDisablePauseButton(){
        JButton playButton = (JButton) playbackBtnsPanel.getComponent(1);
        JButton pauseButton = (JButton) playbackBtnsPanel.getComponent(2);

        playButton.setVisible(true);
        playButton.setEnabled(true);

        pauseButton.setVisible(false);
        pauseButton.setEnabled(false);
    }

    // Load image
    private ImageIcon loadImage(String imagePath){
        try{
            BufferedImage image = ImageIO.read(new File(imagePath));
            return new ImageIcon(image);
        }catch (Exception e){
            System.err.println("Error loading image: " + imagePath);
            e.printStackTrace();
        }
        return null;
    }
}