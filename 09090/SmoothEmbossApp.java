import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

public class SmoothEmbossApp {

    public static void main(String[] args) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Images", "jpg", "png", "jpeg"));
        
        if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            try {
                BufferedImage src = ImageIO.read(chooser.getSelectedFile());
                int w = src.getWidth();
                int h = src.getHeight();

                // 1. 顯著加大模糊半徑 (radius 設為 3 或更高)，讓灰白處更模糊平滑
                BufferedImage smooth = applyBlur(src, 3); 

                BufferedImage resultImg = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);

                for (int y = 1; y < h - 1; y++) {
                    for (int x = 1; x < w - 1; x++) {
                        // 取得灰階值 [cite: 29, 31]
                        int L = getGray(smooth.getRGB(x - 1, y));
                        int R = getGray(smooth.getRGB(x + 1, y));
                        int T = getGray(smooth.getRGB(x, y - 1));
                        int B = getGray(smooth.getRGB(x, y + 1));

                        // 2. 計算梯度 (Finite Difference) [cite: 30, 31]
                        double gradX = (R - L) / 2.0;
                        double gradY = (B - T) / 2.0;

                        // 3. 合併 Ix 與 Iy 並轉換為「灰白浮雕感」
                        // 取兩者平均或最大變動量，並加上 128 偏移 
                        int combinedGrad = (int)((gradX + gradY) / 2.0);
                        int finalPixel = Math.max(0, Math.min(255, combinedGrad + 128));

                        resultImg.setRGB(x, y, new Color(finalPixel, finalPixel, finalPixel).getRGB());
                    }
                }

                // 4. 生成單張結果視窗
                showResult(resultImg);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // 均值濾波 (Average of differences) 
    private static BufferedImage applyBlur(BufferedImage img, int r) {
        int w = img.getWidth(), h = img.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        for (int y = r; y < h - r; y++) {
            for (int x = r; x < w - r; x++) {
                int rgbR=0, rgbG=0, rgbB=0, count=0;
                for (int ky = -r; ky <= r; ky++) {
                    for (int kx = -r; kx <= r; kx++) {
                        Color c = new Color(img.getRGB(x + kx, y + ky));
                        rgbR += c.getRed(); rgbG += c.getGreen(); rgbB += c.getBlue();
                        count++;
                    }
                }
                out.setRGB(x, y, new Color(rgbR/count, rgbG/count, rgbB/count).getRGB());
            }
        }
        return out;
    }

    private static int getGray(int rgb) {
        Color c = new Color(rgb);
        return (int)(c.getRed() * 0.299 + c.getGreen() * 0.587 + c.getBlue() * 0.114);
    }

    private static void showResult(BufferedImage img) {
        JFrame frame = new JFrame("灰白模糊邊緣效果 (Embossed)");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new JScrollPane(new JLabel(new ImageIcon(img))));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}