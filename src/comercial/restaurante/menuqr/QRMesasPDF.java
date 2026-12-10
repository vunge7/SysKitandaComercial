package comercial.restaurante.menuqr;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Folhas A4 com os QR codes das mesas, 6 por folha (2 x 3), para recortar e
 * pôr nas mesas: nome do restaurante, número da mesa, QR e instruções.
 * Grava em anexos/menuqr/ e devolve o ficheiro.
 */
public final class QRMesasPDF {

    private QRMesasPDF() {
    }

    public static File gerar(List<MenuQR.Mesa> mesas, MenuQR.Config c) throws Exception {
        File pasta = new File("anexos" + File.separator + "menuqr");
        if (!pasta.exists() && !pasta.mkdirs()) {
            throw new Exception("Não foi possível criar a pasta " + pasta.getAbsolutePath());
        }
        File f = new File(pasta, "QR_Mesas_" + new SimpleDateFormat("yyyy-MM-dd_HHmm").format(new Date()) + ".pdf");
        String restaurante = MenuQR.nomeRestaurante();

        Document doc = new Document(PageSize.A4, 24, 24, 24, 24);
        try (FileOutputStream out = new FileOutputStream(f)) {
            PdfWriter.getInstance(doc, out);
            doc.open();
            PdfPTable t = new PdfPTable(2);
            t.setWidthPercentage(100);
            t.setSplitRows(false);
            Font fRest = new Font(Font.HELVETICA, 13, Font.BOLD, new Color(100, 116, 139));
            Font fMesa = new Font(Font.HELVETICA, 24, Font.BOLD, new Color(15, 23, 42));
            Font fTexto = new Font(Font.HELVETICA, 10, Font.NORMAL, new Color(51, 65, 85));
            Font fWifi = new Font(Font.HELVETICA, 10, Font.BOLD, new Color(194, 65, 12));
            Font fEndereco = new Font(Font.HELVETICA, 7, Font.NORMAL, new Color(148, 163, 184));
            for (MenuQR.Mesa m : mesas) {
                String endereco = MenuQR.enderecoMesa(c, m.token);
                PdfPCell cel = new PdfPCell();
                cel.setFixedHeight(252);
                cel.setPadding(8);
                cel.setBorderColor(new Color(203, 213, 225));
                cel.setBorderWidth(0.6f);
                cel.setHorizontalAlignment(Element.ALIGN_CENTER);
                cel.addElement(centrado(restaurante, fRest));
                cel.addElement(centrado(m.designacao, fMesa));
                Image qr = Image.getInstance(util.QRFactura.imagem(endereco), null);
                qr.scaleAbsolute(128, 128);
                qr.setAlignment(Image.ALIGN_CENTER);
                cel.addElement(qr);
                cel.addElement(centrado("Aponte a câmara do telemóvel para ver o menu e fazer o seu pedido", fTexto));
                if (c.wifi != null && !c.wifi.trim().isEmpty()) {
                    cel.addElement(centrado("Wi-Fi: " + c.wifi.trim(), fWifi));
                }
                cel.addElement(centrado(endereco, fEndereco));
                t.addCell(cel);
            }
            if (mesas.size() % 2 == 1) {
                PdfPCell vazia = new PdfPCell();
                vazia.setBorder(Rectangle.NO_BORDER);
                t.addCell(vazia);
            }
            doc.add(t);
            doc.close();
        }
        return f;
    }

    private static Paragraph centrado(String texto, Font f) {
        Paragraph p = new Paragraph(texto, f);
        p.setAlignment(Element.ALIGN_CENTER);
        p.setSpacingAfter(1);
        return p;
    }
}
