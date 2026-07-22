package com.zhangyuchen.coibackend.mapper;

import com.zhangyuchen.coibackend.entity.BoldRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface BoldImportMapper {

    @Select("SELECT id FROM taxonomy WHERE taxonomy_key = #{taxonomyKey}")
    Long findTaxonomyIdByKey(@Param("taxonomyKey") String taxonomyKey);

    @Insert("""
            INSERT INTO taxonomy
            (taxonomy_key, tax_id, kingdom, phylum, class_name, order_name,
             family, subfamily, tribe, genus, species, subspecies)
            VALUES
            (#{taxonomyKey}, #{record.taxId}, #{record.kingdom}, #{record.phylum},
             #{record.className}, #{record.orderName}, #{record.family},
             #{record.subfamily}, #{record.tribe}, #{record.genus},
             #{record.species}, #{record.subspecies})
            """)
    int insertTaxonomy(
            @Param("taxonomyKey") String taxonomyKey,
            @Param("record") BoldRecord record
    );

    @Select("SELECT id FROM specimen WHERE process_id = #{processId}")
    Long findSpecimenIdByProcessId(@Param("processId") String processId);

    @Insert("""
            INSERT INTO specimen
            (process_id, sample_id, field_id, museum_id, record_id, specimen_code,
             bin_uri, collection_code, institution, taxonomy_id)
            VALUES
            (#{record.processId}, #{record.sampleId}, #{record.fieldId},
             #{record.museumId}, #{record.recordId}, #{record.specimenId},
             #{record.binUri}, #{record.collectionCode}, #{record.institution},
             #{taxonomyId})
            """)
    int insertSpecimen(
            @Param("record") BoldRecord record,
            @Param("taxonomyId") long taxonomyId
    );

    @Update("""
            UPDATE specimen
            SET sample_id = #{record.sampleId},
                field_id = #{record.fieldId},
                museum_id = #{record.museumId},
                record_id = #{record.recordId},
                specimen_code = #{record.specimenId},
                bin_uri = #{record.binUri},
                collection_code = #{record.collectionCode},
                institution = #{record.institution},
                taxonomy_id = #{taxonomyId}
            WHERE id = #{id}
            """)
    int updateSpecimen(
            @Param("id") long id,
            @Param("record") BoldRecord record,
            @Param("taxonomyId") long taxonomyId
    );

    @Insert("""
            INSERT INTO barcode_sequence
            (specimen_id, marker_code, dna_sequence, raw_sequence_length,
             base_count, ambiguous_base_count)
            VALUES
            (#{specimenId}, #{record.markerCode}, #{record.dnaSequence},
             #{record.rawSequenceLength}, #{record.baseCount},
             #{record.ambiguousBaseCount})
            ON DUPLICATE KEY UPDATE
                dna_sequence = VALUES(dna_sequence),
                raw_sequence_length = VALUES(raw_sequence_length),
                base_count = VALUES(base_count),
                ambiguous_base_count = VALUES(ambiguous_base_count)
            """)
    int upsertSequence(
            @Param("record") BoldRecord record,
            @Param("specimenId") long specimenId
    );

    @Insert("""
            INSERT INTO location
            (specimen_id, country, country_iso, province, region, site,
             latitude, longitude, elevation, depth)
            VALUES
            (#{specimenId}, #{record.country}, #{record.countryIso},
             #{record.province}, #{record.region}, #{record.site},
             #{record.latitude}, #{record.longitude}, #{record.elevation},
             #{record.depth})
            ON DUPLICATE KEY UPDATE
                country = VALUES(country),
                country_iso = VALUES(country_iso),
                province = VALUES(province),
                region = VALUES(region),
                site = VALUES(site),
                latitude = VALUES(latitude),
                longitude = VALUES(longitude),
                elevation = VALUES(elevation),
                depth = VALUES(depth)
            """)
    int upsertLocation(
            @Param("record") BoldRecord record,
            @Param("specimenId") long specimenId
    );

    @Insert("""
            INSERT INTO identification
            (specimen_id, identification_name, identification_method,
             identification_rank, identified_by)
            VALUES
            (#{specimenId}, #{record.identification},
             #{record.identificationMethod}, #{record.identificationRank},
             #{record.identifiedBy})
            ON DUPLICATE KEY UPDATE
                identification_name = VALUES(identification_name),
                identification_method = VALUES(identification_method),
                identification_rank = VALUES(identification_rank),
                identified_by = VALUES(identified_by)
            """)
    int upsertIdentification(
            @Param("record") BoldRecord record,
            @Param("specimenId") long specimenId
    );

    @Select("SELECT COUNT(*) FROM taxonomy")
    long countTaxonomy();

    @Select("SELECT COUNT(*) FROM specimen")
    long countSpecimen();

    @Select("SELECT COUNT(*) FROM barcode_sequence")
    long countBarcodeSequence();

    @Select("SELECT COUNT(*) FROM location")
    long countLocation();

    @Select("SELECT COUNT(*) FROM identification")
    long countIdentification();
}
