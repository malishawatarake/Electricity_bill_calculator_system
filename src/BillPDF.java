import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.FileOutputStream;

public class BillPDF {

    public static void create(String id, String name, String address,
                              String type, int units, double total) {

        try {
            String file = "Bill_" + id + ".pdf";

            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream(file));
            doc.open();

            Font title = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);

            Paragraph heading = new Paragraph("Electricity Bill", title);
            heading.setAlignment(Element.ALIGN_CENTER);

            doc.add(heading);
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Customer ID: " + id));
            doc.add(new Paragraph("Name: " + name));
            doc.add(new Paragraph("Address: " + address));
            doc.add(new Paragraph("Billing Type: " + type));
            doc.add(new Paragraph("Units Used: " + units));
            doc.add(new Paragraph("Total Amount: Rs " + total));
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Thank you for your payment!"));

            doc.close();

            // open automatically
            java.awt.Desktop.getDesktop().open(new java.io.File(file));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}