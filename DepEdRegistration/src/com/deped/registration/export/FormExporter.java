package com.deped.registration.export;

import com.deped.registration.model.Learner;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class FormExporter {

    private final Learner learner;
    private BufferedImage logoImage;

    // Letter page: 8.5 x 11 inches
    private static final float PAGE_W_PT = 8.5f * 72;
    private static final float PAGE_H_PT = 11.0f * 72;
    private static final float MARGIN_PT  = 0.25f * 72;

    public FormExporter(Learner learner) {
        this.learner = learner;
        tryLoadLogo();
    }

    // ── Logo loading ────────────────────────────────────────────────────────
    private void tryLoadLogo() {
        // 1) Classpath resource
        String[] res = {"/resources/logo.png", "/resources/logo.jpg", "/logo.png", "/logo.jpg"};
        for (String r : res) {
            URL url = getClass().getResource(r);
            if (url != null) { logoImage = loadAndProcess(url); if (logoImage != null) return; }
        }
        // 2) Filesystem paths relative to CWD
        String[] paths = {
            "resources/logo.png", "resources/logo.jpg", "resources/logo.jpeg",
            "out/resources/logo.png", "out/resources/logo.jpg",
            "logo.png", "logo.jpg"
        };
        for (String p : paths) {
            File f = new File(p);
            if (f.exists()) { logoImage = loadAndProcess(f); if (logoImage != null) return; }
        }
        // 3) Jar-sibling directory
        try {
            File jar = new File(FormExporter.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            File dir = jar.isFile() ? jar.getParentFile() : jar;
            for (String name : new String[]{"logo.png","logo.jpg","logo.jpeg"}) {
                File f = new File(dir, "resources/" + name);
                if (f.exists()) { logoImage = loadAndProcess(f); if (logoImage != null) return; }
            }
        } catch (Exception ignored) {}
    }

    private BufferedImage loadAndProcess(URL url) {
        try (InputStream is = url.openStream()) { return removeWhiteBg(ImageIO.read(is)); }
        catch (IOException e) { return null; }
    }
    private BufferedImage loadAndProcess(File f) {
        try { return removeWhiteBg(ImageIO.read(f)); } catch (IOException e) { return null; }
    }

    private BufferedImage removeWhiteBg(BufferedImage src) {
        if (src == null) return null;
        // If it's already a PNG with alpha, we might not need to remove white
        // but let's do a light cleanup anyway if it's not already transparent.
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D gfx = out.createGraphics();
        gfx.drawImage(src, 0, 0, null);
        gfx.dispose();

        for (int y = 0; y < out.getHeight(); y++) {
            for (int x = 0; x < out.getWidth(); x++) {
                int argb = out.getRGB(x, y);
                int a = (argb >> 24) & 0xFF;
                if (a < 255) continue; // Already transparent

                int r = (argb >> 16) & 0xFF;
                int gv = (argb >> 8) & 0xFF;
                int b  = argb & 0xFF;
                
                // Only remove very bright white (near 255,255,255)
                if (r > 245 && gv > 245 && b > 245) {
                    out.setRGB(x, y, 0x00FFFFFF & argb); // fully transparent
                }
            }
        }
        return out;
    }

    // ── Static export entry point ────────────────────────────────────────────
    public static void exportToPdf(Learner learner, JFrame parent) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Save Registration Form as PDF");
        String name = (learner.getLastName() + "_" + learner.getFirstName()).replaceAll("[^a-zA-Z0-9]", "_");
        fc.setSelectedFile(new File("DepEd_Form_" + name + ".pdf"));
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;
        File out = fc.getSelectedFile();
        if (!out.getName().toLowerCase().endsWith(".pdf"))
            out = new File(out.getParentFile(), out.getName() + ".pdf");

        try {
            FormExporter exp = new FormExporter(learner);
            float imgW = PAGE_W_PT - 2 * MARGIN_PT;
            float imgH = (PAGE_H_PT / 2f) - (MARGIN_PT * 1.5f); 
            int scale = 4;
            BufferedImage img = new BufferedImage((int)(imgW * scale), (int)(imgH * scale), BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, img.getWidth(), img.getHeight());
            g.scale(scale, scale);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,  RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_RENDERING,          RenderingHints.VALUE_RENDER_QUALITY);
            exp.drawForm(g, imgW, imgH);
            g.dispose();

            try (PDDocument doc = new PDDocument()) {
                PDPage page = new PDPage(new PDRectangle(PAGE_W_PT, PAGE_H_PT));
                doc.addPage(page);
                PDImageXObject pdi = LosslessFactory.createFromImage(doc, img);
                try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                    // Draw top copy
                    float topY = PAGE_H_PT / 2f + MARGIN_PT / 2f;
                    cs.drawImage(pdi, MARGIN_PT, topY, imgW, imgH);
                    
                    // Draw bottom copy
                    float botY = MARGIN_PT;
                    cs.drawImage(pdi, MARGIN_PT, botY, imgW, imgH);
                    
                    // Draw a dashed middle line
                    cs.setLineDashPattern(new float[]{3, 3}, 0);
                    cs.setLineWidth(0.5f);
                    cs.moveTo(0, PAGE_H_PT / 2f);
                    cs.lineTo(PAGE_W_PT, PAGE_H_PT / 2f);
                    cs.stroke();
                }
                doc.save(out);
            }
            JOptionPane.showMessageDialog(parent, "PDF saved:\n" + out.getAbsolutePath(),
                    "Export Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent, "Error: " + e.getMessage(),
                    "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Main drawing method ─────────────────────────────────────────────────
    void drawForm(Graphics2D g, float W, float H) {
        // Outer border
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(1.2f));
        g.drawRect(0, 0, (int)W - 1, (int)H - 1);

        // ── HEADER SECTION ─────────────────────────────────────────────────
        plainFont(g, 7);
        String asOf = "As of " + LocalDate.now().format(DateTimeFormatter.ofPattern("MM/dd/yyyy"));
        g.drawString(asOf, 4, 10);

        int lx = 55, ly = 2, lw = 38, lh = 38;
        if (logoImage != null) {
            g.drawImage(logoImage, lx, ly, lw, lh, null);
        } else {
            g.setStroke(new BasicStroke(0.8f));
            g.drawOval(lx, ly, lw, lh);
            italicFont(g, 6);
            g.drawString("Logo", lx + 8, ly + 20);
        }

        float titleAreaX = lx + lw + 2;
        float titleAreaW = W - titleAreaX - 4;
        float cx = titleAreaX + titleAreaW / 2f;

        boldFont(g, 11);
        String t1 = "BASIC EDUCATION EARLY REGISTRATION FORM";
        g.drawString(t1, cx - g.getFontMetrics().stringWidth(t1) / 2f, 18);

        boldFont(g, 8);
        String t2 = "THIS FORM IS NOT FOR SALE";
        g.drawString(t2, cx - g.getFontMetrics().stringWidth(t2) / 2f, 28);

        float y = 42;
        hLine(g, 0, W, y);

        // ── INSTRUCTIONS ───────────────────────────────────────────────────
        g.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 6));
        g.drawString("Instructions:", 4, 49);
        int instrLabelW = g.getFontMetrics().stringWidth("Instructions: ");
        italicFont(g, 6);
        String instr = "Print legibly all information required in CAPITAL letters and check all appropriate boxes. Submit " +
                "accomplished form to the Person-in-Charge/Registrar/Class Adviser. Use black or blue pen only.";
        drawWrapped(g, instr, 4 + instrLabelW, 49, W - 8 - instrLabelW, 6);

        y = 54;
        hLine(g, 0, W, y);

        // ── ROW 1: School Year / ELP / LRN ────────────────────────────────
        y = 64;
        boldFont(g, 8); g.drawString("1. School Year", 4, (int)y);
        float syX = 66;
        drawInputBoxes(g, syX, y - 7, 4, 8, 8);
        plainFont(g, 8); g.drawString("-", syX + 4 * 9 + 1, (int)y);
        drawInputBoxes(g, syX + 44, y - 7, 4, 8, 8);
        fillBoxes(g, syX, y - 7, 8, s(learner.getSchoolYearFrom()), 4);
        fillBoxes(g, syX + 44, y - 7, 8, s(learner.getSchoolYearTo()), 4);

        float elpX = 180;
        italicFont(g, 6); g.drawString("(For Kindergarten)", elpX, (int)(y - 4));
        drawCheckbox(g, elpX,      y - 2,  learner.isAttendedElp());
        plainFont(g, 8); g.drawString("ELP? Spec:", elpX + 10, (int)(y + 4));
        g.drawLine((int)(elpX + 60), (int)(y + 4), (int)(W * 0.58f), (int)(y + 4));

        float lrnLX = W * 0.60f;
        boldFont(g, 7); g.drawString("LRN, if applicable:", (int)lrnLX, (int)(y - 5));
        drawInputBoxes(g, lrnLX, y - 1, 12, 8, 8);
        fillBoxes(g, lrnLX, y - 1, 8, s(learner.getLrn()), 12);

        // ── ROW 2: Grade Level / Track ─────────────────────────────────────
        y = 82;
        boldFont(g, 8); g.drawString("2. Grade Level to Enroll:", 4, (int)y);
        plainFont(g, 8); g.drawString(s(learner.getGradeLevel()), 105, (int)y);
        g.drawLine(103, (int)y + 3, 160, (int)y + 3);

        boldFont(g, 7); g.drawString("(SHS)Track & Strand:", 170, (int)y);
        plainFont(g, 8); g.drawString(s(learner.getTrackStrand()), 245, (int)y);
        g.drawLine(243, (int)y + 3, (int)W - 4, (int)y + 3);

        // ── SECTION 3 header ───────────────────────────────────────────────
        y = 92;
        hLine(g, 0, W, y);
        boldFont(g, 8); g.drawString("3. Learner's Personal Information", 4, (int)(y + 8));
        hLine(g, 0, W, y + 11);

        // ── LEARNER'S NAME ─────────────────────────────────────────────────
        y = 114;
        boldFont(g, 8); g.drawString("Learner's Name:", 4, (int)y);
        g.drawLine(80, (int)y + 3, (int)W - 4, (int)y + 3);

        String[] nv = {s(learner.getLastName()), s(learner.getFirstName()), s(learner.getMiddleName()), s(learner.getExtensionName())};
        String[] nl = {"(Last Name)", "(First Name)", "(Middle Name)", "(Extn. Name)"};
        float[] nw = { (W-8)*0.28f, (W-8)*0.32f, (W-8)*0.25f, (W-8)*0.15f };

        float nx = 4, nameY = y + 14;
        for (int i = 0; i < 4; i++) {
            plainFont(g, 8); g.drawString(nv[i], nx + 2, nameY);
            g.drawLine((int)nx, (int)(nameY + 3), (int)(nx + nw[i] - 4), (int)(nameY + 3));
            italicFont(g, 6); g.drawString(nl[i], nx + 2, (int)(nameY + 10));
            nx += nw[i];
        }

        // ── BIRTHDATE / AGE / SEX / RELIGION ──────────────────────────────
        y = nameY + 20;
        boldFont(g, 8); g.drawString("Birthdate(mm/dd/yyyy):", 4, (int)y);
        String bd = learner.getBirthdate() != null
                ? new java.text.SimpleDateFormat("MMddyyyy").format(learner.getBirthdate()) : "";
        drawBirthdateBoxes(g, 100, y - 9, bd);

        boldFont(g, 8); g.drawString("Age:", 215, (int)y);
        plainFont(g, 8);
        String ageStr = learner.getAge() > 0 ? "" + learner.getAge() : "";
        g.drawString(ageStr, 237, (int)y);
        g.drawLine(235, (int)y + 3, 255, (int)y + 3);

        boldFont(g, 8); g.drawString("Sex:", 265, (int)y);
        drawCheckbox(g, 290, y - 8, "Male".equalsIgnoreCase(learner.getSex()));
        plainFont(g, 8); g.drawString("M", 300, (int)y);
        drawCheckbox(g, 320, y - 8, "Female".equalsIgnoreCase(learner.getSex()));
        g.drawString("F", 330, (int)y);

        boldFont(g, 8); g.drawString("Religion:", 350, (int)y);
        plainFont(g, 8); g.drawString(s(learner.getReligion()), 390, (int)y);
        g.drawLine(388, (int)y + 3, (int)W - 4, (int)y + 3);

        // ── IP ─────────────────────────────────────────────────────────────
        y += 14;
        boldFont(g, 8);
        g.drawString("IP Community Member?", 4, (int)y);
        drawCheckbox(g, 110, y - 8, !learner.isIp());
        plainFont(g, 8); g.drawString("No", 122, (int)y);
        drawCheckbox(g, 140, y - 8, learner.isIp());
        g.drawString("If yes, specify:", 152, (int)y);
        g.drawString(s(learner.getIpSpecify()), 215, (int)y);
        g.drawLine(213, (int)y + 3, (int)W - 4, (int)y + 3);

        // ── PWD ────────────────────────────────────────────────────────────
        y += 13;
        boldFont(g, 8); g.drawString("Is the learner PWD?", 4, (int)y);
        drawCheckbox(g, 110, y - 8, !learner.isPwd());
        plainFont(g, 8); g.drawString("No", 122, (int)y);
        drawCheckbox(g, 140, y - 8, learner.isPwd());
        g.drawString("If yes, specify:", 152, (int)y);
        g.drawString(s(learner.getPwdSpecify()), 215, (int)y);
        g.drawLine(213, (int)y + 3, (int)W - 4, (int)y + 3);

        // ── CURRENT ADDRESS ────────────────────────────────────────────────
        y += 15;
        boldFont(g, 8); g.drawString("Current Address:", 4, (int)y);
        
        String[] av   = {s(learner.getHouseNo()), s(learner.getSitioStreet()), s(learner.getBarangay()), s(learner.getMunicipalityCity()), s(learner.getProvince())};
        String[] alab = {"House No.", "Sitio/Street", "Barangay", "Municipality/City", "Province"};
        float[] aw = {45f, 100f, 100f, 110f, 100f};
        float valY = y;
        float lblY = y + 10;
        float ax = 80;
        for (int i = 0; i < 5; i++) {
            plainFont(g, 8); g.drawString(av[i], ax + 2, valY);
            italicFont(g, 6); g.drawString(alab[i], ax + 2, (int)lblY);
            ax += aw[i] + 3;
        }

        // ── PARENTS ────────────────────────────────────────────────────────
        float parentRowH = 26f;
        y += 24;
        parentRow(g, "Father's Name:", y, W, learner.getFatherLast(), learner.getFatherFirst(), learner.getFatherMiddle(), learner.getFatherExtension());
        y += parentRowH;
        parentRow(g, "Mother's Maiden Name:", y, W, learner.getMotherLast(), learner.getMotherFirst(), learner.getMotherMiddle(), learner.getMotherExtension());
        y += parentRowH;
        parentRow(g, "Guardian's Name:", y, W, learner.getGuardianLast(), learner.getGuardianFirst(), learner.getGuardianMiddle(), learner.getGuardianExtension());

        // ── CONTACT NUMBER ─────────────────────────────────────────────────
        y += 25; 
        boldFont(g, 8); g.drawString("Contact Number:", 4, (int)y);
        plainFont(g, 8); g.drawString(s(learner.getContactNumber()), 107, (int)y);
        g.drawLine(105, (int)y + 3, (int)W - 4, (int)y + 3);

        // ── CERTIFICATION BOX ──────────────────────────────────────────────
        y += 14;
        hLine(g, 0, W, y);
        y += 7;
        italicFont(g, 6);
        String cert = "     I hereby certify that the above information given are true and correct to the best of my knowledge and I allow DepEd " +
                "to process the learner\u2019s personal information for early registration. This is treated as confidential.";
        drawWrapped(g, cert, 8, y, W - 16, 7);

        // ── SIGNATURE / DATE ───────────────────────────────────────────────
        y = H - 18;
        g.setStroke(new BasicStroke(0.8f));
        float sigEnd = W * 0.55f;
        g.drawLine(40, (int)y, (int)(sigEnd - 10), (int)y);
        boldFont(g, 6);
        String sigLbl = "Signature Over Printed Name of Parent/Guardian";
        float sigMid = (40 + sigEnd - 10) / 2f;
        g.drawString(sigLbl, sigMid - g.getFontMetrics().stringWidth(sigLbl) / 2f, (int)(y + 8));

        float dateS = sigEnd + 25;
        g.drawLine((int)dateS, (int)y, (int)(W - 40), (int)y);
        String dateLbl = "Date";
        float dateMid = (dateS + W - 40) / 2f;
        g.drawString(dateLbl, dateMid - g.getFontMetrics().stringWidth(dateLbl) / 2f, (int)(y + 8));
    }

    // ── Helper: parent name row ─────────────────────────────────────────────
    // Layout within a row (relative to y = label baseline):
    //   y       -> label text (e.g. "Father's Name:")
    //   y+1     -> horizontal underline after label
    //   y+14    -> name values (Last, First, Middle, Ext)
    //   y+16    -> underline under each name value
    //   y+24    -> italic sub-labels (Last Name), (First Name), etc.
    // Total row height needed: ~28pt  (caller passes parentRowH=28)
    private void parentRow(Graphics2D g, String label, float y, float W,
                           String last, String first, String middle, String ext) {
        boldFont(g, 8); g.drawString(label, 4, (int)y);
        
        float nx = 105; // Fixed start for all rows to ensure alignment
        float remW = W - nx - 4;
        float[] ww = {remW * 0.30f, remW * 0.28f, remW * 0.24f, remW * 0.18f};
        String[] vv = {s(last), s(first), s(middle), s(ext)};
        String[] ll = {"(Last Name)", "(First Name)", "(Middle Name)", "(Extn. Name)"};
        
        float valY  = y; 
        float lineY = valY + 3;
        float lblY  = valY + 10;
        for (int i = 0; i < 4; i++) {
            plainFont(g, 8);  g.drawString(vv[i], nx + 2, valY);
            g.drawLine((int)nx, (int)lineY, (int)(nx + ww[i] - 4), (int)lineY);
            italicFont(g, 6); g.drawString(ll[i], nx + 2, lblY);
            nx += ww[i];
        }
    }

    // ── Helper: individual input boxes (like LRN boxes) ─────────────────────
    private void drawInputBoxes(Graphics2D g, float x, float y, int count, int bw, int bh) {
        g.setStroke(new BasicStroke(0.8f));
        for (int i = 0; i < count; i++) {
            g.drawRect((int)(x + i * (bw + 1)), (int)y, bw, bh);
        }
    }

    private void fillBoxes(Graphics2D g, float x, float y, int bw, String text, int max) {
        plainFont(g, 7);
        for (int i = 0; i < max && i < text.length(); i++) {
            g.drawString(String.valueOf(text.charAt(i)), x + i * (bw + 1) + 2, y + bw - 2);
        }
    }

    // ── Helper: birthdate boxes MM/DD/YYYY ─────────────────────────────────
    private void drawBirthdateBoxes(Graphics2D g, float x, float y, String bd) {
        // 8 digit boxes: MM(2) / DD(2) / YYYY(4) with "/" separators
        g.setStroke(new BasicStroke(0.8f));
        int bw = 11, bh = 11;
        int[] groups = {2, 2, 4}; // month, day, year
        int digitIdx = 0;
        float curX = x;
        for (int gi = 0; gi < groups.length; gi++) {
            for (int bi = 0; bi < groups[gi]; bi++) {
                g.drawRect((int)curX, (int)y, bw, bh);
                if (digitIdx < bd.length()) {
                    plainFont(g, 7);
                    g.drawString(String.valueOf(bd.charAt(digitIdx)), curX + 3, y + bh - 2);
                }
                digitIdx++;
                curX += bw + 1;
            }
            // Draw "/" separator between groups (but not after last)
            if (gi < 2) {
                boldFont(g, 8);
                g.drawString("/", curX + 1, y + bh - 1);
                curX += 9;
            }
        }
    }

    // ── Helper: checkbox ────────────────────────────────────────────────────
    private void drawCheckbox(Graphics2D g, float x, float y, boolean checked) {
        g.setStroke(new BasicStroke(0.8f));
        g.drawRect((int)x, (int)y, 8, 8);
        if (checked) {
            g.drawLine((int)x + 1, (int)y + 1, (int)x + 7, (int)y + 7);
            g.drawLine((int)x + 7, (int)y + 1, (int)x + 1, (int)y + 7);
        }
    }

    // ── Helper: wrapped text ────────────────────────────────────────────────
    private void drawWrapped(Graphics2D g, String text, float x, float y, float maxW, int size) {
        FontMetrics fm = g.getFontMetrics();
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        float curY = y;
        for (String w : words) {
            String test = line.length() == 0 ? w : line + " " + w;
            if (fm.stringWidth(test) > maxW) {
                g.drawString(line.toString(), x, curY);
                curY += fm.getHeight();
                line = new StringBuilder(w);
            } else {
                line = new StringBuilder(test);
            }
        }
        if (line.length() > 0) g.drawString(line.toString(), x, curY);
    }

    // ── Helper: horizontal line ─────────────────────────────────────────────
    private void hLine(Graphics2D g, float x1, float x2, float y) {
        g.setStroke(new BasicStroke(0.8f));
        g.drawLine((int)x1, (int)y, (int)x2, (int)y);
    }

    // ── Font helpers ────────────────────────────────────────────────────────
    private void boldFont(Graphics2D g, int size)   { g.setFont(new Font("Arial", Font.BOLD,   size)); }
    private void plainFont(Graphics2D g, int size)  { g.setFont(new Font("Arial", Font.PLAIN,  size)); }
    private void italicFont(Graphics2D g, int size) { g.setFont(new Font("Arial", Font.ITALIC, size)); }
    private String s(String v) { return v != null ? v : ""; }
}
