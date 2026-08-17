package com.restro.restaurant_management.util;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class PdfReportGenerator {

    public record PaymentRow(Long orderId, String customerName, String tableNumber,
                             BigDecimal amount, LocalDateTime paidAt) {}

    public byte[] generateIncomeReport(String restaurantName, String period,
                                       List<PaymentRow> rows, BigDecimal totalRevenue) {
        try {
            Document document = new Document(PageSize.A4);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            PdfWriter.getInstance(document, outputStream);
            document.open();

            Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);
            Font normalFont = new Font(Font.HELVETICA, 11, Font.NORMAL);
            Font boldFont = new Font(Font.HELVETICA, 13, Font.BOLD);

            document.add(new Paragraph(restaurantName, titleFont));
            document.add(new Paragraph("Income Report - " + period, normalFont));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.addCell("Order #");
            table.addCell("Customer");
            table.addCell("Table");
            table.addCell("Amount");
            table.addCell("Paid At");

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM, hh:mm a");
            for (PaymentRow row : rows) {
                table.addCell(String.valueOf(row.orderId()));
                table.addCell(row.customerName());
                table.addCell(row.tableNumber());
                table.addCell("Rs. " + row.amount());
                table.addCell(row.paidAt().format(fmt));
            }
            document.add(table);

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Total Revenue: Rs. " + totalRevenue, boldFont));
            document.add(new Paragraph("Total Orders: " + rows.size(), normalFont));

            document.close();
            return outputStream.toByteArray();

        } catch (DocumentException e) {
            throw new RuntimeException("Failed to generate income report: " + e.getMessage());
        }
    }
}