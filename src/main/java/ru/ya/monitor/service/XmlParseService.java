package ru.ya.monitor.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.w3c.dom.*;
import org.xml.sax.InputSource;
import ru.ya.monitor.model.MTConnectStreams;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Сервис для парсинга XML-данных в объектную модель {@link MTConnectStreams}.
 *
 * <p>Функционал:</p>
 * <ul>
 *     <li>Извлечение заголовка потока (Header)</li>
 *     <li>Извлечение всех DeviceStream и их ComponentStream</li>
 *     <li>Извлечение DataItem для каждого ComponentStream</li>
 * </ul>
 *
 * <p>Пример использования:</p>
 * <pre>{@code
 * MTConnectStreams streams = xmlParseService.parse(xmlString);
 * }</pre>
 *
 * <p>При ошибках парсинга XML возвращается {@code null}, ошибка логируется через SLF4J.</p>
 */
@Slf4j
@Service
public class XmlParseService {

    /**
     * Парсинг XML-строки MTConnect в объект {@link MTConnectStreams}.
     *
     * <p>Метод разбирает XML-данные, извлекает Header, DeviceStream, ComponentStream и DataItem,
     * формирует вложенные объекты и возвращает их в виде {@link MTConnectStreams}.</p>
     *
     * @param xml XML-строка с данными MTConnect
     * @return {@link MTConnectStreams} с разобранными данными или {@code null} при ошибке парсинга
     */
    public MTConnectStreams parse(String xml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            Document doc = factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));

            // Header
            Element headerEl = (Element) doc.getElementsByTagName("Header").item(0);
            MTConnectStreams.Header header = new MTConnectStreams.Header(
                    headerEl.getAttribute("creationTime"),
                    headerEl.getAttribute("version")
            );

            // DeviceStreams
            List<MTConnectStreams.DeviceStream> deviceStreams = new ArrayList<>();
            NodeList deviceNodes = doc.getElementsByTagName("DeviceStream");

            for (int i = 0; i < deviceNodes.getLength(); i++) {
                Element deviceEl = (Element) deviceNodes.item(i);
                String name = deviceEl.getAttribute("name");
                String uuid = deviceEl.getAttribute("uuid");

                List<MTConnectStreams.ComponentStream> components = new ArrayList<>();
                NodeList compNodes = deviceEl.getElementsByTagName("ComponentStream");

                for (int j = 0; j < compNodes.getLength(); j++) {
                    Element compEl = (Element) compNodes.item(j);
                    String componentName = compEl.getAttribute("component");

                    NodeList dataItems = compEl.getElementsByTagName("DataItem");
                    List<MTConnectStreams.DataItem> dataItemList = new ArrayList<>();

                    for (int k = 0; k < dataItems.getLength(); k++) {
                        Element di = (Element) dataItems.item(k);
                        dataItemList.add(new MTConnectStreams.DataItem(
                                di.getAttribute("dataItemId"),
                                di.getTextContent(),
                                di.getAttribute("timestamp"),
                                di.getAttribute("type")
                        ));
                    }

                    components.add(new MTConnectStreams.ComponentStream(componentName, dataItemList));
                }

                deviceStreams.add(new MTConnectStreams.DeviceStream(name, uuid, components));
            }

            MTConnectStreams result = new MTConnectStreams(header, deviceStreams);
            log.info("Parsed {} devices from MTConnect stream", deviceStreams.size());
            return result;

        } catch (Exception e) {
            log.error("XML parsing error: {}", e.getMessage(), e);
            return null;
        }
    }
}