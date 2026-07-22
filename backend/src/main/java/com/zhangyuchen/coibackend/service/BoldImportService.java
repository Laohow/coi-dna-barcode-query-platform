package com.zhangyuchen.coibackend.service;

import com.zhangyuchen.coibackend.data.BoldDataReader;
import com.zhangyuchen.coibackend.entity.BoldRecord;
import com.zhangyuchen.coibackend.mapper.BoldImportMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class BoldImportService {

    private static final int TEST_LIMIT = 9767;

    private final BoldImportMapper boldImportMapper;
    private final Path dataPath;

    public BoldImportService(
            BoldImportMapper boldImportMapper,
            @Value("${coi.data.path:../data/DS-AUSDDP.tsv}") String dataPath
    ) {
        this.boldImportMapper = boldImportMapper;
        this.dataPath = Path.of(dataPath).toAbsolutePath().normalize();
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> importFirstTen() throws IOException {
        List<BoldRecord> records = BoldDataReader.readAll(dataPath);
        int imported = 0;
        int skipped = 0;

        for (BoldRecord record : records) {
            if (imported >= TEST_LIMIT) {
                break;
            }
            if (isBlank(record.getProcessId())
                    || isBlank(record.getMarkerCode())
                    || isBlank(record.getDnaSequence())) {
                skipped++;
                continue;
            }

            long taxonomyId = upsertTaxonomy(record);
            long specimenId = upsertSpecimen(record, taxonomyId);
            boldImportMapper.upsertSequence(record, specimenId);
            boldImportMapper.upsertLocation(record, specimenId);
            boldImportMapper.upsertIdentification(record, specimenId);
            imported++;
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", "success");
        result.put("mode", "safe-test");
        result.put("requestedLimit", TEST_LIMIT);
        result.put("imported", imported);
        result.put("skippedBeforeLimit", skipped);
        result.put("counts", tableCounts());
        return result;
    }

    public Map<String, Long> tableCounts() {
        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("taxonomy", boldImportMapper.countTaxonomy());
        counts.put("specimen", boldImportMapper.countSpecimen());
        counts.put("barcodeSequence", boldImportMapper.countBarcodeSequence());
        counts.put("location", boldImportMapper.countLocation());
        counts.put("identification", boldImportMapper.countIdentification());
        return counts;
    }

    private long upsertTaxonomy(BoldRecord record) {
        String key = taxonomyKey(record);
        Long id = boldImportMapper.findTaxonomyIdByKey(key);
        if (id != null) {
            return id;
        }

        boldImportMapper.insertTaxonomy(key, record);
        Long insertedId = boldImportMapper.findTaxonomyIdByKey(key);
        if (insertedId == null) {
            throw new IllegalStateException("插入分类信息后未能读取数据库主键");
        }
        return insertedId;
    }

    private long upsertSpecimen(BoldRecord record, long taxonomyId) {
        Long id = boldImportMapper.findSpecimenIdByProcessId(record.getProcessId());
        if (id != null) {
            boldImportMapper.updateSpecimen(id, record, taxonomyId);
            return id;
        }

        boldImportMapper.insertSpecimen(record, taxonomyId);
        Long insertedId = boldImportMapper.findSpecimenIdByProcessId(record.getProcessId());
        if (insertedId == null) {
            throw new IllegalStateException("插入样本信息后未能读取数据库主键");
        }
        return insertedId;
    }

    private String taxonomyKey(BoldRecord record) {
        String source = String.join("|",
                normalized(record.getKingdom()), normalized(record.getPhylum()),
                normalized(record.getClassName()), normalized(record.getOrderName()),
                normalized(record.getFamily()), normalized(record.getSubfamily()),
                normalized(record.getTribe()), normalized(record.getGenus()),
                normalized(record.getSpecies()), normalized(record.getSubspecies()));
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(source.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 不可用", exception);
        }
    }

    private String normalized(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
