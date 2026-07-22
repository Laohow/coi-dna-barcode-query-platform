package com.zhangyuchen.coibackend.data;

import com.zhangyuchen.coibackend.entity.BoldRecord;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * BOLD TSV数据读取器。
 *
 * 主要功能：
 * 1. 读取BOLD导出的TSV文件；
 * 2. 将每一行转换成BoldRecord对象；
 * 3. 清洗DNA序列；
 * 4. 拆分经纬度；
 * 5. 统计数据集的基本质量信息。
 */
public final class BoldDataReader {

    /**
     * BOLD数据文件的位置。
     */
    private static final Path DATA_PATH =
            Path.of(
                    System.getenv().getOrDefault(
                            "COI_DATA_PATH",
                            "../data/DS-AUSDDP.tsv"
                    )
            ).toAbsolutePath().normalize();

    /**
     * 工具类不需要创建对象。
     */
    private BoldDataReader() {
    }

    public static void main(String[] args) {

        try {

            // 读取文件，并把每一行转换成BoldRecord对象
            List<BoldRecord> records = readAll(DATA_PATH);

            // 输出统计信息
            printStatistics(records);

            // 输出前5个Java对象
            System.out.println();
            System.out.println("========== 前5条Java对象 ==========");

            records.stream()
                    .limit(5)
                    .forEach(System.out::println);

            System.out.println();
            System.out.println("数据对象转换成功。");

        } catch (IOException exception) {

            System.err.println(
                    "读取BOLD数据失败：" + exception.getMessage()
            );

            exception.printStackTrace();
        }
    }

    /**
     * 读取整个TSV文件。
     *
     * @param filePath TSV文件路径
     * @return 转换完成的BoldRecord集合
     */
    public static List<BoldRecord> readAll(Path filePath)
            throws IOException {

        // 先检查文件是否存在
        if (!Files.exists(filePath)) {

            throw new IOException(
                    "文件不存在：" + filePath.toAbsolutePath()
            );
        }

        /*
         * TDF就是Tab Delimited Format，
         * 表示使用制表符分隔数据，适用于TSV文件。
         */
        CSVFormat format = CSVFormat.TDF.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .build();

        List<BoldRecord> records = new ArrayList<>();

        /*
         * try-with-resources会在读取完成后自动关闭文件和解析器。
         */
        try (
                Reader reader = Files.newBufferedReader(
                        filePath,
                        StandardCharsets.UTF_8
                );

                CSVParser parser = format.parse(reader)
        ) {

            for (CSVRecord csvRecord : parser) {

                BoldRecord boldRecord =
                        convertToBoldRecord(csvRecord);

                records.add(boldRecord);
            }
        }

        return records;
    }

    /**
     * 将一行CSVRecord转换成BoldRecord对象。
     */
    private static BoldRecord convertToBoldRecord(
            CSVRecord record
    ) {

        /*
         * 清洗DNA序列：
         * 删除空白字符，并统一转换成大写。
         */
        String sequence =
                normalizeSequence(
                        getValue(record, "nuc")
                );

        /*
         * 将BOLD中的坐标：
         * [-42.9667, 147.75]
         *
         * 拆分成纬度和经度。
         */
        Double[] coordinates =
                parseCoordinates(
                        getValue(record, "coord")
                );

        return BoldRecord.builder()

                // 样本标识信息
                .processId(
                        getValue(record, "processid")
                )
                .sampleId(
                        getValue(record, "sampleid")
                )
                .fieldId(
                        getValue(record, "fieldid")
                )
                .museumId(
                        getValue(record, "museumid")
                )
                .recordId(
                        getValue(record, "record_id")
                )
                .specimenId(
                        getValue(record, "specimenid")
                )
                .binUri(
                        getValue(record, "bin_uri")
                )
                .collectionCode(
                        getValue(record, "collection_code")
                )
                .institution(
                        getValue(record, "inst")
                )

                // 分类学信息
                .taxId(
                        getValue(record, "taxid")
                )
                .kingdom(
                        getValue(record, "kingdom")
                )
                .phylum(
                        getValue(record, "phylum")
                )
                .className(
                        getValue(record, "class")
                )
                .orderName(
                        getValue(record, "order")
                )
                .family(
                        getValue(record, "family")
                )
                .subfamily(
                        getValue(record, "subfamily")
                )
                .tribe(
                        getValue(record, "tribe")
                )
                .genus(
                        getValue(record, "genus")
                )
                .species(
                        getValue(record, "species")
                )
                .subspecies(
                        getValue(record, "subspecies")
                )

                // 鉴定信息
                .identification(
                        getValue(record, "identification")
                )
                .identificationMethod(
                        getValue(record, "identification_method")
                )
                .identificationRank(
                        getValue(record, "identification_rank")
                )
                .identifiedBy(
                        getValue(record, "identified_by")
                )

                // 地理位置数据
                .country(
                        getValue(record, "country/ocean")
                )
                .countryIso(
                        getValue(record, "country_iso")
                )
                .province(
                        getValue(record, "province/state")
                )
                .region(
                        getValue(record, "region")
                )
                .site(
                        getValue(record, "site")
                )
                .latitude(
                        coordinates[0]
                )
                .longitude(
                        coordinates[1]
                )
                .elevation(
                        parseDouble(
                                getValue(record, "elev")
                        )
                )
                .depth(
                        parseDouble(
                                getValue(record, "depth")
                        )
                )

                // DNA序列信息
                .markerCode(
                        getValue(record, "marker_code")
                )
                .dnaSequence(
                        sequence
                )
                .rawSequenceLength(
                        sequence == null
                                ? 0
                                : sequence.length()
                )
                .baseCount(
                        parseInteger(
                                getValue(
                                        record,
                                        "nuc_basecount"
                                )
                        )
                )
                .ambiguousBaseCount(
                        countAmbiguousBases(sequence)
                )

                .build();
    }

    /**
     * 安全获取TSV中的字段值。
     *
     * 空字符串将被转换成null。
     */
    private static String getValue(
            CSVRecord record,
            String header
    ) {

        /*
         * 先判断TSV文件中是否存在这个字段。
         */
        if (!record.isMapped(header)) {
            return null;
        }

        String value = record.get(header);

        if (value == null) {
            return null;
        }

        value = value.trim();

        /*
         * 空字符串统一转换成null，
         * 避免数据库中出现大量无意义的空字符串。
         */
        return value.isEmpty()
                ? null
                : value;
    }

    /**
     * 清洗DNA序列。
     *
     * 1. 删除换行、空格、制表符；
     * 2. 统一转换为大写；
     * 3. 暂时保留N等不确定碱基。
     */
    private static String normalizeSequence(
            String sequence
    ) {

        if (sequence == null || sequence.isBlank()) {
            return null;
        }

        return sequence
                .replaceAll("\\s+", "")
                .toUpperCase(Locale.ROOT);
    }

    /**
     * 解析BOLD坐标。
     *
     * BOLD原格式：
     * [-42.9667, 147.75]
     *
     * 返回：
     * coordinates[0] = 纬度
     * coordinates[1] = 经度
     */
    private static Double[] parseCoordinates(
            String coordinateText
    ) {

        Double[] coordinates =
                new Double[]{null, null};

        if (coordinateText == null
                || coordinateText.isBlank()) {

            return coordinates;
        }

        String cleaned = coordinateText
                .replace("[", "")
                .replace("]", "")
                .trim();

        String[] parts = cleaned.split(",");

        if (parts.length != 2) {
            return coordinates;
        }

        coordinates[0] =
                parseDouble(parts[0]);

        coordinates[1] =
                parseDouble(parts[1]);

        return coordinates;
    }

    /**
     * 将字符串安全地转换成Integer。
     */
    private static Integer parseInteger(
            String value
    ) {

        if (value == null || value.isBlank()) {
            return null;
        }

        try {

            return Integer.valueOf(
                    value.trim()
            );

        } catch (NumberFormatException exception) {

            return null;
        }
    }

    /**
     * 将字符串安全地转换成Double。
     */
    private static Double parseDouble(
            String value
    ) {

        if (value == null || value.isBlank()) {
            return null;
        }

        try {

            return Double.valueOf(
                    value.trim()
            );

        } catch (NumberFormatException exception) {

            return null;
        }
    }

    /**
     * 统计DNA序列中不确定碱基的数量。
     *
     * A、C、G、T以外的字符都会被计数，
     * 例如N、R、Y等。
     */
    private static int countAmbiguousBases(
            String sequence
    ) {

        if (sequence == null) {
            return 0;
        }

        int count = 0;

        for (
                int index = 0;
                index < sequence.length();
                index++
        ) {

            char base = sequence.charAt(index);

            if (
                    base != 'A'
                            && base != 'C'
                            && base != 'G'
                            && base != 'T'
            ) {

                count++;
            }
        }

        return count;
    }

    /**
     * 输出BOLD数据集统计结果。
     */
    private static void printStatistics(
            List<BoldRecord> records
    ) {

        long recordsWithSequence =
                records.stream()
                        .filter(record ->
                                record.getDnaSequence() != null
                        )
                        .count();

        long coi5pRecords =
                records.stream()
                        .filter(record ->
                                "COI-5P".equalsIgnoreCase(
                                        record.getMarkerCode()
                                )
                        )
                        .count();

        long recordsWithSpecies =
                records.stream()
                        .filter(record ->
                                record.getSpecies() != null
                        )
                        .count();

        long recordsWithCoordinates =
                records.stream()
                        .filter(record ->
                                record.getLatitude() != null
                                        && record.getLongitude() != null
                        )
                        .count();

        long recordsWithAmbiguousBases =
                records.stream()
                        .filter(record ->
                                record.getAmbiguousBaseCount() != null
                                        && record.getAmbiguousBaseCount() > 0
                        )
                        .count();

        System.out.println(
                "========== BOLD数据对象化统计 =========="
        );

        System.out.println(
                "总记录数：" + records.size()
        );

        System.out.println(
                "具有物种名称的记录数："
                        + recordsWithSpecies
        );

        System.out.println(
                "具有DNA序列的记录数："
                        + recordsWithSequence
        );

        System.out.println(
                "COI-5P记录数："
                        + coi5pRecords
        );

        System.out.println(
                "具有有效经纬度的记录数："
                        + recordsWithCoordinates
        );

        System.out.println(
                "包含N或其他不确定字符的记录数："
                        + recordsWithAmbiguousBases
        );
    }
}
