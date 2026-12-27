package com.dsatracker.dto;

public record PdfUploadResponse(
        String pdfName,
        String webViewLink
) {
}
