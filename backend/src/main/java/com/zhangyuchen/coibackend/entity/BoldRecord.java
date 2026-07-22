package com.zhangyuchen.coibackend.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * BOLD数据记录对象。
 *
 * 一条BoldRecord对象对应TSV文件中的一行数据。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "dnaSequence")
public class BoldRecord {

    // ==================== 样本标识信息 ====================

    private String processId;

    private String sampleId;

    private String fieldId;

    private String museumId;

    private String recordId;

    private String specimenId;

    private String binUri;

    private String collectionCode;

    private String institution;


    // ==================== 分类学信息 ====================

    private String taxId;

    private String kingdom;

    private String phylum;

    private String className;

    private String orderName;

    private String family;

    private String subfamily;

    private String tribe;

    private String genus;

    private String species;

    private String subspecies;


    // ==================== 鉴定信息 ====================

    private String identification;

    private String identificationMethod;

    private String identificationRank;

    private String identifiedBy;


    // ==================== 地理位置数据 ====================

    private String country;

    private String countryIso;

    private String province;

    private String region;

    private String site;

    private Double latitude;

    private Double longitude;

    private Double elevation;

    private Double depth;


    // ==================== DNA序列信息 ====================

    private String markerCode;

    /**
     * DNA序列正文。
     */
    private String dnaSequence;

    /**
     * 序列实际字符总数，包括N等不确定字符。
     */
    private Integer rawSequenceLength;

    /**
     * BOLD提供的nuc_basecount。
     */
    private Integer baseCount;

    /**
     * 非A、C、G、T字符的数量。
     */
    private Integer ambiguousBaseCount;
}