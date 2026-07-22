package com.zhangyuchen.coibackend.mapper;

import org.apache.ibatis.annotations.Select;

public interface DatabaseTestMapper {

    @Select("SELECT DATABASE()")
    String findDatabaseName();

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
