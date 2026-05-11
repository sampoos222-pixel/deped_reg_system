package com.deped.registration.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class SchoolGuidelinesDialog extends JDialog {

    private static final Color DEPED_BLUE = new Color(20, 80, 170);
    private static final Color BG = new Color(240, 244, 255);

    public SchoolGuidelinesDialog(Frame parent) {
        super(parent, "School Guidelines / Alituntunin", true);
        setSize(700, 600);
        setLocationRelativeTo(parent);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(BG);
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Title
        JLabel lblTitle = new JLabel("PAMPAARALANG PATNUBAY / ALITUNTUNIN", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(DEPED_BLUE);
        mainPanel.add(lblTitle, BorderLayout.NORTH);

        // Content
        JTextArea txtContent = new JTextArea();
        txtContent.setEditable(false);
        txtContent.setLineWrap(true);
        txtContent.setWrapStyleWord(true);
        txtContent.setFont(new Font("Arial", Font.PLAIN, 12));
        txtContent.setText(getGuidelinesText());
        txtContent.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(txtContent);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Bottom Section: Pangalan ng Magulang at Petsa
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBackground(BG);
        bottomPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        formPanel.setBackground(BG);

        JLabel lblName = new JLabel("Pangalan ng Magulang:");
        lblName.setFont(new Font("Arial", Font.BOLD, 14));
        JTextField txtName = new JTextField();
        txtName.setFont(new Font("Arial", Font.PLAIN, 14));

        JLabel lblDate = new JLabel("Petsa:");
        lblDate.setFont(new Font("Arial", Font.BOLD, 14));
        JTextField txtDate = new JTextField();
        txtDate.setFont(new Font("Arial", Font.PLAIN, 14));

        formPanel.add(lblName);
        formPanel.add(txtName);
        formPanel.add(lblDate);
        formPanel.add(txtDate);

        bottomPanel.add(formPanel);
        bottomPanel.add(Box.createVerticalStrut(15));

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(BG);

        JButton btnClose = new JButton("Close");
        btnClose.setFont(new Font("Arial", Font.BOLD, 12));
        btnClose.addActionListener(e -> dispose());
        
        JButton btnExport = new JButton("Export");
        btnExport.setFont(new Font("Arial", Font.BOLD, 12));
        btnExport.setBackground(DEPED_BLUE);
        btnExport.setForeground(Color.WHITE);
        btnExport.setFocusPainted(false);
        btnExport.addActionListener(e -> exportToFile(txtName.getText(), txtDate.getText()));

        btnPanel.add(btnClose);
        btnPanel.add(btnExport);

        bottomPanel.add(btnPanel);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void exportToFile(String name, String date) {
        if (name.trim().isEmpty() || date.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the Pangalan ng Magulang and Petsa.", "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Save Guidelines Document");
        String sanitizedName = name.trim().replaceAll("[^a-zA-Z0-9 ]", "_");
        fc.setSelectedFile(new java.io.File("School_Guidelines_" + sanitizedName + ".docx"));
        
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            java.io.File outFile = fc.getSelectedFile();
            if (!outFile.getName().toLowerCase().endsWith(".docx")) {
                outFile = new java.io.File(outFile.getParentFile(), outFile.getName() + ".docx");
            }
            
            java.io.File templateFile = new java.io.File("resources/Republic of the Philippines.docx");
            if (!templateFile.exists()) {
                JOptionPane.showMessageDialog(this, "Template not found at: " + templateFile.getAbsolutePath(), "Export Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try (java.util.zip.ZipInputStream zis = new java.util.zip.ZipInputStream(new java.io.FileInputStream(templateFile));
                 java.util.zip.ZipOutputStream zos = new java.util.zip.ZipOutputStream(new java.io.FileOutputStream(outFile))) {

                java.util.zip.ZipEntry entry = zis.getNextEntry();
                while (entry != null) {
                    zos.putNextEntry(new java.util.zip.ZipEntry(entry.getName()));

                    if (entry.getName().equals("word/document.xml")) {
                        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                        byte[] buffer = new byte[1024];
                        int len;
                        while ((len = zis.read(buffer)) > 0) {
                            baos.write(buffer, 0, len);
                        }
                        String xmlContent = new String(baos.toByteArray(), java.nio.charset.StandardCharsets.UTF_8);

                        // Replacements
                        xmlContent = xmlContent.replace("____________________________________", "___ " + name + " ___");
                        xmlContent = xmlContent.replace("PANGALAN AT LAGDA NG MAGULANG", "PANGALAN AT LAGDA NG MAGULANG: " + name);
                        xmlContent = xmlContent.replace("Petsa", "Petsa: " + date);

                        byte[] outBytes = xmlContent.getBytes(java.nio.charset.StandardCharsets.UTF_8);
                        zos.write(outBytes, 0, outBytes.length);
                    } else {
                        byte[] buffer = new byte[1024];
                        int len;
                        while ((len = zis.read(buffer)) > 0) {
                            zos.write(buffer, 0, len);
                        }
                    }
                    zos.closeEntry();
                    entry = zis.getNextEntry();
                }

                JOptionPane.showMessageDialog(this, "Successfully exported to:\n" + outFile.getAbsolutePath(), "Export Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } catch (java.io.IOException ex) {
                JOptionPane.showMessageDialog(this, "Error exporting file:\n" + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private String getGuidelinesText() {
        return "Republic of the Philippines\n" +
                "Department Of Education\n" +
                "REGION III – CENTRAL LUZON\n" +
                "SCHOOLS DIVISION OFFICE OF NUEVA ECIJA\n" +
                "JULIA ORTIZ LUIS NATIONAL HIGH SCHOOL\n" +
                "BRGY.SAGABA, STO. DOMINGO, NUEVA ECIJA\n\n" +
                "PAMPAARALANG PATNUBAY/ALITUNTUNIN\n\n" +
                "Sa mga araw na may klase pati sa mga okasyong espesyal:\n\n" +
                "1. Ang mga mag-aaral ay kailangang mag-suot ng unipormeng pampaaralan na iniatas/itinakda ng Pambansang Mataas na Paaralan ng Julia Ortiz Luis.\n\n" +
                "2. Ang mga mag-aaral ay kailangang gumamit/magkabit ng kanilang ID. Mahigpit na ipinagbabawal sa sinumang mag-aaral na gumamit ng ID ng iba at magpahiram ng kanyang ID.\n\n" +
                "3. Ang mga mag-aaral ay dapat dumalo sa pagtataas ng watawat sa ganap na ika-7 ng umaga tuwing Lunes (depende sa iskedyul).\n\n" +
                "4. Ang iskedyul ng pagsasara at pag bubukas ng pinto ng paaralan ay ang mga sumusunod:\n" +
                "   7:30 pagsasara araw-araw sa umaga at 1:15 sa hapon, 11:30 pagbubukas ng pinto sa umaga at 4:00 sa hapon\n\n" +
                "5. Ang mga mag-aaral na lumiban sa klase o hindi pumasok sa ibang klase ay kinakailangang magpakita ng sulat sa kanyang guro na may lagda ng kanyang magulang/tagasubaybay o Gurong tagapayo na nagsasaad ng kadahilanan sa kanyang pagliban, pagkahuli o pagpasok sa klase.\n\n" +
                "6. Mahigpit na ipinagbabawal ang pagdala/paggamit ng mga sandatang nakamamatay, anumang pumuputok na nakapananakit at kauri nito sa loob at labas ng paaralan. Ang sinumang mag-aaral ay ititiwalag matapos maipagbigay alam sa kanyang magulang/tagapagsubaybay.\n\n" +
                "7. Mahigpit na ipinagbabawal ng paaralan sa mga mag-aaral ang:\n" +
                "   a. pagsusugal at pagnanakaw lalo na sa ari-arian ng paaralan.\n" +
                "   b. paninigarilyo o ang paggamit ng electronic cigarette vape at pag-inom ng nakakalasing na inumin sa loob ng paaralan.\n" +
                "   c. pagsuway/paglaban sa guro o kawani ng paaralan.\n" +
                "   d. pananakit sa kapwa mag-aaral, pagbuo at pagsama sa mga gang, fraternity at sorority.\n" +
                "   e. pandaraya sa panahon ng pagsusulit.\n" +
                "   f. paninira sa mga kagamitan/kasangkapan ng paaralan, pagsulat sa mga pader, mesa, upuan, dinding atpb.\n" +
                "   g. paghuhuwad/pagtutulad o pagpapalsipika sa lagda ng sinumang guro o kawani ng paaralan.\n" +
                "   h. ang walang katuturang paglaboy o paggala sa pasilyo ng paaralan at paglalaro sa gymnasium sa panahon na may klase.\n" +
                "   i. pagpunit sa mga pahina ng mga aklat at mga magasin, peryodiko at iba pang babasahin na pag-aari ng paaralan.\n" +
                "   j. pagkakabit ng hikaw sa tenga o saan mang bahagi ng katawan ng lalaking mag-aaral.\n" +
                "   k. pagkukulay ng buhok at pagpapahaba ng buhok sa mga lalaking mag-aaral.\n" +
                "   l. pagsusuot ng shorts, mini-skirts, rip jeans at maluluwang na pantalon, sando, crop top, backless at sleeveless sa oras at araw ng klase.\n" +
                "   m. anumang Gawain o pagsasanay sa loob ng paaralan kapag tapos na ang oras ng klase o sa araw ng Sabado o Linggo, maliban na lang kung may permiso ng magulang o kasama ang mga magulang.\n\n" +
                "8. Ang sinumang mag-aaral na mabatid at mapatunayang lasing na pumasok sa loob ng paaralan at lalo na kung siya ay nasa ilalim ng kapangyarihan ng mga ipinagbabawal na gamot o kaya may dala, nagbenta o naghihikayat sa mga mag-aaral na gumamit/uminom ng ipinagbabawal na gamot ay agad na ipapatawag ang kanyang mga magulang / taga-pagalaga para ipagbigay alam ang kanyang suliranin, pagkasuspinde o pagkatiwalag sa listahan ng mga mag-aaral o irerekomenda sa mga ahensya ng gobyerno na nakakasakop dito.\n\n" +
                "9. Ang sinuman mag-aaral na may problema o suliranin tungkol sa kanyang kapwa mag-aaral o sa mga batang hindi mag-aaral (OSY) ay kinakailangang sabihin at ipagtapat sa kanyang gurong tagapayo o sa sinumang guro, security guard o kawani upang mabigyan ng kaukulang solusyon.\n\n" +
                "10. Ang mga mag-aaral na may hinaing o problema sa kanyang guro / mga guro o kawani ng paaralan hinggil sa pagtuturo, pakikihalubilo at pagtrato nila sa mga mag-aaral ay kinakailangang magpunta sa tanggapan ng Puno ng Departamento na nakakasakop sa guro o Guidance Coordinator ng paaralan kung kawani ang dahilan at ipagtapat ang mga bagay na ito para maliwanagan at mabigyan ng kaukulang hakbang at solusyon.\n\n" +
                "11. Ang mga mag-aaral na at risk of dropping out (SARDO) ay pinapayuhang pumasok sa Open High School Program upang maiwasang magkaroon ng bagsak na asignatura o ma-drop out.\n\n" +
                "12. Ang tanggapan ng Punong-guro ay bukas sa lahat ng mag-aaral, guro, kawani at magulang upang makipag-ugnayan para sa kabutihan at kaunlaran ng paaralan lalung-lalo na ang mga mag-aaral.\n\n" +
                "13. Ang pampaaralang patnubay o alituntuning ito na ipinaiiral ng Pambansang Mataas na Paaralan ng Julia Ortiz Luis ay dapat tuparin at sundin ng walang pasubali ng bawat mag-aaral sa pamamatnubay at tulong ng mga guro, kawani at mga magulang upang makamtan at mapanatili ng buong husay ang kaayusan, kaunlaran, katahimikan, at kapayapaan sa loob at labas ng paaralan.\n\n" +
                "========================================================================\n\n" +
                "Ako bilang magulang o guardian ay nabasa at naunawaan ang PAMPAARALANG PATNUBAY/ALITUNTUNIN na ito. Ako ay buong pusong sumasang-ayon sa lahat ng mga ito at nangangakong susunod ang aking anak sa mga tinakdang alituntunin ng paaralan.";
    }
}
