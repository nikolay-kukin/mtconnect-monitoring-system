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
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

/**
 * Сервис для генерации PDF-отчета за смену на основе данных ClickHouse.
 *
 * <p>Функционал:</p>
 * <ul>
 *     <li>Получение уникальных устройств, участвующих в смене</li>
 *     <li>Расчет времени работы и простоя для каждого устройства</li>
 *     <li>Подсчет загрузки (utilization) и количества аварийных событий</li>
 *     <li>Формирование PDF-файла с детализированной информацией по каждому устройству</li>
 * </ul>
 *
 * <p>Отчет формируется в формате PDF с использованием шрифта JetBrains Mono, построчно выводя:
 * имя устройства, UUID, время работы, время простоя, загрузку и количество аварий.</p>
 *
 * <p>Пример использования:</p>
 * <pre>{@code
 * ShiftReportRequest req = new ShiftReportRequest(startMillis, endMillis, "Иванов И.И.");
 * byte[] pdfBytes = shiftReportService.generateShiftReport(req);
 * }</pre>
 */
@Service
@RequiredArgsConstructor
public class ShiftReportService {

    /** JdbcTemplate для выполнения запросов к ClickHouse */
    private final JdbcTemplate jdbcTemplate;

    /**
     * Генерация PDF-отчета за смену.
     *
     * <p>Метод формирует отчет для каждого уникального устройства, подсчитывает время работы, простоя,
     * загрузку и количество аварийных событий за указанный интервал времени. Результат возвращается в виде
     * массива байт PDF-файла.</p>
     *
     * @param req Объект {@link ShiftReportRequest} с параметрами отчета:
     *            <ul>
     *                <li>startTime — начало интервала (UTC millis)</li>
     *                <li>endTime — конец интервала (UTC millis)</li>
     *                <li>operatorName — ФИО оператора</li>
     *            </ul>
     * @return PDF-отчет в виде массива байт
     * @throws RuntimeException если произошла ошибка при формировании PDF
     */
    public byte[] generateShiftReport(ShiftReportRequest req) {
        long start = req.getStartTime();
        long end = req.getEndTime();

        // Получаем список уникальных устройств
        String deviceQuery = """
            SELECT DISTINCT device_uuid, device_name
            FROM mtconnect_data
            WHERE ts_raw BETWEEN ? AND ?
        """;

        List<Map<String, Object>> devices = jdbcTemplate.queryForList(deviceQuery, start, end);

        StringBuilder reportText = new StringBuilder();

        // Формируем заголовок отчета
        reportText.append("ОТЧЕТ ЗА СМЕНУ\n\n")
                .append("Оператор: ").append(req.getOperatorName()).append("\n")
                .append("Период: ").append(formatTs(start)).append(" - ").append(formatTs(end)).append("\n")
                .append("Общее время смены: ").append(formatDuration(end - start)).append("\n\n");

        // Обрабатываем каждый девайс
        for (Map<String, Object> d : devices) {
            String uuid = (String) d.get("device_uuid");
            String name = (String) d.get("device_name");

            reportText.append("Устройство: ").append(name).append(" (").append(uuid).append(")\n");

            // Анализ RUN/STOP по скорости шпинделя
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

            // Подсчет аварий
            String alarmQuery = """
                SELECT COUNT(*) AS cnt
                FROM mtconnect_data
                WHERE device_uuid = ? AND data_type = 'ALARM' AND data_value = 'true' AND ts_raw BETWEEN ? AND ?
            """;
            Integer alarms = jdbcTemplate.queryForObject(alarmQuery, Integer.class, uuid, start, end);
            if (alarms == null) alarms = 0;

            reportText.append("  Время работы: ").append(formatDuration(runTime)).append("\n")
                    .append("  Время простоя: ").append(formatDuration(stopTime)).append("\n")
                    .append("  Загрузка: ").append(String.format("%.2f", utilization)).append(" %\n")
                    .append("  Аварий: ").append(alarms).append("\n\n");
        }

        return buildPdf(reportText.toString());
    }

    /**
     * Форматирование timestamp в строку "dd.MM.yyyy HH:mm:ss" по московскому времени.
     *
     * @param ts Время в миллисекундах UTC
     * @return Форматированная дата-время
     */
    private static String formatTs(long ts) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
        sdf.setTimeZone(TimeZone.getTimeZone("Europe/Moscow"));
        return sdf.format(new Date(ts));
    }

    /**
     * Форматирование длительности в строку "HH:mm:ss".
     *
     * @param ms Длительность в миллисекундах
     * @return Строковое представление длительности
     */
    private static String formatDuration(long ms) {
        long totalSeconds = ms / 1000;
        long h = totalSeconds / 3600;
        long m = (totalSeconds % 3600) / 60;
        long s = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", h, m, s);
    }

    /**
     * Генерация PDF-документа из текста.
     *
     * @param content Содержимое отчета
     * @return PDF в виде массива байт
     * @throws RuntimeException если произошла ошибка при формировании PDF
     */
    private byte[] buildPdf(String content) {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            PDPage page = new PDPage();
            document.addPage(page);

            // Подключаем JetBrainsMono-Regular.ttf из ресурсов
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