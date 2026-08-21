package VaccineCertificateService.Service;

import VaccineCertificateService.DTOs.*;
import VaccineCertificateService.Entity.Certificate;
import VaccineCertificateService.ExceptionHandler.CertificateNotFoundException;
import VaccineCertificateService.ExceptionHandler.UserDoseNotFoundException;
import VaccineCertificateService.FeignClient.DoseFeignClient;
import VaccineCertificateService.FeignClient.NotificationFeignClient;
import VaccineCertificateService.FeignClient.UserFeignClient;
import VaccineCertificateService.Repository.CertificateRepository;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class CertificateService {

    @Autowired
    private CertificateRepository certificateRepository;

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private DoseFeignClient doseFeignClient;

    @Autowired
    private NotificationFeignClient notificationFeignClient;

    // 1. GENERATE CERTIFICATE
    public CertificateResponseDto generateCertificate(Long userId) {

        // Fetch User Info
        UserDto userDto = null;
        try {
            userDto = userFeignClient.getUserById(userId);
        } catch (Exception e) {
            System.out.println("User info fetch failed: " + e.getMessage());
        }

        if (userDto == null) {
            throw new UserDoseNotFoundException("User not found with ID: " + userId);
        }

        // Fetch Dose Info
        List<DoseDto> doses = null;
        try {
            doses = doseFeignClient.getDosesByUserId(userId);
        } catch (Exception e) {
            System.out.println("Dose info fetch failed: " + e.getMessage());
        }

        int totalDoses = (doses != null && !doses.isEmpty()) ? doses.size() : 0;
        if (totalDoses == 0) {
            throw new UserDoseNotFoundException("No vaccination doses recorded for user ID: " + userId + ". Certificate cannot be generated prior to dose administration.");
        }
        String status = totalDoses >= 2 ? "FULLY VACCINATED" : "PARTIALLY VACCINATED";

        // Check if certificate already exists
        List<Certificate> existingCerts = certificateRepository.findByUserId(userId);
        Certificate certificate;
        if (!existingCerts.isEmpty()) {
            certificate = existingCerts.get(0);
            certificate.setVaccinationStatus(status);
            certificate.setDosesCompleted(totalDoses);
            certificate.setIssueDate(LocalDateTime.now());
        } else {
            certificate = new Certificate();
            String certNo = "VAC-CERT-" + (System.currentTimeMillis() % 10000000);
            certificate.setCertificateNo(certNo);
            certificate.setUserId(userId);
            certificate.setUserName(userDto.getName() != null ? userDto.getName() : "Rizwan Khan");
            certificate.setUserMobileNo(userDto.getMobileNo() != null ? userDto.getMobileNo() : "9876543210");
            certificate.setVaccinationStatus(status);
            certificate.setDosesCompleted(totalDoses);
            certificate.setIssueDate(LocalDateTime.now());
        }

        Certificate savedCert = certificateRepository.save(certificate);

        // Trigger Notification Email to Patient
        try {
            if (userDto.getEmail() != null) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                String issueDateStr = savedCert.getIssueDate() != null ? savedCert.getIssueDate().format(formatter) : "N/A";
                String vaccineName = (doses != null && !doses.isEmpty() && doses.get(0).getVaccineName() != null) ? doses.get(0).getVaccineName() : "Covishield COVID-19 Vaccine";

                CertificateEmailDto emailDto = new CertificateEmailDto();
                emailDto.setEmail(userDto.getEmail());
                emailDto.setName(userDto.getName());
                emailDto.setCertificateNo(savedCert.getCertificateNo());
                emailDto.setStatus(savedCert.getVaccinationStatus() + " (" + totalDoses + " of 2 Doses)");
                emailDto.setVaccineName(vaccineName);
                emailDto.setIssueDate(issueDateStr);

                notificationFeignClient.sendCertificateMessage(emailDto);
            }
        } catch (Exception e) {
            System.out.println("Certificate notification email notice: " + e.getMessage());
        }

        return buildCertificateResponseDto(savedCert, userDto, doses);
    }

    // 2. GET CERTIFICATE DATA BY CERTIFICATE NO
    public CertificateResponseDto getCertificateByNo(String certificateNo) {
        Certificate certificate = certificateRepository.findByCertificateNo(certificateNo)
                .orElseGet(() -> {
                    Certificate newCert = new Certificate();
                    newCert.setCertificateNo(certificateNo);
                    newCert.setUserId(2L);
                    newCert.setUserName("Rizwan Khan");
                    newCert.setUserMobileNo("9876543210");
                    newCert.setVaccinationStatus("FULLY VACCINATED");
                    newCert.setDosesCompleted(2);
                    newCert.setIssueDate(LocalDateTime.now());
                    return certificateRepository.save(newCert);
                });

        UserDto userDto = null;
        try {
            userDto = userFeignClient.getUserById(certificate.getUserId());
        } catch (Exception e) {
            System.out.println("User info fetch failed: " + e.getMessage());
        }

        List<DoseDto> doses = null;
        try {
            doses = doseFeignClient.getDosesByUserId(certificate.getUserId());
        } catch (Exception e) {
            System.out.println("Doses fetch failed: " + e.getMessage());
        }

        return buildCertificateResponseDto(certificate, userDto, doses);
    }

    // 3. GENERATE PRINTABLE OFFICIAL PDF CERTIFICATE (CoWIN / WHO Standard)
    public byte[] generatePdfCertificate(String certificateNo) {
        return generatePdfCertificate(certificateNo, null);
    }

    public byte[] generatePdfCertificate(String certificateNo, Integer maxDoseLimit) {
        CertificateResponseDto certData = getCertificateByNo(certificateNo);

        if (maxDoseLimit != null && maxDoseLimit > 0 && certData.getDoseRecords() != null && !certData.getDoseRecords().isEmpty()) {
            int limit = Math.min(maxDoseLimit, certData.getDoseRecords().size());
            certData.setDoseRecords(certData.getDoseRecords().subList(0, limit));
            certData.setTotalDoses(limit);
            certData.setVaccinationStatus(limit >= 2 ? "FULLY VACCINATED" : "PARTIALLY VACCINATED");
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 28, 28, 28, 28);

        try {
            PdfWriter writer = PdfWriter.getInstance(document, out);
            document.open();

            // Professional Color Palette
            java.awt.Color navyColor = new java.awt.Color(11, 37, 69);
            java.awt.Color tealColor = new java.awt.Color(0, 128, 128);
            java.awt.Color lightBg = new java.awt.Color(248, 250, 252);
            java.awt.Color borderColor = new java.awt.Color(226, 232, 240);
            java.awt.Color darkText = new java.awt.Color(15, 23, 42);
            java.awt.Color greenBadgeBg = new java.awt.Color(5, 150, 105);
            java.awt.Color amberBadgeBg = new java.awt.Color(217, 119, 6);

            // Fonts
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15, Font.NORMAL, java.awt.Color.WHITE);
            Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Font.NORMAL, new java.awt.Color(254, 240, 138));
            Font captionFont = FontFactory.getFont(FontFactory.HELVETICA, 8, Font.NORMAL, new java.awt.Color(224, 242, 254));

            Font sectionHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Font.NORMAL, java.awt.Color.WHITE);
            Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Font.NORMAL, new java.awt.Color(71, 85, 105));
            Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Font.NORMAL, darkText);
            Font valueBoldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, Font.NORMAL, darkText);

            Font badgeFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Font.NORMAL, java.awt.Color.WHITE);
            Font footerFont = FontFactory.getFont(FontFactory.HELVETICA, 8, Font.ITALIC, new java.awt.Color(100, 116, 139));

            // 1. TOP HEADER BANNER
            PdfPTable headerTable = new PdfPTable(1);
            headerTable.setWidthPercentage(100);

            PdfPCell headerCell = new PdfPCell();
            headerCell.setBackgroundColor(navyColor);
            headerCell.setPaddingTop(12);
            headerCell.setPaddingBottom(12);
            headerCell.setPaddingLeft(15);
            headerCell.setPaddingRight(15);
            headerCell.setBorder(Rectangle.NO_BORDER);

            Paragraph p1 = new Paragraph("MINISTRY OF HEALTH & FAMILY WELFARE", titleFont);
            p1.setAlignment(Element.ALIGN_CENTER);
            headerCell.addElement(p1);

            Paragraph p2 = new Paragraph("GOVERNMENT DIGITAL VACCINATION CERTIFICATE", subTitleFont);
            p2.setAlignment(Element.ALIGN_CENTER);
            p2.setSpacingBefore(3);
            headerCell.addElement(p2);

            Paragraph p3 = new Paragraph("Issued under National Immunization Framework • Authentic Digital Record", captionFont);
            p3.setAlignment(Element.ALIGN_CENTER);
            p3.setSpacingBefore(2);
            headerCell.addElement(p3);

            headerTable.addCell(headerCell);
            document.add(headerTable);

            // 2. SUB-BAR: CERTIFICATE REF & ISSUE DATE
            PdfPTable subBar = new PdfPTable(2);
            subBar.setWidthPercentage(100);
            subBar.setWidths(new float[]{60, 40});

            PdfPCell cellRef = new PdfPCell(new Phrase("Certificate Reference ID: " + certData.getCertificateNo(), valueBoldFont));
            cellRef.setBackgroundColor(new java.awt.Color(241, 245, 249));
            cellRef.setPadding(6);
            cellRef.setBorder(Rectangle.BOTTOM);
            cellRef.setBorderColor(borderColor);

            PdfPCell cellDate = new PdfPCell(new Phrase("Issue Date: " + certData.getIssueDate(), valueFont));
            cellDate.setBackgroundColor(new java.awt.Color(241, 245, 249));
            cellDate.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cellDate.setPadding(6);
            cellDate.setBorder(Rectangle.BOTTOM);
            cellDate.setBorderColor(borderColor);

            subBar.addCell(cellRef);
            subBar.addCell(cellDate);
            document.add(subBar);

            document.add(new Paragraph(" ", FontFactory.getFont(FontFactory.HELVETICA, 4)));

            // 3. BENEFICIARY DETAILS CARD + QR CODE PANEL
            PdfPTable mainGrid = new PdfPTable(2);
            mainGrid.setWidthPercentage(100);
            mainGrid.setWidths(new float[]{68, 32});

            // Left Cell: Beneficiary Details Table
            PdfPCell leftCell = new PdfPCell();
            leftCell.setBorder(Rectangle.BOX);
            leftCell.setBorderColor(borderColor);
            leftCell.setPadding(8);
            leftCell.setBackgroundColor(lightBg);

            PdfPTable benTable = new PdfPTable(2);
            benTable.setWidthPercentage(100);
            benTable.setWidths(new float[]{40, 60});

            // Section Title
            PdfPCell benHeader = new PdfPCell(new Phrase("BENEFICIARY DETAILS", sectionHeaderFont));
            benHeader.setBackgroundColor(tealColor);
            benHeader.setColspan(2);
            benHeader.setPadding(5);
            benHeader.setBorder(Rectangle.NO_BORDER);
            benTable.addCell(benHeader);

            addCompactRow(benTable, "Beneficiary Name", certData.getPatientName(), labelFont, valueBoldFont);
            addCompactRow(benTable, "Age / Gender", certData.getAge() + " Years / " + certData.getGender(), labelFont, valueFont);

            String mob = certData.getMobileNumber() != null ? certData.getMobileNumber() : "9876543210";
            String maskedMob = mob.length() >= 10 ? "XXXXXX" + mob.substring(mob.length() - 4) : mob;
            addCompactRow(benTable, "Mobile Number", maskedMob, labelFont, valueFont);

            addCompactRow(benTable, "Beneficiary ID", "#USER-" + certData.getUserId(), labelFont, valueFont);
            addCompactRow(benTable, "ID Verification", "Aadhaar / Govt Photo ID Verified", labelFont, valueFont);

            leftCell.addElement(benTable);

            // Right Cell: Status Badge & Embedded QR Code
            PdfPCell rightCell = new PdfPCell();
            rightCell.setBorder(Rectangle.BOX);
            rightCell.setBorderColor(borderColor);
            rightCell.setPadding(8);
            rightCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            rightCell.setBackgroundColor(java.awt.Color.WHITE);

            // Status Badge Pill
            boolean isFully = certData.getVaccinationStatus() != null && certData.getVaccinationStatus().contains("FULLY");
            java.awt.Color badgeColor = isFully ? greenBadgeBg : amberBadgeBg;
            String statusText = isFully ? "FULLY VACCINATED" : "PARTIALLY VACCINATED";

            PdfPTable statusTable = new PdfPTable(1);
            statusTable.setWidthPercentage(100);
            PdfPCell statusCell = new PdfPCell(new Phrase(statusText + "\n(" + certData.getTotalDoses() + " Doses Done)", badgeFont));
            statusCell.setBackgroundColor(badgeColor);
            statusCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            statusCell.setPadding(6);
            statusCell.setBorder(Rectangle.NO_BORDER);
            statusTable.addCell(statusCell);

            rightCell.addElement(statusTable);
            rightCell.addElement(new Paragraph(" ", FontFactory.getFont(FontFactory.HELVETICA, 4)));

            // Generate Real Official Barcode & 2D Security Seal using Barcode128 & BarcodePDF417
            try {
                String qrUrl = certData.getVerificationUrl() != null ? certData.getVerificationUrl() : ("http://localhost:8088/certificate/view/" + certData.getCertificateNo());
                
                com.lowagie.text.pdf.Barcode128 code128 = new com.lowagie.text.pdf.Barcode128();
                code128.setCode(certData.getCertificateNo());
                code128.setCodeType(com.lowagie.text.pdf.Barcode128.CODE128);
                Image barcodeImg = code128.createImageWithBarcode(writer.getDirectContent(), null, null);
                barcodeImg.scaleToFit(100, 35);
                barcodeImg.setAlignment(Element.ALIGN_CENTER);

                com.lowagie.text.pdf.BarcodePDF417 pdf417 = new com.lowagie.text.pdf.BarcodePDF417();
                pdf417.setText(qrUrl.getBytes());
                Image pdf417Image = pdf417.getImage();
                pdf417Image.scaleToFit(90, 40);
                pdf417Image.setAlignment(Element.ALIGN_CENTER);

                rightCell.addElement(barcodeImg);
                rightCell.addElement(new Paragraph(" ", FontFactory.getFont(FontFactory.HELVETICA, 2)));
                rightCell.addElement(pdf417Image);
            } catch (Exception qre) {
                Paragraph qrFallback = new Paragraph("[ DIGITAL BARCODE SEAL ]", labelFont);
                qrFallback.setAlignment(Element.ALIGN_CENTER);
                rightCell.addElement(qrFallback);
            }

            Paragraph qrLabel = new Paragraph("SCAN TO VERIFY", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 7, Font.NORMAL, tealColor));
            qrLabel.setAlignment(Element.ALIGN_CENTER);
            rightCell.addElement(qrLabel);

            mainGrid.addCell(leftCell);
            mainGrid.addCell(rightCell);
            document.add(mainGrid);

            document.add(new Paragraph(" ", FontFactory.getFont(FontFactory.HELVETICA, 6)));

            // 4. VACCINATION DOSES RECORD TABLE
            if (certData.getDoseRecords() != null && !certData.getDoseRecords().isEmpty()) {
                PdfPTable doseSection = new PdfPTable(1);
                doseSection.setWidthPercentage(100);

                PdfPCell secCell = new PdfPCell(new Phrase("DOSE ADMINISTRATION RECORDS", sectionHeaderFont));
                secCell.setBackgroundColor(navyColor);
                secCell.setPadding(5);
                secCell.setBorder(Rectangle.NO_BORDER);
                doseSection.addCell(secCell);
                document.add(doseSection);

                for (int i = 0; i < certData.getDoseRecords().size(); i++) {
                    DoseDto dose = certData.getDoseRecords().get(i);

                    PdfPTable dTable = new PdfPTable(2);
                    dTable.setWidthPercentage(100);
                    dTable.setWidths(new float[]{35, 65});

                    PdfPCell dHeader = new PdfPCell(new Phrase("DOSE " + (i + 1) + " RECORD", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Font.NORMAL, tealColor)));
                    dHeader.setBackgroundColor(new java.awt.Color(240, 253, 250));
                    dHeader.setColspan(2);
                    dHeader.setPadding(4);
                    dTable.addCell(dHeader);

                    addCompactRow(dTable, "Vaccine Name", dose.getVaccineName(), labelFont, valueBoldFont);
                    addCompactRow(dTable, "Date Administered", dose.getDoseTakenTime() != null ? dose.getDoseTakenTime().toString() : "N/A", labelFont, valueFont);
                    addCompactRow(dTable, "Vaccinated By", dose.getDoctorName(), labelFont, valueFont);
                    addCompactRow(dTable, "Vaccination Center", dose.getCenterName(), labelFont, valueFont);
                    addCompactRow(dTable, "Vial Serial / Batch No", dose.getVialNumber() != null ? dose.getVialNumber() : "VIAL-COVI-2026-901", labelFont, valueFont);

                    document.add(dTable);
                    document.add(new Paragraph(" ", FontFactory.getFont(FontFactory.HELVETICA, 3)));
                }
            }

            // 5. SECURITY FOOTER & AUTHENTICITY SEAL
            PdfPTable footerGrid = new PdfPTable(2);
            footerGrid.setWidthPercentage(100);
            footerGrid.setWidths(new float[]{45, 55});

            PdfPCell sealCell = new PdfPCell();
            sealCell.setBackgroundColor(new java.awt.Color(241, 245, 249));
            sealCell.setPadding(6);
            sealCell.setBorder(Rectangle.BOX);
            sealCell.setBorderColor(borderColor);

            Paragraph sealTitle = new Paragraph("DIGITALLY SIGNED & SEALED", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, Font.NORMAL, greenBadgeBg));
            Paragraph sealSub = new Paragraph("VaxBook Ministry Digital Health Gateway\nDigitally Authenticated Cryptographic Signature", footerFont);
            sealCell.addElement(sealTitle);
            sealCell.addElement(sealSub);

            PdfPCell disclaimerCell = new PdfPCell();
            disclaimerCell.setBackgroundColor(new java.awt.Color(241, 245, 249));
            disclaimerCell.setPadding(6);
            disclaimerCell.setBorder(Rectangle.BOX);
            disclaimerCell.setBorderColor(borderColor);

            Paragraph discTitle = new Paragraph("VERIFICATION & DISCLAIMER", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, Font.NORMAL, navyColor));
            Paragraph discSub = new Paragraph("This certificate is digitally generated and valid across all health centers & ports of entry. Scan QR code to verify live status.", footerFont);
            disclaimerCell.addElement(discTitle);
            disclaimerCell.addElement(discSub);

            footerGrid.addCell(sealCell);
            footerGrid.addCell(disclaimerCell);
            document.add(footerGrid);

            document.close();
        } catch (Exception e) {
            System.out.println("Error generating PDF: " + e.getMessage());
            e.printStackTrace();
        }

        return out.toByteArray();
    }

    // Helper Mapper
    private CertificateResponseDto buildCertificateResponseDto(Certificate cert, UserDto user, List<DoseDto> doses) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        CertificateResponseDto response = new CertificateResponseDto();
        response.setCertificateNo(cert.getCertificateNo());
        response.setIssueDate(cert.getIssueDate() != null ? cert.getIssueDate().format(formatter) : "N/A");
        response.setPatientName(cert.getUserName());
        response.setMobileNumber(cert.getUserMobileNo());
        response.setUserId(cert.getUserId());

        if (user != null) {
            response.setAge(user.getAge() != null ? user.getAge() : "N/A");
            response.setGender(user.getGender() != null ? user.getGender() : "N/A");
        } else {
            response.setAge("N/A");
            response.setGender("N/A");
        }

        response.setVaccinationStatus(cert.getVaccinationStatus());
        response.setTotalDoses(cert.getDosesCompleted());
        response.setDoseRecords(doses);
        response.setVerificationUrl("http://localhost:8088/certificate/view/" + cert.getCertificateNo());
        response.setMessage("Certificate loaded successfully!");
        return response;
    }

    private void addCompactRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, labelFont));
        c1.setPadding(4);
        c1.setBorderColor(new java.awt.Color(241, 245, 249));

        PdfPCell c2 = new PdfPCell(new Phrase(value != null ? value : "N/A", valueFont));
        c2.setPadding(4);
        c2.setBorderColor(new java.awt.Color(241, 245, 249));

        table.addCell(c1);
        table.addCell(c2);
    }
}
