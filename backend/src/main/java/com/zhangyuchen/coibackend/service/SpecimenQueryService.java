package com.zhangyuchen.coibackend.service;

import com.zhangyuchen.coibackend.mapper.SpecimenMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SpecimenQueryService {

    private final SpecimenMapper specimenMapper;

    public SpecimenQueryService(SpecimenMapper specimenMapper) {
        this.specimenMapper = specimenMapper;
    }

    public Map<String, Object> getSummary() {
        Map<String, Object> databaseResult = specimenMapper.findSummary();
        Map<String, Object> result = new LinkedHashMap<>();

        result.put("status", "success");
        result.put("specimenCount", databaseResult.get("specimen_count"));
        result.put("speciesCount", databaseResult.get("species_count"));
        result.put("genusCount", databaseResult.get("genus_count"));
        result.put("familyCount", databaseResult.get("family_count"));
        result.put("countryCount", databaseResult.get("country_count"));
        result.put("coordinateCount", databaseResult.get("coordinate_count"));
        result.put("averageSequenceLength", databaseResult.get("average_sequence_length"));
        result.put("ambiguousSequenceCount", databaseResult.get("ambiguous_sequence_count"));

        return result;
    }

    public Map<String, Object> getSpecimens(int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        int offset = (safePage - 1) * safeSize;

        long totalElements = specimenMapper.countSpecimens();
        List<Map<String, Object>> records = specimenMapper.findSpecimens(safeSize, offset);
        long totalPages = (totalElements + safeSize - 1) / safeSize;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("page", safePage);
        result.put("size", safeSize);
        result.put("totalElements", totalElements);
        result.put("totalPages", totalPages);
        result.put("records", records);
        return result;
    }

    public Map<String, Object> getSpecimenDetail(String processId) {
        Map<String, Object> record = specimenMapper.findSpecimenDetail(processId);
        if (record == null || record.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "没有找到 Process ID：" + processId
            );
        }
        return record;
    }

    public List<Map<String, Object>> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }
        String searchValue = "%" + keyword.trim().toLowerCase() + "%";
        return specimenMapper.search(searchValue);
    }
}
