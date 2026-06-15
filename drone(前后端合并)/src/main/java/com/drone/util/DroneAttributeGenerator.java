package com.drone.util;

import com.drone.entity.Drone;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/**
 * 无人机属性生成器
 * AI自动生成无人机属性
 */
public class DroneAttributeGenerator {

    private static final Random random = new Random();

    // 常见无人机型号前缀
    private static final String[] MODEL_PREFIXES = {
            "DJI", "Phantom", "Mavic", "Inspire", "Matrice",
            "Autel", "EVO", "Skydio", "Parrot", "Anafi",
            "Yuneec", "Typhoon", "Hubsan", "Zino", "FIMI"
    };

    // 常见相机分辨率
    private static final String[] CAMERA_RESOLUTIONS = {
            "4K/30fps", "4K/60fps", "5.4K/30fps", "5.1K/50fps",
            "1080p/120fps", "6K/30fps", "8K/25fps", "2.7K/60fps"
    };

    // 制造商列表
    private static final String[] MANUFACTURERS = {
            "DJI大疆创新", "Autel道通智能", "Skydio", "Parrot",
            "Yuneec昊翔", "Hubsan哈博森", "FIMI飞米", "Hubsan"
    };

    /**
     * 生成无人机属性
     * 
     * @param droneName    无人机名称
     * @param manufacturer 制造商（可选）
     * @return 生成的无人机对象
     */
    public static Drone generate(String droneName, String manufacturer) {
        Drone drone = new Drone();
        drone.setDroneName(droneName);

        // 生成或设置制造商
        if (manufacturer == null || manufacturer.isEmpty()) {
            drone.setManufacturer(MANUFACTURERS[random.nextInt(MANUFACTURERS.length)]);
        } else {
            drone.setManufacturer(manufacturer);
        }

        // 生成型号
        drone.setModel(generateModel(drone.getManufacturer()));

        // 生成序列号
        drone.setSerialNumber(generateSerialNumber());

        // 生成重量 (0.2kg - 25kg)
        drone.setWeight(BigDecimal.valueOf(0.2 + random.nextDouble() * 24.8).setScale(2, RoundingMode.HALF_UP));

        // 生成最大飞行时间 (15 - 55分钟)
        drone.setMaxFlightTime(15 + random.nextInt(41));

        // 生成最大飞行距离 (5 - 30km)
        drone.setMaxFlightDistance(
                BigDecimal.valueOf(5 + random.nextDouble() * 25).setScale(2, BigDecimal.ROUND_HALF_UP));

        // 生成最大速度 (15 - 120km/h)
        drone.setMaxSpeed(BigDecimal.valueOf(15 + random.nextDouble() * 105).setScale(2, BigDecimal.ROUND_HALF_UP));

        // 生成相机分辨率
        drone.setCameraResolution(CAMERA_RESOLUTIONS[random.nextInt(CAMERA_RESOLUTIONS.length)]);

        // 生成电池容量 (1500 - 8000mAh)
        drone.setBatteryCapacity(1500 + random.nextInt(6501));

        // 生成控制范围 (3 - 15km)
        drone.setControlRange(BigDecimal.valueOf(3 + random.nextDouble() * 12).setScale(2, BigDecimal.ROUND_HALF_UP));

        // 生成购买日期（最近3年内）
        drone.setPurchaseDate(LocalDate.now().minusDays(random.nextInt(1095)).format(DateTimeFormatter.ISO_LOCAL_DATE));

        // 设置默认状态
        drone.setStatus(Drone.STATUS_AVAILABLE);

        // 生成描述
        drone.setDescription(generateDescription(drone));

        return drone;
    }

    /**
     * 生成型号
     */
    private static String generateModel(String manufacturer) {
        String prefix = MODEL_PREFIXES[random.nextInt(MODEL_PREFIXES.length)];
        int modelNumber = 1 + random.nextInt(9);
        String suffix = random.nextBoolean() ? " Pro" : (random.nextBoolean() ? " Zoom" : "");
        return prefix + " " + modelNumber + suffix;
    }

    /**
     * 生成序列号
     */
    private static String generateSerialNumber() {
        StringBuilder sb = new StringBuilder();
        // 前缀
        sb.append("DR");
        // 年份代码
        sb.append(String.format("%02d", random.nextInt(100)));
        // 随机字母和数字
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        for (int i = 0; i < 10; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    /**
     * 生成描述
     */
    private static String generateDescription(Drone drone) {
        StringBuilder sb = new StringBuilder();
        sb.append("【AI自动生成】");
        sb.append(drone.getManufacturer()).append("生产的");
        sb.append(drone.getModel()).append("型号无人机，");
        sb.append("配备").append(drone.getCameraResolution()).append("相机，");
        sb.append("续航时间约").append(drone.getMaxFlightTime()).append("分钟，");
        sb.append("最大飞行距离").append(drone.getMaxFlightDistance()).append("公里，");
        sb.append("适合航拍、测绘等专业用途。");
        return sb.toString();
    }

    /**
     * 根据制造商生成特定属性
     */
    public static Drone generateForManufacturer(String droneName, String manufacturer) {
        Drone drone = generate(droneName, manufacturer);

        // 根据不同制造商调整属性范围
        switch (manufacturer) {
            case "DJI大疆创新":
                // 大疆无人机通常性能较好
                drone.setMaxFlightTime(25 + random.nextInt(21)); // 25-45分钟
                drone.setCameraResolution("4K/60fps");
                break;
            case "Autel道通智能":
                drone.setCameraResolution("6K/30fps");
                break;
            case "Skydio":
                // Skydio擅长避障
                drone.setMaxSpeed(
                        BigDecimal.valueOf(60 + random.nextDouble() * 30).setScale(2, BigDecimal.ROUND_HALF_UP));
                break;
            default:
                break;
        }

        return drone;
    }
}
