package ru.ya.monitor.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FrontDeviceStream {
    private Header header;
    private List<DeviceStream> deviceStreams;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Header {
        private String creationTime;
        private String version;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeviceStream {
        private String name;
        private String uuid;
        private List<DataItem> dataItems;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DataItem {
        private String dataItemId;
        private String value;
        private String timestamp;
        private String type;
    }
}