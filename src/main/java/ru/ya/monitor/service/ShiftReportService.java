package ru.ya.monitor.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import ru.ya.monitor.dto.ShiftReportRequest;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

@Service
@RequiredArgsConstructor
public class ShiftReportService {

    private final JdbcTemplate jdbcTemplate;

    public byte[] generateShiftReport(ShiftReportRequest req) {
        long start = req.getStartTime();
        long end = req.getEndTime();

        // --- Получаем список уникальных устройств ---
        String deviceQuery = """
            SELECT DISTINCT device_uuid, device_name
            FROM mtconnect_data
            WHERE ts_raw BETWEEN ? AND ?
        """;

        List<Map<String, Object>> devices = jdbcTemplate.queryForList(deviceQuery, start, end);

        StringBuilder reportText = new StringBuilder();

        // --- Заголовок ---
        reportText.append("ОТЧЕТ ЗА СМЕНУ\n\n");
        reportText.append("Оператор: ").append(req.getOperatorName()).append("\n");
        reportText.append("Период: ").append(formatTs(start)).append(" - ").append(formatTs(end)).append("\n");
        reportText.append("Общее время смены: ").append(formatDuration(end - start)).append("\n\n");

        // --- По каждому устройству ---
        for (Map<String, Object> d : devices) {
            String uuid = (String) d.get("device_uuid");
            String name = (String) d.get("device_name");

            reportText.append("Устройство: ").append(name).append(" (").append(uuid).append(")\n");

            // RUN/STOP анализ
            String spindleQuery = """
                SELECT ts_raw, toFloat64OrZero(data_value) AS speed
                FROM mtconnect_data
                WHERE device_uuid = ? AND data_type = 'SPINDLE_SPEED' AND ts_raw BETWEEN ? AND ?
                ORDER BY ts_raw
            """;

            List<Map<String, Object>> speeds = jdbcTemplate.queryForList(spindleQuery, uuid, start, end);

            long runTime = 0;
            long prevTs = 0;
            boolean prevRunning = false;

            for (Map<String, Object> row : speeds) {
                long ts = ((Number) row.get("ts_raw")).longValue();
                boolean running = ((Number) row.get("speed")).doubleValue() > 0;

                if (prevTs != 0) {
                    long delta = ts - prevTs;
                    if (prevRunning) runTime += delta;
                }
                prevTs = ts;
                prevRunning = running;
            }

            long totalTime = end - start;
            long stopTime = totalTime - runTime;
            double utilization = (totalTime > 0) ? (runTime * 100.0 / totalTime) : 0.0;

            // ALARM-события
            String alarmQuery = """
                SELECT COUNT(*) AS cnt
                FROM mtconnect_data
                WHERE device_uuid = ? AND data_type = 'ALARM' AND data_value = 'true' AND ts_raw BETWEEN ? AND ?
            """;
            Integer alarms = jdbcTemplate.queryForObject(alarmQuery, Integer.class, uuid, start, end);
            if (alarms == null) alarms = 0;

            reportText.append("  Время работы: ").append(formatDuration(runTime)).append("\n");
            reportText.append("  Время простоя: ").append(formatDuration(stopTime)).append("\n");
            reportText.append("  Загрузка: ").append(String.format("%.2f", utilization)).append(" %\n");
            reportText.append("  Аварий: ").append(alarms).append("\n\n");
        }

        return buildPdf(reportText.toString());
    }

    private static String formatTs(long ts) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
        sdf.setTimeZone(TimeZone.getTimeZone("Europe/Moscow"));
        return sdf.format(new Date(ts));
    }

    private static String formatDuration(long ms) {
        long totalSeconds = ms / 1000;
        long h = totalSeconds / 3600;
        long m = (totalSeconds % 3600) / 60;
        long s = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", h, m, s);
    }

    private byte[] buildPdf(String content) {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            PDPage page = new PDPage();
            document.addPage(page);

            // Подключаем JetBrainsMono-Regular.ttf из resources/fonts
            InputStream fontStream = getClass().getResourceAsStream("/fonts/JetBrainsMono-Regular.ttf");
            if (fontStream == null) {
                throw new RuntimeException("Шрифт не найден в ресурсах!");
            }
            PDType0Font font = PDType0Font.load(document, fontStream, true);

            PDPageContentStream stream = new PDPageContentStream(document, page);
            stream.setFont(font, 10);
            stream.beginText();
            stream.setLeading(14f);
            stream.newLineAtOffset(50, 750);

            // Разбиваем текст построчно
            for (String line : content.split("\n")) {
                stream.showText(line);
                stream.newLine();
            }

            stream.endText();
            stream.close();

            document.save(baos);
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Ошибка при формировании PDF", e);
        }
    }
}