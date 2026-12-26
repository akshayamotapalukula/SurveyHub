
package com.survey.controller;

import com.survey.entity.Answer;
import com.survey.entity.Question;
import com.survey.entity.Survey;
import com.survey.repository.AnswerRepository;
import com.survey.repository.QuestionRepository;
import com.survey.repository.ResponseRepository;
import com.survey.repository.SurveyRepository;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/export")
public class ExportController {

    private final SurveyRepository surveyRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final ResponseRepository responseRepository;

    public ExportController(
            SurveyRepository surveyRepository,
            QuestionRepository questionRepository,
            AnswerRepository answerRepository,
            ResponseRepository responseRepository) {

        this.surveyRepository = surveyRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.responseRepository = responseRepository;
    }

    // Export Survey Results to Excel

    @GetMapping("/survey/{surveyId}/excel")
    public ResponseEntity<byte[]> exportExcel(
            @PathVariable Long surveyId) throws IOException {

        Survey survey = surveyRepository.findById(surveyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Survey not found"));

        List<Question> questions =
                questionRepository.findBySurveyOrderByDisplayOrderAsc(survey);

        Workbook workbook = new XSSFWorkbook();

        Sheet sheet = workbook.createSheet("Survey Results");

        Row header = sheet.createRow(0);

        String[] columns = {
                "Survey Title",
                "Question",
                "Question Type",
                "Answer"
        };

        for (int i = 0; i < columns.length; i++) {
            header.createCell(i).setCellValue(columns[i]);
        }

        int rowNumber = 1;

        for (Question question : questions) {

            List<Answer> answers =
                    answerRepository.findByQuestion(question);

            for (Answer answer : answers) {

                Row row = sheet.createRow(rowNumber++);

                row.createCell(0).setCellValue(survey.getTitle());
                row.createCell(1).setCellValue(question.getQuestionText());
                row.createCell(2).setCellValue(question.getQuestionType());

                row.createCell(3).setCellValue(
                        answer.getAnswerText() == null
                                ? ""
                                : answer.getAnswerText()
                );
            }
        }

        for (int i = 0; i < columns.length; i++) {
            sheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        workbook.write(outputStream);
        workbook.close();

        byte[] fileBytes = outputStream.toByteArray();

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=survey-results-" + surveyId + ".xlsx"
                )
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                ))
                .body(fileBytes);
    }

    // Export Survey Results to PDF

    @GetMapping("/survey/{surveyId}/pdf")
    public ResponseEntity<byte[]> exportPdf(
            @PathVariable Long surveyId) throws IOException {

        Survey survey = surveyRepository.findById(surveyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Survey not found"));

        List<Question> questions =
                questionRepository.findBySurveyOrderByDisplayOrderAsc(survey);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        PdfWriter writer = new PdfWriter(outputStream);
        PdfDocument pdfDocument = new PdfDocument(writer);
        Document document = new Document(pdfDocument);

        document.add(
                new Paragraph("Survey Results Report")
                        .setBold()
                        .setFontSize(20)
        );

        document.add(
                new Paragraph("Survey Title: " + survey.getTitle())
        );

        document.add(
                new Paragraph("Description: " + survey.getDescription())
        );

        document.add(
                new Paragraph("Total Responses: "
                        + responseRepository.countBySurvey(survey))
        );

        document.add(new Paragraph(" "));

        Table table = new Table(
                UnitValue.createPercentArray(new float[]{3, 2, 3})
        );

        table.setWidth(UnitValue.createPercentValue(100));

        table.addHeaderCell(new Cell().add(new Paragraph("Question")));
        table.addHeaderCell(new Cell().add(new Paragraph("Type")));
        table.addHeaderCell(new Cell().add(new Paragraph("Answer")));

        for (Question question : questions) {

            List<Answer> answers =
                    answerRepository.findByQuestion(question);

            if (answers.isEmpty()) {

                table.addCell(new Cell().add(
                        new Paragraph(question.getQuestionText())
                ));

                table.addCell(new Cell().add(
                        new Paragraph(question.getQuestionType())
                ));

                table.addCell(new Cell().add(
                        new Paragraph("No responses")
                ));

            } else {

                for (Answer answer : answers) {

                    table.addCell(new Cell().add(
                            new Paragraph(question.getQuestionText())
                    ));

                    table.addCell(new Cell().add(
                            new Paragraph(question.getQuestionType())
                    ));

                    table.addCell(new Cell().add(
                            new Paragraph(
                                    answer.getAnswerText() == null
                                            ? ""
                                            : answer.getAnswerText()
                            )
                    ));
                }
            }
        }

        document.add(table);

        document.close();

        byte[] fileBytes = outputStream.toByteArray();

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=survey-results-" + surveyId + ".pdf"
                )
                .contentType(MediaType.APPLICATION_PDF)
                .body(fileBytes);
    }
}
