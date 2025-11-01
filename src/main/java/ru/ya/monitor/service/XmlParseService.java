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

@Slf4j
@Service
public class XmlParseService {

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

                NodeList dataItems = deviceEl.getElementsByTagName("DataItem");
                List<MTConnectStreams.DataItem> dataItemList = new ArrayList<>();

                for (int j = 0; j < dataItems.getLength(); j++) {
                    Element di = (Element) dataItems.item(j);
                    dataItemList.add(new MTConnectStreams.DataItem(
                            di.getAttribute("dataItemId"),
                            di.getTextContent(),
                            di.getAttribute("timestamp"),
                            di.getAttribute("type")
                    ));
                }
                deviceStreams.add(new MTConnectStreams.DeviceStream(name, uuid, dataItemList));
            }

            MTConnectStreams result = new MTConnectStreams(header, deviceStreams);
            log.info("✅ Parsed {} devices from MTConnect stream", deviceStreams.size());
            return result;

        } catch (Exception e) {
            log.error("XML parsing error: {}", e.getMessage(), e);
            return null;
        }
    }
}
