//import javax.swing.plaf.basic.BasicSliderUI;
//import javax.swing.*;
//import java.awt.*;
//import java.awt.geom.RoundRectangle2D;
//
//public class CustomSliderUI extends BasicSliderUI {
//
//    // Track color
//    private static final Color TRACK_COLOR = new Color(50, 50, 50);
//    // Filled color
//    private static final Color FILLED_TRACK_COLOR = MusicPlayerGUI.ACCENT_COLOR;
//    // Thumb color
//    private static final Color THUMB_COLOR = MusicPlayerGUI.ACCENT_COLOR;
//
//    public CustomSliderUI(JSlider b) {
//        super(b);
//    }
//
//    @Override
//    public void paintTrack(Graphics g) {
//        Graphics2D g2d = (Graphics2D) g;
//        Rectangle trackBounds = trackRect;
//
//        // Anti-alias
//        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//
//        // Draw unfilled
//        g2d.setColor(TRACK_COLOR);
//        g2d.fill(new RoundRectangle2D.Double(trackBounds.x, trackBounds.y + trackBounds.height / 2 - 3,
//                trackBounds.width, 6, 6, 6));
//
//        // Draw filled
//        int thumbMiddle = thumbRect.x + (thumbRect.width / 2);
//        g2d.setColor(FILLED_TRACK_COLOR);
//        g2d.fill(new RoundRectangle2D.Double(trackBounds.x, trackBounds.y + trackBounds.height / 2 - 3,
//                thumbMiddle - trackBounds.x, 6, 6, 6));
//    }
//
//    @Override
//    public void paintThumb(Graphics g) {
//        Graphics2D g2d = (Graphics2D) g;
//        Rectangle thumbBounds = thumbRect;
//
//        // Anti-alias
//        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//
//        // Draw circle
//        g2d.setColor(THUMB_COLOR);
//        g2d.fillOval(thumbBounds.x, thumbBounds.y, thumbBounds.width, thumbBounds.height);
//    }
//}