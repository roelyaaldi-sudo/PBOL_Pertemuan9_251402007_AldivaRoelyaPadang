import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class GaleriHewan extends JFrame {

    private static final int IMAGE_SIZE = 190;
    private static final Border DEFAULT_IMAGE_BORDER = BorderFactory.createLineBorder(Color.WHITE, 3);
    private static final Border HOVER_IMAGE_BORDER = BorderFactory.createLineBorder(Color.BLUE, 3);

    public GaleriHewan() {
        setTitle("Galeri Hewan");
        setSize(750, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout(0, 8));
        setIconImage(createAppIcon());

        initMenuBar();
        initMainContent();
        initBottomButton();
        initWindowListener();
    }

    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuFile = new JMenu("File");
        menuFile.setMnemonic(KeyEvent.VK_F);

        JMenuItem itemSapaSemua = new JMenuItem("Sapa Semua Hewan");
        itemSapaSemua.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        itemSapaSemua.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Semua hewan senang disapa olehmu!",
                "Message",
                JOptionPane.INFORMATION_MESSAGE
        ));

        JMenuItem itemKeluar = new JMenuItem("Keluar");
        itemKeluar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
        itemKeluar.addActionListener(e -> konfirmasiKeluar());

        menuFile.add(itemSapaSemua);
        menuFile.addSeparator();
        menuFile.add(itemKeluar);

        JMenu menuBantuan = new JMenu("Bantuan");
        menuBantuan.setMnemonic(KeyEvent.VK_B);

        JMenuItem itemCaraInteraksi = new JMenuItem("Cara Interaksi");
        itemCaraInteraksi.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        itemCaraInteraksi.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "• Arahkan kursor (hover) ke gambar hewan untuk efek sorotan.\n"
                        + "• Klik gambar hewan untuk menyapa masing-masing hewan.\n"
                        + "• Klik tombol 'Sapa Mereka!' di bagian bawah untuk menyapa semuanya.",
                "Petunjuk",
                JOptionPane.INFORMATION_MESSAGE
        ));

        menuBantuan.add(itemCaraInteraksi);

        menuBar.add(menuFile);
        menuBar.add(menuBantuan);
        setJMenuBar(menuBar);
    }

    private void initMainContent() {
        JPanel galleryPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        galleryPanel.setBackground(Color.WHITE);
        galleryPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 15, 25));

        galleryPanel.add(createAnimalCard(
                "Anjing",
                "dog.jpg",
                "Guk Guk",
                "Halo sahabat! Ayo main lempar bola!"
        ));
        galleryPanel.add(createAnimalCard(
                "Kucing",
                "cat.jpg",
                "Meow Meow",
                "Purrr... elus kepalaku dong!"
        ));
        galleryPanel.add(createAnimalCard(
                "Hamster",
                "hamster.jpg",
                "Ciittt Cittt",
                "Hai! Ada kuaci buat aku nggak?"
        ));

        add(galleryPanel, BorderLayout.CENTER);
    }

    private JPanel createAnimalCard(String namaHewan, String fileGambar, String suara, String sapaan) {
        JPanel cardPanel = new JPanel(new BorderLayout(0, 10));
        cardPanel.setBackground(Color.WHITE);

        JLabel imageLabel = createImageLabel(fileGambar);
        imageLabel.setBorder(DEFAULT_IMAGE_BORDER);
        imageLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel soundLabel = new JLabel(suara, SwingConstants.CENTER);
        soundLabel.setFont(soundLabel.getFont().deriveFont(Font.BOLD, 13f));
        soundLabel.setForeground(Color.BLACK);

        JPopupMenu popupMenu = createCardPopupMenu(namaHewan, sapaan);
        imageLabel.setComponentPopupMenu(popupMenu);

        imageLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                imageLabel.setBorder(HOVER_IMAGE_BORDER);
                soundLabel.setForeground(Color.BLUE);
                soundLabel.setText(suara + "!");
            }

            @Override
            public void mouseExited(MouseEvent e) {
                imageLabel.setBorder(DEFAULT_IMAGE_BORDER);
                soundLabel.setForeground(Color.BLACK);
                soundLabel.setText(suara);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    sapaHewan(namaHewan, sapaan);
                }
            }
        });

        JPanel imageWrapper = new JPanel(new GridBagLayout());
        imageWrapper.setBackground(Color.WHITE);
        imageWrapper.add(imageLabel);

        cardPanel.add(imageWrapper, BorderLayout.CENTER);
        cardPanel.add(soundLabel, BorderLayout.SOUTH);
        return cardPanel;
    }

    private JLabel createImageLabel(String fileGambar) {
        JLabel label = new JLabel("", SwingConstants.CENTER);
        Dimension size = new Dimension(IMAGE_SIZE, IMAGE_SIZE);
        label.setPreferredSize(size);
        label.setMinimumSize(size);
        label.setMaximumSize(size);

        File file = new File(fileGambar);
        if (file.exists() && file.isFile()) {
            try {
                BufferedImage img = ImageIO.read(file);
                if (img != null) {
                    Image scaled = img.getScaledInstance(IMAGE_SIZE, IMAGE_SIZE, Image.SCALE_SMOOTH);
                    label.setIcon(new ImageIcon(scaled));
                    return label;
                }
            } catch (IOException ignored) {
                // Fallback to missing-file placeholder below
            }
        }

        label.setText("[" + fileGambar + " tidak ditemukan]");
        label.setOpaque(true);
        label.setBackground(Color.LIGHT_GRAY);
        label.setForeground(Color.DARK_GRAY);
        return label;
    }

    private JPopupMenu createCardPopupMenu(String namaHewan, String sapaan) {
        JPopupMenu popup = new JPopupMenu();

        JMenuItem itemSapa = new JMenuItem("Sapa " + namaHewan);
        itemSapa.addActionListener(e -> sapaHewan(namaHewan, sapaan));

        JMenuItem itemSapaSemua = new JMenuItem("Sapa Semua Hewan");
        itemSapaSemua.addActionListener(e -> sapaSemuaDialog());

        popup.add(itemSapa);
        popup.addSeparator();
        popup.add(itemSapaSemua);
        return popup;
    }

    private void sapaHewan(String namaHewan, String sapaan) {
        JOptionPane.showMessageDialog(
                this,
                namaHewan + " berkata: \"" + sapaan + "\"",
                "Sapa " + namaHewan,
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void sapaSemuaDialog() {
        JOptionPane.showMessageDialog(
                this,
                "Halo teman-teman kecil!\n"
                        + "Anjing: Guk Guk!\n"
                        + "Kucing: Meow Meow!\n"
                        + "Hamster: Ciittt Cittt!",
                "Sapaan Terkirim",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void initBottomButton() {
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 6, 6, 6));

        JButton btnSapaMereka = new JButton("Sapa Mereka!");
        btnSapaMereka.setFont(btnSapaMereka.getFont().deriveFont(Font.BOLD, 13f));
        btnSapaMereka.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSapaMereka.setPreferredSize(new Dimension(0, 32));
        btnSapaMereka.addActionListener(e -> sapaSemuaDialog());

        bottomPanel.add(btnSapaMereka, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void initWindowListener() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                konfirmasiKeluar();
            }
        });
    }

    private void konfirmasiKeluar() {
        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Kamu yakin gamau sapa mereka :(",
                "Konfirmasi Keluar",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (pilihan == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    private Image createAppIcon() {
        BufferedImage icon = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = icon.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(45, 115, 220));
        g2.fillRoundRect(2, 2, 28, 28, 8, 8);
        g2.setColor(Color.WHITE);
        g2.fillOval(10, 15, 12, 10);
        g2.fillOval(7, 9, 5, 6);
        g2.fillOval(13, 6, 5, 6);
        g2.fillOval(20, 9, 5, 6);
        g2.dispose();
        return icon;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Gunakan Look and Feel default jika sistem tidak tersedia
        }

        SwingUtilities.invokeLater(() -> {
            GaleriHewan frame = new GaleriHewan();
            frame.setVisible(true);
        });
    }
}
