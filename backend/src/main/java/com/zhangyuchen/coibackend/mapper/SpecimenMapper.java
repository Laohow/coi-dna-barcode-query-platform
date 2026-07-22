package com.zhangyuchen.coibackend.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface SpecimenMapper {

    @Select("""
            SELECT
                COUNT(DISTINCT s.id) AS specimen_count,
                COUNT(DISTINCT NULLIF(t.species, '')) AS species_count,
                COUNT(DISTINCT NULLIF(t.genus, '')) AS genus_count,
                COUNT(DISTINCT NULLIF(t.family, '')) AS family_count,
                COUNT(DISTINCT NULLIF(l.country, '')) AS country_count,
                SUM(
                    CASE
                        WHEN l.latitude IS NOT NULL
                         AND l.longitude IS NOT NULL
                        THEN 1
                        ELSE 0
                    END
                ) AS coordinate_count,
                ROUND(AVG(b.raw_sequence_length), 2) AS average_sequence_length,
                SUM(
                    CASE
                        WHEN b.ambiguous_base_count > 0
                        THEN 1
                        ELSE 0
                    END
                ) AS ambiguous_sequence_count
            FROM specimen s
            JOIN taxonomy t ON t.id = s.taxonomy_id
            JOIN barcode_sequence b ON b.specimen_id = s.id
            LEFT JOIN location l ON l.specimen_id = s.id
            """)
    Map<String, Object> findSummary();

    @Select("SELECT COUNT(*) FROM specimen")
    long countSpecimens();

    @Select("""
            SELECT
                s.process_id AS processId,
                s.sample_id AS sampleId,
                t.species AS species,
                t.genus AS genus,
                t.family AS family,
                b.marker_code AS markerCode,
                b.raw_sequence_length AS sequenceLength,
                b.ambiguous_base_count AS ambiguousBaseCount,
                l.country AS country,
                l.province AS province
            FROM specimen s
            JOIN taxonomy t ON t.id = s.taxonomy_id
            JOIN barcode_sequence b ON b.specimen_id = s.id
            LEFT JOIN location l ON l.specimen_id = s.id
            ORDER BY s.id
            LIMIT #{size} OFFSET #{offset}
            """)
    List<Map<String, Object>> findSpecimens(
            @Param("size") int size,
            @Param("offset") int offset
    );

    @Select("""
            SELECT
                s.process_id AS processId,
                s.sample_id AS sampleId,
                s.field_id AS fieldId,
                s.museum_id AS museumId,
                s.record_id AS recordId,
                s.specimen_code AS specimenCode,
                s.bin_uri AS binUri,
                s.institution AS institution,
                t.tax_id AS taxId,
                t.kingdom AS kingdom,
                t.phylum AS phylum,
                t.class_name AS className,
                t.order_name AS orderName,
                t.family AS family,
                t.subfamily AS subfamily,
                t.tribe AS tribe,
                t.genus AS genus,
                t.species AS species,
                t.subspecies AS subspecies,
                b.marker_code AS markerCode,
                b.dna_sequence AS dnaSequence,
                b.raw_sequence_length AS rawSequenceLength,
                b.base_count AS baseCount,
                b.ambiguous_base_count AS ambiguousBaseCount,
                l.country AS country,
                l.country_iso AS countryIso,
                l.province AS province,
                l.region AS region,
                l.site AS site,
                l.latitude AS latitude,
                l.longitude AS longitude,
                l.elevation AS elevation,
                l.depth AS depth,
                i.identification_name AS identificationName,
                i.identification_method AS identificationMethod,
                i.identification_rank AS identificationRank,
                i.identified_by AS identifiedBy
            FROM specimen s
            JOIN taxonomy t ON t.id = s.taxonomy_id
            JOIN barcode_sequence b ON b.specimen_id = s.id
            LEFT JOIN location l ON l.specimen_id = s.id
            LEFT JOIN identification i ON i.specimen_id = s.id
            WHERE s.process_id = #{processId}
            """)
    Map<String, Object> findSpecimenDetail(@Param("processId") String processId);

    @Select("""
            SELECT
                s.process_id AS processId,
                s.sample_id AS sampleId,
                t.species AS species,
                t.genus AS genus,
                t.family AS family,
                b.marker_code AS markerCode,
                b.raw_sequence_length AS sequenceLength,
                l.country AS country,
                l.province AS province
            FROM specimen s
            JOIN taxonomy t ON t.id = s.taxonomy_id
            JOIN barcode_sequence b ON b.specimen_id = s.id
            LEFT JOIN location l ON l.specimen_id = s.id
            WHERE LOWER(COALESCE(t.species, '')) LIKE #{searchValue}
               OR LOWER(COALESCE(t.genus, '')) LIKE #{searchValue}
               OR LOWER(COALESCE(t.family, '')) LIKE #{searchValue}
               OR LOWER(s.process_id) LIKE #{searchValue}
            ORDER BY t.species, s.process_id
            LIMIT 100
            """)
    List<Map<String, Object>> search(@Param("searchValue") String searchValue);
}
