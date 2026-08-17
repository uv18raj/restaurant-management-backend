package com.restro.restaurant_management.util;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class PdfReceiptGenerator {

    public record ReceiptLine(String itemName, int quantity, BigDecimal price, BigDecimal lineTotal) {}

    public byte[] generateReceipt(String restaurantName, Long orderId, String customerName,
                                  String tableNumber, List<ReceiptLine> lines,
                                  BigDecimal total, String paidAt) {
        try {
            Document document = new Document(PageSize.A5);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            PdfWriter.getInstance(document, outputStream);
            document.open();

            Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);
            Font normalFont = new Font(Font.HELVETICA, 11, Font.NORMAL);
            Font boldFont = new Font(Font.HELVETICA, 12, Font.BOLD);

            document.add(new Paragraph(restaurantName, titleFont));
            document.add(new Paragraph("Order Receipt", normalFont));
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Order #: " + orderId, normalFont));
            document.add(new Paragraph("Customer: " + customerName, normalFont));
            document.add(new Paragraph("Table: " + tableNumber, normalFont));
            document.add(new Paragraph("Paid At: " + paidAt, normalFont));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.addCell("Item");
            table.addCell("Qty");
            table.addCell("Price");
            table.addCell("Total");

            for (ReceiptLine line : lines) {
                table.addCell(line.itemName());
                table.addCell(String.valueOf(line.quantity()));
                table.addCell("Rs. " + line.price());
                table.addCell("Rs. " + line.lineTotal());
            }
            document.add(table);

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Grand Total: Rs. " + total, boldFont));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Thank you for dining with us!", normalFont));

            document.close();
            return outputStream.toByteArray();

        } catch (DocumentException e) {
            throw new RuntimeException("Failed to generate receipt PDF: " + e.getMessage());
        }
    }
}